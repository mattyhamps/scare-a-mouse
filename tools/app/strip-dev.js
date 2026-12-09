// Strips developer mode out of a copy of the built site, for the app's store builds (docs/APP_STORE.md, "Privacy
// checklist", item 1). Everything that belongs to developer mode sits between dev markers: /*<dev>*/ ... /*</dev>*/
// in the script and stylesheet, <!--<dev>--> ... <!--</dev>--> in the page. They're cut out with what's between them,
// then the result is checked: it fails if any trace of developer mode is left (the passphrase's fingerprint, the #dev=
// link, the developer flag, the test buttons, the reset button, the test date) or the script no longer parses.
// Usage: node tools/app/strip-dev.js SITE_DIR       (changes the files in SITE_DIR; never run it on web/src)
const fs = require('fs'), path = require('path'), vm = require('vm');
const dir = process.argv[2];
if (!dir || !fs.existsSync(path.join(dir, 'index.html'))) { console.error('usage: node tools/app/strip-dev.js SITE_DIR'); process.exit(2); }
if (path.resolve(dir).split(path.sep).includes('src')) { console.error('refusing to strip the source files: give a copy of the built site'); process.exit(2); }
const CUTS = { 'js/game.js': /\/\*<dev>\*\/[\s\S]*?\/\*<\/dev>\*\//g, 'css/game.css': /\/\*<dev>\*\/[\s\S]*?\/\*<\/dev>\*\//g, 'index.html': /<!--<dev>-->[\s\S]*?<!--<\/dev>-->/g };
const TRACES = [/DEV_HASH/, /devFlag/, /sam_dev/, /checkDevLink/, /resetProgress/, /devtest/, /TEST_DAY/, /#dev=/, /[0-9a-f]{64}/, /<\/?dev>/];
const bad = [];
for (const [file, cut] of Object.entries(CUTS)) {
  const f = path.join(dir, file), before = fs.readFileSync(f, 'utf8'), after = before.replace(cut, '');
  if (after === before) bad.push(`${file}: no dev markers found (already stripped, or the markers moved?)`);
  fs.writeFileSync(f, after);
}
for (const file of ['js/game.js', 'js/native.js', 'css/game.css', 'index.html']) {
  const text = fs.readFileSync(path.join(dir, file), 'utf8');
  for (const t of TRACES) { const m = t.exec(text); if (m) bad.push(`${file}: developer mode is still in it (${m[0].slice(0, 20)})`); }
}
try { new vm.Script(fs.readFileSync(path.join(dir, 'js/game.js'), 'utf8')); } catch (e) { bad.push(`js/game.js no longer parses: ${e.message}`); }
if (bad.length) { console.error(bad.join('\n')); process.exit(1); }
console.log(`Developer mode stripped from ${dir}.`);
