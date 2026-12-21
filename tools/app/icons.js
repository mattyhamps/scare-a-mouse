// Draws the app's icon and the launch screen from the game's own drawings in js/game.js, into the iOS project's asset
// catalog and the Android project's resources. The icon is "Peek" (Matt picked it, 9 December 2026): Pip peeking out of the hole on a plain cream background,
// with the game's castle (CASTLE_SCENE, the home screen's) faded on a hill behind, in soft colours.
// Usage: node tools/app/icons.js [--masks]       (then check that the PNGs have no transparency: Apple refuses icons that do)
const fs = require('fs'), path = require('path');
const { browser } = require('../screens/common');
const root = path.resolve(__dirname, '../..'), assets = path.join(root, 'app/ios/App/App/Assets.xcassets');
const src = fs.readFileSync(path.join(root, 'web/src/main/webapp/js/game.js'), 'utf8');
const MOUSE = /\n    mouse: '([^']*)'/.exec(src)[1];
const pip = (x, y, s) => `<g transform="translate(${x} ${y}) scale(${s})">${MOUSE}</g>`;
// the castle without its sky (moon, sparkles, ground, clouds), each colour swapped for a soft, faded one
const CASTLE = /const CASTLE_SCENE = `<svg[^>]*>([\s\S]*?)<\/svg>`/.exec(src)[1].split('\n')
  .filter(l => !/circle cx="13[06]"|fill="#d9a43a"><path|ellipse cx="80" cy="110"|<g fill="#f1e3c2">/.test(l)).join('\n');
const SOFT = { '#aaa194': '#ddcfb6', '#9b9285': '#d6c7ad', '#a8353a': '#e2b9a0', '#842629': '#d9aa91', '#2b3f6b': '#c9c0b4', '#2b1d14': '#c7b399', '#d9a43a': '#ecd08f' };
if (!/#a8353a/.test(CASTLE)) throw new Error("couldn't find the castle drawing (CASTLE_SCENE) in js/game.js");
// iOS rounds the corners itself, so the icon is a full square. Pip's lower half is hidden in the hole (the clip).
const ICON = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024">
  <defs><clipPath id="up"><rect x="0" y="0" width="1024" height="740"/><ellipse cx="512" cy="740" rx="300" ry="110"/></clipPath></defs>
  <rect width="1024" height="1024" fill="#f1e3c2"/><ellipse cx="740" cy="360" rx="360" ry="120" fill="#e8d6ad"/>
  <ellipse cx="200" cy="200" rx="70" ry="22" fill="#ead9b3"/><ellipse cx="300" cy="150" rx="50" ry="16" fill="#ead9b3"/>
  <g transform="translate(600 90) scale(2.6)">${CASTLE.replace(/#[0-9a-f]{6}/g, c => SOFT[c] || c)}</g>
  <ellipse cx="512" cy="752" rx="404" ry="170" fill="#c9a873"/><ellipse cx="512" cy="740" rx="380" ry="150" fill="#2b1d14"/>
  <g clip-path="url(#up)">${pip(142, 250, 7.4)}</g>
  <path d="M132 740 A380 150 0 0 0 892 740 A380 120 0 0 1 132 740 Z" fill="#1a110b"/></svg>`;
// The launch screen: Pip on the game's brown page, so the step into the home screen is smooth. iOS fills the screen
// with this square (cropping its sides on a phone), so Pip sits in the middle.
const SPLASH = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 2732 2732"><rect width="2732" height="2732" fill="#4a3328"/>${pip(1066, 1066, 6)}</svg>`;
// Android's adaptive icon: two layers of 108 units, of which the phone shows about the middle 72 through its own mask (a
// circle, a squircle, a square...) and may slide one against the other. Pip in the hole is the front layer, a little
// smaller so a circle doesn't cut the hole; the cream with the castle is the back one, the castle moved in from the
// corner the circle cuts off. 1536 here = 108, so the 1024 in the middle is what shows.
const layer = (inside, px = 1536) => `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${px} ${px}">${inside}</svg>`;
const HOLE = /(<ellipse cx="512" cy="752"[\s\S]*)<\/svg>/.exec(ICON)[1], UP = /<defs>[\s\S]*?<\/defs>/.exec(ICON)[0];
const FRONT = layer(`${UP}<g transform="translate(305 300) scale(.9)">${HOLE}</g>`);
const BACK = layer(`<rect width="1536" height="1536" fill="#f1e3c2"/><ellipse cx="960" cy="640" rx="430" ry="130" fill="#e8d6ad"/>
  <ellipse cx="500" cy="520" rx="70" ry="22" fill="#ead9b3"/><ellipse cx="600" cy="450" rx="50" ry="16" fill="#ead9b3"/>
  <g transform="translate(790 365) scale(2.5)">${CASTLE.replace(/#[0-9a-f]{6}/g, c => SOFT[c] || c)}</g>`);
// Before Android 8 there are no layers: the two together, already cut to a rounded square or a circle
const inner = svg => svg.replace(/^<svg[^>]*>|<\/svg>$/g, '');
const LEGACY = round => `<svg xmlns="http://www.w3.org/2000/svg" viewBox="256 256 1024 1024"><defs><clipPath id="cut"><rect x="296" y="296" width="944" height="944" rx="${round ? 472 : 190}"/></clipPath></defs>
  <g clip-path="url(#cut)">${inner(BACK)}${inner(FRONT)}</g></svg>`;
// Android's launch screen is a plain colour (values/styles.xml) with one picture in the middle, 288 units across, of which
// a circle of 192 shows: Pip, the same size on screen as on the iPhone's.
const SPLASH_PIP = layer(pip(56, 56, 1.76), 288);
(async () => {
  const b = await browser(), shot = async (svg, px, file, clear = false) => {
    const p = await b.newPage({ viewport: { width: px, height: px }, deviceScaleFactor: 1 });
    await p.setContent(`<body style="margin:0">${svg.replace('<svg ', `<svg width="${px}" height="${px}" style="display:block" `)}</body>`);
    await p.screenshot({ path: file, omitBackground: clear }); await p.close(); };
  await shot(ICON, 1024, path.join(assets, 'AppIcon.appiconset/AppIcon-512@2x.png'));
  for (const f of ['splash-2732x2732.png', 'splash-2732x2732-1.png', 'splash-2732x2732-2.png']) await shot(SPLASH, 2732, path.join(assets, 'Splash.imageset', f));
  fs.writeFileSync(path.join(__dirname, 'icon.svg'), ICON);
  const res = path.join(root, 'app/android/app/src/main/res');
  for (const [dpi, k] of [['mdpi', 1], ['hdpi', 1.5], ['xhdpi', 2], ['xxhdpi', 3], ['xxxhdpi', 4]]) {
    const dir = path.join(res, `mipmap-${dpi}`); fs.mkdirSync(dir, { recursive: true });
    await shot(FRONT, 108 * k, path.join(dir, 'ic_launcher_foreground.png'), true);
    await shot(BACK, 108 * k, path.join(dir, 'ic_launcher_background.png'));
    await shot(LEGACY(false), 48 * k, path.join(dir, 'ic_launcher.png'), true);
    await shot(LEGACY(true), 48 * k, path.join(dir, 'ic_launcher_round.png'), true);
  }
  fs.mkdirSync(path.join(res, 'drawable-xxxhdpi'), { recursive: true });
  await shot(SPLASH_PIP, 1152, path.join(res, 'drawable-xxxhdpi/splash_pip.png'), true);
  // a look at the adaptive icon under the masks phones use, and the launch picture in its circle: node tools/app/icons.js --masks
  if (process.argv.includes('--masks')) {
    const uri = svg => 'data:image/svg+xml;base64,' + Buffer.from(svg).toString('base64');
    const look = css => `<div style="width:300px;height:300px;overflow:hidden;position:relative;${css}"><img src="${uri(BACK)}" style="position:absolute;width:450px;left:-75px;top:-75px"><img src="${uri(FRONT)}" style="position:absolute;width:450px;left:-75px;top:-75px"></div>`;
    const p = await b.newPage({ viewport: { width: 1360, height: 380 } });
    await p.setContent(`<body style="margin:0;padding:30px;display:flex;gap:32px;background:#5b6f86">${look('border-radius:50%')}${look('border-radius:38%')}${look('border-radius:12%')}
      <div style="width:300px;height:300px;border-radius:50%;overflow:hidden;background:#4a3328;position:relative"><img src="${uri(SPLASH_PIP)}" style="position:absolute;width:450px;left:-75px;top:-75px"></div></body>`);
    const out = path.join(root, 'tools/screens/out'); fs.mkdirSync(out, { recursive: true });
    await p.screenshot({ path: path.join(out, 'android-icon-masks.png') });
  }
  await b.close();
  console.log('Wrote the app icon and the launch screen.');
})();
