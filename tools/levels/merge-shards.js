// Merges the levels built by the parallel build (.github/workflows/build-levels.yml) into one levels file.
//   node tools/levels/merge-shards.js data/levels.json shards/
// Each folder in shards/ has a levels.json (a full copy, with its own levels rebuilt), a range.txt ("FROM TO")
// and a builder-seeds.txt. Level n is line n of levels.json, so each shard's lines FROM..TO are copied over.
// The builder-test seeds are combined, keeping the seed with the fewest tries for each recipe.
const fs = require('fs');
const path = require('path');
const [levelsFile, shardsDir] = process.argv.slice(2);
const lines = fs.readFileSync(levelsFile, 'utf8').split('\n');
const seedsFile = path.join(path.dirname(levelsFile), 'builder-seeds.txt');
const seeds = new Map();
const readSeeds = file => {
  if (!fs.existsSync(file)) return;
  for (const line of fs.readFileSync(file, 'utf8').split('\n')) {
    if (!line.trim() || line.startsWith('#')) continue;
    const [seed, tries, ...key] = line.split(' ');
    const k = key.join(' ');
    if (!seeds.has(k) || Number(tries) < seeds.get(k).tries) seeds.set(k, { seed, tries: Number(tries) });
  }
};
readSeeds(seedsFile);
for (const shard of fs.readdirSync(shardsDir).sort()) {
  const dir = path.join(shardsDir, shard);
  const range = path.join(dir, 'range.txt');
  if (!fs.existsSync(range)) continue;
  const [from, to] = fs.readFileSync(range, 'utf8').trim().split(/\s+/).map(Number);
  const theirs = fs.readFileSync(path.join(dir, 'levels.json'), 'utf8').split('\n');
  for (let n = from; n <= to; n++) {
    if (!theirs[n] || !theirs[n].startsWith('{')) throw new Error(`${shard}: no level ${n}`);
    lines[n] = theirs[n];
  }
  readSeeds(path.join(dir, 'builder-seeds.txt'));
  console.log(`${shard}: levels ${from}-${to}`);
}
fs.writeFileSync(levelsFile, lines.join('\n'));
const header = '# Seeds for the builder test: seed, candidates until one passes the checker, recipe. Written by LevelsCli make --write.';
// sorted the same way as Java's TreeMap (by UTF-16 code units, which is what JavaScript's < compares)
const keys = [...seeds.keys()].sort((a, b) => (a < b ? -1 : a > b ? 1 : 0));
fs.writeFileSync(seedsFile, [header, ...keys.map(k => `${seeds.get(k).seed} ${seeds.get(k).tries} ${k}`)].join('\n') + '\n');
console.log(`${keys.length} builder-test seeds`);
