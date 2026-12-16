// Puts the store's products into App Store Connect (docs/APP_STORE.md, step 4) through the App Store Connect API:
// each in-app purchase with its English (U.S.) name and description, its price (set in US dollars; Apple works out
// every other country's), where it's sold (everywhere but the EU, which the app leaves out at first: Matt,
// 10 December 2026) and the review screenshot. Run by the "In-app purchases" workflow with the App Manager key.
//   node tools/app/products.js check    says what it would do, changes nothing
//   node tools/app/products.js create   creates what's missing
// Safe to run again: it skips what's there and never changes or deletes a product (a live product's ID and type
// can't change). The IDs must match PRODUCTS in js/game.js (this script checks).
const fs = require('fs'), path = require('path');
const { api, find, all, rel, theApp, upload } = require('./asc');
const mode = process.argv[2];
if (!['check', 'create'].includes(mode)) { console.error('usage: products.js check|create'); process.exit(2); }
const create = mode === 'create';
const SHOT = path.resolve(__dirname, '../../app/products/review-shop.png');   // the shop, for App Review

const C = 'CONSUMABLE', N = 'NON_CONSUMABLE';
// [product ID, type, reference name (only in App Store Connect), display name (30 at most), description (45 at most), US price]
const LIST = [
  ['pipsqueak.cheese15', C, '15 cheese', '15 Cheese', "About 5 hints' worth of cheese", '0.99'],
  ['pipsqueak.cheese40', C, '40 cheese', '40 Cheese', "About 13 hints' worth of cheese", '1.99'],
  ['pipsqueak.kit.puzzle.pass', N, 'Puzzle Kit with the Daily pass', 'Puzzle Kit', '8 hints, 8 checks, 3 sweeps, 15 cheese, pass', '2.99'],
  ['pipsqueak.kit.puzzle', C, 'Puzzle Kit', 'Puzzle Kit', '8 hints, 8 checks, 3 sweeps and 15 cheese', '1.99'],
  ['pipsqueak.kit.explorer.pass', N, 'Explorer Kit with the Daily pass', 'Explorer Kit', '15 hints, checks, 5 sweeps, 30 cheese, pass', '3.99'],
  ['pipsqueak.kit.explorer', C, 'Explorer Kit', 'Explorer Kit', '15 hints, 15 checks, 5 sweeps, 30 cheese', '2.99'],
  ['pipsqueak.kit.bundle.pass', N, 'Big Bundle with the Daily pass', 'Big Bundle', '20 hints, checks, 8 sweeps, 60 cheese, pass', '5.99'],
  ['pipsqueak.kit.bundle', C, 'Big Bundle', 'Big Bundle', '20 hints, 20 checks, 8 sweeps, 60 cheese', '4.99'],
  ['pipsqueak.dailypass', N, 'Daily pass', 'Daily Pass', 'Unlimited daily runs and every past puzzle', '1.99'],
];
// the EU's 27 countries (ISO 3166 alpha-3, as App Store Connect's territories use)
const EU = ['AUT', 'BEL', 'BGR', 'HRV', 'CYP', 'CZE', 'DNK', 'EST', 'FIN', 'FRA', 'DEU', 'GRC', 'HUN', 'IRL', 'ITA', 'LVA', 'LTU', 'LUX', 'MLT',
  'NLD', 'POL', 'PRT', 'ROU', 'SVK', 'SVN', 'ESP', 'SWE'];
const NOTE = 'Pipsqueak is a puzzle game. Cheese buys hints, checks and sweeps; kits hold those until used. The Daily pass gives '
  + 'unlimited runs on the daily puzzle and opens its archive. Open the cheese shop from the cheese count at the top of any level, '
  + 'or from the shop button on the home screen.';

// the IDs in the game (PRODUCTS in js/game.js)
const src = fs.readFileSync(path.resolve(__dirname, '../../web/src/main/webapp/js/game.js'), 'utf8');
const block = src.slice(src.indexOf('const PRODUCTS = {'), src.indexOf('const KITS'));
const inGame = new Set([...block.matchAll(/'(pipsqueak\.[a-z0-9.]+)'/g)].map(m => m[1]));
if (/\[PASS\]/.test(block)) inGame.add(/const PASS = '([^']+)'/.exec(src)[1]);
const here = new Set(LIST.map(p => p[0]));
const differ = [...inGame].filter(id => !here.has(id)).concat([...here].filter(id => !inGame.has(id)));
if (differ.length) { console.error('IDs differ from js/game.js: ' + differ.join(', ')); process.exit(1); }
for (const p of LIST) if (p[3].length > 30 || p[4].length > 45) { console.error('too long for App Store Connect: ' + p[0]); process.exit(1); }
if (!fs.existsSync(SHOT)) { console.error('missing ' + SHOT); process.exit(1); }
// Apple takes a picture of any size here, then refuses the product when it's added for review: it must be a real iPhone screen's
const png = fs.readFileSync(SHOT), size = `${png.readUInt32BE(16)}x${png.readUInt32BE(20)}`;
if (size !== '1320x2868') { console.error(`${SHOT} is ${size}, not 1320x2868 (the 6.9-inch iPhone)`); process.exit(1); }

(async () => {
  const app = await theApp();
  console.log(`App: ${app.attributes.name} (${app.id})`);
  const have = new Map((await all(`/v1/apps/${app.id}/inAppPurchasesV2?limit=200`)).map(p => [p.attributes.productId, p]));
  console.log(`Already in App Store Connect: ${have.size}.`);
  const territories = (await all('/v1/territories?limit=200')).map(t => t.id).filter(id => !EU.includes(id));
  let problems = 0;
  for (const [id, type, ref, name, desc, usd] of LIST) {
    let iap = have.get(id);
    if (iap) {
      if (iap.attributes.inAppPurchaseType !== type) { problems++; console.log(`  ${id}: is ${iap.attributes.inAppPurchaseType} there, ${type} here: left as it is`); }
    } else {
      console.log(`  ${id}: ${create ? 'creating' : 'would create'} "${name}" (${type === C ? 'consumable' : 'one-time'}), $${usd}`);
      if (!create) continue;
      iap = (await api('POST', '/v2/inAppPurchases', { data: { type: 'inAppPurchases',
        attributes: { name: ref, productId: id, inAppPurchaseType: type, reviewNote: NOTE, familySharable: false },
        relationships: { app: rel('apps', app.id) } } })).data;
    }
    // English (U.S.) name and description
    const locs = (await find(`/v2/inAppPurchases/${iap.id}/inAppPurchaseLocalizations?limit=50`)).data || [];
    if (!locs.some(l => l.attributes.locale === 'en-US')) {
      console.log(`  ${id}: ${create ? 'adding' : 'would add'} its English (U.S.) name and description`);
      if (create) await api('POST', '/v1/inAppPurchaseLocalizations', { data: { type: 'inAppPurchaseLocalizations',
        attributes: { locale: 'en-US', name, description: desc }, relationships: { inAppPurchaseV2: rel('inAppPurchases', iap.id) } } }).catch(async e => {
        // the newer API puts the text on the product's version instead
        const v = ((await find(`/v2/inAppPurchases/${iap.id}/versions?limit=10`)).data || [])[0];
        if (!v) throw e;
        await api('POST', '/v2/inAppPurchaseLocalizations', { data: { type: 'inAppPurchaseLocalizations',
          attributes: { locale: 'en-US', name, description: desc }, relationships: { version: rel('inAppPurchaseVersions', v.id) } } });
      });
    }
    // the price, set in the US (Apple sets the other countries to match)
    const schedule = (await find(`/v2/inAppPurchases/${iap.id}/iapPriceSchedule`)).data;
    if (!schedule) {
      console.log(`  ${id}: ${create ? 'setting' : 'would set'} its price, $${usd}`);
      if (create) {
        let point = null;
        for (let next = `/v2/inAppPurchases/${iap.id}/pricePoints?filter[territory]=USA&limit=200`; next && !point; ) {
          const r = await api('GET', next); point = r.data.find(pp => pp.attributes.customerPrice === usd); next = r.links && r.links.next; }
        if (!point) throw new Error(`no US price point of $${usd}`);
        await api('POST', '/v1/inAppPurchasePriceSchedules', {
          data: { type: 'inAppPurchasePriceSchedules', relationships: { inAppPurchase: rel('inAppPurchases', iap.id),
            baseTerritory: rel('territories', 'USA'), manualPrices: { data: [{ type: 'inAppPurchasePrices', id: '${price}' }] } } },
          included: [{ type: 'inAppPurchasePrices', id: '${price}', attributes: { startDate: null },
            relationships: { inAppPurchasePricePoint: rel('inAppPurchasePricePoints', point.id) } }] });
      }
    }
    // where it's sold: everywhere but the EU, and not in new countries until someone decides
    const avail = (await find(`/v2/inAppPurchases/${iap.id}/inAppPurchaseAvailability`)).data;
    if (!avail) {
      console.log(`  ${id}: ${create ? 'setting' : 'would set'} where it's sold (${territories.length} countries, not the EU)`);
      if (create) await api('POST', '/v1/inAppPurchaseAvailabilities', { data: { type: 'inAppPurchaseAvailabilities',
        attributes: { availableInNewTerritories: false }, relationships: { inAppPurchase: rel('inAppPurchases', iap.id),
          availableTerritories: { data: territories.map(t => ({ type: 'territories', id: t })) } } } });
    }
    // the review screenshot: the shop
    const shot = (await find(`/v2/inAppPurchases/${iap.id}/appStoreReviewScreenshot`)).data;
    if (!shot) {
      console.log(`  ${id}: ${create ? 'uploading' : 'would upload'} the review screenshot`);
      if (create) { const bytes = fs.readFileSync(SHOT);
        const reserved = (await api('POST', '/v1/inAppPurchaseAppStoreReviewScreenshots', { data: { type: 'inAppPurchaseAppStoreReviewScreenshots',
          attributes: { fileSize: bytes.length, fileName: path.basename(SHOT) }, relationships: { inAppPurchaseV2: rel('inAppPurchases', iap.id) } } })).data;
        await upload('inAppPurchaseAppStoreReviewScreenshots', reserved, bytes, 'v1', true); }
    }
  }
  console.log(create ? `Done${problems ? `, ${problems} to look at (above)` : ''}. The products go to App Review with the app's next version.`
    : `Check only: nothing was changed${problems ? `; ${problems} to look at (above)` : ''}. Run again with create to make them.`);
})().catch(e => { console.error(e.message); process.exit(1); });
