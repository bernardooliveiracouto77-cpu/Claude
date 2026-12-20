// PDF A4 portrait avec le QR code seul, centré, 12 cm : node render-qr.cjs qr-video.svg qr-code-A4.pdf
const fs = require('fs'); const { chromium } = require('playwright');
(async () => {
  const svg = fs.readFileSync(process.argv[2], 'utf8');
  const b = await chromium.launch(); const p = await b.newPage();
  await p.setContent(`<!DOCTYPE html><html><head><style>@page{size:210mm 297mm;margin:0}html,body{margin:0;width:210mm;height:297mm;background:#fff}
  body{display:grid;place-items:center}svg{width:120mm;height:120mm;display:block}</style></head><body>${svg}</body></html>`);
  await p.pdf({ path: process.argv[3], width: '210mm', height: '297mm', printBackground: true });
  await b.close();
})();
