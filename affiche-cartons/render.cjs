// Rendu de l'affiche : PNG haute définition (+ PDF vectoriel A3 paysage)
// usage : node render.cjs [sortie.png] [échelle] [--pdf sortie.pdf] [--a4] [--no-qr]
const path = require('path');
const { chromium } = require('playwright');

(async () => {
  const args = process.argv.slice(2);
  const pdfIdx = args.indexOf('--pdf');
  const pdfOut = pdfIdx >= 0 ? args.splice(pdfIdx, 2)[1] : null;
  const a4Idx = args.indexOf('--a4');
  if (a4Idx >= 0) args.splice(a4Idx, 1);
  const [W, H] = a4Idx >= 0 ? [297, 210] : [420, 297];
  const nqIdx = args.indexOf('--no-qr');
  if (nqIdx >= 0) args.splice(nqIdx, 1);
  const out = args[0] || path.join(__dirname, 'affiche-cartons.png');
  const scale = Number(args[1] || 3);
  const url = 'file://' + path.join(__dirname, 'src', 'index.html');

  const browser = await chromium.launch();
  const page = await browser.newPage({ viewport: { width: 1600, height: 1131 }, deviceScaleFactor: scale });
  page.on('console', (m) => console.log('console:', m.text()));
  page.on('pageerror', (e) => console.log('PAGEERROR:', e.message));
  await page.goto(url);
  await page.waitForFunction(() => window.__ready === true);
  await page.evaluate(async () => {
    await document.fonts.load("800 80px 'Gabarito'");
    await document.fonts.load("500 30px 'Gabarito'");
    await document.fonts.load("600 40px 'Material Symbols Rounded'", 'recycling');
    await document.fonts.ready;
  });
  if (nqIdx >= 0) await page.addStyleTag({ content: '.qr { display: none !important } h1 { font-size: 86px !important }' });
  await page.waitForTimeout(200);
  const el = await page.$('#poster');
  await el.screenshot({ path: out });
  console.log('PNG :', out);

  if (pdfOut) {
    await page.emulateMedia({ media: 'screen' });
    await page.addStyleTag({ content: `@page { size: ${W}mm ${H}mm; margin: 0 } html, body { background: #EEF2F8 !important; }` });
    await page.pdf({ path: pdfOut, width: `${W}mm`, height: `${H}mm`, printBackground: true, scale: (W / 25.4 * 96) / 1600, pageRanges: '1' });
    console.log('PDF :', pdfOut);
  }
  await browser.close();
})();
