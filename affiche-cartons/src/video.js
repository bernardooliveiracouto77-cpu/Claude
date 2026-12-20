/* video.js — timeline de la vidéo motion design (1920 × 1080).
   renderFrame(t) dessine l'image à l'instant t (en secondes) : tout est
   recalculé à chaque image, rien ne dépend des animations CSS. */
(function () {
  const $ = (id) => document.getElementById(id);
  const clamp = (x, a = 0, b = 1) => Math.min(b, Math.max(a, x));
  const prog = (t, a, b) => clamp((t - a) / (b - a));
  const lerp = (a, b, x) => a + (b - a) * x;
  const eOutC = (x) => 1 - Math.pow(1 - x, 3);
  const eInC = (x) => x * x * x;
  const eInOutC = (x) => (x < 0.5 ? 4 * x * x * x : 1 - Math.pow(-2 * x + 2, 3) / 2);
  const eInOutS = (x) => -(Math.cos(Math.PI * x) - 1) / 2;
  const eOutBack = (x, s = 1.70158) => (x <= 0 ? 0 : 1 + (s + 1) * Math.pow(x - 1, 3) + s * Math.pow(x - 1, 2));
  const eOutBounce = (x) => {
    const n = 7.5625, d = 2.75;
    if (x < 1 / d) return n * x * x;
    if (x < 2 / d) return n * (x -= 1.5 / d) * x + 0.75;
    if (x < 2.5 / d) return n * (x -= 2.25 / d) * x + 0.9375;
    return n * (x -= 2.625 / d) * x + 0.984375;
  };
  const { mix } = window.Iso;

  const SHOTS = {
    B: { t: [3.1, 7.9], n: '1', title: 'Coupez', sub: 'les grands cartons' },
    C: { t: [7.9, 13.5], n: '2', title: 'Pliez-les', sub: 'plusieurs fois' },
    D: { t: [13.5, 18.9], n: '3', title: 'Déposez-les', sub: 'dans le conteneur' },
    E: { t: [18.9, 26.5] },
  };
  const DURATION = 26.5;

  let G = null; // mesures et cadrages figés
  function init() {
    if (G) return;
    const hdr = $('hdrIn');
    const w0 = hdr.offsetWidth, h0 = hdr.offsetHeight;
    const sub = $('sub');
    G = {
      xi: (1920 - w0) / 2, yi: 380, w0, h0,
      subX: (1920 - sub.offsetWidth) / 2, subY: 380 + h0 + 44,
      dotsX: 1836 - $('dots').offsetWidth, words: [...document.querySelectorAll('#title .w > span')],
      lock: {},
    };
    // cadrage de chaque scène calculé une fois sur l'état final (pas de « tremblement » d'une image à l'autre)
    const tmp = document.createElementNS('http://www.w3.org/2000/svg', 'svg');
    tmp.setAttribute('style', 'position:absolute;left:0;top:0;width:440px;height:316px;visibility:hidden');
    document.body.appendChild(tmp);
    const lockOf = (fn, vb) => { tmp.setAttribute('viewBox', vb); tmp.innerHTML = ''; const S = fn(tmp); return S.fitT; };
    G.lock.cut = lockOf(Scenes.sceneCut, '0 0 440 316');
    G.lock.fold = lockOf(Scenes.sceneFold, '0 0 440 316');
    G.lock.drop = lockOf(Scenes.sceneDrop, '0 0 440 316');
    G.lock.neat = lockOf(Scenes.sceneNeat, '0 0 410 410');
    G.lock.mess = lockOf(Scenes.sceneMess, '0 0 410 410');
    tmp.remove();
  }

  const tf = (el, s, op) => { el.style.transform = s; if (op != null) el.style.opacity = op; };
  const redraw = (svg, fn, p) => { svg.innerHTML = ''; fn(svg, p); };
  const trail = (f, u, lags, min) => lags.map(([d, o]) => [f(u - d), o]).filter(([v]) => Math.abs(v - f(u)) > min);

  function caption(tau) {
    const n = eOutBack(prog(tau, 0.25, 0.7), 2.2);
    tf($('num'), `scale(${n})`);
    const a = eOutC(prog(tau, 0.35, 0.85)), b = eOutC(prog(tau, 0.5, 1.0));
    tf($('ct'), `translateY(${(1 - a) * 110}%)`);
    tf($('cs'), `translateY(${(1 - b) * 120}%)`);
  }

  function renderFrame(t) {
    init();
    // ---------- titre : apparition puis repli en en-tête ----------
    const lp = eOutBack(prog(t, 0.15, 0.8), 2.2);
    tf($('logo'), `scale(${lp}) rotate(${(1 - lp) * -40}deg)`);
    G.words.forEach((w, i) => { const e = eOutC(prog(t, 0.4 + i * 0.08, 1.0 + i * 0.08)); tf(w, `translateY(${(1 - e) * 115}%)`); });
    const m = eInOutC(prog(t, 2.45, 3.25));
    tf($('hdr'), `translate(${lerp(G.xi, 84, m)}px, ${lerp(G.yi, 50, m)}px) scale(${lerp(1, 0.44, m)})`);
    {
      const e = eOutC(prog(t, 1.05, 1.65)), f = eInC(prog(t, 2.25, 2.7));
      tf($('sub'), `translate(${G.subX}px, ${G.subY + (1 - e) * 30 - f * 40}px)`, e * (1 - f));
    }
    // ---------- pastilles d'étape ----------
    {
      const a = eOutC(prog(t, 3.2, 3.7)) * (1 - prog(t, 18.9, 19.3));
      tf($('dots'), `translate(${G.dotsX}px, ${64 + (1 - a) * -20}px)`, a);
      [...$('dots').children].forEach((d, i) => {
        const sh = SHOTS['BCD'[i]].t;
        const k = prog(t, sh[0] - 0.1, sh[0] + 0.3) * (1 - prog(t, sh[1] - 0.1, sh[1] + 0.3));
        d.style.background = mix('#D7DFEC', '#13285E', k);
        d.style.color = mix('#7486AF', '#FFFFFF', k);
        d.style.transform = `scale(${1 + 0.14 * k})`;
      });
    }

    // ---------- plans 1 à 3 ----------
    const shot = $('shot'), svg = $('ill');
    const cur = ['B', 'C', 'D'].find((k) => t >= SHOTS[k].t[0] && t < SHOTS[k].t[1]);
    if (!cur) shot.style.opacity = 0;
    else {
      const sh = SHOTS[cur], tau = t - sh.t[0], dur = sh.t[1] - sh.t[0];
      const e = eOutC(prog(tau, 0, 0.65)), x = eInC(prog(tau, dur - 0.5, dur));
      tf(shot, `translateX(${(1 - e) * 160 - x * 160}px)`, Math.min(e, 1 - x));
      if ($('num').textContent !== sh.n) { $('num').textContent = sh.n; $('ct').textContent = sh.title; $('cs').textContent = sh.sub; }
      caption(tau);
      const pop = 0.92 + 0.08 * eOutBack(prog(tau, 0, 0.7), 1.6);
      let zoom = 1;

      if (cur === 'B') {
        const fo = [0, 1, 2, 3].map((i) => Math.max(0, eOutBack(prog(tau, 0.5 + 0.09 * i, 1.05 + 0.09 * i), 2.0)));
        const ap = eOutC(prog(tau, 1.15, 1.6));
        const xs = 3.5 - 4.1 * eInOutS(prog(tau, 1.75, 3.95));
        const cutting = tau > 1.75 && tau < 3.95;
        const snip = cutting ? 3 + 11 * (0.5 + 0.5 * Math.cos(2 * Math.PI * 2.6 * (tau - 1.75))) : 13;
        redraw(svg, Scenes.sceneCut, { flaps: fo, cut: xs, rightSlit: false, scissors: { op: ap, off: [(1 - ap) * 80, -(1 - ap) * 50], rot: (1 - ap) * -25, snip }, lock: G.lock.cut });
      } else if (cur === 'C') {
        const A = (u) => 180 * eInOutC(prog(u, 1.0, 2.15));
        const A2 = (u) => 180 * eInOutC(prog(u, 2.9, 4.05));
        const lags = [[0.035, 0.34], [0.07, 0.22], [0.105, 0.12]];
        if (tau < 2.5) redraw(svg, Scenes.sceneFold, { alpha: A(tau), ghosts: trail(A, tau, lags, 1.5), arc: eOutC(prog(tau, 0.55, 1.05)), arcOp: 1 - prog(tau, 2.05, 2.4), lock: G.lock.fold });
        else redraw(svg, Scenes.sceneFold, { alpha2: A2(tau), ghosts2: trail(A2, tau, lags, 1.5), arc2: eOutC(prog(tau, 2.45, 2.95)), arc2Op: 1 - prog(tau, 4.1, 4.45), lock: G.lock.fold });
        zoom = 1.22 + 0.2 * eInOutC(prog(tau, 2.2, 3.0));
      } else {
        const lid = tau < 2.7 ? 114 * Math.max(0, eOutBack(prog(tau, 0.6, 1.15), 1.3)) : 114 * (1 - eOutBounce(prog(tau, 2.75, 3.45)));
        const DZ = (u) => {
          if (u < 1.7) return 8.5 + 1.2 * (1 - eOutC(prog(u, 1.2, 1.7)));
          if (u < 2.2) { const k = prog(u, 1.7, 2.2); return 8.5 - 12.1 * k * k; }
          return -3.6 + 0.45 * Math.sin(Math.PI * prog(u, 2.2, 2.42));
        };
        const ghosts = tau > 1.72 && tau < 2.26 ? trail(DZ, tau, [[0.03, 0.3], [0.06, 0.18], [0.09, 0.09]], 0.15) : [];
        redraw(svg, Scenes.sceneDrop, { lid, dz: DZ(tau), ghosts, bundleOp: eOutC(prog(tau, 1.2, 1.5)), arrow: eOutC(prog(tau, 0.95, 1.45)), arrowOp: 1 - prog(tau, 2.4, 2.7), lock: G.lock.drop });
      }
      tf(svg, `scale(${pop * zoom})`);
    }

    // ---------- comparaison ----------
    {
      const [a] = SHOTS.E.t, tau = t - a;
      const on = t >= a;
      const eY = on ? eOutC(prog(tau, 0.1, 0.75)) : 0, eN = on ? eOutC(prog(tau, 0.25, 0.9)) : 0;
      tf($('pY'), `translateY(${(1 - eY) * 90}px)`, eY);
      tf($('pN'), `translateY(${(1 - eN) * 90}px)`, eN);
      if (on) {
        tf($('mY'), `scale(${eOutBack(prog(tau, 0.55, 0.95), 2.2)})`);
        tf($('mN'), `scale(${eOutBack(prog(tau, 0.7, 1.1), 2.2)})`);
        tf($('hY'), `translateY(${(1 - eOutC(prog(tau, 0.65, 1.1))) * 110}%)`);
        tf($('hN'), `translateY(${(1 - eOutC(prog(tau, 0.8, 1.25))) * 110}%)`);

        // bien rangé : les feuilles tombent une à une, puis ça brille
        const dz = [0, 1, 2, 3, 4].map((i) => { const st = 1.3 + 0.16 * i; return tau < st ? 999 : 20 * (1 - eOutBack(prog(tau, st, st + 0.5), 0.9)); });
        const spark = [0, 1, 2, 3].map((i) => tau < 2.5 ? 0 : eOutBack(prog(tau, 2.5 + 0.12 * i, 2.9 + 0.12 * i), 2) * (0.82 + 0.18 * Math.sin(2 * Math.PI * (1.3 * tau + 0.27 * i))));
        redraw($('cY'), Scenes.sceneNeat, { lid: 114 * Math.max(0, eOutBack(prog(tau, 0.8, 1.3), 1.3)), dz, spark, lock: G.lock.neat });

        // en désordre : les cartons s'entassent, ça déborde et ça tremble
        const dzM = [0, 1, 2, 3, 4].map((k) => { const st = 1.45 + 0.14 * k; return tau < st ? 999 : 26 * (1 - eOutBack(prog(tau, st, st + 0.5), 1.5)); });
        const gz = tau < 2.45 ? 999 : 16 * (1 - eOutBounce(prog(tau, 2.45, 3.2)));
        const bs = tau < 2.6 ? 0 : eOutBack(prog(tau, 2.6, 3.0), 2) * (1 + 0.08 * Math.sin(2 * Math.PI * 1.6 * (tau - 2.6)));
        redraw($('cN'), Scenes.sceneMess, { lid: 114 * Math.max(0, eOutBack(prog(tau, 0.95, 1.45), 1.3)), dz: dzM, gz, burst: bs, lock: G.lock.mess });
        const k = prog(tau, 2.2, 3.4);
        const ang = k > 0 && k < 1 ? 2.2 * Math.sin(2 * Math.PI * 7 * (tau - 2.2)) * (1 - k) : 0;
        tf($('cN'), `rotate(${ang}deg)`);
      }
    }
  }

  window.renderFrame = renderFrame;
  window.DURATION = DURATION;
})();
