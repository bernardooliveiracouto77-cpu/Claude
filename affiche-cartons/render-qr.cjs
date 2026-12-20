// QR code seul sur une page A4 portrait.
// usage : node render-qr.cjs qr-video.svg sortie.pdf [taille_mm=120] [--coin] [--n=3]
//   --coin : QR placé en haut à droite (marge 12 mm), avec un cadre de découpe en pointillés
//   --n=3  : nombre d'exemplaires, alignés en ligne vers la gauche
const fs = require('fs'); const { chromium } = require('playwright');
(async () => {
  const [svgPath, out, sizeArg] = process.argv.slice(2).filter((a) => !a.startsWith('--'));
  const n = Number((process.argv.find((a) => a.startsWith('--n=')) || '--n=1').slice(4));
  const coin = process.argv.includes('--coin');
  const size = Number(sizeArg || 120);
  // le QR code seul, sans la zone blanche du fichier (viewBox recadré sur les modules)
  const svg = fs.readFileSync(svgPath, 'utf8').replace(/<rect[^>]*\/>/, '').replace(/viewBox="-4 -4 (\d+) (\d+)"/, (m, a) => `viewBox="0 0 ${a - 8} ${a - 8}"`);
  const pad = 3; // marge blanche autour du code, en mm (≈ 7 modules à 2 cm)
  const css = coin
    ? `.row{position:absolute;top:12mm;right:12mm;display:flex;gap:8mm}.box{padding:${pad}mm;border:0.2mm dashed #9AA5BC}`
    : `body{display:grid;place-items:center}.row{display:grid;gap:10mm}`;
  const b = await chromium.launch(); const p = await b.newPage();
  await p.setContent(`<!DOCTYPE html><html><head><style>@page{size:210mm 297mm;margin:0}
  html,body{margin:0;width:210mm;height:297mm;background:#fff;position:relative}
  svg{width:${size}mm;height:${size}mm;display:block} ${css}</style></head>
  <body><div class="row">${Array(n).fill(`<div class="box">${svg}</div>`).join('')}</div></body></html>`);
  await p.pdf({ path: out, width: '210mm', height: '297mm', printBackground: true });
  await b.close();
})();
