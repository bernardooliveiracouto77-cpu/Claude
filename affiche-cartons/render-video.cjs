// Rendu de la vidéo motion design (1920 × 1080) image par image, encodée en MP4 (H.264)
// usage : node render-video.cjs [sortie.mp4] [ips]        → vidéo complète
//         node render-video.cjs --stills 1.2,4.5 [dossier] → images fixes de contrôle
const path = require('path');
const { spawn } = require('child_process');
const { chromium } = require('playwright');

(async () => {
  const args = process.argv.slice(2);
  const browser = await chromium.launch();
  const page = await browser.newPage({ viewport: { width: 1920, height: 1080 }, deviceScaleFactor: 1 });
  page.on('pageerror', (e) => console.log('PAGEERROR:', e.message));
  page.on('console', (m) => console.log('console:', m.text()));
  await page.goto('file://' + path.join(__dirname, 'src', 'video.html'));
  await page.evaluate(async () => {
    await document.fonts.load("800 100px 'Gabarito'");
    await document.fonts.load("500 40px 'Gabarito'");
    await document.fonts.load("600 40px 'Material Symbols Rounded'", 'recycling');
    await document.fonts.ready;
  });

  if (args[0] === '--stills') {
    const dir = args[2] || __dirname;
    for (const t of args[1].split(',').map(Number)) {
      await page.evaluate((tt) => window.renderFrame(tt), t);
      await page.screenshot({ path: path.join(dir, `still-${t.toFixed(2)}.png`) });
    }
    await browser.close();
    return;
  }

  const out = args[0] || path.join(__dirname, 'video-cartons.mp4');
  const fps = Number(args[1] || 60);
  const duration = await page.evaluate(() => window.DURATION);
  const n = Math.round(duration * fps);
  const ff = spawn('ffmpeg', ['-y', '-loglevel', 'error', '-f', 'image2pipe', '-framerate', String(fps), '-i', '-',
    '-c:v', 'libx264', '-preset', 'slow', '-crf', '15', '-pix_fmt', 'yuv420p', '-tune', 'animation', '-movflags', '+faststart', out], { stdio: ['pipe', 'inherit', 'inherit'] });
  const t0 = Date.now();
  for (let f = 0; f < n; f++) {
    await page.evaluate((tt) => window.renderFrame(tt), f / fps);
    const buf = await page.screenshot({ type: 'png' });
    if (!ff.stdin.write(buf)) await new Promise((r) => ff.stdin.once('drain', r));
    if (f % 120 === 0) console.log(`image ${f}/${n} (${((Date.now() - t0) / 1000).toFixed(0)} s)`);
  }
  ff.stdin.end();
  await new Promise((r) => ff.on('close', r));
  await browser.close();
  console.log('MP4 :', out);
})();
