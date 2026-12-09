// Draws the app's icon (Matt picked "D Board", 9 December 2026: Pip on the cream board with a red arrow to the hole)
// and the launch screen, from the game's own drawing of Pip in js/game.js, into the iOS project's asset catalog.
// Usage: node tools/app/icons.js        (then check that the PNGs have no transparency: Apple refuses icons that do)
const fs = require('fs'), path = require('path');
const { browser } = require('../screens/common');
const root = path.resolve(__dirname, '../..'), assets = path.join(root, 'app/ios/App/App/Assets.xcassets');
const src = fs.readFileSync(path.join(root, 'web/src/main/webapp/js/game.js'), 'utf8');
const MOUSE = /\n    mouse: '([^']*)'/.exec(src)[1];
const pip = (x, y, s) => `<g transform="translate(${x} ${y}) scale(${s})">${MOUSE}</g>`;
// iOS rounds the corners itself, so the icon is a full square
const ICON = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024"><rect width="1024" height="1024" fill="#f1e3c2"/>
  ${[0, 1, 2, 3].map(r => [0, 1, 2, 3].map(c => (r + c) % 2 ? `<rect x="${c * 256}" y="${r * 256}" width="256" height="256" fill="#e0cb9c"/>` : '').join('')).join('')}
  <ellipse cx="760" cy="790" rx="190" ry="95" fill="#2b1d14"/>${pip(120, 150, 5.4)}
  <path d="M520 560 L600 640 M600 640 L520 640 M600 640 L600 560" stroke="#a8353a" stroke-width="44" stroke-linecap="round" stroke-linejoin="round" fill="none"/></svg>`;
// The launch screen: Pip on the game's brown page, so the step into the home screen is smooth. iOS fills the screen
// with this square (cropping its sides on a phone), so Pip sits in the middle.
const SPLASH = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 2732 2732"><rect width="2732" height="2732" fill="#4a3328"/>${pip(1066, 1066, 6)}</svg>`;
(async () => {
  const b = await browser(), shot = async (svg, px, file) => {
    const p = await b.newPage({ viewport: { width: px, height: px }, deviceScaleFactor: 1 });
    await p.setContent(`<body style="margin:0">${svg.replace('<svg ', `<svg width="${px}" height="${px}" style="display:block" `)}</body>`);
    await p.screenshot({ path: file, omitBackground: false }); await p.close(); };
  await shot(ICON, 1024, path.join(assets, 'AppIcon.appiconset/AppIcon-512@2x.png'));
  for (const f of ['splash-2732x2732.png', 'splash-2732x2732-1.png', 'splash-2732x2732-2.png']) await shot(SPLASH, 2732, path.join(assets, 'Splash.imageset', f));
  fs.writeFileSync(path.join(__dirname, 'icon.svg'), ICON);
  await b.close();
  console.log('Wrote the app icon and the launch screen.');
})();
