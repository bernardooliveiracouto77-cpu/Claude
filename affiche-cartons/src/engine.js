/* engine.js — mini moteur 3D orthographique → SVG.
   Toutes les illustrations de l'affiche partagent la même caméra, la même
   lumière et les mêmes ombres portées : c'est ce qui leur donne l'aspect
   « motion design » cohérent. */
(function (global) {
  const NS = 'http://www.w3.org/2000/svg';
  const D2R = Math.PI / 180;

  const V = {
    add: (a, b) => [a[0] + b[0], a[1] + b[1], a[2] + b[2]],
    sub: (a, b) => [a[0] - b[0], a[1] - b[1], a[2] - b[2]],
    mul: (a, s) => [a[0] * s, a[1] * s, a[2] * s],
    dot: (a, b) => a[0] * b[0] + a[1] * b[1] + a[2] * b[2],
    cross: (a, b) => [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]],
    len: (a) => Math.hypot(a[0], a[1], a[2]),
    norm: (a) => { const l = Math.hypot(a[0], a[1], a[2]) || 1; return [a[0] / l, a[1] / l, a[2] / l]; },
    lerp: (a, b, t) => [a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t],
    avg: (pts) => { const s = [0, 0, 0]; for (const p of pts) { s[0] += p[0]; s[1] += p[1]; s[2] += p[2]; } return [s[0] / pts.length, s[1] / pts.length, s[2] / pts.length]; },
  };

  // Rotation de Rodrigues d'un point autour d'un axe passant par o
  function rotP(p, o, axis, ang) {
    const k = V.norm(axis), v = V.sub(p, o), c = Math.cos(ang), s = Math.sin(ang);
    return V.add(o, V.add(V.add(V.mul(v, c), V.mul(V.cross(k, v), s)), V.mul(k, V.dot(k, v) * (1 - c))));
  }
  const rotV = (v, axis, ang) => rotP(v, [0, 0, 0], axis, ang);

  function mk(tag, attrs, parent) {
    const e = document.createElementNS(NS, tag);
    if (attrs) for (const k in attrs) if (attrs[k] != null) e.setAttribute(k, attrs[k]);
    if (parent) parent.appendChild(e);
    return e;
  }

  // ---------- couleurs ----------
  const hex2rgb = (h) => { h = h.replace('#', ''); return [0, 2, 4].map((i) => parseInt(h.substr(i, 2), 16)); };
  const rgb2hex = (c) => '#' + c.map((x) => Math.max(0, Math.min(255, Math.round(x))).toString(16).padStart(2, '0')).join('');
  function mix(a, b, t) {
    const A = hex2rgb(a), B = hex2rgb(b);
    t = Math.max(0, Math.min(1, t));
    return rgb2hex(A.map((x, i) => x + (B[i] - x) * t));
  }
  // Matériau : { d: ombre, b: base, l: lumière }. lam = N·L dans [-1, 1].
  function tone(mat, lam) {
    if (mat.fixed) return mat.fixed;
    const t = (lam + 1) / 2;
    const kd = mat.kd ?? 0.22, k0 = mat.k0 ?? 0.64, kl = mat.kl ?? 0.95;
    if (t < k0) return mix(mat.d, mat.b, (t - kd) / (k0 - kd));
    return mix(mat.b, mat.l, (t - k0) / (kl - k0));
  }

  function hull(pts) {
    const p = pts.slice().sort((a, b) => a[0] - b[0] || a[1] - b[1]);
    const cr = (o, a, b) => (a[0] - o[0]) * (b[1] - o[1]) - (a[1] - o[1]) * (b[0] - o[0]);
    const lo = [], up = [];
    for (const q of p) { while (lo.length >= 2 && cr(lo[lo.length - 2], lo[lo.length - 1], q) <= 0) lo.pop(); lo.push(q); }
    for (let i = p.length - 1; i >= 0; i--) { const q = p[i]; while (up.length >= 2 && cr(up[up.length - 2], up[up.length - 1], q) <= 0) up.pop(); up.push(q); }
    up.pop(); lo.pop();
    return lo.concat(up);
  }

  const f2 = (n) => (Math.round(n * 100) / 100).toString();
  const pathOf = (pts, close = true) => 'M' + pts.map((p) => f2(p[0]) + ' ' + f2(p[1])).join('L') + (close ? 'Z' : '');

  let SCENE_N = 0;

  class Scene {
    constructor(svg, o) {
      this.svg = svg;
      const az = o.az * D2R, elv = o.el * D2R;
      const ca = Math.cos(az), sa = Math.sin(az), ce = Math.cos(elv), se = Math.sin(elv);
      this.R = [ca, -sa, 0];            // droite écran
      this.U = [sa * se, ca * se, ce];  // haut écran
      this.Vw = [-sa * ce, -ca * ce, se]; // vers le spectateur
      this.s = o.scale; this.cx = o.cx; this.cy = o.cy;
      const L = o.light || [-0.55, 0.78, 0.45];
      this.L = V.norm(V.add(V.add(V.mul(this.R, L[0]), V.mul(this.U, L[1])), V.mul(this.Vw, L[2])));
      const vh = V.norm([this.Vw[0], this.Vw[1], 0]);
      const sd = o.shadowDir || [0.85, 0.5];
      this.SD = V.norm(V.add(V.mul(this.R, sd[0]), V.mul(vh, -sd[1])));
      this.shadowLen = o.shadowLen ?? 0.55;
      this.uid = ++SCENE_N; this.gid = 0;
      this.defs = mk('defs', null, svg);
      this.bg = mk('g', null, svg);   // sol, ombres
      this.root = mk('g', null, svg); // objets
      this.cur = this.root;
      this.cache = new Map();
    }
    id(p) { return `s${this.uid}${p}${++this.gid}`; }

    // ---------- projection ----------
    P(p) { return [this.cx + this.s * V.dot(p, this.R), this.cy - this.s * V.dot(p, this.U)]; }
    Pl(v) { return [this.s * V.dot(v, this.R), -this.s * V.dot(v, this.U)]; }
    depth(p) { return V.dot(p, this.Vw); }
    visible(n) { return V.dot(n, this.Vw) > 1e-4; }
    lam(n) { return V.dot(n, this.L); }

    // ---------- structure ----------
    group(attrs, parent) { return mk('g', attrs, parent || this.cur); }
    into(g, fn) { const prev = this.cur; this.cur = g; try { fn(); } finally { this.cur = prev; } return g; }

    // Dégradé vertical discret (lumière en haut) pour donner du modelé aux faces
    fill(color, g = 0.05) {
      if (!g || color.startsWith('url') || color === 'none') return color;
      const key = 'lg' + color + g;
      if (this.cache.has(key)) return this.cache.get(key);
      const id = this.id('g');
      const lg = mk('linearGradient', { id, x1: 0, y1: 0, x2: 0, y2: 1 }, this.defs);
      mk('stop', { offset: 0, 'stop-color': mix(color, '#ffffff', g) }, lg);
      mk('stop', { offset: 1, 'stop-color': mix(color, '#000000', g * 0.7) }, lg);
      const url = `url(#${id})`; this.cache.set(key, url); return url;
    }
    blur(std) {
      const key = 'bl' + std;
      if (this.cache.has(key)) return this.cache.get(key);
      const id = this.id('f');
      const f = mk('filter', { id, x: '-60%', y: '-60%', width: '220%', height: '220%' }, this.defs);
      mk('feGaussianBlur', { stdDeviation: std }, f);
      const url = `url(#${id})`; this.cache.set(key, url); return url;
    }

    // ---------- primitives ----------
    path2(pts, fill, o = {}) {
      const a = { d: pathOf(pts, o.close !== false), fill };
      if (o.seal !== false && fill !== 'none') { a.stroke = fill; a['stroke-width'] = o.sw ?? 0.8; a['stroke-linejoin'] = 'round'; }
      if (o.stroke) { a.stroke = o.stroke; a['stroke-width'] = o.sw ?? 1; a['stroke-linejoin'] = 'round'; a['stroke-linecap'] = 'round'; }
      if (o.opacity != null) a.opacity = o.opacity;
      if (o.filter) a.filter = o.filter;
      if (o.dash) a['stroke-dasharray'] = o.dash;
      if (o.blend) a.style = `mix-blend-mode:${o.blend}`;
      return mk('path', a, o.parent || this.cur);
    }
    poly(pts3, fill, o = {}) { return this.path2(pts3.map((p) => this.P(p)), fill, o); }
    line(pts3, o = {}) {
      return mk('path', {
        d: pathOf(pts3.map((p) => this.P(p)), false), fill: 'none', stroke: o.stroke || '#fff',
        'stroke-width': o.sw ?? 2, 'stroke-linecap': o.cap || 'round', 'stroke-linejoin': 'round',
        'stroke-dasharray': o.dash, opacity: o.opacity,
      }, o.parent || this.cur);
    }

    // Face plane quelconque avec ombrage calculé (normale orientée vers 'toward')
    face(pts, mat, o = {}) {
      let n = V.norm(V.cross(V.sub(pts[1], pts[0]), V.sub(pts[2], pts[0])));
      if (o.normal) n = o.normal;
      if (!o.force && !this.visible(n)) return null;
      const col = tone(mat, this.lam(n));
      return this.poly(pts, this.fill(col, mat.g ?? 0.05), o);
    }

    // Parallélépipède : origine o, arêtes a (x), b (y), c (z)
    boxFaces(o, a, b, c, mats) {
      const P0 = o, P1 = V.add(o, a), P2 = V.add(P1, b), P3 = V.add(o, b);
      const B = [P0, P1, P2, P3], T = B.map((p) => V.add(p, c));
      const ctr = V.add(o, V.mul(V.add(V.add(a, b), c), 0.5));
      const F = [
        ['bottom', [B[0], B[3], B[2], B[1]]],
        ['top', [T[0], T[1], T[2], T[3]]],
        ['front', [B[0], B[1], T[1], T[0]]],
        ['right', [B[1], B[2], T[2], T[1]]],
        ['back', [B[2], B[3], T[3], T[2]]],
        ['left', [B[3], B[0], T[0], T[3]]],
      ];
      const out = [];
      for (const [name, pts] of F) {
        let n = V.norm(V.cross(V.sub(pts[1], pts[0]), V.sub(pts[2], pts[0])));
        if (V.dot(n, V.sub(V.avg(pts), ctr)) < 0) n = V.mul(n, -1);
        if (!this.visible(n)) continue;
        const mat = mats[name] || mats.all || mats;
        out.push({ name, pts, n, mat, col: tone(mat, this.lam(n)), depth: this.depth(V.avg(pts)) });
      }
      return out;
    }
    drawFaces(faces, o = {}) {
      const els = [];
      for (const f of faces) {
        const e = this.poly(f.pts, this.fill(f.col, f.mat.g ?? 0.05), { parent: o.parent, sw: o.sw });
        els.push(e);
        if (f.mat.edge && f.name === 'top' && o.rim !== false) { /* réservé */ }
      }
      return els;
    }
    box(o, a, b, c, mats, opt = {}) {
      const faces = this.boxFaces(o, a, b, c, mats);
      if (opt.collect) return faces;
      this.drawFaces(faces, opt);
      return faces;
    }
    aabb(x0, y0, z0, x1, y1, z1, mats, opt) {
      return this.box([x0, y0, z0], [x1 - x0, 0, 0], [0, y1 - y0, 0], [0, 0, z1 - z0], mats, opt);
    }
    // Sommets d'un parallélépipède (pour les ombres)
    boxPts(o, a, b, c) {
      const P0 = o, P1 = V.add(o, a), P2 = V.add(P1, b), P3 = V.add(o, b);
      return [P0, P1, P2, P3].flatMap((p) => [p, V.add(p, c)]);
    }

    // Groupe dont le repère local 2D est collé sur un plan 3D (o, u, v)
    plane(o, u, v, attrs = {}, parent) {
      const O = this.P(o), A = this.Pl(u), B = this.Pl(v);
      const m = [A[0], A[1], B[0], B[1], O[0], O[1]].map((n) => n.toFixed(4)).join(' ');
      return mk('g', { transform: `matrix(${m})`, ...attrs }, parent || this.cur);
    }

    // Recadrage : place l'ensemble des objets dans le rectangle cible
    fit(t, o = {}) {
      let dx, dy;
      if (o.lock) ({ dx, dy } = o.lock);
      else {
        const bb = this.root.getBBox();
        const ax = o.ax ?? 0.5, ay = o.ay ?? 1;
        dx = t.x + (t.w - bb.width) * ax - bb.x;
        dy = t.y + (t.h - bb.height) * ay - bb.y;
      }
      for (const g of [this.bg, this.root]) g.setAttribute('transform', `translate(${dx.toFixed(2)} ${dy.toFixed(2)})`);
      this.fitT = { dx, dy };
      return this.fitT;
    }

    // ---------- ombres ----------
    groundPt(p, k) { return [p[0] + this.SD[0] * p[2] * k, p[1] + this.SD[1] * p[2] * k, 0]; }
    shadow(points, o = {}) {
      const k = o.len ?? this.shadowLen;
      const pts = hull(points.map((p) => this.P(this.groundPt(p, k))));
      return this.path2(pts, o.color || '#1B2B52', { seal: false, opacity: o.opacity ?? 0.16, filter: this.blur(o.blur ?? 7), parent: o.parent || this.bg });
    }
    contact(points, o = {}) {
      const pts = hull(points.map((p) => this.P([p[0], p[1], 0])));
      return this.path2(pts, o.color || '#14203F', { seal: false, opacity: o.opacity ?? 0.28, filter: this.blur(o.blur ?? 2.6), parent: o.parent || this.bg });
    }

    // Cylindre (roues)
    cylinder(c0, axis, r, len, mat, o = {}) {
      const n = o.n || 44;
      const ax = V.norm(axis);
      const e1 = V.norm(V.cross(ax, Math.abs(ax[2]) < 0.9 ? [0, 0, 1] : [1, 0, 0]));
      const e2 = V.cross(ax, e1);
      const ring = (c, rr) => Array.from({ length: n }, (_, i) => { const t = (i / n) * 2 * Math.PI; return V.add(c, V.add(V.mul(e1, Math.cos(t) * rr), V.mul(e2, Math.sin(t) * rr))); });
      const c1 = V.add(c0, V.mul(ax, len));
      const A = ring(c0, r), B = ring(c1, r);
      const sides = [];
      for (let i = 0; i < n; i++) {
        const j = (i + 1) % n;
        const pts = [A[i], A[j], B[j], B[i]];
        const t = ((i + 0.5) / n) * 2 * Math.PI;
        const nn = V.add(V.mul(e1, Math.cos(t)), V.mul(e2, Math.sin(t)));
        if (!this.visible(nn)) continue;
        sides.push({ pts, col: tone(mat, this.lam(nn)) });
      }
      for (const sd of sides) this.poly(sd.pts, sd.col, { sw: 1.2 });
      const capN = this.visible(ax) ? ax : V.mul(ax, -1);
      const capC = this.visible(ax) ? c1 : c0;
      const capPts = this.visible(ax) ? B : A;
      this.poly(capPts, this.fill(tone(o.capMat || mat, this.lam(capN)), 0.06));
      if (o.hub) {
        this.poly(ring(V.add(capC, V.mul(capN, 0.02)), r * o.hub.r), this.fill(tone(o.hub.mat, this.lam(capN)), 0.12));
      }
      return { capC, capN };
    }
  }

  global.Iso = { V, D2R, mk, mix, tone, hull, pathOf, Scene, rotP, rotV, hex2rgb };
})(window);
