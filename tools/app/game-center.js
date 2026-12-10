// Puts the Game Center achievements into App Store Connect (docs/APP_STORE.md, step 3), from app/achievements/README.md
// and the badges beside it (both made by tools/app/achievements.js), through the App Store Connect API. Run by the
// "Game Center achievements" workflow with the App Manager key; no packages needed (Node 22).
//   node tools/app/game-center.js check    says what it would do, changes nothing
//   node tools/app/game-center.js create   creates what's missing: each achievement, its English (U.S.) text, its badge
// Safe to run again: it skips anything already there, so a run that stopped half way just carries on. It never changes
// or deletes an achievement that exists (points can't change once live): it only reports differences.
// The App Store Connect calls are in asc.js.
const fs = require('fs'), path = require('path');
const { api, rel, theApp, upload } = require('./asc');
const LOCALE = 'en-US';
const dir = path.resolve(__dirname, '../../app/achievements');
const mode = process.argv[2];
if (!['check', 'create'].includes(mode)) { console.error('usage: game-center.js check|create'); process.exit(2); }
const create = mode === 'create';

// the table in app/achievements/README.md: ID | title | before | after | points | image
const LIST = fs.readFileSync(path.join(dir, 'README.md'), 'utf8').split('\n')
  .filter(l => l.startsWith('| `pipsqueak.'))
  .map(l => { const c = l.split('|').slice(1, -1).map(s => s.trim());
    return { id: c[0].replace(/`/g, ''), title: c[1], before: c[2], after: c[3], points: +c[4], image: c[5].replace(/`/g, '') }; });
if (!LIST.length) { console.error('no achievements found in app/achievements/README.md'); process.exit(1); }
for (const a of LIST) if (!fs.existsSync(path.join(dir, a.image))) { console.error('missing badge ' + a.image); process.exit(1); }

(async () => {
  const app = await theApp();
  console.log(`App: ${app.attributes.name} (${app.id})`);

  // Game Center for the app (made the first time)
  let detail = (await api('GET', `/v1/apps/${app.id}/gameCenterDetail`).catch(e => { if (/ 404 /.test(e.message)) return { data: null }; throw e; })).data;
  if (!detail) {
    console.log('Game Center is not set up for the app yet' + (create ? ': setting it up.' : ': create would set it up.'));
    if (!create) { for (const a of LIST) console.log(`  would create ${a.id} "${a.title}", ${a.points} points, with its text and badge`); return; }
    detail = (await api('POST', '/v1/gameCenterDetails', { data: { type: 'gameCenterDetails', relationships: { app: rel('apps', app.id) } } })).data;
  }

  const have = new Map();
  for (const a of (await api('GET', `/v1/gameCenterDetails/${detail.id}/gameCenterAchievementsV2?limit=200`)).data) have.set(a.attributes.vendorIdentifier, a);
  const total = LIST.reduce((s, a) => s + a.points, 0) + [...have.values()].filter(a => !LIST.some(x => x.id === a.attributes.vendorIdentifier)).reduce((s, a) => s + a.attributes.points, 0);
  console.log(`Already in App Store Connect: ${have.size}. Points after this run: ${total} of 1000.`);
  if (total > 1000) throw new Error('that would be over Apple\'s 1000 points');

  let made = 0, problems = 0;
  for (const a of LIST) {
    let ach = have.get(a.id);
    if (ach) {
      const x = ach.attributes, diff = [];
      if (x.points !== a.points) diff.push(`points ${x.points} there, ${a.points} here`);
      if (x.referenceName !== a.title) diff.push(`reference name "${x.referenceName}" there`);
      if (x.showBeforeEarned !== true || x.repeatable !== false) diff.push('hidden or repeatable differs');
      if (diff.length) { problems++; console.log(`  ${a.id}: differs, left as it is (${diff.join('; ')})`); }
    } else {
      console.log(`  ${a.id}: ${create ? 'creating' : 'would create'} "${a.title}", ${a.points} points`);
      if (!create) continue;
      ach = (await api('POST', '/v2/gameCenterAchievements', {
        data: { type: 'gameCenterAchievements',
          attributes: { referenceName: a.title, vendorIdentifier: a.id, points: a.points, showBeforeEarned: true, repeatable: false },
          relationships: { gameCenterDetail: rel('gameCenterDetails', detail.id), versions: { data: [{ type: 'gameCenterAchievementVersions', id: '${v1}' }] } } },
        included: [{ type: 'gameCenterAchievementVersions', id: '${v1}' }],
      })).data;
      made++;
    }
    if (!create && !have.get(a.id)) { console.log('     and its English (U.S.) text and badge'); continue; }

    // the newest version holds the text and the badge
    const versions = (await api('GET', `/v2/gameCenterAchievements/${ach.id}/versions?limit=50`)).data;
    if (!versions.length) { problems++; console.log(`  ${a.id}: no version to put the text on`); continue; }
    const version = versions.reduce((best, v) => (v.attributes && v.attributes.version || 0) >= (best.attributes && best.attributes.version || 0) ? v : best);
    let loc = (await api('GET', `/v2/gameCenterAchievementVersions/${version.id}/localizations?limit=50`)).data.find(l => l.attributes.locale === LOCALE);
    if (!loc) {
      console.log(`  ${a.id}: ${create ? 'adding' : 'would add'} the English (U.S.) text`);
      if (create) loc = (await api('POST', '/v2/gameCenterAchievementLocalizations', { data: { type: 'gameCenterAchievementLocalizations',
        attributes: { locale: LOCALE, name: a.title, beforeEarnedDescription: a.before, afterEarnedDescription: a.after },
        relationships: { version: rel('gameCenterAchievementVersions', version.id) } } })).data;
    }
    if (!loc) { console.log(`  ${a.id}: ${create ? '' : 'would add '}its badge`); continue; }
    const image = (await api('GET', `/v2/gameCenterAchievementLocalizations/${loc.id}/image`).catch(e => { if (/ 404 /.test(e.message)) return { data: null }; throw e; })).data;
    if (image && image.attributes && image.attributes.assetDeliveryState && image.attributes.assetDeliveryState.state === 'FAILED') {
      problems++; console.log(`  ${a.id}: its badge failed at Apple: add it by hand`); continue;
    }
    if (image) continue;
    console.log(`  ${a.id}: ${create ? 'uploading' : 'would upload'} its badge`);
    if (!create) continue;
    const bytes = fs.readFileSync(path.join(dir, a.image));
    const reserved = (await api('POST', '/v2/gameCenterAchievementImages', { data: { type: 'gameCenterAchievementImages',
      attributes: { fileSize: bytes.length, fileName: a.image }, relationships: { localization: rel('gameCenterAchievementLocalizations', loc.id) } } })).data;
    await upload('gameCenterAchievementImages', reserved, bytes, 'v2');
  }
  console.log(create ? `Done: ${made} achievements created${problems ? `, ${problems} to look at (above)` : ''}.`
    : `Check only: nothing was changed${problems ? `; ${problems} to look at (above)` : ''}. Run again with create to make them.`);
  if (create) console.log('Next, by hand: on the app version page (1.0), turn on Game Center and add the achievements.');
})().catch(e => { console.error(e.message); process.exit(1); });
