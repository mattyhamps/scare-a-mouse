// The App Store Connect API for the tools in this folder (game-center.js, products.js): a token signed with the
// App Manager key, JSON calls, and the reserve-upload-commit steps for a picture. No packages needed (Node 22).
// Needs ASC_KEY_ID, ASC_ISSUER_ID and ASC_KEY_P8 (the key's text) in the environment.
const crypto = require('crypto');
const API = 'https://api.appstoreconnect.apple.com', BUNDLE_ID = 'com.pipsqueak.puzzle';

// a 20-minute token signed with the API key (ES256)
function token() {
  const b64 = o => Buffer.from(JSON.stringify(o)).toString('base64url'), now = Math.floor(Date.now() / 1000);
  const head = b64({ alg: 'ES256', kid: process.env.ASC_KEY_ID, typ: 'JWT' });
  const body = b64({ iss: process.env.ASC_ISSUER_ID, iat: now, exp: now + 1200, aud: 'appstoreconnect-v1' });
  const sig = crypto.sign('sha256', Buffer.from(head + '.' + body), { key: process.env.ASC_KEY_P8, dsaEncoding: 'ieee-p1363' });
  return `${head}.${body}.${sig.toString('base64url')}`;
}
let jwt = null, jwtAt = 0;
async function api(method, url, body) {
  if (!jwt || Date.now() - jwtAt > 15 * 60e3) { jwt = token(); jwtAt = Date.now(); }
  const res = await fetch((url.startsWith('http') ? '' : API) + url, { method, headers: { Authorization: 'Bearer ' + jwt, 'Content-Type': 'application/json' },
    body: body ? JSON.stringify(body) : undefined });
  const text = await res.text(), json = text ? JSON.parse(text) : null;
  if (!res.ok) {
    const why = (json && json.errors || []).map(e => `${e.title}: ${e.detail}`).join('; ') || text;
    throw new Error(`${method} ${url}: ${res.status} ${why}`);
  }
  return json;
}
// a GET that may find nothing: null instead of an error for a 404
const find = url => api('GET', url).catch(e => { if (/ 404 /.test(e.message)) return { data: null }; throw e; });
// every page of a list
async function all(url) { const out = []; for (let next = url; next; ) { const r = await api('GET', next); out.push(...r.data); next = r.links && r.links.next; } return out; }
const rel = (type, id) => ({ data: { type, id } });
// The app (by its bundle ID)
async function theApp() {
  const apps = await api('GET', `/v1/apps?filter[bundleId]=${BUNDLE_ID}&fields[apps]=name,bundleId`);
  const app = apps.data.find(a => a.attributes.bundleId === BUNDLE_ID);
  if (!app) throw new Error(`no app with bundle ID ${BUNDLE_ID} in App Store Connect`);
  return app;
}
// Sends a picture's bytes to a reservation's upload operations, then commits it (uploaded: true; checksum: also its MD5).
async function upload(type, reserved, bytes, version = 'v1', checksum = false) {
  for (const op of reserved.attributes.uploadOperations) {
    const headers = Object.fromEntries((op.requestHeaders || []).map(h => [h.name, h.value]));
    const res = await fetch(op.url, { method: op.method, headers, body: bytes.subarray(op.offset, op.offset + op.length) });
    if (!res.ok) throw new Error(`uploading ${type}: ${res.status}`);
  }
  const attributes = { uploaded: true };
  if (checksum) attributes.sourceFileChecksum = crypto.createHash('md5').update(bytes).digest('hex');
  await api('PATCH', `/${version}/${type}/${reserved.id}`, { data: { type, id: reserved.id, attributes } });
}
module.exports = { api, find, all, rel, theApp, upload };
