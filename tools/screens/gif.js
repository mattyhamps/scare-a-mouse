// Records a level being solved, for the README's GIF: places the intended solution one animal at a time, presses Go
// and saves a frame every step of the run until the mouse is in its hole.
// Usage: node tools/screens/gif.js 99      (frames go to tools/screens/out/gif-99/, then run frames-to-gif.py)
const fs = require('fs'), path = require('path'), { serve, browser, openLevel } = require('./common');
(async () => {
  const n = Number(process.argv[2] || 99), PORT = 8792, base = `http://localhost:${PORT}/`;
  const out = path.join(__dirname, 'out', `gif-${n}`); fs.rmSync(out, { recursive: true, force: true }); fs.mkdirSync(out, { recursive: true });
  const srv = serve(PORT), b = await browser();
  const p = await b.newPage({ viewport: { width: 390, height: 740 }, deviceScaleFactor: 1 });
  await openLevel(p, base, n);
  let k = 0; const frame = async (hold = 1) => { for (let i = 0; i < hold; i++) await p.screenshot({ path: path.join(out, `${String(k++).padStart(4, '0')}.png`) }); };
  await frame(8);
  const L = await p.evaluate(async i => (await (await fetch('levels.json')).json())[i], n - 1), rem = [...L.inv];
  for (const s of L.solution) {
    const i = rem.indexOf(s.t); await p.click(`.piece[data-i="${i}"]`); rem.splice(i, 1);
    await p.evaluate(s => [...document.querySelectorAll('.floor')].find(e => +e.dataset.x === s.x && +e.dataset.y === s.y && !e.classList.contains('turn')).click(), s);
    await p.waitForTimeout(250); await frame(5);
  }
  await p.click('#goBtn');
  for (let t = 0; t < 400 && !(await p.$('#win.show')); t++) { await frame(); await p.waitForTimeout(40); }
  await p.waitForTimeout(400); await frame(20);
  console.log(`${k} frames in ${out}`);
  await b.close(); srv.close();
})();
