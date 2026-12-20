/* scenes.js — les cinq illustrations de l'affiche */
(function () {
  const { V, D2R, mk, mix, tone, Scene, rotP, rotV, pathOf } = window.Iso;

  // Caméra et lumière communes à toutes les scènes
  const CAM = { az: -28, el: 26 };

  // ---------- matériaux ----------
  const M = {
    kraft:   { d: '#99602F', b: '#C78A4E', l: '#E6B57A' },
    kraft2:  { d: '#8F592A', b: '#BC8045', l: '#DDA96E' },
    kraft3:  { d: '#A46B38', b: '#D09557', l: '#EDBE84' },
    kraftIn: { d: '#B58552', b: '#D8AF7E', l: '#EFD2A6' },
    edge:    { d: '#B9864B', b: '#DDB27A', l: '#F2D7A8', g: 0 },
    binBody: { d: '#1B2230', b: '#2F3A50', l: '#4A5876' },
    binIn:   { d: '#0D1118', b: '#161C27', l: '#202836', g: 0 },
    rim:     { d: '#212938', b: '#3A465D', l: '#5D6D8C' },
    lid:     { d: '#163B9B', b: '#2658D8', l: '#548BF7' },
    lidIn:   { d: '#11307E', b: '#1D46B2', l: '#3C6EDD' },
    wheel:   { d: '#0C1015', b: '#1A2029', l: '#2E3644' },
    hub:     { d: '#6A7486', b: '#9BA6B9', l: '#CDD4E0' },
  };
  const BLUE = '#2457D6';
  const STEP_BOX = { x: 14, y: 8, w: 412, h: 296 };
  const CMP_BOX = { x: 8, y: 26, w: 394, h: 364 };

  // ---------- utilitaires ----------
  const lerp = V.lerp;
  function bil(F, u, v) { // F = [B0, B1, T1, T0]
    return lerp(lerp(F[0], F[1], u), lerp(F[3], F[2], u), v);
  }
  function rotFn(rot) {
    return (v) => {
      if (rot.z) v = rotV(v, [0, 0, 1], rot.z * D2R);
      if (rot.x) v = rotV(v, [1, 0, 0], rot.x * D2R);
      if (rot.y) v = rotV(v, [0, 1, 0], rot.y * D2R);
      return v;
    };
  }
  function rbox(center, size, rot, mats) {
    const R = rotFn(rot);
    const a = R([size[0], 0, 0]), b = R([0, size[1], 0]), c = R([0, 0, size[2]]);
    const o = V.sub(center, V.mul(V.add(V.add(a, b), c), 0.5));
    return { o, a, b, c, mats };
  }
  function boxPts(bx) {
    const { o, a, b, c } = bx;
    const P0 = o, P1 = V.add(o, a), P2 = V.add(P1, b), P3 = V.add(o, b);
    return [P0, P1, P2, P3].flatMap((p) => [p, V.add(p, c)]);
  }
  const centerOf = (bx) => V.add(bx.o, V.mul(V.add(V.add(bx.a, bx.b), bx.c), 0.5));
  // Dessine une liste de boîtes triées de la plus lointaine à la plus proche
  function drawSorted(S, boxes) {
    const items = boxes.map((bx) => ({ bx, d: bx.depth ?? S.depth(centerOf(bx)) }));
    items.sort((p, q) => p.d - q.d);
    for (const it of items) {
      const faces = S.boxFaces(it.bx.o, it.bx.a, it.bx.b, it.bx.c, it.bx.mats);
      S.drawFaces(faces);
      if (it.bx.after) it.bx.after(S, it.bx, faces);
    }
  }

  // Courbe lisse (Catmull-Rom → Bézier)
  function smooth(pts) {
    let d = `M${pts[0][0].toFixed(2)} ${pts[0][1].toFixed(2)}`;
    for (let i = 0; i < pts.length - 1; i++) {
      const p0 = pts[i - 1] || pts[i], p1 = pts[i], p2 = pts[i + 1], p3 = pts[i + 2] || p2;
      const c1 = [p1[0] + (p2[0] - p0[0]) / 6, p1[1] + (p2[1] - p0[1]) / 6];
      const c2 = [p2[0] - (p3[0] - p1[0]) / 6, p2[1] - (p3[1] - p1[1]) / 6];
      d += `C${c1[0].toFixed(2)} ${c1[1].toFixed(2)} ${c2[0].toFixed(2)} ${c2[1].toFixed(2)} ${p2[0].toFixed(2)} ${p2[1].toFixed(2)}`;
    }
    return d;
  }
  // Flèche de mouvement : tracé épais + pointe arrondie
  function motionArrow(parent, pts, o = {}) {
    const w = o.w ?? 7, col = o.color || BLUE;
    let strokeCol = col;
    if (o.fade && o.S) {
      // la traînée naît en fondu, comme une trajectoire de motion design
      const id = o.S.id('fd');
      const a = pts[0], b = pts[Math.round((pts.length - 1) * (o.fadeAt ?? 0.4))];
      const lg = mk('linearGradient', { id, gradientUnits: 'userSpaceOnUse', x1: a[0], y1: a[1], x2: b[0], y2: b[1] }, o.S.defs);
      mk('stop', { offset: 0, 'stop-color': col, 'stop-opacity': 0 }, lg);
      mk('stop', { offset: 1, 'stop-color': col, 'stop-opacity': 1 }, lg);
      strokeCol = `url(#${id})`;
    }
    const n = pts.length, tip = pts[n - 1], prev = pts[n - 2];
    let dx = tip[0] - prev[0], dy = tip[1] - prev[1];
    const l = Math.hypot(dx, dy); dx /= l; dy /= l;
    const hl = w * 2.45, hw = w * 2.0;
    const base = [tip[0] - dx * hl, tip[1] - dy * hl];
    const body = pts.slice(0, n - 1).concat([[tip[0] - dx * hl * 0.6, tip[1] - dy * hl * 0.6]]);
    const g = mk('g', { opacity: o.opacity }, parent);
    mk('path', { d: smooth(body), fill: 'none', stroke: strokeCol, 'stroke-width': w, 'stroke-linecap': 'round', 'stroke-linejoin': 'round' }, g);
    const nx = -dy, ny = dx;
    const head = [tip, [base[0] + nx * hw, base[1] + ny * hw], [base[0] - nx * hw, base[1] - ny * hw]];
    mk('path', { d: pathOf(head), fill: col, stroke: col, 'stroke-width': w * 0.6, 'stroke-linejoin': 'round' }, g);
    return g;
  }
  function strokes(parent, lines, o = {}) {
    const g = mk('g', { opacity: o.opacity ?? 1 }, parent);
    for (const [a, b, w] of lines) mk('path', { d: `M${a[0].toFixed(2)} ${a[1].toFixed(2)}L${b[0].toFixed(2)} ${b[1].toFixed(2)}`, stroke: o.color || BLUE, 'stroke-width': w ?? o.w ?? 5, 'stroke-linecap': 'round', fill: 'none' }, g);
    return g;
  }
  // Rayons d'accentuation autour d'un point (tirets orientés vers l'extérieur)
  function burst(parent, c, angles, r0, r1, o = {}) {
    const lines = angles.map((a) => {
      const k = [Math.cos(a * D2R), Math.sin(a * D2R)];
      return [[c[0] + k[0] * r0, c[1] + k[1] * r0], [c[0] + k[0] * r1, c[1] + k[1] * r1], o.w ?? 6];
    });
    return strokes(parent, lines, o);
  }
  function sparkle(parent, x, y, r, col) {
    const k = r * 0.2;
    const d = `M${x} ${y - r}Q${x + k} ${y - k} ${x + r} ${y}Q${x + k} ${y + k} ${x} ${y + r}Q${x - k} ${y + k} ${x - r} ${y}Q${x - k} ${y - k} ${x} ${y - r}Z`;
    return mk('path', { d, fill: col }, parent);
  }
  // Disque de sol très doux sous chaque illustration
  function stage(S, cx, cy, r, col, op = 1) {
    const g = S.plane([cx, cy, 0], [1, 0, 0], [0, 1, 0], {}, S.bg);
    const id = S.id('st');
    const rg = mk('radialGradient', { id }, S.defs);
    mk('stop', { offset: 0, 'stop-color': col, 'stop-opacity': op }, rg);
    mk('stop', { offset: 0.55, 'stop-color': col, 'stop-opacity': op * 0.7 }, rg);
    mk('stop', { offset: 1, 'stop-color': col, 'stop-opacity': 0 }, rg);
    mk('circle', { cx: 0, cy: 0, r, fill: `url(#${id})` }, g);
  }

  // Volet de carton articulé sur l'arête A→B ; w = direction vers l'intérieur (fermé)
  function flap(A, B, w, angDeg, len, t, mats) {
    const a = angDeg * D2R;
    const dir = V.add(V.mul(w, Math.cos(a)), V.mul([0, 0, 1], Math.sin(a)));
    const nOut = V.sub(V.mul([0, 0, 1], Math.cos(a)), V.mul(w, Math.sin(a)));
    return { o: A, a: V.sub(B, A), b: V.mul(dir, len), c: V.mul(nOut, t), mats };
  }

  // ======================================================================
  // 1. Couper : grand carton ouvert + ciseaux
  // ======================================================================
  function sceneCut(svg, p = {}) {
    const S = new Scene(svg, { ...CAM, scale: 27.5, cx: 200, cy: 200 });
    const W = 7.0, D = 5.0, H = 4.5, t = 0.13, fl = 2.5;
    const x0 = -W / 2, x1 = W / 2, y0 = -D / 2, y1 = D / 2;
    const FL = { top: M.kraft, bottom: M.kraftIn, all: M.edge };

    const fo = p.flaps ?? [1, 1, 1, 1];
    const FA = [104 * fo[0], 114 * fo[1], 122 * fo[2], 128 * fo[3]];
    const flaps = {
      back: flap([x1, y1 - t, H], [x0, y1 - t, H], [0, -1, 0], FA[0], fl, t, FL),
      left: flap([x0 + t, y1, H], [x0 + t, y0, H], [1, 0, 0], FA[1], fl, t, FL),
      front: flap([x0, y0 + t, H], [x1, y0 + t, H], [0, 1, 0], FA[2], fl, t, FL),
      right: flap([x1 - t, y0, H], [x1 - t, y1, H], [-1, 0, 0], FA[3], fl, t, FL),
    };
    // volets du fond : derrière l'intérieur s'ils sont ouverts, par-dessus s'ils sont rabattus
    const backOpen = [], backClosed = [];
    (FA[0] >= 90 ? backOpen : backClosed).push(flaps.back);
    (FA[1] >= 90 ? backOpen : backClosed).push(flaps.left);

    stage(S, 0.6, 0.4, 8.2, '#D3DCEA', 0.9);
    const pts = [];
    for (const x of [x0, x1]) for (const y of [y0, y1]) for (const z of [0, H]) pts.push([x, y, z]);
    Object.values(flaps).forEach((f) => pts.push(...boxPts(f)));
    S.shadow(pts, { len: 0.42, opacity: 0.14, blur: 9 });
    S.contact([[x0, y0, 0], [x1, y0, 0], [x1, y1, 0], [x0, y1, 0]], { opacity: 0.3, blur: 2.2 });

    drawSorted(S, backOpen);

    // intérieur
    const zf = 0.12;
    const floor = [[x0 + t, y0 + t, zf], [x1 - t, y0 + t, zf], [x1 - t, y1 - t, zf], [x0 + t, y1 - t, zf]];
    const ib = [[x1 - t, y1 - t, zf], [x0 + t, y1 - t, zf], [x0 + t, y1 - t, H], [x1 - t, y1 - t, H]];
    const il = [[x0 + t, y1 - t, zf], [x0 + t, y0 + t, zf], [x0 + t, y0 + t, H], [x0 + t, y1 - t, H]];
    S.face(floor, M.kraftIn, { normal: [0, 0, 1], force: true });
    S.face(ib, M.kraftIn, { normal: [0, -1, 0], force: true });
    S.face(il, M.kraftIn, { normal: [1, 0, 0], force: true });
    const aoId = S.id('ao');
    const ao = mk('linearGradient', { id: aoId, x1: 0, y1: 0, x2: 0, y2: 1 }, S.defs);
    mk('stop', { offset: 0, 'stop-color': '#4A2A10', 'stop-opacity': 0.05 }, ao);
    mk('stop', { offset: 1, 'stop-color': '#4A2A10', 'stop-opacity': 0.42 }, ao);
    S.poly(ib, `url(#${aoId})`, { seal: false });
    S.poly(il, `url(#${aoId})`, { seal: false });

    // parois extérieures
    const front = [[x0, y0, 0], [x1, y0, 0], [x1, y0, H], [x0, y0, H]];
    const right = [[x1, y0, 0], [x1, y1, 0], [x1, y1, H], [x1, y0, H]];
    S.face(front, M.kraft, { normal: [0, -1, 0] });
    S.face(right, M.kraft, { normal: [1, 0, 0] });
    S.line([[x1, y0, 0.05], [x1, y0, H - 0.02]], { stroke: '#F3CB93', sw: 1.4, opacity: 0.85 });

    // étiquette d'expédition
    {
      const g = S.plane([x0 + 0.55, y0 - 0.01, H - 0.5], [1, 0, 0], [0, 0, -1]);
      mk('rect', { x: 0, y: 0, width: 2.3, height: 1.45, rx: 0.14, fill: '#F7F1E6' }, g);
      const bars = [0.05, 0.1, 0.05, 0.05, 0.12, 0.05, 0.08, 0.05, 0.1, 0.05, 0.07];
      bars.forEach((w, i) => mk('rect', { x: 0.2 + i * 0.12, y: 0.22, width: w, height: 0.55, fill: '#3B2A1C', opacity: 0.85 }, g));
      mk('rect', { x: 0.2, y: 0.95, width: 1.9, height: 0.12, rx: 0.06, fill: '#B9AC98' }, g);
      mk('rect', { x: 0.2, y: 1.15, width: 1.3, height: 0.12, rx: 0.06, fill: '#CFC4B2' }, g);
      mk('rect', { x: 1.62, y: 0.22, width: 0.48, height: 0.55, rx: 0.08, fill: '#E2D6C2' }, g);
    }
    // pictogramme « haut »
    {
      const g = S.plane([x1 + 0.01, y0 + 1.3, H - 0.6], [0, 1, 0], [0, 0, -1], { opacity: 0.78 });
      const ink = '#6E4220';
      for (const dx of [0.2, 0.95]) {
        mk('path', { d: `M${dx + 0.3} 0.05 L${dx + 0.6} 0.42 L${dx + 0.4} 0.42 L${dx + 0.4} 1.05 L${dx + 0.2} 1.05 L${dx + 0.2} 0.42 L${dx} 0.42 Z`, fill: ink }, g);
      }
      mk('rect', { x: 0, y: 1.18, width: 1.75, height: 0.13, fill: ink }, g);
    }

    // ligne de coupe : fente (déjà coupé) puis pointillés
    const zc = 2.2, xs = p.cut ?? 0.95;
    const slit = (a, b) => {
      S.line([a, b], { stroke: '#4C2C12', sw: 3 });
      S.line([V.add(a, [0, 0, -0.08]), V.add(b, [0, 0, -0.08])], { stroke: '#F2CB93', sw: 1.1, opacity: 0.9 });
    };
    if (xs < x1 - 0.05) slit([xs, y0, zc], [x1, y0, zc]);
    if (p.rightSlit !== false) slit([x1, y0, zc], [x1, y1, zc]);
    const dashEnd = Math.min(xs - 2.5, x1 - 0.3);
    if (dashEnd > x0 + 0.7) S.line([[x0 + 0.42, y0, zc], [dashEnd, y0, zc]], { stroke: '#FFFFFF', sw: 3.2, dash: '7 8', opacity: p.dashOp ?? 1 });

    drawSorted(S, [...backClosed, flaps.front, flaps.right]);

    // ciseaux alignés sur la ligne de coupe
    const piv = S.P([xs, y0, zc]);
    const dv = S.Pl([1, 0, 0]);
    const ang = Math.atan2(dv[1], dv[0]) / D2R;
    const so = p.scissors ?? {};
    if ((so.op ?? 1) > 0) {
      const off = so.off ?? [0, 0];
      const sc = mk('g', { opacity: so.op ?? 1, transform: `translate(${(piv[0] + off[0]).toFixed(2)} ${(piv[1] + off[1]).toFixed(2)}) rotate(${(ang + (so.rot ?? 0)).toFixed(2)}) scale(${-0.54 * (so.scale ?? 1)} ${0.54 * (so.scale ?? 1)})` }, S.root);
      scissors(sc, S, so.snip ?? 13);
    }

    S.fit(STEP_BOX, { ay: 1, lock: p.lock });
    return S;
  }

  // Ciseaux vectoriels (repère local : pivot en 0,0, lames vers +x)
  function scissors(g, S, snip = 13) {
    const gid = (p) => S.id(p);
    const steel = gid('stl');
    const sg = mk('linearGradient', { id: steel, x1: 0, y1: 0, x2: 0, y2: 1 }, S.defs);
    mk('stop', { offset: 0, 'stop-color': '#F7F9FC' }, sg);
    mk('stop', { offset: 0.55, 'stop-color': '#CDD5E1' }, sg);
    mk('stop', { offset: 1, 'stop-color': '#8F9BAE' }, sg);
    const red = gid('red');
    const rg = mk('linearGradient', { id: red, x1: 0, y1: 0, x2: 0.4, y2: 1 }, S.defs);
    mk('stop', { offset: 0, 'stop-color': '#FF7466' }, rg);
    mk('stop', { offset: 0.6, 'stop-color': '#EE4038' }, rg);
    mk('stop', { offset: 1, 'stop-color': '#C42A28' }, rg);

    const piece = (sign) => {
      // sign = -1 : lame du haut / anneau du bas ; +1 : l'inverse
      const p = mk('g', { transform: `rotate(${sign * snip})` }, g);
      const s = -sign; // côté de l'anneau
      // tige + anneau
      mk('path', { d: `M-6 ${s * 4} C-26 ${s * 8} -40 ${s * 22} -52 ${s * 34}`, fill: 'none', stroke: `url(#${red})`, 'stroke-width': 15, 'stroke-linecap': 'round' }, p);
      mk('ellipse', { cx: -84, cy: s * 44, rx: 34, ry: 23, fill: 'none', stroke: `url(#${red})`, 'stroke-width': 14 }, p);
      mk('path', { d: `M-108 ${s * 36} Q-98 ${s * 24} -78 ${s * 24}`, fill: 'none', stroke: '#FFB2A8', 'stroke-width': 3.2, 'stroke-linecap': 'round', opacity: 0.75 }, p);
      // lame
      const f = sign < 0 ? -1 : 1; // côté du dos de la lame
      const blade = `M-18 ${-f * 3} L150 ${-f * 0.5} Q156 0 150 ${f * 3} C120 ${f * 13} 66 ${f * 27} 4 ${f * 27} C-10 ${f * 27} -20 ${f * 15} -18 ${-f * 3} Z`;
      mk('path', { d: blade, fill: `url(#${steel})` }, p);
      // biseau du tranchant
      mk('path', { d: `M-6 ${f * 2} L146 ${f * 1.6} Q120 ${f * 7} 70 ${f * 10} C40 ${f * 11} 10 ${f * 11} -6 ${f * 10} Z`, fill: '#FFFFFF', opacity: 0.55 }, p);
      mk('path', { d: `M8 ${f * 25} C62 ${f * 25} 116 ${f * 12} 146 ${f * 4}`, stroke: '#6F7C92', 'stroke-width': 1.8, fill: 'none', opacity: 0.55 }, p);
    };
    piece(1);
    piece(-1);
    mk('circle', { cx: 0, cy: 0, r: 8, fill: '#6F7C90' }, g);
    mk('circle', { cx: -1.4, cy: -1.4, r: 4.4, fill: '#EEF2F7' }, g);
  }

  // ======================================================================
  // 2. Plier : feuille de carton qui se replie (images fantômes)
  // ======================================================================
  function sceneFold(svg, p = {}) {
    const S = new Scene(svg, { ...CAM, scale: 37, cx: 200, cy: 200 });
    const Lh = 3.6, Wd = 5.0, t = 0.16, y0 = -Wd / 2;
    const FL = { top: M.kraft, bottom: M.kraftIn, all: M.edge };
    const crease = (a, b) => S.line([a, b], { stroke: '#FFFFFF', sw: 3, dash: '7 8', opacity: 0.95 });
    const arcArrow = (cx, r, from, to, prog, op) => {
      if (prog <= 0.02 || op <= 0.01) return;
      const yA = y0 - 0.5, pts = [];
      const end = from + (to - from) * prog;
      const n = Math.max(3, Math.ceil(Math.abs(end - from) / 4));
      for (let i = 0; i <= n; i++) { const a = from + ((end - from) * i) / n; pts.push(S.P([cx + Math.cos(a * D2R) * r, yA, t + Math.sin(a * D2R) * r])); }
      motionArrow(S.root, pts, { w: 7, color: BLUE, fade: true, S, fadeAt: 0.42, opacity: op });
    };
    const ghostsOf = (list, mk3) => {
      for (const [al, op] of list) {
        const g = S.group({ opacity: op });
        S.into(g, () => { const h = mk3(al); S.drawFaces(S.boxFaces(h.o, h.a, h.b, h.c, { all: M.kraftIn })); });
      }
    };

    stage(S, 0.4, 0.3, 8.6, '#D3DCEA', 0.9);

    if (p.alpha2 == null) {
      // premier pli
      const piv = [0, 0, t / 2];
      const half = (alpha) => {
        const a = -alpha * D2R;
        return { o: rotP([0, y0, 0], piv, [0, 1, 0], a), a: rotV([Lh, 0, 0], [0, 1, 0], a), b: [0, Wd, 0], c: rotV([0, 0, t], [0, 1, 0], a), mats: FL };
      };
      const cur = half(p.alpha ?? 100);
      const fixed = { o: [-Lh, y0, 0], a: [Lh, 0, 0], b: [0, Wd, 0], c: [0, 0, t] };
      S.shadow([...boxPts(fixed), ...boxPts(cur)], { len: 0.36, opacity: 0.13, blur: 8 });
      S.contact([[-Lh, y0, 0], [Lh * Math.max(0, Math.cos((p.alpha ?? 100) * D2R)), y0, 0], [Lh * Math.max(0, Math.cos((p.alpha ?? 100) * D2R)), -y0, 0], [-Lh, -y0, 0]], { opacity: 0.26, blur: 2 });

      S.aabb(-Lh, y0, 0, 0, -y0, t, FL);
      crease([-Lh / 2, y0 + 0.3, t + 0.01], [-Lh / 2, -y0 - 0.3, t + 0.01]);
      // images fantômes (trajectoire passée)
      ghostsOf(p.ghosts ?? [[14, 0.2], [38, 0.3], [64, 0.42]], half);
      S.drawFaces(S.boxFaces(cur.o, cur.a, cur.b, cur.c, cur.mats));
      const mid = V.add(cur.o, V.mul(cur.a, 0.5));
      const nn = V.mul(V.norm(cur.c), (p.alpha ?? 100) > 46 ? -0.01 : 1.01 * t / t);
      if ((p.alpha ?? 100) > 46) crease(...[V.add(mid, [0, 0.3, 0]), V.add(mid, [0, Wd - 0.3, 0])].map((q) => V.add(q, nn)));
      arcArrow(0, Lh + 1.0, 14, 166, p.arc ?? 1, p.arcOp ?? 1);
    } else {
      // second pli : la feuille déjà pliée en deux se replie encore
      const T2 = 2 * t, hx = -Lh / 2;
      const piv2 = [hx, 0, T2];
      const stackM = { top: M.kraftIn, bottom: M.kraft, all: M.edge };
      const mov = (al) => {
        const a = al * D2R;
        return { o: rotP([-Lh, y0, 0], piv2, [0, 1, 0], a), a: rotV([Lh / 2, 0, 0], [0, 1, 0], a), b: [0, Wd, 0], c: rotV([0, 0, T2], [0, 1, 0], a), mats: stackM };
      };
      const cur = mov(p.alpha2);
      const fixed = { o: [hx, y0, 0], a: [-hx, 0, 0], b: [0, Wd, 0], c: [0, 0, T2] };
      S.shadow([...boxPts(fixed), ...boxPts(cur)], { len: 0.36, opacity: 0.13, blur: 8 });
      S.contact([[Math.min(hx, hx - (Lh / 2) * Math.cos(p.alpha2 * D2R)), y0, 0], [0, y0, 0], [0, -y0, 0], [Math.min(hx, hx - (Lh / 2) * Math.cos(p.alpha2 * D2R)), -y0, 0]], { opacity: 0.26, blur: 2 });
      S.box(fixed.o, fixed.a, fixed.b, fixed.c, stackM);
      ghostsOf(p.ghosts2 ?? [], mov);
      S.drawFaces(S.boxFaces(cur.o, cur.a, cur.b, cur.c, cur.mats));
      arcArrow(hx, Lh / 2 + 1.0, 166, 14, p.arc2 ?? 0, p.arc2Op ?? 1);
    }

    S.fit(STEP_BOX, { ay: 1, lock: p.lock });
    return S;
  }

  // ======================================================================
  // Conteneur à roulettes (couvercle bleu)
  // ======================================================================
  function drawBin(S, o = {}) {
    const W = o.W ?? 7.2, D = o.D ?? 6.6, H = o.H ?? 8.4, base = 0.55, tap = 0.45;
    const rimH = 0.62, rimOut = 0.28, wall = 0.16;
    const x0 = -W / 2, x1 = W / 2, y0 = -D / 2, y1 = D / 2, Zt = H + rimH;
    const B = [[x0 + tap, y0 + tap, base], [x1 - tap, y0 + tap, base], [x1 - tap, y1 - tap, base], [x0 + tap, y1 - tap, base]];
    const T = [[x0, y0, H], [x1, y0, H], [x1, y1, H], [x0, y1, H]];
    const geo = { W, D, H, Zt, x0, x1, y0, y1, wall, base, tap, rimOut };

    // --- couvercle (articulé à l'arrière)
    const lidT = 0.34, over = 0.1;
    const hy = y1 + rimOut + 0.16, hz = Zt + 0.04;
    const lx0 = x0 - rimOut - over, lx1 = x1 + rimOut + over;
    const lfront = y0 - rimOut - 0.24;
    const len = hy - lfront;
    const alpha = (o.lid ?? 114) * D2R;
    const piv = [0, hy, hz];
    const RP = (p) => rotP(p, piv, [1, 0, 0], -alpha);
    const RV = (v) => rotV(v, [1, 0, 0], -alpha);
    const part = (oo, a, b, c, mats) => ({ o: RP(oo), a: RV(a), b: RV(b), c: RV(c), mats });
    const lidParts = [
      part([lx0, lfront, hz], [lx1 - lx0, 0, 0], [0, len, 0], [0, 0, lidT], { top: M.lid, bottom: M.lidIn, all: M.lid }),
      part([lx0, lfront, hz - 0.6], [lx1 - lx0, 0, 0], [0, 0.24, 0], [0, 0, 0.6], { all: M.lid }),
      part([lx0, lfront + 0.24, hz - 0.36], [0.22, 0, 0], [0, len - 0.6, 0], [0, 0, 0.36], { all: M.lid }),
      part([lx1 - 0.22, lfront + 0.24, hz - 0.36], [0.22, 0, 0], [0, len - 0.6, 0], [0, 0, 0.36], { all: M.lid }),
    ];
    const ribs = [];
    for (const fx of [0.3, 0.5, 0.7]) {
      const xx = lx0 + (lx1 - lx0) * fx - 0.09;
      ribs.push(part([xx, lfront + 0.5, hz - 0.2], [0.18, 0, 0], [0, len - 1.2, 0], [0, 0, 0.2], { all: M.lidIn }));
    }

    // --- ombres
    S.shadow([...B, ...T, ...lidParts.flatMap(boxPts)], { len: 0.3, opacity: 0.15, blur: 9 });
    S.contact([[x0 + tap - 0.1, y0 + tap - 0.1, 0], [x1 - tap + 0.1, y0 + tap - 0.1, 0], [x1 - tap + 0.1, y1 - tap + 0.5, 0], [x0 + tap - 0.1, y1 - tap + 0.5, 0]], { opacity: 0.34, blur: 2.6 });

    const drawLid = () => {
      const faces = [...lidParts, ...ribs].flatMap((p) => S.boxFaces(p.o, p.a, p.b, p.c, p.mats));
      faces.sort((p, q) => p.depth - q.depth);
      S.drawFaces(faces);
    };
    const lidBehind = alpha >= 92 * D2R;
    if (lidBehind) drawLid();

    // roue droite
    const wr = 1.05, wy = y1 - tap + 0.2, wz = wr + 0.02;
    S.cylinder([x1 - tap - 0.62, wy, wz], [1, 0, 0], wr, 0.82, M.wheel, { hub: { r: 0.42, mat: M.hub } });

    // intérieur
    const ib = [[x1 - tap - wall, y1 - tap - wall, base + 0.3], [x0 + tap + wall, y1 - tap - wall, base + 0.3], [x0 + wall, y1 - wall, Zt], [x1 - wall, y1 - wall, Zt]];
    const il = [[x0 + tap + wall, y1 - tap - wall, base + 0.3], [x0 + tap + wall, y0 + tap + wall, base + 0.3], [x0 + wall, y0 + wall, Zt], [x0 + wall, y1 - wall, Zt]];
    S.face(ib, M.binIn, { normal: [0, -1, 0], force: true });
    S.face(il, M.binIn, { normal: [1, 0, 0], force: true });
    const aoId = S.id('ao');
    const ao = mk('linearGradient', { id: aoId, x1: 0, y1: 0, x2: 0, y2: 1 }, S.defs);
    mk('stop', { offset: 0, 'stop-color': '#3A4A6A', 'stop-opacity': 0.35 }, ao);
    mk('stop', { offset: 0.25, 'stop-color': '#3A4A6A', 'stop-opacity': 0 }, ao);
    S.poly(ib, `url(#${aoId})`, { seal: false });

    const band = (ax0, ay0, ax1, ay1) => ({ o: [ax0, ay0, H], a: [ax1 - ax0, 0, 0], b: [0, ay1 - ay0, 0], c: [0, 0, rimH], mats: { all: M.rim } });
    const rimBack = band(x0 - rimOut, y1 - wall, x1 + rimOut, y1 + rimOut);
    const rimLeft = band(x0 - rimOut, y0 + wall, x0 + wall, y1 - wall);
    const rimFront = band(x0 - rimOut, y0 - rimOut, x1 + rimOut, y0 + wall);
    const rimRight = band(x1 - wall, y0 + wall, x1 + rimOut, y1 - wall);
    for (const b of [rimBack, rimLeft]) S.drawFaces(S.boxFaces(b.o, b.a, b.b, b.c, b.mats));

    if (o.inside) o.inside(S, geo);

    S.aabb(-1.2, y0 + tap + 0.05, 0, 1.2, y0 + tap + 0.95, base + 0.05, { all: M.wheel });

    const F = [B[0], B[1], T[1], T[0]];
    const Rf = [B[1], B[2], T[2], T[1]];
    S.face(F, M.binBody);
    S.face(Rf, M.binBody);
    {
      const nF = V.norm(V.cross(V.sub(F[1], F[0]), V.sub(F[2], F[0])));
      const base_ = tone(M.binBody, S.lam(nF));
      const P = [bil(F, 0.13, 0.1), bil(F, 0.87, 0.1), bil(F, 0.87, 0.86), bil(F, 0.13, 0.86)];
      S.poly(P, mix(base_, '#0B0F17', 0.22), { seal: false });
      S.line([P[0], P[1]], { stroke: mix(base_, '#FFFFFF', 0.16), sw: 1.6, cap: 'butt' });
      S.line([P[1], P[2]], { stroke: mix(base_, '#FFFFFF', 0.12), sw: 1.6, cap: 'butt' });
      S.line([P[3], P[2]], { stroke: mix(base_, '#000000', 0.35), sw: 1.6, cap: 'butt' });
      const c = bil(F, 0.5, 0.64);
      const vv = V.norm(V.sub(bil(F, 0.5, 0), bil(F, 0.5, 1)));
      const g = S.plane(c, [1, 0, 0], vv);
      const sz = o.badge ?? 2.1;
      mk('rect', { x: -sz / 2, y: -sz / 2, width: sz, height: sz, rx: sz * 0.24, fill: '#F4F7FC' }, g);
      const tx = mk('text', { x: 0, y: sz * 0.33, 'text-anchor': 'middle', 'font-family': 'Material Symbols Rounded', 'font-size': sz * 0.8, fill: BLUE, style: "font-feature-settings:'liga';font-variation-settings:'FILL' 1" }, g);
      tx.textContent = 'recycling';
    }
    S.line([B[1], T[1]], { stroke: '#6B7C9E', sw: 1.3, opacity: 0.8 });

    for (const b of [rimRight, rimFront]) S.drawFaces(S.boxFaces(b.o, b.a, b.b, b.c, b.mats));
    S.line([[x0 - rimOut, y0 - rimOut, Zt], [x1 + rimOut, y0 - rimOut, Zt]], { stroke: '#8494B4', sw: 1.4, opacity: 0.75 });
    if (!lidBehind) drawLid();

    if (o.front) o.front(S, geo);
    return geo;
  }

  // Feuilles de carton aplaties, rangées debout, parallèles à la face avant
  function neatSheets(S, g, o = {}) {
    const n = o.n ?? 6;
    const yb = g.y1 - g.wall - 0.5, yf = g.y0 + g.wall + 0.55;
    const mats = [M.kraft, M.kraft3, M.kraft2];
    const jit = [0, 0.14, -0.08, 0.1, -0.05, 0.08, 0, 0.06];
    const ins = [0, 0.2, 0.06, 0.26, 0.1, 0.22, 0.04, 0.16];
    const sh = [0, -0.12, 0.14, -0.04, 0.1, -0.14, 0.06, 0];
    const tilt = (o.tilt ?? 4) * D2R;
    const boxes = [];
    for (let i = 0; i < n; i++) {
      const f = n > 1 ? i / (n - 1) : 1;   // 0 = fond, 1 = devant
      const y = yb - (yb - yf) * f;
      const rise = (o.rise0 ?? 3.4) - (o.riseD ?? 1.3) * f + jit[i % 8];
      const xa = g.x0 + g.wall + 0.34 + ins[i % 8] + sh[i % 8], xb = g.x1 - g.wall - 0.34 - ins[(i + 3) % 8] + sh[i % 8];
      const dz = o.dz ? (o.dz[i] ?? 0) : 0;
      if (dz > 60) continue; // pas encore entrée dans le cadre
      const z0 = g.base + 0.6 + dz, top = g.Zt + rise + dz, h = top - z0;
      const c = [0, Math.sin(tilt) * h, Math.cos(tilt) * h];
      const m = mats[i % 3];
      const fx = [0.38, 0.62, 0.45, 0.7, 0.33, 0.56, 0.4, 0.66][i % 8];
      boxes.push({
        o: [xa, y - 0.12 - c[1], z0], a: [xb - xa, 0, 0], b: [0, 0.24, 0], c, mats: { front: m, back: m, top: M.edge, all: M.edge },
        after: o.crease === false ? null : (S, bx) => {
          // pli marqué : c'est un carton aplati
          const p0 = V.add(V.add(bx.o, V.mul(bx.a, fx)), [0, -0.012, 0]);
          const p1 = V.add(p0, bx.c);
          S.line([p0, p1], { stroke: '#7A4A20', sw: 1.6, opacity: 0.55, cap: 'butt' });
          S.line([V.add(p0, [0.07, 0, 0]), V.add(p1, [0.07, 0, 0])], { stroke: '#F1C88E', sw: 1.1, opacity: 0.7, cap: 'butt' });
        },
      });
    }
    drawSorted(S, boxes);
  }

  // ======================================================================
  // 3. Déposer : conteneur + carton plié qui descend
  // ======================================================================
  // Points denses le long d'une courbe Catmull-Rom (pour tracer une flèche progressivement)
  function densify(pts, per = 12) {
    const out = [];
    for (let i = 0; i < pts.length - 1; i++) {
      const p0 = pts[i - 1] || pts[i], p1 = pts[i], p2 = pts[i + 1], p3 = pts[i + 2] || p2;
      for (let k = 0; k < per; k++) {
        const t = k / per, t2 = t * t, t3 = t2 * t;
        out.push([0, 1].map((j) => 0.5 * ((2 * p1[j]) + (-p0[j] + p2[j]) * t + (2 * p0[j] - 5 * p1[j] + 4 * p2[j] - p3[j]) * t2 + (-p0[j] + 3 * p1[j] - 3 * p2[j] + p3[j]) * t3)));
      }
    }
    out.push(pts[pts.length - 1]);
    return out;
  }

  function sceneDrop(svg, p = {}) {
    const S = new Scene(svg, { ...CAM, scale: 15.5, cx: 200, cy: 200 });
    stage(S, 0.5, 0.6, 10.4, '#D3DCEA', 0.9);
    const dz = p.dz ?? 0;
    const geo = drawBin(S, {
      lid: p.lid ?? 114,
      inside(S, g) {
        neatSheets(S, g, { n: 4, rise0: -0.3, riseD: 0.3 });
        const mk3 = (z, mats) => ({ o: [-2.35, -0.55, g.Zt - 1.6 + z], a: [4.7, 0, 0], b: [0, 0.66, 0], c: [0, 0, 4.9], mats });
        for (const [gz, op] of p.ghosts ?? []) {
          const gg = S.group({ opacity: op });
          S.into(gg, () => { const b = mk3(gz, { all: M.kraftIn }); S.drawFaces(S.boxFaces(b.o, b.a, b.b, b.c, b.mats)); });
        }
        if ((p.bundleOp ?? 1) > 0) {
          const gg = S.group({ opacity: p.bundleOp ?? 1 });
          S.into(gg, () => {
            const bundle = mk3(dz, { front: M.kraft, back: M.kraft, top: M.edge, all: M.edge });
            S.drawFaces(S.boxFaces(bundle.o, bundle.a, bundle.b, bundle.c, bundle.mats));
            const top0 = V.add(bundle.o, bundle.c);
            for (const f of [0.34, 0.67]) S.line([V.add(top0, [0.12, 0.66 * f, 0.01]), V.add(top0, [4.58, 0.66 * f, 0.01])], { stroke: '#B88752', sw: 1, opacity: 0.9 });
          });
        }
      },
    });
    // flèche courbe qui plonge dans le conteneur
    const prog = p.arrow ?? 1;
    if (prog > 0.02 && (p.arrowOp ?? 1) > 0.01) {
      const ctrl = [
        S.P([geo.x0 - 1.4, geo.y0, geo.Zt + 6.2]), S.P([geo.x0 - 2.0, geo.y0, geo.Zt + 3.4]),
        S.P([geo.x0 - 1.0, geo.y0, geo.Zt + 1.2]), S.P([geo.x0 + 0.6, geo.y0, geo.Zt + 0.1]),
      ];
      const pts = prog >= 1 ? ctrl : densify(ctrl).slice(0, Math.max(3, Math.round(densify(ctrl).length * prog)));
      motionArrow(S.root, pts, { w: 7, color: BLUE, fade: true, S, fadeAt: 0.5, opacity: p.arrowOp ?? 1 });
    }

    S.fit(STEP_BOX, { ay: 1, lock: p.lock });
    return S;
  }

  // ======================================================================
  // Comparaison : conteneur bien rangé / en désordre
  // ======================================================================
  function sceneNeat(svg, p = {}) {
    const S = new Scene(svg, { ...CAM, scale: 17.5, cx: 200, cy: 200 });
    stage(S, 0.5, 0.6, 10.5, '#C6E6D3', 0.9);
    const geo = drawBin(S, { lid: p.lid ?? 114, inside: (S, g) => neatSheets(S, g, { n: 5, tilt: 2, dz: p.dz }) });
    const L = S.P([geo.x0 - 1.2, geo.y0, geo.Zt + 2.2]);
    const R = S.P([geo.x1 + 1.0, geo.y1, geo.Zt + 2.0]);
    const sp = p.spark ?? [1, 1, 1, 1];
    const spk = [[L[0] - 14, L[1] - 6, 13], [L[0] + 6, L[1] + 26, 7], [R[0] + 10, R[1] - 2, 12], [R[0] - 6, R[1] + 30, 6.5]];
    spk.forEach(([x, y, r], i) => { if (sp[i] > 0.01) sparkle(S.root, x, y, r * sp[i], '#1E9E57'); });
    S.fit(CMP_BOX, { ay: 1, lock: p.lock });
    return S;
  }

  // Carton ouvert (volets dressés) sous forme de pièces, dans un repère tourné
  function openBoxParts(center, W, D, H, rot, angles) {
    const t = 0.12, fl = Math.min(W, D) / 2;
    const x0 = -W / 2, x1 = W / 2, y0 = -D / 2, y1 = D / 2;
    const FL = { top: M.kraft, bottom: M.kraftIn, all: M.edge };
    const parts = [
      { o: [x0, y0, 0], a: [W, 0, 0], b: [0, t, 0], c: [0, 0, H], mats: { front: M.kraft, back: M.kraftIn, all: M.edge } },
      { o: [x0, y1 - t, 0], a: [W, 0, 0], b: [0, t, 0], c: [0, 0, H], mats: { back: M.kraft, front: M.kraftIn, all: M.edge } },
      { o: [x0, y0 + t, 0], a: [t, 0, 0], b: [0, D - 2 * t, 0], c: [0, 0, H], mats: { left: M.kraft, right: M.kraftIn, all: M.edge } },
      { o: [x1 - t, y0 + t, 0], a: [t, 0, 0], b: [0, D - 2 * t, 0], c: [0, 0, H], mats: { right: M.kraft, left: M.kraftIn, all: M.edge } },
      { o: [x0 + t, y0 + t, 0], a: [W - 2 * t, 0, 0], b: [0, D - 2 * t, 0], c: [0, 0, t], mats: { all: M.kraftIn } },
      flap([x0, y0 + t, H], [x1, y0 + t, H], [0, 1, 0], angles[0], fl, t, FL),
      flap([x1, y1 - t, H], [x0, y1 - t, H], [0, -1, 0], angles[1], fl, t, FL),
      flap([x0 + t, y1, H], [x0 + t, y0, H], [1, 0, 0], angles[2], fl, t, FL),
      flap([x1 - t, y0, H], [x1 - t, y1, H], [-1, 0, 0], angles[3], fl, t, FL),
    ];
    const R = rotFn(rot);
    const lc = [0, 0, H / 2];
    return parts.map((p) => ({ o: V.add(center, R(V.sub(p.o, lc))), a: R(p.a), b: R(p.b), c: R(p.c), mats: p.mats }));
  }

  function sceneMess(svg, p = {}) {
    const S = new Scene(svg, { ...CAM, scale: 17.5, cx: 200, cy: 200 });
    stage(S, 0.5, 0.6, 10.5, '#F2CDCD', 0.9);
    const boxM = (m) => ({ all: m });
    const tape = (S, bx) => {
      const { o, a, b, c } = bx;
      const n = V.norm(c);
      if (!S.visible(n)) return;
      const w = 0.32 / V.len(a);
      const T0 = V.add(o, c);
      const q = [V.add(T0, V.mul(a, 0.5 - w)), V.add(T0, V.mul(a, 0.5 + w)), V.add(V.add(T0, V.mul(a, 0.5 + w)), b), V.add(V.add(T0, V.mul(a, 0.5 - w)), b)];
      S.poly(q.map((r) => V.add(r, V.mul(n, 0.01))), '#F0D6A6', { opacity: 0.85, seal: false });
    };
    const dz = p.dz ?? [0, 0, 0, 0, 0];
    const spin = (i, r) => { const k = dz[i] ?? 0; return { z: r.z + k * 2.2, x: (r.x || 0) + k * 1.4, y: (r.y || 0) - k * 1.8 }; };
    const at = (i, c) => [c[0], c[1], c[2] + (dz[i] ?? 0)];
    const geo = drawBin(S, {
      lid: p.lid ?? 114,
      inside(S, g) {
        const Z = g.Zt;
        const items = [];
        if (dz[0] < 60) items.push(...openBoxParts(at(0, [-1.6, 1.3, Z + 1.5]), 4.4, 3.4, 3.4, spin(0, { z: 16, y: -26, x: 6 }), [120, 102, 128, 110]));
        if (dz[1] < 60) items.push({ ...rbox(at(1, [2.0, 1.5, Z + 1.9]), [3.6, 3.0, 3.6], spin(1, { z: -24, x: 12, y: 30 }), boxM(M.kraft3)), after: tape });
        if (dz[2] < 60) items.push(rbox(at(2, [-0.3, 0.3, Z + 2.8]), [6.0, 0.22, 6.6], spin(2, { z: 8, y: -16, x: -8 }), { front: M.kraft2, back: M.kraft2, all: M.edge }));
        if (dz[3] < 60) items.push({ ...rbox(at(3, [0.5, -1.6, Z + 0.7]), [3.9, 2.9, 2.9], spin(3, { z: 30, x: -16, y: -12 }), boxM(M.kraft2)), after: tape });
        if (dz[4] < 60) items.push(rbox(at(4, [3.2, -1.2, Z + 1.0]), [3.8, 0.2, 4.4], spin(4, { z: 14, y: 40 }), { front: M.kraft, back: M.kraft, all: M.edge }));
        drawSorted(S, items);
      },
      front(S, g) {
        const gz = p.gz ?? 0;
        if (gz > 60) return;
        const bx = { ...rbox([g.x1 + 2.7, g.y0 + 1.4, 1.1 + gz], [3.0, 2.3, 2.2], { z: -32 + gz * 3, x: gz * 2 }, boxM(M.kraft)), after: tape };
        const k = Math.max(0, 1 - gz / 10);
        S.contact(boxPts(bx).map((q) => [q[0], q[1], 0]), { opacity: 0.3 * k });
        S.shadow(boxPts(bx), { len: 0.4, opacity: 0.12 * k, blur: 7 });
        drawSorted(S, [bx]);
      },
    });
    const bs = p.burst ?? 1;
    if (bs > 0.01) {
      const L = S.P([geo.x0 - 0.8, geo.y0, geo.Zt + 3.4]);
      const R = S.P([geo.x1 + 0.9, geo.y1, geo.Zt + 3.8]);
      const r0 = 22 + (1 - Math.min(1, bs)) * -10, r1 = 22 + 22 * bs;
      burst(S.root, L, [190, 218, 246], r0, r1, { color: '#E0484D', w: 6, opacity: Math.min(1, bs) });
      burst(S.root, R, [-66, -38, -10], r0, r1, { color: '#E0484D', w: 6, opacity: Math.min(1, bs) });
    }
    S.fit(CMP_BOX, { ay: 1, lock: p.lock });
    return S;
  }

  window.Scenes = { sceneCut, sceneFold, sceneDrop, sceneNeat, sceneMess, CMP_BOX, STEP_BOX };
})();
