// Checks how the phone app merges the player's progress with their iCloud copy (Cloud in js/native.js), and how
// much a full save takes in iCloud (its limit is 1 MB and 1,024 keys).
// Usage: node web/test/check-cloud.js [path/to/site]
const path = require('path');
const fs = require('fs');
const assert = require('assert');

const root = path.resolve(__dirname, '..', '..');
const site = path.resolve(process.argv[2] || path.join(root, 'web/src/main/webapp'));
global.window = {};   // native.js sets window.storageReady and window.Native; with no Capacitor they do nothing
const { Cloud } = require(path.join(site, 'js/native.js'));
const J = JSON.stringify;
let failed = 0;
const check = (name, f) => { try { f(); console.log('ok   ' + name); } catch (e) { failed++; console.log('FAIL ' + name + '\n     ' + e.message); } };

const phone = { cm_solved: J({ a: [1], b: [2] }), cm_cheese: '12', cm_held: J({ hint: 1 }), cm_txns: J(['t1']), cm_level: '5',
  cm_daily: J({ d1: { n: 1, runs: 1, won: true } }), cm_streak: J({ n: 1, last: 1 }), cm_streak_best: '3', cm_solve_streak: J({ n: 1, last: 1 }), cm_solve_best: '1', cm_saved_at: '1000',
  cm_hints3: J({ a: { h: [2, 0], c: [false, false] } }), cm_seen_rooms: J([0, 1]), cm_gift: 'true' };
const cloud = { cm_solved: J({ b: [2], c: [3] }), cm_cheese: '40', cm_held: J({ hint: 4 }), cm_txns: J(['t2', 't1']), cm_level: '9',
  cm_daily: J({ d2: { n: 2, runs: 2 } }), cm_streak: J({ n: 2, last: 2 }), cm_streak_best: '2', cm_solve_streak: J({ n: 0, last: 1 }), cm_solve_best: '2', cm_saved_at: '2000', cm_pass: 'true',
  cm_hints3: J({ a: { h: [1, 2], c: [true, false] }, c: { h: [1], c: [false] } }), cm_seen_rooms: J([1, 2]), cm_gift: 'false',
  cm_something_new: '1' };
const parse = m => Object.fromEntries(Object.entries(m).map(([k, v]) => [k, JSON.parse(v)]));

check('a phone with no progress takes iCloud\'s', () => {
  const fresh = { cm_cheese: '0', cm_seen_rooms: J([0]), cm_map_at: '0' };
  const m = parse(Cloud.merge(fresh, cloud));
  assert.strictEqual(m.cm_cheese, 40); assert.deepStrictEqual(Object.keys(m.cm_solved), ['b', 'c']); assert.strictEqual(m.cm_pass, true);
  assert.strictEqual(m.cm_map_at, undefined, 'one-phone keys stay out');
});
check('an empty iCloud keeps the phone\'s', () => {
  const m = Cloud.merge(phone, {});
  for (const k in phone) assert.strictEqual(m[k], phone[k], k);
});
check('both: solved levels and the ledger are the union', () => {
  const m = parse(Cloud.merge(phone, cloud));
  assert.deepStrictEqual(Object.keys(m.cm_solved).sort(), ['a', 'b', 'c']);
  assert.deepStrictEqual(m.cm_txns.sort(), ['t1', 't2']);
  assert.deepStrictEqual(m.cm_seen_rooms.sort(), [0, 1, 2]);
});
check('both: the pass if either, the gift if either, the higher best streak and level', () => {
  const m = parse(Cloud.merge(phone, cloud));
  assert.strictEqual(m.cm_pass, true); assert.strictEqual(m.cm_gift, true);
  assert.strictEqual(m.cm_streak_best, 3); assert.strictEqual(m.cm_solve_best, 2); assert.strictEqual(m.cm_level, 9);
});
check('both: hints taken on either phone stay taken', () => {
  const m = parse(Cloud.merge(phone, cloud));
  assert.deepStrictEqual(m.cm_hints3.a, { h: [2, 2], c: [true, false] }); assert.deepStrictEqual(m.cm_hints3.c, { h: [1], c: [false] });
});
check('both: cheese, kit items, the daily log and the streak come from the copy saved last', () => {
  let m = parse(Cloud.merge(phone, cloud));   // iCloud's is newer
  assert.strictEqual(m.cm_cheese, 40); assert.deepStrictEqual(m.cm_held, { hint: 4 }); assert.deepStrictEqual(Object.keys(m.cm_daily), ['d2']);
  assert.deepStrictEqual(m.cm_streak, { n: 2, last: 2 }); assert.deepStrictEqual(m.cm_solve_streak, { n: 0, last: 1 }); assert.strictEqual(m.cm_saved_at, 2000);
  m = parse(Cloud.merge({ ...phone, cm_saved_at: '3000' }, cloud));   // the phone's is newer
  assert.strictEqual(m.cm_cheese, 12); assert.deepStrictEqual(m.cm_held, { hint: 1 }); assert.strictEqual(m.cm_saved_at, 3000);
  m = parse(Cloud.merge({ ...phone, cm_saved_at: undefined }, { ...cloud, cm_saved_at: undefined }));   // no stamps: the phone's
  assert.strictEqual(m.cm_cheese, 12);
});
check('cheese never adds up across two copies', () => {
  const m = parse(Cloud.merge(phone, cloud)), n = parse(Cloud.merge(cloud, phone));
  assert.strictEqual(m.cm_cheese, 40); assert.strictEqual(n.cm_cheese, 40);
});
check('merging is settled: merging the result again changes nothing', () => {
  const m = Cloud.merge(phone, cloud), again = Cloud.merge(m, cloud), back = Cloud.merge(cloud, m);
  for (const k in m) assert.strictEqual(again[k], m[k], k);
  const same = v => Array.isArray(v) ? [...v].sort() : v;   // a list's order doesn't matter
  for (const k in m) assert.deepStrictEqual(same(JSON.parse(back[k])), same(JSON.parse(m[k])), k);
});
check('a value that doesn\'t change keeps its exact text (nothing is written for it)', () => {
  const m = Cloud.merge(phone, { ...phone, cm_saved_at: '1' });
  for (const k in phone) assert.strictEqual(m[k], phone[k], k);
});
check('a broken value in iCloud is ignored', () => {
  const m = parse(Cloud.merge(phone, { ...cloud, cm_solved: '{oops', cm_txns: '"x"' }));
  assert.deepStrictEqual(Object.keys(m.cm_solved).sort(), ['a', 'b']); assert.deepStrictEqual(m.cm_txns, ['t1']);
});
check('only the listed keys go to iCloud', () => {
  const m = Cloud.merge(phone, cloud);
  assert.ok(!('cm_something_new' in m));
  for (const k of ['sam_sound', 'sam_dev', 'cm_map_at', 'cm_hints2', 'cm_doors']) assert.ok(!Cloud.KEYS.includes(k), k);
});

// The size of a full save after level 1100: every level solved with its setup, a hint taken on every level, a year
// of dailies with their setups, 60 purchases, every room cleared and seen. iCloud counts keys and values (UTF-8).
check('a full save after level 1100 is well under 1 MB', () => {
  const levels = JSON.parse(fs.readFileSync(path.join(root, 'data/levels.json'), 'utf8'));
  const key = l => { const parts = [l.hole, l.walls, l.fixed, l.inv]; if (l.turns && l.turns.length) parts.push(l.turns);
    if (l.traps && l.traps.length) parts.push(['traps', ...l.traps]); if (l.trapdoors && l.trapdoors.length) parts.push(['trapdoors', ...l.trapdoors]);
    const s = JSON.stringify(parts); let h = 5381; for (let i = 0; i < s.length; i++) h = ((h << 5) + h + s.charCodeAt(i)) | 0; return (h >>> 0).toString(36); };
  const solved = {}, hints = {};
  for (const l of levels) { solved[key(l)] = l.solution.map(p => ({ t: p.t, x: p.x, y: p.y })); hints[key(l)] = { h: l.solution.map(() => 2), c: l.solution.map(() => true) }; }
  const daily = {};
  for (let n = 1; n <= 365; n++) daily[key({ ...levels[n], hole: [n, n] })] = { n, runs: 2, won: true, placed: levels[n + 200].solution.map(p => ({ t: p.t, x: p.x, y: p.y })), a: { runs: 1 } };
  const rooms = [...Array(40).keys()];
  const save = { cm_solved: J(solved), cm_hints3: J(hints), cm_txns: J([...Array(60).keys()].map(i => String(2000000000000000 + i))), cm_pass: 'true',
    cm_gift: 'true', cm_intro: 'true', cm_doors2: J(rooms), cm_seen_rooms: J(rooms), cm_seen_areas: J([...Array(10).keys()]), cm_streak_best: '365', cm_solve_best: '365',
    cm_level: '1099', cm_cheese: '1234', cm_held: J({ hint: 20, check: 20, sweep: 9, saver: 3 }), cm_daily: J(daily), cm_streak: J({ n: 365, last: 365 }), cm_solve_streak: J({ n: 365, last: 365 }),
    cm_saved_at: String(Date.now()) };
  assert.deepStrictEqual(Object.keys(save).sort(), [...Cloud.KEYS].sort(), 'the measured save has every key');
  const bytes = Object.entries(save).reduce((n, [k, v]) => n + Buffer.byteLength(k) + Buffer.byteLength(v), 0);
  const each = Object.entries(save).map(([k, v]) => [k, Buffer.byteLength(v)]).sort((a, b) => b[1] - a[1]).slice(0, 3).map(([k, b]) => `${k} ${(b / 1024).toFixed(0)} KB`);
  console.log(`     ${Object.keys(save).length} keys, ${(bytes / 1024).toFixed(0)} KB (${each.join(', ')}; a year of dailies is ${(Buffer.byteLength(save.cm_daily) / 1024).toFixed(0)} KB)`);
  assert.ok(bytes < 512 * 1024, `${bytes} bytes`);
});

// The flow in the app, with a pretend plugin: the launch merge, a change the game saves, and another phone's change.
(async () => {
  const mem = {}; global.localStorage = { getItem: k => k in mem ? mem[k] : null, setItem: (k, v) => { mem[k] = String(v); } };
  const prefs = {}, P = { set: ({ key, value }) => { prefs[key] = value; return Promise.resolve(); } };
  let icloud = { ...cloud }, listener = null, reloads = 0, synced = 0;
  global.window.Capacitor = { Plugins: { Pipsqueak: {
    cloudRead: async () => ({ values: { ...icloud } }), cloudWrite: async ({ values }) => { Object.assign(icloud, values); },
    addListener: (name, f) => { listener = f; } } } };
  global.location = { reload: () => reloads++ }; global.window.progressSynced = () => synced++;
  Object.assign(mem, phone);
  const raw = (k, v) => { mem[k] = v; };
  await Cloud.start(P, raw);
  check('at launch both copies end up merged', () => {
    assert.strictEqual(mem.cm_cheese, '40'); assert.strictEqual(prefs.cm_cheese, '40');
    assert.deepStrictEqual(Object.keys(JSON.parse(icloud.cm_solved)).sort(), ['a', 'b', 'c']);
    assert.strictEqual(icloud.cm_level, '9'); assert.strictEqual(icloud.cm_streak_best, '3');
  });
  // the game spends cheese: it's stamped and sent a moment later
  const before = mem.cm_cheese; mem.cm_cheese = '37'; Cloud.saved('cm_cheese', before);
  // a first save from nothing (a new install's starting cheese) isn't stamped
  const stamp = mem.cm_saved_at; mem.cm_held = J({ hint: 0 }); Cloud.saved('cm_held', null);
  await new Promise(r => setTimeout(r, 1700));
  check('a change the game saves goes to iCloud, stamped', () => {
    assert.strictEqual(icloud.cm_cheese, '37'); assert.ok(+icloud.cm_saved_at > 2000);
    assert.strictEqual(mem.cm_saved_at, stamp, 'a first save is not stamped');
  });
  // another phone solves a level and buys cheese later
  icloud = { ...icloud, cm_solved: J({ ...JSON.parse(icloud.cm_solved), d: [4] }), cm_cheese: '52', cm_saved_at: String(Date.now() + 5000) };
  listener({ reason: 0 }); await new Promise(r => setTimeout(r, 50));
  check('another phone\'s change is merged while the game runs', () => {
    assert.ok('d' in JSON.parse(mem.cm_solved)); assert.strictEqual(mem.cm_cheese, '52'); assert.strictEqual(synced, 1); assert.strictEqual(reloads, 0);
  });
  // a phone with nothing yet gets the player's progress after launch (iCloud's first download): it starts again with it
  for (const k in mem) delete mem[k]; mem.cm_cheese = '0';
  listener({ reason: 1 }); await new Promise(r => setTimeout(r, 50));
  check('a new phone that hears from iCloud late starts again with its progress', () => {
    assert.strictEqual(reloads, 1); assert.strictEqual(mem.cm_cheese, '52'); assert.strictEqual(prefs.cm_cheese, '52');
  });
  if (failed) { console.log(`${failed} failed`); process.exit(1); }
})();
