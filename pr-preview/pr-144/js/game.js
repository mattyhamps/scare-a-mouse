// Pipsqueak: the game. The page is index.html and its look css/game.css; the physics is js/engine.js
// (the Java engine, compiled by TeaVM). Everything below waits for the levels, then runs inside one function.
Promise.all([
  fetch('levels.json').then(r => { if (!r.ok) throw new Error('levels.json: ' + r.status); return r.json(); }),
  fetch('legacy-holes.json').then(r => r.ok ? r.json() : []).catch(() => []),
  fetch('hard-levels.json').then(r => r.ok ? r.json() : []).catch(() => []),
  // Testing only: ?lab swaps in the levels from turn-lab.json (each named "Test <level number>"); ?lab=trap-lab
  // uses trap-lab.json instead, and ?lab=trapdoor-lab trapdoor-lab.json.
  new URLSearchParams(location.search).has('lab') ? fetch(`${(new URLSearchParams(location.search).get('lab') || '').match(/^[a-z-]+$/) ? new URLSearchParams(location.search).get('lab') : 'turn-lab'}.json`).then(r => r.ok ? r.json() : []).catch(() => []) : [],
  // the daily puzzles (data/dailies.json), kept apart from the castle's levels
  fetch('dailies.json').then(r => r.ok ? r.json() : []).catch(() => []),
  // in the phone app, saved progress is copied in from the phone's storage first (js/native.js)
  window.storageReady
]).then(([LEVELS, LEGACY, HARD_LIST, LAB, DAILIES]) => { (function(){
  for (const t of LAB) { const n = +String(t.name).split(' ')[1]; if (n > 0 && n <= LEVELS.length + 1) LEVELS[n - 1] = t; }   // a test level can also go just past the last one
  // The tester link: ?demo plays only the first room (the Meadow, levels 1-20), with its own saved progress,
  // no developer mode, and a thank-you screen once the Meadow is cleared. The rest of the castle shows as coming soon.
  const DEMO = new URLSearchParams(location.search).has('demo'), DEMO_LEVELS = 20;
  if (DEMO) LEVELS.length = Math.min(LEVELS.length, DEMO_LEVELS);
  const ORDER = ['mouse','cat','dog','bear','lion','elephant'];
  // All game physics happen in the Java engine; the page only draws and animates the frames it returns.
  const simulate = (level, placed) => JSON.parse(scareSimulate(JSON.stringify(level), JSON.stringify(placed)));
  // The six animals, drawn flat in the game's palette (each on a 100×100 canvas). art(t, px) is an <svg> that size.
  const ART = {
    mouse: '<circle cx="24" cy="34" r="20" fill="#b9b2a6"/><circle cx="76" cy="34" r="20" fill="#9d968a"/><circle cx="25" cy="35" r="11" fill="#d4917f"/><circle cx="75" cy="35" r="11" fill="#b87666"/><ellipse cx="50" cy="62" rx="29" ry="26" fill="#b9b2a6"/><path d="M79 62 A29 26 0 0 1 50 88 A29 26 0 0 0 72 62 Z" fill="#9d968a"/><ellipse cx="50" cy="74" rx="13" ry="8" fill="#f1e3c2"/><ellipse cx="40" cy="57" rx="3.6" ry="6.2" fill="#2b1d14"/><ellipse cx="60" cy="57" rx="3.6" ry="6.2" fill="#2b1d14"/><ellipse cx="31" cy="68" rx="6" ry="3.6" fill="#d4917f"/><ellipse cx="69" cy="68" rx="6" ry="3.6" fill="#d4917f"/><ellipse cx="50" cy="70" rx="5" ry="3.8" fill="#a8353a"/>',
    cat: '<path d="M20 50 L24 12 L46 34 Z" fill="#b5622a"/><path d="M80 50 L76 12 L54 34 Z" fill="#954d1f"/><path d="M27 42 L28 24 L38 34 Z" fill="#d4917f"/><path d="M73 42 L72 24 L62 34 Z" fill="#b87666"/><ellipse cx="50" cy="58" rx="33" ry="29" fill="#b5622a"/><path d="M83 58 A33 29 0 0 1 50 87 A33 29 0 0 0 76 58 Z" fill="#954d1f"/><path d="M44 30 L46 40 M50 29 L50 40 M56 30 L54 40" stroke="#954d1f" stroke-width="3.4" stroke-linecap="round"/><path d="M36 66 Q50 58 64 66 Q64 82 50 84 Q36 82 36 66 Z" fill="#f1e3c2"/><ellipse cx="39" cy="55" rx="3.6" ry="6.2" fill="#2b1d14"/><ellipse cx="61" cy="55" rx="3.6" ry="6.2" fill="#2b1d14"/><ellipse cx="29" cy="66" rx="6" ry="3.6" fill="#d4917f"/><ellipse cx="71" cy="66" rx="6" ry="3.6" fill="#d4917f"/><path d="M46 64 L54 64 L50 68 Z" fill="#a8353a"/>',
    dog: '<ellipse cx="50" cy="56" rx="31" ry="30" fill="#cfae78"/><path d="M81 56 A31 30 0 0 1 50 86 A31 30 0 0 0 74 56 Z" fill="#b39260"/><path d="M58 28 C72 24 80 38 74 50 C66 50 58 42 58 28 Z" fill="#8a5432"/><path d="M24 30 C6 32 6 66 20 70 C30 62 30 40 26 30 Z" fill="#8a5432"/><path d="M76 30 C94 32 94 66 80 70 C70 62 70 40 74 30 Z" fill="#6e4126"/><ellipse cx="50" cy="70" rx="16" ry="12" fill="#f1e3c2"/><ellipse cx="40" cy="51" rx="3.6" ry="6.2" fill="#2b1d14"/><ellipse cx="60" cy="51" rx="3.6" ry="6.2" fill="#2b1d14"/><ellipse cx="30" cy="63" rx="6" ry="3.6" fill="#d4917f"/><ellipse cx="70" cy="63" rx="6" ry="3.6" fill="#d4917f"/><ellipse cx="50" cy="64" rx="8" ry="5.5" fill="#2b1d14"/><path d="M46 74 Q50 88 54 74 Z" fill="#a8353a"/>',
    bear: '<circle cx="24" cy="28" r="14" fill="#8a5432"/><circle cx="76" cy="28" r="14" fill="#6e4126"/><circle cx="24" cy="29" r="6.5" fill="#cfae78"/><circle cx="76" cy="29" r="6.5" fill="#b39260"/><circle cx="50" cy="56" r="33" fill="#8a5432"/><path d="M83 56 A33 33 0 0 1 50 89 A33 33 0 0 0 76 56 Z" fill="#6e4126"/><ellipse cx="50" cy="69" rx="16" ry="12" fill="#cfae78"/><ellipse cx="38" cy="50" rx="3.6" ry="6.2" fill="#2b1d14"/><ellipse cx="62" cy="50" rx="3.6" ry="6.2" fill="#2b1d14"/><ellipse cx="50" cy="64" rx="7" ry="5" fill="#2b1d14"/><ellipse cx="28" cy="61" rx="6" ry="3.6" fill="#d4917f"/><ellipse cx="72" cy="61" rx="6" ry="3.6" fill="#d4917f"/>',
    lion: '<path d="M50 10 C78 10 94 30 92 54 C90 76 74 92 50 92 C26 92 10 76 8 54 C6 30 22 10 50 10 Z" fill="#b5622a"/><path d="M50 10 C78 10 94 30 92 54 C90 76 74 92 50 92 C66 84 80 72 80 52 C80 30 68 16 50 10 Z" fill="#954d1f"/> <path d="M14 40 L6 46 L14 50 M86 40 L94 46 L86 50 M22 76 L14 84 L26 82 M78 76 L86 84 L74 82" fill="#b5622a"/> <circle cx="30" cy="30" r="7" fill="#d9a43a"/><circle cx="70" cy="30" r="7" fill="#b8862a"/> <circle cx="50" cy="55" r="27" fill="#d9a43a"/><path d="M77 55 A27 27 0 0 1 50 82 A27 27 0 0 0 71 55 Z" fill="#b8862a"/><path d="M38 63 Q50 55 62 63 Q62 77 50 79 Q38 77 38 63 Z" fill="#f1e3c2"/><ellipse cx="40" cy="51" rx="3.6" ry="6.2" fill="#2b1d14"/><ellipse cx="60" cy="51" rx="3.6" ry="6.2" fill="#2b1d14"/><ellipse cx="32" cy="62" rx="6" ry="3.6" fill="#d4917f"/><ellipse cx="68" cy="62" rx="6" ry="3.6" fill="#d4917f"/><path d="M45 60 L55 60 L50 65 Z" fill="#a8353a"/>',
    elephant: '<path d="M26 28 C0 26 2 76 28 72 C32 58 34 40 26 28 Z" fill="#8f9cb8"/><path d="M74 28 C100 26 98 76 72 72 C68 58 66 40 74 28 Z" fill="#72809f"/><path d="M28 32 C14 36 16 62 28 64 Z" fill="#d4917f"/><path d="M72 32 C86 36 84 62 72 64 Z" fill="#b87666"/><ellipse cx="50" cy="48" rx="26" ry="27" fill="#8f9cb8"/><path d="M76 48 A26 27 0 0 1 56 74 L58 62 C66 60 70 54 70 48 Z" fill="#72809f"/><path d="M43 62 C43 78 44 88 56 90 C62 90 64 84 58 82 C54 82 56 74 57 62 Z" fill="#8f9cb8"/><path d="M52 62 C52 76 54 84 58 86 C62 88 64 84 58 82 C54 82 56 74 57 62 Z" fill="#72809f"/><ellipse cx="40" cy="45" rx="3.6" ry="6.2" fill="#2b1d14"/><ellipse cx="60" cy="45" rx="3.6" ry="6.2" fill="#2b1d14"/><ellipse cx="33" cy="56" rx="6" ry="3.6" fill="#d4917f"/><ellipse cx="67" cy="56" rx="6" ry="3.6" fill="#d4917f"/><path d="M40 60 Q38 66 34 68 M60 60 Q62 66 66 68" stroke="#f1e3c2" stroke-width="4.5" stroke-linecap="round"/>',
  };
  const art = (t, px) => `<svg class="art" viewBox="0 0 100 100" width="${px}" height="${px}" role="img" aria-label="${t}">${ART[t]}</svg>`;
  const holeArt = px => `<svg class="art" viewBox="0 0 100 50" width="${px}" height="${px/2}" role="img" aria-label="hole"><ellipse cx="50" cy="25" rx="46" ry="20" fill="#2b1d14"/></svg>`;
  document.querySelector('.brand .crest').innerHTML = art('mouse', 28);
  const NAME = { mouse:'mouse', cat:'cat', dog:'dog', bear:'bear', lion:'lion', elephant:'elephant' };
  const $ = id => document.getElementById(id);
  // The game's name lives in index.html's head (the title and the app title): the short one goes wherever space is tight
  const GAME_NAME = document.querySelector('meta[name="apple-mobile-web-app-title"]').content;
  $('gameName').textContent = GAME_NAME;
  document.querySelectorAll('.game-name').forEach(e => e.textContent = GAME_NAME);
  // Pull request previews live at /pr-preview/pr-N/ on the same site: keep their progress separate
  // so testing never marks levels solved in the real game.
  const PREVIEW = /\/pr-preview\/pr-(\d+)\//.exec(location.pathname);
  const KEY = (DEMO ? 'demo_' : '') + (PREVIEW ? `preview${PREVIEW[1]}_` : '');
  const store = { get(k,d){ try{ const v=localStorage.getItem(KEY+k); return v==null?d:JSON.parse(v);}catch(e){return d;} },
                  set(k,v){ try{ localStorage.setItem(KEY+k,JSON.stringify(v)); }catch(e){} } };

  // Sound: small effects made on the fly with the Web Audio API (no sound files). On by default; the
  // speaker button mutes it, and the choice is remembered for this browser (all previews too).
  const Sound = (() => {
    let ctx = null, on = true;
    try { on = localStorage.getItem('sam_sound') !== 'off'; } catch(e) {}
    const audio = () => {
      if (!ctx) { const AC = window.AudioContext || window.webkitAudioContext; if (!AC) return null; ctx = new AC(); }
      if (ctx.state === 'suspended') ctx.resume();
      return ctx;
    };
    // one note: frequency (slides to `to`), length in seconds, wave shape, volume, start delay
    const note = (f, len, type='sine', vol=0.12, delay=0, to=null) => {
      if (!on) return; const a = audio(); if (!a) return;
      const t = a.currentTime + delay, o = a.createOscillator(), g = a.createGain();
      o.type = type; o.frequency.setValueAtTime(f, t); if (to) o.frequency.exponentialRampToValueAtTime(to, t + len);
      g.gain.setValueAtTime(0.0001, t); g.gain.exponentialRampToValueAtTime(vol, t + 0.01); g.gain.exponentialRampToValueAtTime(0.0001, t + len);
      o.connect(g).connect(a.destination); o.start(t); o.stop(t + len + 0.02);
    };
    // each animal's "eek!" when it gets scared: small animals high, big ones low
    const VOICE = { mouse:[1500,1900,'sine'], cat:[880,1100,'triangle'], dog:[520,420,'square'], bear:[200,160,'sawtooth'],
                    lion:[260,180,'sawtooth'], elephant:[330,520,'square'] };
    return {
      get on(){ return on; },
      toggle(){ on = !on; try { localStorage.setItem('sam_sound', on ? 'on' : 'off'); } catch(e) {} if (on) this.place(); return on; },
      unlock(){ audio(); },
      place(){ note(660, 0.07, 'triangle', 0.10); note(990, 0.06, 'triangle', 0.06, 0.04); },
      lift(){ note(520, 0.06, 'triangle', 0.08, 0, 380); },
      go(){ note(330, 0.18, 'triangle', 0.08, 0, 660); },
      scared(t){ const v = VOICE[t] || VOICE.cat; note(v[0], 0.12, v[2], t==='bear'||t==='lion'||t==='elephant' ? 0.06 : 0.08, 0, v[1]); },
      bump(){ note(140, 0.12, 'square', 0.07, 0, 90); },
      turn(){ note(620, 0.09, 'triangle', 0.07, 0, 1040); },
      drop(){ note(700, 0.12, 'sine', 0.08, 0, 220); note(260, 0.12, 'sine', 0.07, 0.12, 620); },
      snap(){ note(1500, 0.04, 'square', 0.08, 0, 400); note(170, 0.09, 'square', 0.09, 0.03, 80); },
      win(){ [523,659,784,1047].forEach((f,k)=>note(f, 0.22, 'triangle', 0.10, k*0.11)); },
      fail(){ note(392, 0.16, 'triangle', 0.08); note(294, 0.28, 'triangle', 0.08, 0.15); },
      door(){ [784,988,1319].forEach((f,k)=>note(f, 0.5, 'sine', 0.07, k*0.09)); },
      cheer(){ [523,659,784,1047,1319].forEach((f,k)=>note(f, 0.25, 'triangle', 0.09, k*0.09)); },
    };
  })();

  // Progress is keyed by each level's exact layout, so a rebuilt level automatically shows as unplayed.
  // solved = { layoutKey: [placed animals of the winning setup] }
  function levelKey(l){ const parts=[l.hole,l.walls,l.fixed,l.inv]; if(l.turns && l.turns.length) parts.push(l.turns); if(l.traps && l.traps.length) parts.push(['traps', ...l.traps]); if(l.trapdoors && l.trapdoors.length) parts.push(['trapdoors', ...l.trapdoors]);
    const s=JSON.stringify(parts); let h=5381; for(let i=0;i<s.length;i++) h=((h<<5)+h+s.charCodeAt(i))|0; return (h>>>0).toString(36); }
  let solved = store.get('cm_solved', {});
  // The hole used to sit in the castle wall. Levels whose hole simply moved onto the board keep the
  // same solution, so carry over progress saved under the old layout.
  (function keepOldProgress(){
    let changed = false;
    for (const e of LEGACY) {
      const l = LEVELS[e.level - 1]; if (!l) continue;
      const before = levelKey({...l, hole: e.hole}), now = levelKey(l);
      if (before in solved && !(now in solved)) { solved[now] = solved[before]; changed = true; }
    }
    if (changed) store.set('cm_solved', solved);
  })();
  const isDone = i => levelKey(LEVELS[i]) in solved;
  const doneCount = () => LEVELS.filter((_,i)=>isDone(i)).length;
  // Levels unlock in order: everything up to one past your highest solved level. (Highest, not
  // "first unsolved", so rebuilding an earlier level never locks anyone out of where they'd reached.)
  // Developer mode opens every level and shows the reset button. Everything that belongs to it sits between dev
  // markers, which the app's store builds cut out with what's between them (tools/app/strip-dev.js), so there DEV is
  // just false. The website and the app's test builds keep it.
  /*<dev>*/
  // It is turned on once per browser by
  // opening the game with #dev=<passphrase>; only a SHA-256 fingerprint of the passphrase is in this
  // public code. Pull request previews follow the same rules, so locking can be tested there too.
  const DEV_HASH = '3ccd5f1d0d17131c97a09a91fdf8531b445c627418158b77d65afb954bfb25af';
  const devFlag = { get(){ try{ return localStorage.getItem('sam_dev')==='1'; }catch(e){ return false; } },
                    set(on){ try{ on ? localStorage.setItem('sam_dev','1') : localStorage.removeItem('sam_dev'); }catch(e){} } };
  Native.testBuild = true;   // the app's test builds keep their level stats apart (js/native.js)
  /*</dev>*/
  let DEV = /*<dev>*/!DEMO && devFlag.get() || /*</dev>*/false;   // the tester link never opens every level
  const unlockedUpTo = () => {
    if(DEV) return LEVELS.length-1;
    let hi=-1; LEVELS.forEach((_,i)=>{ if(isDone(i)) hi=i; });
    return Math.min(hi+1, LEVELS.length-1);
  };
  const isOpen = i => i <= unlockedUpTo();
  let li = Math.min(store.get('cm_level', 0), unlockedUpTo());
  let L, placed, selected, selPlaced=null, hints, mode, cell, animalEls, timer, hintShown, backTimer, hintPlan=null;
  let mapFromHome = false;
  let daily = null;   // the daily puzzle being played (see "The daily puzzle" below), or null in the castle   // the map was opened from the home screen: closing it without picking a level goes back home
  // edge: thickness of the castle wall around the board, in px. Boards bigger than 7x7 get a thinner
  // wall so their squares stay big enough to tap. P(v) is the pixel offset of column or row v.
  let edge = 0, boardTheme = '';
  const P = v => edge + v*cell;

  if (PREVIEW) {
    const b=document.createElement('div'); b.className='preview-banner';
    b.textContent=`Preview of pull request #${PREVIEW[1]} · progress here is separate`;
    document.querySelector('.app').prepend(b);
    document.title = `Preview #${PREVIEW[1]} · ${GAME_NAME}`;
  }

  // Food-chain legend
  $('chain').innerHTML = '<span class="cap">each fears<br>the next</span>' +
    ORDER.concat('mouse').map(t=>`<span title="${t}">${art(t,24)}</span>`).join('<span class="arrow">→</span>');

  // Feel like an app, not a web page: no pinch zoom (iOS Safari ignores user-scalable=no) and no
  // double-tap zoom (touch-action above). Scrolling inside the map and cards still works.
  ['gesturestart', 'gesturechange'].forEach(t => document.addEventListener(t, e => e.preventDefault()));
  // (two-finger scrolling still works inside the maps)
  document.addEventListener('touchmove', e => { if (e.touches.length > 1 && !e.target.closest('.map')) e.preventDefault(); }, { passive: false });

  // A message on the board stays long enough to read (longer ones longer), and a tap anywhere closes it sooner
  // (Matt: they went before he could read them). The tap still does whatever it was going to do.
  function toast(msg){ const t=$('toast'); t.textContent=msg; t.classList.add('show'); t._at=Date.now(); clearTimeout(t._h);
    t._h=setTimeout(()=>t.classList.remove('show'), Math.min(8000, 2500 + 50*msg.length)); }
  document.addEventListener('pointerdown', () => { const t=$('toast'); if (t && t.classList.contains('show') && Date.now() - t._at > 300) { clearTimeout(t._h); t.classList.remove('show'); } }, true);

  // The castle: the Outside, then floors of rooms (plus the cellars below). Each area's last level is
  // its boss. Boards grow through the Outside a room at a time (7x7 Meadow, 8x8 Orchard, 9x9 Stables,
  // 10x10 from the Moat bridge on); a level's board size comes with the level.
  const AREAS = [
    {name:'Outside',         kind:'outside'},
    {name:'Cellars',         kind:'cellars'},
    {name:'First floor',},
    {name:'Second floor',},
    {name:'Third floor',},
    {name:'Fourth floor',},
    {name:'Royal floor',},
    {name:'Towers and roof',},
    {name:'Tower top',       kind:'top'},
    {name:'East wing',},
  ];
  // Rooms in order. `end` is the room's last level, `area` its place in AREAS, `plan` its spot on the
  // area's map (x, y, width, height in %). out: outdoors (no torches or windows); top/deco: scenery.
  const ROOMS = [
    {end:20,  area:0, name:'Meadow',         bg:'#55703f', out:1, plan:[4,76,44,20]},
    {end:40,  area:0, name:'Orchard',        bg:'#4f6a3a', out:1, plan:[52,60,44,20]},
    {end:60,  area:0, name:'Stables',        bg:'#6b5434',        plan:[4,42,44,20]},
    {end:80,  area:0, name:'Moat bridge',    bg:'#3f5f6a', out:1, plan:[52,24,44,18]},
    {end:100, area:0, name:'Gate',           bg:'#4b5a3a', out:1, plan:[28,2,44,18]},
    // Into the castle through the cellars
    {end:120, area:1, name:'Storeroom',      bg:'#4a3e30', plan:[6,70,42,24]},
    {end:145, area:1, name:'Wine cellar',    bg:'#40302e', plan:[54,62,40,32]},
    {end:170, area:1, name:'Dungeon',        bg:'#2f2f36', plan:[54,24,40,30]},
    {end:200, area:1, name:'Kitchens',       bg:'#664a32', plan:[6,6,42,56]},
    {end:230, area:2, name:'Library',        bg:'#3f3a5a', plan:[4,54,34,40]},
    {end:260, area:2, name:'Study',          bg:'#4a3f36', plan:[4,6,34,42]},
    {end:290, area:2, name:'Great hall',     bg:'#5b3c3a', plan:[44,6,52,34]},
    {end:320, area:2, name:'Ballroom',       bg:'#5b3a5c', plan:[44,46,52,24]},
    {end:350, area:2, name:'Gallery',        bg:'#5a4048', plan:[44,76,52,18]},
    {end:390, area:3, name:'Chapel',         bg:'#4d4a63', plan:[6,58,40,34]},
    {end:420, area:3, name:'Secret passage', bg:'#2a2833', plan:[52,66,42,24]},
    {end:460, area:3, name:'Map room',       bg:'#4a4a36', plan:[52,24,42,36]},
    {end:500, area:3, name:'Armory',         bg:'#45484f', plan:[6,6,40,40]},
    // 501-650: the Third floor (turn tiles come in at 501)
    {end:530, area:4, name:'Guard room',     bg:'#4a4540', plan:[6,64,40,30]},
    {end:560, area:4, name:'Toy room',       bg:'#5a3f48', plan:[54,70,40,24]},
    {end:590, area:4, name:'Hall of mirrors',bg:'#2f4a52', plan:[54,34,40,30]},
    {end:620, area:4, name:'Bathhouse',      bg:'#3f6466', plan:[6,30,40,28]},
    {end:650, area:4, name:'Trophy room',    bg:'#2f4a30', plan:[20,4,60,20]},
    // 651-800: the Fourth floor
    {end:680, area:5, name:'Treasury',       bg:'#2f4a44', plan:[6,62,40,30]},
    {end:710, area:5, name:'Music room',     bg:'#4a3a52', plan:[54,66,40,26]},
    {end:740, area:5, name:'Sewing room',    bg:'#5a4048', plan:[54,32,40,28]},
    {end:770, area:5, name:'Guest bedrooms', bg:'#3f4a5a', plan:[6,28,40,28]},
    {end:800, area:5, name:'Clock tower',    bg:'#4a4440', plan:[30,2,40,22]},
    // 801-950: the Royal floor (mousetraps come in at 801)
    {end:830, area:6, name:'Royal chambers', bg:'#5c3646', plan:[6,64,40,30]},
    {end:860, area:6, name:'Wardrobe',       bg:'#4a3a52', plan:[54,70,40,24]},
    {end:890, area:6, name:'Sitting room',   bg:'#3f5a52', plan:[54,34,40,30]},
    {end:920, area:6, name:'Tower stairs',   bg:'#454049', plan:[6,30,22,30]},
    {end:950, area:6, name:'Throne room',    bg:'#5e2f35', plan:[24,2,52,24]},
    // 951-1075: the towers and the roof (trapdoors come in at 951), five rooms of 25 levels
    {end:975, area:7, name:'Battlements',    bg:'#4e5866', out:1, plan:[6,62,88,24]},
    {end:1000,area:7, name:'Aviary',         bg:'#4a5a48', plan:[6,30,40,26]},
    {end:1025,area:7, name:'Watchtower',     bg:'#4a5060', plan:[54,30,40,26]},
    {end:1050,area:7, name:'Belfry',         bg:'#4a4440', plan:[6,2,40,22]},
    {end:1075,area:7, name:'Crown vault',    bg:'#5a4a25', plan:[54,2,40,22]},
    // 1076-1100: the top of the tower, the finale
    {end:1100,area:8, name:'Tower top',      bg:'#2e3557', out:1, night:1, plan:[25,25,50,50]},
  ];
  // Each room's board: floor tiles, castle-wall stone and the look of walls. Kept close to the
  // original board, just tinted to fit the room. [floor A, floor B, stone light, stone, stone dark]
  const BOARDS = {
    'Meadow':         ['#e8e6c6','#dbdcb4','#a7a68e','#919078','#706f5a'],
    'Orchard':        ['#ece4c4','#dfd6ae','#aca48a','#968e74','#746d58'],
    'Stables':        ['#ecdcae','#e1cd95','#b0a088','#998a72','#766953'],
    'Moat bridge':    ['#e2e4d6','#d2d8c8','#9fa7a6','#89918f','#6a716f'],
    'Gate':           ['#e6e4d0','#d6d6be','#a39f90','#8d897a','#6c695c'],
    'Storeroom':      ['#e6d9c4','#d8c8ae','#998a78','#837464','#63574b'],
    'Great hall':     ['#ecdacb','#e0c9b5','#a8968b','#917f74','#6f5f56', 'table'],
    'Ballroom':       ['#f0e3e6','#e5d2d7','#ab98a4','#94808d','#74626d', 'pillar'],
    'Kitchens':       ['#f2e2cc','#e0b48e','#ad9a88','#968371','#736252', 'counter'],
    'Library':        ['#e7decf','#dbcfba','#9d98a8','#868192','#66626f', 'shelf'],
    'Study':          ['#ebe0cc','#ddd0b8','#a29a8e','#8b8378','#6b655c', 'shelf'],
    'Gallery':        ['#ece2df','#e0d3cf','#a99a96','#928380','#716462', 'statue'],
    'Chapel':         ['#ebe6dc','#ded8cc','#aeaabb','#9893a6','#767184', 'pew'],
    'Secret passage': ['#d6cfc2','#c6beb0','#86828c','#716d77','#55525a', 'rock'],
    'Map room':       ['#ece3c8','#dfd4b2','#a59d84','#8f876e','#6e6853', 'maptable'],
    'Armory':         ['#e2dfd8','#d4d0c7','#999da3','#83878d','#65686d', 'rack'],
    'Guard room':     ['#e4ddd2','#d6cdbf','#a1988d','#8a8177','#6a635b', 'crate'],
    'Toy room':       ['#f3e6dc','#e9d8cc','#b0a0a6','#9a8a90','#776a70', 'block'],
    'Hall of mirrors':['#e6eff0','#d6e4e6','#93a7ad','#7d9197','#5f7177', 'palm'],
    'Bathhouse':      ['#eef3ea','#dde9e2','#98aea8','#829892','#637671', 'tub'],
    'Wine cellar':    ['#e3d3c6','#d6c2b2','#927e77','#7b6862','#5d4d48'],
    'Dungeon':        ['#d6d2cc','#c8c3bb','#817f87','#6c6a72','#504f55'],
    'Trophy room':    ['#ede0c8','#e0d0b2','#aa9a80','#93836a','#726552', 'stand'],
    'Battlements':    ['#e2e2df','#d3d4d0','#a5abb3','#8f959d','#70757c'],
    'Aviary':         ['#e4ecd8','#d5e0c6','#a3b096','#8d9a80','#6c7962'],
    'Watchtower':     ['#f1e7d0','#dccaa4','#9c8a68','#857356','#62543e'],
    'Belfry':         ['#ecdec8','#d4bd9b','#7d6248','#664e38','#4a3828'],
    'Crown vault':    ['#f4e9cc','#e2cd9a','#5e4c3a','#4a3c2e','#2e2620'],
    'Royal chambers': ['#f0e0e2','#e5cfd3','#ad979b','#968084','#756367', 'footstool'],
    'Wardrobe':       ['#efe9f3','#e2d8ea','#a59bb0','#8f859a','#6f6679'],
    'Sitting room':   ['#eaf0e6','#dde7da','#a2b0a5','#8c9a8f','#6c7a70', 'teachest'],
    'Tower stairs':   ['#ddd6cf','#cfc6bd','#9a928b','#837b74','#655f59', 'stoneblock'],
    'Throne room':    ['#f0dcd6','#e5c9c1','#ad8b85','#96746e','#755853', 'column'],
    'Tower top':      ['#e9eaf3','#d3d6e8','#5f6588','#4c5274','#33384f'],
    'Treasury':       ['#ece6cf','#e0d8bc','#98aaa2','#82948c','#63756e', 'chest'],
    'Music room':     ['#efe6ec','#e3d6df','#a898a6','#918190','#71636f', 'drum'],
    'Sewing room':    ['#f6ebe4','#efdcd2','#b49c96','#9d8680','#7b6661', 'spool'],
    'Guest bedrooms': ['#e8ecf2','#d9e0ea','#9aa6b8','#8490a2','#667183', 'trunk'],
    'Clock tower':    ['#e3dcd1','#d6cdbf','#a29a8f','#8b8378','#6b645b', 'gear'],
  };

  // Room r covers levels (start, end]; past level 1100 the castle grows an east wing, 50 levels a room.
  const room = r => r < ROOMS.length ? {...ROOMS[r], start: r ? ROOMS[r-1].end : 0}
    : {name:`East wing ${r-ROOMS.length+1}`, bg:'#4a4155', area:9, plan:[10,10,80,80], start: 1100 + (r-ROOMS.length)*50, end: 1100 + (r-ROOMS.length+1)*50};
  // The rooms of area a, in order (the east wing only grows as far as there are levels for it).
  const roomsOf = a => { const out=[]; for (let r=0; r<ROOMS.length || room(r).start < LEVELS.length; r++) if (room(r).area===a) out.push(r); return out; };

  // Doors already seen opening (room numbers), and the level the map's mouse last stood on.
  // (cm_doors2: room numbers changed with the castle floors, so the old cm_doors list is set aside)
  let doorsSeen = store.get('cm_doors2', null);
  const roomIndexOf = i => { let r=0; while (room(r).end <= i) r++; return r; };
  const areaOf = i => room(roomIndexOf(i)).area;
  const areaEnd = a => { const rs=roomsOf(a); return room(rs[rs.length-1]).end; };
  // The last level of each area (the Gate at 100, the Kitchens at 200, ...) is its boss: a harder
  // puzzle, with a crown on the map.
  const isBoss = i => i + 1 === areaEnd(areaOf(i));
  // Extra-hard levels (data/hard-levels.json, worked out by LevelsCli hard): a flame on the map. They pay
  // 1 cheese like any other level (Matt); only bosses pay more.
  const HARD = new Set(HARD_LIST.map(n => n - 1));
  const isHard = i => HARD.has(i) && !isBoss(i);
  const roomExists = r => room(r).start < LEVELS.length;
  const roomReached = r => roomExists(r) && isOpen(room(r).start);
  // A room is cleared when all of its levels exist and are solved.
  const roomCleared = r => { const rm=room(r); if (rm.end > LEVELS.length) return false;
    for (let i=rm.start;i<rm.end;i++) if (!isDone(i)) return false; return true; };
  const areaReached = a => roomReached(roomsOf(a)[0]);
  const areaCleared = a => roomsOf(a).every(roomCleared);
  // Rooms and areas you have seen appear on the map (each appears with a little flourish once).
  // Progress from before the maps existed counts as seen.
  let seenRooms = store.get('cm_seen_rooms', null), seenAreas = store.get('cm_seen_areas', null);
  if (!seenRooms) { seenRooms = []; for (let r=0; roomExists(r); r++) if (roomReached(r)) seenRooms.push(r); store.set('cm_seen_rooms', seenRooms); }
  if (!doorsSeen) { doorsSeen = []; for (let r=0; roomExists(r); r++) if (roomCleared(r)) doorsSeen.push(r); store.set('cm_doors2', doorsSeen); }
  // Cheese starts at the castle (Matt): before level 101 there's no cheese and no counter, and hints are free
  // while you learn (see freeHints). Level 101's card gives a gift of 6 (once) and says hints cost cheese now.
  // From there a level solved the first time with no hints earns 1 (a boss level 3; nothing if you used a
  // hint), and clearing a room earns 2. It buys hints (see HINT_PRICE below). (docs/APP_STORE.md)
  const CHEESE_FROM = 100, CHEESE_GIFT = 6;   // level 101, the first level in the castle
  const hasCheese = i => i >= CHEESE_FROM;
  const START_CHEESE = 0;
  // Free hints in the Outside (Matt): the same hints as the castle's, at no cost and from the start of each level.
  const freeHints = i => i < CHEESE_FROM;
  let cheese = store.get('cm_cheese', null);
  if (cheese === null) { cheese = START_CHEESE; store.set('cm_cheese', cheese); }
  // Hints are bought per animal: tap one of your animals, then Hint. Its first hint costs 3 and shades the
  // patch of board it goes in; its second costs 3 more and lights up its exact square. If the animal is already
  // on its right square, the hint confirms that instead (same price), and that animal needs no more hints.
  // Hints stay bought for that level. level key -> { h: hints per solution animal, c: confirmed or not }.
  // (cm_hints2 counted hints in solution order, area then square for each animal; they carry over.)
  const HINT_PRICE = [3, 3];
  // Check (how many placed animals are on their right square, not which) and Sweep (greys out about half the empty
  // squares no animal goes on, once per level): docs/APP_STORE.md, "How the game earns" (Matt, 8 December 2026).
  const CHECK_PRICE = 1, SWEEP_PRICE = 3;
  // Held items, from the shop's kits: a held hint is one hint step, and a held item is always used before cheese.
  // Streak savers (10 cheese each in the shop) are held the same way.
  let held = { hint: 0, check: 0, sweep: 0, saver: 0, ...store.get('cm_held', {}) };
  const saveHeld = () => store.set('cm_held', held);
  // Any help on a level (a hint step, a check or a sweep) means it earns no cheese. A level's hintBook entry also
  // keeps k: checks used, and s: swept.
  // the board as it was at the last check: checking again without changing anything tells nothing new, so it waits
  let checkedAt = null;
  const boardNow = () => placed.map(p => p.t + p.x + ',' + p.y).sort().join(' ');
  const helpUsed = h => !!h && (h.h.some(n => n > 0) || h.c.some(Boolean) || !!h.k || !!h.s);
  let hintBook = store.get('cm_hints3', null);
  if (!hintBook) { hintBook = {}; const old = store.get('cm_hints2', {});
    for (const k in old) { const lvl = LEVELS.find(l => levelKey(l) === k); if (!lvl) continue;
      hintBook[k] = { h: lvl.solution.map((_, j) => Math.max(0, Math.min(2, old[k] - 2 * j))), c: lvl.solution.map(() => false) }; }
    store.set('cm_hints3', hintBook); }
  function showCheese(bump){ const e=$('cheese'); e.hidden = !daily && !hasCheese(li); $('market').hidden = DEMO; e.innerHTML=`${icon('cheese', 16)} ${cheese}`; if(bump){ e.classList.remove('bump'); void e.offsetWidth; e.classList.add('bump'); } }
  function addCheese(n){ cheese = Math.max(0, cheese + n); store.set('cm_cheese', cheese); showCheese(n > 0); }
  if (!seenAreas) { seenAreas = AREAS.map((_,a)=>a).filter(a => roomsOf(a).length && areaReached(a)); store.set('cm_seen_areas', seenAreas); }
  const markSeen = () => {
    for (let r=0; roomExists(r); r++) if (roomReached(r) && !seenRooms.includes(r)) seenRooms.push(r);
    AREAS.forEach((_,a) => { if (roomsOf(a).length && areaReached(a) && !seenAreas.includes(a)) seenAreas.push(a); });
    store.set('cm_seen_rooms', seenRooms); store.set('cm_seen_areas', seenAreas);
  };

  // What the castle map shows: the whole castle, one area's map, or one room's road.
  let view = { kind: 'castle' };
  let mouseRoom = null;   // where the map's mouse stands (the current level's room, or a room just opened)

  const solvedIn = r => { const rm=room(r); let n=0; for (let i=rm.start; i<Math.min(rm.end, LEVELS.length); i++) if (isDone(i)) n++; return n; };
  const areaSolved = a => roomsOf(a).reduce((n,r)=>n+solvedIn(r),0);
  const areaSize = a => roomsOf(a).reduce((n,r)=>n+Math.max(0, Math.min(room(r).end, LEVELS.length)-room(r).start),0);   // levels that exist (the tester link has only the Meadow)

  // Small flat icons (24×24) for rooms and buttons, drawn in paper colours to sit on a coloured block.
  // icon(key, px) gives an <svg>; room icons are keyed by the room's name.
  // The mousetrap: wood base, spring, snap bar, and a big wedge of cheese on the pedal. Sprung: the bar is
  // over on the pedal side, the cheese is gone and the whole trap is faded.
  const TRAP_ART = {
    set: `<rect x="2.5" y="5.5" width="19" height="13" rx="2.2" fill="#d6a062" stroke="#7a4d22" stroke-width="1"/>
      <path d="M4.8 8.6h3.6M5.2 15.4h3.2" stroke="#7a4d22" stroke-width=".6" opacity=".4"/>
      <line x1="11" y1="7.2" x2="11" y2="16.8" stroke="#4d535c" stroke-width="1.1"/>
      <circle cx="11" cy="8.4" r="1.4" fill="#d6a062" stroke="#4d535c" stroke-width="1"/><circle cx="11" cy="15.6" r="1.4" fill="#d6a062" stroke="#4d535c" stroke-width="1"/>
      <path d="M11 7.2H4.4V16.8H11" fill="none" stroke="#4d535c" stroke-width="1.6" stroke-linejoin="round"/>
      <line x1="4.4" y1="12" x2="13.4" y2="12" stroke="#4d535c" stroke-width="1"/>
      <rect x="13.2" y="8.6" width="6.4" height="6.8" rx=".9" fill="#a3a9b1" stroke="#4d535c" stroke-width=".7"/>
      <path d="M12.2 17.2h8.9v-10.4z" fill="#f4c64e" stroke="#b9821c" stroke-width=".65" stroke-linejoin="round"/><circle cx="19" cy="15" r=".95" fill="#b9821c"/><circle cx="16.2" cy="15.9" r=".6" fill="#b9821c"/><circle cx="19.6" cy="11.6" r=".55" fill="#b9821c"/>`,
    sprung: `<g opacity=".72"><rect x="2.5" y="5.5" width="19" height="13" rx="2.2" fill="#d6a062" stroke="#7a4d22" stroke-width="1"/>
      <path d="M4.8 8.6h3.6M5.2 15.4h3.2" stroke="#7a4d22" stroke-width=".6" opacity=".4"/>
      <rect x="13.2" y="8.6" width="6.4" height="6.8" rx=".9" fill="#a3a9b1" stroke="#4d535c" stroke-width=".7"/>
      <line x1="11" y1="7.2" x2="11" y2="16.8" stroke="#4d535c" stroke-width="1.1"/>
      <circle cx="11" cy="8.4" r="1.4" fill="#d6a062" stroke="#4d535c" stroke-width="1"/><circle cx="11" cy="15.6" r="1.4" fill="#d6a062" stroke="#4d535c" stroke-width="1"/>
      <path d="M11 7.2H19.6V16.8H11" fill="none" stroke="#4d535c" stroke-width="1.6" stroke-linejoin="round"/>
      <line x1="5.6" y1="9.6" x2="9.4" y2="13.4" stroke="#4d535c" stroke-width="1"/></g>`,
  };
  const trapSvg = (state) => `<svg class="${state}" viewBox="0 0 24 24">${TRAP_ART[state]}</svg>`;
  // The trapdoor: an open wooden hatch with stone steps going down into the dark (Matt picked this look).
  const TRAPDOOR_ART = `<rect x="3" y="3" width="18" height="18" rx="1.2" fill="#7d5030"/><rect x="4.4" y="4.4" width="15.2" height="15.2" fill="#1e130b"/>
      <rect x="4.4" y="15.6" width="15.2" height="4" fill="#a39cab"/><rect x="5.6" y="11.8" width="12.8" height="3.8" fill="#7a7384"/><rect x="6.8" y="8.4" width="10.4" height="3.4" fill="#5e5866"/>
      <path d="M4.4 15.6h15.2M5.6 11.8h12.8M6.8 8.4h10.4" stroke="#c9c3cd" stroke-width=".6"/>`;
  const trapdoorSvg = () => `<svg viewBox="0 0 24 24">${TRAPDOOR_ART}</svg>`;
  const ICONS = {
    'Meadow': '<circle cx="12" cy="6" r="4" fill="#f1e3c2"/><circle cx="18" cy="11" r="4" fill="#e0cb9c"/><circle cx="15.5" cy="18" r="4" fill="#e0cb9c"/><circle cx="8.5" cy="18" r="4" fill="#f1e3c2"/><circle cx="6" cy="11" r="4" fill="#f1e3c2"/><circle cx="12" cy="12.5" r="3.6" fill="#d9a43a"/>',
    'Orchard': '<path d="M12 7 C6 4 2 9 4 15 C6 21 10 22 12 20 C14 22 18 21 20 15 C22 9 18 4 12 7 Z" fill="#f1e3c2"/><path d="M12 7 C18 4 22 9 20 15 C18 21 14 22 12 20 C15 17 16 11 12 7 Z" fill="#e0cb9c"/><path d="M12 7 C12 4 13 2 15 1" stroke="#e0cb9c" stroke-width="2" fill="none"/><path d="M13 5 C15 2 19 2 20 4 C17 6 15 6 13 5 Z" fill="#d9a43a"/>',
    'Stables': '<path d="M5 3 L5 12 C5 17 8 21 12 21 C16 21 19 17 19 12 L19 3 L15 3 L15 12 C15 15 14 17 12 17 C10 17 9 15 9 12 L9 3 Z" fill="#f1e3c2"/><path d="M15 3 L19 3 L19 12 C19 17 16 21 12 21 L12 17 C14 17 15 15 15 12 Z" fill="#e0cb9c"/><circle cx="7" cy="7" r="1" fill="#2b1d14"/><circle cx="17" cy="7" r="1" fill="#2b1d14"/>',
    'Moat bridge': '<path d="M2 14 L2 9 L22 9 L22 14 L18 14 C18 11 15 10 12 10 C9 10 6 11 6 14 Z" fill="#f1e3c2"/><rect x="2" y="7" width="20" height="2" fill="#e0cb9c"/><path d="M2 18 q2.5 -2 5 0 t5 0 t5 0 t5 0" stroke="#e0cb9c" stroke-width="2" fill="none"/><path d="M2 22 q2.5 -2 5 0 t5 0 t5 0 t5 0" stroke="#e0cb9c" stroke-width="2" fill="none"/>',
    'Gate': '<path d="M3 22 L3 5 L6 5 L6 8 L9 8 L9 5 L15 5 L15 8 L18 8 L18 5 L21 5 L21 22 Z" fill="#f1e3c2"/><rect x="15" y="5" width="6" height="17" fill="#e0cb9c"/><path d="M8 22 L8 15 C8 11 16 11 16 15 L16 22 Z" fill="#2b1d14"/><path d="M10 13 L10 22 M12 12 L12 22 M14 13 L14 22 M8 17 L16 17" stroke="#857e72" stroke-width="1.2"/>',
    'Storeroom': '<rect x="3" y="4" width="18" height="17" rx="2" fill="#f1e3c2"/><rect x="15" y="4" width="6" height="17" rx="1" fill="#e0cb9c"/><path d="M5 6 L19 19 M19 6 L5 19" stroke="#e0cb9c" stroke-width="2.4"/><rect x="3" y="4" width="18" height="3" fill="#e0cb9c"/>',
    'Wine cellar': '<rect x="10" y="1" width="4" height="6" fill="#e0cb9c"/><path d="M10 7 L14 7 C17 9 17 11 17 13 L17 22 L7 22 L7 13 C7 11 7 9 10 7 Z" fill="#f1e3c2"/><path d="M13 7 L14 7 C17 9 17 11 17 13 L17 22 L13 22 Z" fill="#e0cb9c"/><rect x="7" y="14" width="10" height="4" fill="#d9a43a"/>',
    'Dungeon': '<rect x="3" y="3" width="18" height="18" rx="3" fill="#f1e3c2"/><rect x="6" y="6" width="12" height="12" fill="#2b1d14"/><path d="M9 6 L9 18 M12 6 L12 18 M15 6 L15 18" stroke="#e0cb9c" stroke-width="2"/>',
    'Kitchens': '<path d="M3 10 L21 10 L19 20 C19 21 18 22 17 22 L7 22 C6 22 5 21 5 20 Z" fill="#f1e3c2"/><path d="M14 10 L21 10 L19 20 C19 21 18 22 17 22 L14 22 Z" fill="#e0cb9c"/><rect x="2" y="8" width="20" height="3" rx="1.5" fill="#e0cb9c"/><path d="M8 6 q1 -2 0 -4 M12 6 q1 -2 0 -4 M16 6 q1 -2 0 -4" stroke="#f1e3c2" stroke-width="1.6" fill="none"/>',
    'Library': '<path d="M2 5 C6 3 10 4 12 6 L12 21 C10 19 6 18 2 20 Z" fill="#f1e3c2"/><path d="M22 5 C18 3 14 4 12 6 L12 21 C14 19 18 18 22 20 Z" fill="#e0cb9c"/><path d="M4 9 L10 9 M4 12 L10 12 M14 9 L20 9 M14 12 L20 12" stroke="#b39260" stroke-width="1.2"/>',
    'Study': '<path d="M20 2 C10 4 6 10 5 18 L7 18 C9 12 13 7 20 2 Z" fill="#f1e3c2"/><path d="M20 2 C17 9 13 14 7 18 L9 18 C14 14 18 9 20 2 Z" fill="#e0cb9c"/><path d="M5 18 L3 22" stroke="#f1e3c2" stroke-width="2" stroke-linecap="round"/>',
    'Great hall': '<path d="M3 3 L21 3 L21 11 C21 17 16 21 12 22 C8 21 3 17 3 11 Z" fill="#f1e3c2"/><path d="M12 3 L21 3 L21 11 C21 17 16 21 12 22 Z" fill="#e0cb9c"/><path d="M12 6 L12 18 M7 10 L17 10" stroke="#d9a43a" stroke-width="2.4"/>',
    'Ballroom': '<path d="M9 4 L20 2 L20 16" stroke="#f1e3c2" stroke-width="2.4" fill="none"/><path d="M9 4 L9 18" stroke="#f1e3c2" stroke-width="2.4"/><ellipse cx="6.5" cy="18.5" rx="3.6" ry="3" fill="#f1e3c2"/><ellipse cx="17.5" cy="16.5" rx="3.6" ry="3" fill="#e0cb9c"/><path d="M9 7 L20 5" stroke="#e0cb9c" stroke-width="2.4"/>',
    'Gallery': '<rect x="2" y="3" width="20" height="18" rx="1" fill="#d9a43a"/><rect x="5" y="6" width="14" height="12" fill="#f1e3c2"/><path d="M5 18 L10 11 L13 15 L15 13 L19 18 Z" fill="#7a9a4a"/><circle cx="15.5" cy="9" r="1.6" fill="#d9a43a"/>',
    'Chapel': '<path d="M12 2 C7 2 5 6 5 10 L5 16 L3 18 L21 18 L19 16 L19 10 C19 6 17 2 12 2 Z" fill="#f1e3c2"/><path d="M12 2 C17 2 19 6 19 10 L19 16 L21 18 L12 18 Z" fill="#e0cb9c"/><circle cx="12" cy="20.5" r="2" fill="#d9a43a"/>',
    'Secret passage': '<circle cx="7" cy="12" r="5" fill="none" stroke="#d9a43a" stroke-width="3"/><rect x="11" y="10.5" width="11" height="3" fill="#d9a43a"/><rect x="17" y="13" width="2.4" height="4" fill="#d9a43a"/><rect x="20" y="13" width="2" height="3" fill="#d9a43a"/>',
    'Map room': '<circle cx="12" cy="12" r="10" fill="#f1e3c2"/><path d="M12 2 A10 10 0 0 1 12 22 Z" fill="#e0cb9c"/><path d="M12 4 L14.5 12 L12 20 L9.5 12 Z" fill="#a8353a"/><path d="M12 12 L14.5 12 L12 20 Z" fill="#842629"/><circle cx="12" cy="12" r="1.6" fill="#2b1d14"/>',
    'Guard room': '<path d="M3 20 L3 12 Q3 3 12 3 Q21 3 21 12 L21 20 Z" fill="#f1e3c2"/><path d="M12 3 Q21 3 21 12 L21 20 L12 20 Z" fill="#e0cb9c"/><rect x="6" y="11" width="12" height="2.6" fill="#2b1d14"/><rect x="10.7" y="13" width="2.6" height="7" fill="#2b1d14"/><path d="M12 3.5 L12 0.5" stroke="#a8353a" stroke-width="3"/>',
    'Toy room': '<rect x="3" y="3" width="18" height="18" rx="3" fill="#f1e3c2"/><rect x="14" y="3" width="7" height="18" rx="2" fill="#e0cb9c"/><path d="M12 6 L13.8 10 L18 10.4 L14.8 13.2 L15.8 17.4 L12 15.2 L8.2 17.4 L9.2 13.2 L6 10.4 L10.2 10 Z" fill="#d9a43a"/>',
    'Hall of mirrors': '<ellipse cx="12" cy="11" rx="8" ry="10" fill="#d9a43a"/><ellipse cx="12" cy="11" rx="5.6" ry="7.6" fill="#f1e3c2"/><path d="M8 14 L15 5 L16.5 7 L9.5 16 Z" fill="#fff" opacity=".8"/><rect x="10.5" y="20" width="3" height="3" fill="#b8862a"/>',
    'Bathhouse': '<path d="M2 11 L22 11 Q22 20 12 20 Q2 20 2 11 Z" fill="#f1e3c2"/><path d="M14 11 L22 11 Q22 20 12 20 Z" fill="#e0cb9c"/><circle cx="7" cy="8.6" r="2.6" fill="#f1e3c2"/><circle cx="11.4" cy="7.4" r="2" fill="#f1e3c2"/><rect x="18" y="3" width="2" height="8" fill="#d9a43a"/><path d="M5 20 L4 23 M19 20 L20 23" stroke="#d9a43a" stroke-width="2"/>',
    'Trophy room': '<path d="M6 3 L18 3 Q18 13 12 15 Q6 13 6 3 Z" fill="#d9a43a"/><path d="M12 3 L18 3 Q18 13 12 15 Z" fill="#b8862a"/><path d="M6 5 Q2 5 3 9 Q4 11 7 11 M18 5 Q22 5 21 9 Q20 11 17 11" stroke="#d9a43a" stroke-width="1.6" fill="none"/><rect x="10.5" y="15" width="3" height="4" fill="#b8862a"/><rect x="7" y="19" width="10" height="3" rx="1" fill="#f1e3c2"/>',
    'Treasury': '<path d="M2 21 L4.5 15 L11.5 15 L14 21 Z" fill="#d9a43a"/><path d="M9 15 L11.5 15 L14 21 L9 21 Z" fill="#b8862a"/><path d="M10 21 L12.5 15 L19.5 15 L22 21 Z" fill="#f1e3c2"/><path d="M17 15 L19.5 15 L22 21 L17 21 Z" fill="#e0cb9c"/><path d="M6 14 L8.5 8 L15.5 8 L18 14 Z" fill="#d9a43a"/><path d="M13 8 L15.5 8 L18 14 L13 14 Z" fill="#b8862a"/><circle cx="12" cy="4" r="2.6" fill="#f1e3c2"/>',
    'Music room': '<ellipse cx="6" cy="18.5" rx="4" ry="3.2" fill="#f1e3c2"/><ellipse cx="18" cy="16.5" rx="4" ry="3.2" fill="#e0cb9c"/><rect x="8.4" y="4" width="2.4" height="15" fill="#f1e3c2"/><rect x="20.2" y="2" width="2.4" height="15" fill="#e0cb9c"/><path d="M8.4 4 L22.6 2 L22.6 6 L8.4 8 Z" fill="#d9a43a"/>',
    'Sewing room': '<rect x="5" y="2" width="14" height="4" rx="1.5" fill="#e0cb9c"/><rect x="7" y="6" width="10" height="12" fill="#a8353a"/><rect x="13" y="6" width="4" height="12" fill="#842629"/><path d="M7 9 L17 9 M7 12 L17 12 M7 15 L17 15" stroke="#842629" stroke-width="1.2"/><rect x="5" y="18" width="14" height="4" rx="1.5" fill="#f1e3c2"/><path d="M17 10 Q23 12 21 20" stroke="#a8353a" stroke-width="1.6" fill="none"/>',
    'Guest bedrooms': '<rect x="2" y="5" width="3" height="16" rx="1" fill="#e0cb9c"/><rect x="19" y="10" width="3" height="11" rx="1" fill="#e0cb9c"/><rect x="5" y="9" width="7" height="4" rx="2" fill="#f1e3c2"/><path d="M5 13 L22 13 L22 18 L5 18 Z" fill="#2f4f8f"/><path d="M15 13 L22 13 L22 18 L15 18 Z" fill="#233b6c"/><rect x="5" y="12" width="17" height="2" fill="#f1e3c2"/>',
    'Clock tower': '<circle cx="12" cy="12" r="10" fill="#d9a43a"/><circle cx="12" cy="12" r="8" fill="#f1e3c2"/><path d="M12 4 A8 8 0 0 1 12 20 Z" fill="#e0cb9c"/><path d="M12 12 L12 6.5 M12 12 L16 13.5" stroke="#2b1d14" stroke-width="1.8" stroke-linecap="round"/><circle cx="12" cy="12" r="1.4" fill="#2b1d14"/>',
    'Royal chambers': '<path d="M7 9 L7 3.5 L9.5 6 L12 1.5 L14.5 6 L17 3.5 L17 9 Z" fill="#d9a43a"/><rect x="2" y="8" width="3" height="14" rx="1" fill="#e0cb9c"/><rect x="19" y="11" width="3" height="11" rx="1" fill="#e0cb9c"/><rect x="5" y="11" width="6" height="4" rx="2" fill="#f1e3c2"/><path d="M5 15 L19 15 L19 20 L5 20 Z" fill="#a8353a"/><path d="M13 15 L19 15 L19 20 L13 20 Z" fill="#842629"/><rect x="5" y="14" width="14" height="2" fill="#f1e3c2"/>',
    'Wardrobe': '<path d="M12 8 Q11 3 14 3 Q17 3.5 15.5 6.5" stroke="#d9a43a" stroke-width="2" fill="none" stroke-linecap="round"/><path d="M12 8 L2.5 16 Q1.5 18 4 18 L20 18 Q22.5 18 21.5 16 Z" fill="none" stroke="#f1e3c2" stroke-width="2.6" stroke-linejoin="round"/>',
    'Sitting room': '<path d="M4 9 L17 9 L16 16 Q15 19 12 19 L9 19 Q6 19 5 16 Z" fill="#f1e3c2"/><path d="M11 9 L17 9 L16 16 Q15 19 12 19 L11 19 Z" fill="#e0cb9c"/><path d="M17 11 Q21 11 20 14 Q19 16 16.5 15.5" stroke="#f1e3c2" stroke-width="2" fill="none"/><rect x="2" y="19" width="18" height="2.4" rx="1.2" fill="#d9a43a"/><path d="M8 7 Q7 5 8.5 3.5 M12 7 Q11 5 12.5 3.5" stroke="#f1e3c2" stroke-width="1.6" fill="none" stroke-linecap="round"/>',
    'Tower stairs': '<path d="M2 21 L2 17 L7 17 L7 13 L12 13 L12 9 L17 9 L17 5 L22 5 L22 21 Z" fill="#e0cb9c"/><path d="M2 17 L7 17 M7 13 L12 13 M12 9 L17 9 M17 5 L22 5" stroke="#f1e3c2" stroke-width="2"/>',
    'Throne room': '<path d="M6 14 L6 5 Q6 2 12 1.5 Q18 2 18 5 L18 14 Z" fill="#d9a43a"/><path d="M8.5 13 L8.5 6 Q8.5 4 12 3.8 Q15.5 4 15.5 6 L15.5 13 Z" fill="#a8353a"/><rect x="3" y="12" width="4" height="6" rx="1.5" fill="#d9a43a"/><rect x="17" y="12" width="4" height="6" rx="1.5" fill="#d9a43a"/><rect x="5" y="14" width="14" height="4" rx="1.5" fill="#a8353a"/><path d="M6 18 L5 22 M18 18 L19 22" stroke="#d9a43a" stroke-width="2" stroke-linecap="round"/>',
    'Battlements': '<path d="M2 21 L2 8 L6 8 L6 11 L10 11 L10 8 L14 8 L14 11 L18 11 L18 8 L22 8 L22 21 Z" fill="#f1e3c2"/><rect x="14" y="8" width="8" height="13" fill="#e0cb9c"/><rect x="11" y="2" width="1.6" height="9" fill="#e0cb9c"/><path d="M12.6 2 L19 4 L12.6 6 Z" fill="#d9a43a"/>',
    'Aviary': '<path d="M18 7 L23 5.5 L22 9 Z" fill="#e0cb9c"/><ellipse cx="12" cy="13" rx="8" ry="6.5" fill="#f1e3c2"/><circle cx="6.5" cy="8" r="4.5" fill="#f1e3c2"/><path d="M10 11 Q16 9 19 14 Q15 18 10 16 Z" fill="#e0cb9c"/><path d="M2.6 8 L-0.5 9.2 L2.8 10 Z" fill="#d9a43a"/><circle cx="5.4" cy="7.4" r="1.1" fill="#2b1d14"/><path d="M10 19.5 L9.5 22 M13 19.5 L13.5 22" stroke="#d9a43a" stroke-width="1.4"/>',
    'Watchtower': '<rect x="7" y="8" width="10" height="14" fill="#f1e3c2"/><rect x="12" y="8" width="5" height="14" fill="#e0cb9c"/><path d="M6 8 L6 5 L8 5 L8 7 L11 7 L11 5 L13 5 L13 7 L16 7 L16 5 L18 5 L18 8 Z" fill="#f1e3c2"/><rect x="10.5" y="11" width="3" height="5" rx="1.5" fill="#2b1d14"/><rect x="11.4" y="0.5" width="1.2" height="5" fill="#e0cb9c"/><path d="M12.6 0.5 L17 2 L12.6 3.5 Z" fill="#d9a43a"/>',
    'Belfry': '<path d="M12 3 Q7 3 7 9 Q7 15 4 18 L20 18 Q17 15 17 9 Q17 3 12 3 Z" fill="#d9a43a"/><path d="M12 3 Q17 3 17 9 Q17 15 20 18 L13 18 Z" fill="#b8862a"/><rect x="3" y="17" width="18" height="2.4" rx="1" fill="#f1e3c2"/><circle cx="12" cy="21" r="2" fill="#e0cb9c"/><rect x="10.5" y="1" width="3" height="2.6" rx="1" fill="#e0cb9c"/>',
    'Tower top': '<circle cx="10" cy="12" r="8" fill="#f1e3c2"/><circle cx="14" cy="9" r="7" fill="#2e3557"/><path d="M18 13 L19 16 L22 17 L19 18 L18 21 L17 18 L14 17 L17 16 Z" fill="#d9a43a"/>',
    'Crown vault': '<path d="M3 18 L3 7 L7.5 12 L12 4 L16.5 12 L21 7 L21 18 Z" fill="#d9a43a"/><path d="M12 4 L16.5 12 L21 7 L21 18 L12 18 Z" fill="#b8862a"/><rect x="3" y="16" width="18" height="3" fill="#f1e3c2"/><circle cx="12" cy="13.5" r="1.8" fill="#f1e3c2"/>',
    'Armory': '<path d="M4 2 L6 2 L20 16 L18 18 Z" fill="#f1e3c2"/><path d="M20 2 L18 2 L4 16 L6 18 Z" fill="#e0cb9c"/><path d="M14 18 L20 12 M10 18 L4 12" stroke="#d9a43a" stroke-width="2.4"/><circle cx="21" cy="21" r="2" fill="#d9a43a"/><circle cx="3" cy="21" r="2" fill="#d9a43a"/>',
    _: '<path d="M12 2 L14.6 8.6 L22 9 L16.2 13.6 L18.2 21 L12 16.8 L5.8 21 L7.8 13.6 L2 9 L9.4 8.6 Z" fill="#f1e3c2"/>',
    cheese: '<path d="M2 19 L2 11 L19 4 L22 9 L22 19 Z" fill="#d9a43a"/><path d="M2 11 L19 4 L22 9 L5 15 Z" fill="#f0d07a"/><path d="M15 19 L22 19 L22 9 L15 12 Z" fill="#b8862a"/><circle cx="8" cy="16" r="1.6" fill="#b8862a"/><circle cx="12" cy="14.5" r="1.2" fill="#b8862a"/>',
    speaker: '<path d="M3 9 L7 9 L13 4 L13 20 L7 15 L3 15 Z" fill="currentColor"/><path d="M16 8 Q19 12 16 16 M18.5 5.5 Q23.5 12 18.5 18.5" stroke="currentColor" stroke-width="2.2" fill="none" stroke-linecap="round"/>',
    mute: '<path d="M3 9 L7 9 L13 4 L13 20 L7 15 L3 15 Z" fill="currentColor"/><path d="M16.5 9 L22 15 M22 9 L16.5 15" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"/>',
    rewind: '<path d="M12 5 L12 19 L3 12 Z M22 5 L22 19 L13 12 Z" fill="currentColor"/>',
    play: '<path d="M6 4 L20 12 L6 20 Z" fill="currentColor"/>',
    pause: '<rect x="5" y="4" width="5" height="16" rx="1.5" fill="currentColor"/><rect x="14" y="4" width="5" height="16" rx="1.5" fill="currentColor"/>',
    again: '<path d="M20 12 A8 8 0 1 1 15.5 4.8" stroke="currentColor" stroke-width="3" fill="none" stroke-linecap="round"/><path d="M13 1 L20 4 L15 9 Z" fill="currentColor"/>',
    arrow: '<path d="M2 9 L13 9 L13 4 L22 12 L13 20 L13 15 L2 15 Z" fill="#d9a43a"/><path d="M13 12 L22 12 L13 20 L13 15 Z" fill="#b8862a"/>',
    tap: '<rect x="9" y="2" width="5" height="12" rx="2.5" fill="#f1e3c2"/><path d="M6 12 C6 10 9 10 9 12 L9 11 C9 9 14 9 14 11 L14 10.5 C14 8.5 18 8.5 18 10.5 L18 16 C18 20 15 22 12 22 L11 22 C8 22 6 20 5 17 L4 14 C3 12 6 11 6 12 Z" fill="#f1e3c2"/><path d="M14 10.5 C14 8.5 18 8.5 18 10.5 L18 16 C18 20 15 22 12 22 C15 20 16 18 16 15 Z" fill="#e0cb9c"/>',
    snow: '<path d="M12 2 L12 22 M3.5 7 L20.5 17 M20.5 7 L3.5 17" stroke="#cfe6f2" stroke-width="2.6" stroke-linecap="round"/><path d="M9.5 3.5 L12 6 L14.5 3.5 M9.5 20.5 L12 18 L14.5 20.5" stroke="#cfe6f2" stroke-width="2" fill="none" stroke-linecap="round"/>',
    door: '<path d="M4 23 L4 9 C4 3 20 3 20 9 L20 23 Z" fill="#857e72"/><path d="M6 23 L6 10 C6 5 18 5 18 10 L18 23 Z" fill="#f6dfa6"/><path d="M6 23 L6 10 C6 7 8 6 9 6 L9 23 Z" fill="#8a5432"/>',
    sparkle: '<path d="M12 1 L14.6 9.4 L23 12 L14.6 14.6 L12 23 L9.4 14.6 L1 12 L9.4 9.4 Z" fill="#d9a43a"/>',
    flame: '<path d="M12 1.5 C13.5 5.5 19 8 19 14.5 A7 7 0 0 1 5 14.5 C5 10.5 7.5 9 8.5 5.5 C10 7.5 10.5 8.5 12 1.5 Z" fill="#d9622a"/><path d="M12 1.5 C13.5 5.5 19 8 19 14.5 A7 7 0 0 1 12 21.5 Z" fill="#b84a22"/><path d="M12 10 C13.2 12.4 15.6 13.6 15.6 16.6 A3.6 3.6 0 0 1 8.4 16.6 C8.4 14.2 10.6 13.2 12 10 Z" fill="#f0c04a"/>',
    crown: '<path d="M2 18 L3 7 L8 12 L12 4 L16 12 L21 7 L22 18 Z" fill="#d9a43a"/><path d="M12 4 L16 12 L21 7 L22 18 L12 18 Z" fill="#b8862a"/><rect x="2" y="18" width="20" height="3" rx="1" fill="#b8862a"/><circle cx="12" cy="13" r="1.6" fill="#a8353a"/>',
    home: '<path d="M2.5 11.5 L12 3 L21.5 11.5" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"/><path d="M5 10.5 V21 H10 V15.5 H14 V21 H19 V10.5 L12 4.5 Z" fill="currentColor"/>',
    stall: '<rect x="4" y="9" width="2" height="8" fill="#6e4126"/><rect x="18" y="9" width="2" height="8" fill="#6e4126"/><path d="M8.5 15.4 L8.5 13.2 L14 11.2 L15.5 12.8 L15.5 15.4 Z" fill="#d9a43a"/><rect x="2.5" y="15" width="19" height="6.5" rx="1.6" fill="#8a5a32"/><rect x="2.5" y="15" width="19" height="2" rx="1" fill="#a86c3c"/><path d="M1.6 3.4 H22.4 V8.4 H1.6 Z" fill="#ffffff"/><path d="M1.6 3.4 H5.8 V8.4 H1.6 Z M9.9 3.4 H14.1 V8.4 H9.9 Z M18.2 3.4 H22.4 V8.4 H18.2 Z" fill="#a8353a"/><path d="M1.6 8.4 A2.08 2.08 0 0 0 5.8 8.4 Z M9.9 8.4 A2.08 2.08 0 0 0 14.1 8.4 Z M18.2 8.4 A2.08 2.08 0 0 0 22.4 8.4 Z" fill="#a8353a"/><path d="M5.8 8.4 A2.08 2.08 0 0 0 9.9 8.4 Z M14.1 8.4 A2.08 2.08 0 0 0 18.2 8.4 Z" fill="#ffffff"/><path d="M1.6 8.4 V3.4 H22.4 V8.4 A2.08 2.08 0 0 1 18.2 8.4 A2.08 2.08 0 0 1 14.1 8.4 A2.08 2.08 0 0 1 9.9 8.4 A2.08 2.08 0 0 1 5.8 8.4 A2.08 2.08 0 0 1 1.6 8.4 Z" fill="none" stroke="#6e4126" stroke-width="1.1" stroke-linejoin="round"/>',
    lock: '<path d="M7 11 L7 7 C7 2 17 2 17 7 L17 11" fill="none" stroke="#857e72" stroke-width="3"/><rect x="4" y="10" width="16" height="12" rx="3" fill="#d9a43a"/><rect x="11" y="14" width="2.4" height="5" rx="1" fill="#2b1d14"/>',
    up: '<path d="M12 4 L20 13 L15 13 L15 20 L9 20 L9 13 L4 13 Z" fill="currentColor"/>',
    down: '<path d="M12 20 L20 11 L15 11 L15 4 L9 4 L9 11 L4 11 Z" fill="currentColor"/>',
    // the daily's streak: three of Pip's paw prints, climbing
    paws: [[5.5,18.5],[12,12],[18.5,5.5]].map(([x,y]) => `<ellipse cx="${x}" cy="${y+1.1}" rx="2.3" ry="1.9" fill="currentColor"/>` + [[-2.3,-1.2],[-0.8,-2.6],[0.8,-2.6],[2.3,-1.2]].map(([dx,dy]) => `<circle cx="${x+dx}" cy="${y+dy}" r="0.85" fill="currentColor"/>`).join('')).join(''),
    tick: '<path d="M3.5 12.5 L9.5 18.5 L20.5 6" fill="none" stroke="currentColor" stroke-width="3.6" stroke-linecap="round" stroke-linejoin="round"/>',
    // the help buttons: a light bulb (Hint), a ticked circle (Check) and a broom (Sweep)
    bulb: '<path d="M12 2 a7 7 0 0 1 4 12.7 V17 H8 V14.7 A7 7 0 0 1 12 2 Z" fill="#f0d07a"/><path d="M12 2 a7 7 0 0 1 4 12.7 V17 H12 Z" fill="#d9a43a"/><rect x="8.5" y="18" width="7" height="2.4" rx="1" fill="#857e72"/><rect x="9.5" y="21" width="5" height="2" rx="1" fill="#857e72"/>',
    checked: '<circle cx="12" cy="12" r="10" fill="#7a9a4e"/><path d="M6.5 12.5 L10.5 16.5 L17.5 8" fill="none" stroke="#fffaf0" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"/>',
    broom: '<path d="M19 2 L12.5 11" stroke="#8a5432" stroke-width="2.6" stroke-linecap="round"/><path d="M10 10 L15 13.5 L11 22 C8 21 4.5 18.5 3 16 Z" fill="#d9a43a"/><path d="M6.2 17.6 L11.8 13.5 M8.3 19.7 L13 14.2" stroke="#b8862a" stroke-width="1.4"/>',
    castle: '<path d="M2 22 L2 9 L5 9 L5 11 L7 11 L7 9 L10 9 L10 4 L12 2 L14 4 L14 9 L17 9 L17 11 L19 11 L19 9 L22 9 L22 22 Z" fill="currentColor"/><path d="M9.5 22 L9.5 17 C9.5 14 14.5 14 14.5 17 L14.5 22 Z" fill="#b8862a"/>',
  };
  const icon = (k, px) => `<svg class="icon" viewBox="0 0 24 24" width="${px}" height="${px}" aria-hidden="true">${ICONS[k] || ICONS._}</svg>`;
  $('replayLabel').innerHTML = `${icon('rewind', 20)} Instant replay`; $('replayBtn').innerHTML = `${icon('rewind', 18)} Instant replay`;
  // Room blocks on a floor's map take these colours in turn (face, lower lip).
  const PLAN_COLORS = [['#b5622a','#954d1f'],['#2f4f8f','#233b6c'],['#a8353a','#842629'],['#3f6b3a','#2f5530'],['#5e3460','#4a2850'],['#8a5432','#6e4126']];
  // A map box: one block per room of the area, joined by corridors in order.
  function areaMap(a) {
    const rs = roomsOf(a), outside = AREAS[a].kind === 'outside';
    const firstMissing = rs.find(r => !roomReached(r));
    let corridors = '', blocks = '';
    rs.forEach((r, k) => {
      const rm = room(r), [x,y,w,h] = rm.plan;
      if (k) { const [px,py,pw,ph] = room(rs[k-1]).plan;
        // L-shaped corridor: across from the last room, then up or down into this one
        const ax=px+pw/2, ay=py+ph/2, bx=x+w/2, by=y+h/2;
        corridors += `<polyline points="${ax},${ay} ${bx},${ay} ${bx},${by}" />`; }
      const pos = `left:${x}%;top:${y}%;width:${w}%;height:${h}%`;
      if (roomReached(r)) {
        const n = rm.end - rm.start, s = solvedIn(r), done = roomCleared(r), here = r === mouseRoom;
        const fresh = !seenRooms.includes(r) ? ' reveal' : '';
        const lift = fresh ? '<span class="fog lift"></span>' : '';  // the fog clears off a room you just reached
        const boss = rm.end === areaEnd(a) ? `<span class="crown">${icon('crown',18)}</span>` : '';
        const [rc, rcd] = PLAN_COLORS[(k + a * 2) % PLAN_COLORS.length];
        blocks += `<button class="plan-room${outside?' place':''}${done?' done':''}${here?' here':''}${fresh}" data-r="${r}" style="${pos};--rc:${outside ? '#3f6b3a' : rc};--rcd:${outside ? '#2f5530' : rcd}">
          <span class="pr-head"><span class="pr-ic">${icon(rm.name,26)}</span><b>${rm.name}</b></span><small>${done ? '✓ ' : ''}${s}/${n}</small>${boss}
          ${here ? `<span class="pr-mouse">${art('mouse',20)}</span>` : ''}${lift}</button>`;
      } else if (r === firstMissing) {
        blocks += `<div class="plan-room next fogged${w < 20 ? ' narrow' : ''}" style="${pos}"><span class="fog"></span><span class="fog-q">${roomExists(r) ? '?' : `<small>coming${w < 20 ? ' ' : '<br>'}soon</small>`}</span></div>`;
      } else {
        blocks += `<div class="plan-room far fogged" style="${pos}"><span class="fog"></span></div>`;
      }
    });
    const up = AREAS[a+1] && roomsOf(a+1).length ? a+1 : null, down = a > 0 ? a-1 : null;
    const stairs = `${down!==null ? `<button class="stairs down" data-a="${down}">${outside ? '' : `${icon('down',16)} ${a===1 ? 'Outside' : AREAS[down].name}`}</button>` : ''}
      ${up!==null ? `<button class="stairs up${areaReached(up)?'':' locked'}" data-a="${up}" ${areaReached(up)?'':'disabled'}>${areaReached(up) ? `${icon('up',16)} ${outside ? 'Into the castle' : AREAS[up].name}` : `${icon('lock',16)} ${outside ? 'Into the castle' : 'Upstairs'}`}</button>` : ''}`;
    return `<div class="plan ${outside ? 'outside' : 'floor'}${AREAS[a].kind === 'cellars' ? ' cellars' : ''}">
      ${outside ? '<span class="castle-wall"></span><span class="moat"></span>' : ''}
      <svg viewBox="0 0 100 100" preserveAspectRatio="none" class="corridors">${corridors}</svg>
      ${blocks}</div><div class="stairs-row">${stairs}</div>`;
  }

  // The whole castle, side on, as a cutaway drawing: the Outside in front, the floors stacked inside
  // the keep, the cellars below. Floors you have reached show a little scene; the rest are boarded up.
  // Each floor is a button laid over the drawing (class band-floor, data-a) so taps open its map.
  const CASTLE_FLOOR_LOOK = {   // wall, wall top, floor boards, and a few pieces of furniture
    1: ['#4a3a36','#3a2c28','#5a4038','cellars'], 2: ['#7a3a3a','#652e2e','#8a5a32','library'],
    3: ['#3a4a7a','#2f3d66','#8a5a32','armory'],  4: ['#3f6b3a','#2f5530','#8a5a32','hall'],
    5: ['#5e3460','#4a2850','#8a5a32','hall'],    6: ['#842629','#6a1e20','#8a5a32','hall'], 7: ['#5a4a25','#4a3c1e','#8a5a32','hall'],
  };
  function castleMap() {
    const W = 390, X0 = 58, X1 = 332, FH = 86, LH = 62, GAP = 6;
    const two = (x,y,w,h,c,c2,r=4) => `<rect x="${x}" y="${y}" width="${w}" height="${h}" rx="${r}" fill="${c}"/><rect x="${x+w*0.62}" y="${y}" width="${w*0.38}" height="${h}" rx="${r}" fill="${c2}"/>`;
    const win = (x,y) => `<rect x="${x}" y="${y}" width="20" height="30" rx="10" fill="#2a3a5a"/><rect x="${x+9}" y="${y}" width="2" height="30" fill="#857e72"/>`;
    const barrel = (x,y) => two(x,y,20,26,'#b5622a','#954d1f',8)+`<rect x="${x}" y="${y+8}" width="20" height="3" fill="#954d1f"/><rect x="${x}" y="${y+16}" width="20" height="3" fill="#954d1f"/>`;
    const table = (x,y,w) => two(x,y,w,10,'#8a5432','#6e4126',4)+`<rect x="${x+4}" y="${y+10}" width="5" height="14" fill="#6e4126"/><rect x="${x+w-9}" y="${y+10}" width="5" height="14" fill="#6e4126"/>`;
    const shelf = (x,y) => two(x,y,36,46,'#8a5432','#6e4126',4)+['#a8353a','#2f4f8f','#7a9a4a','#d9a43a','#a8353a'].map((c,i)=>`<rect x="${x+4+i*6}" y="${y+6}" width="5" height="14" fill="${c}"/>`).join('')+['#7a9a4a','#d9a43a','#2f4f8f','#a8353a','#f1e3c2'].map((c,i)=>`<rect x="${x+4+i*6}" y="${y+26}" width="5" height="14" fill="${c}"/>`).join('');
    const torch = (x,y) => `<rect x="${x}" y="${y+10}" width="4" height="10" fill="#6e4126"/><path d="M${x+2} ${y} C${x-3} ${y+6} ${x-1} ${y+11} ${x+2} ${y+11} C${x+5} ${y+11} ${x+7} ${y+6} ${x+2} ${y} Z" fill="#d9a43a"/>`;
    const furniture = (kind, y) => kind === 'cellars' ? barrel(80,y+46)+barrel(102,y+46)+barrel(91,y+22)+two(250,y+40,44,32,'#a39c8f','#857e72',8)+`<path d="M262 ${y+72} L262 ${y+52} C262 ${y+44} 282 ${y+44} 282 ${y+52} L282 ${y+72} Z" fill="#2a1a14"/>`+torch(190,y+30)+torch(316,y+30)
      : kind === 'library' ? shelf(74,y+26)+shelf(114,y+26)+table(170,y+50,70)+`<circle cx="190" cy="${y+46}" r="5" fill="#d9a43a"/><circle cx="214" cy="${y+46}" r="5" fill="#a8353a"/>`+win(262,y+30)+win(296,y+30)
      : kind === 'armory' ? `<circle cx="110" cy="${y+48}" r="18" fill="#a8353a"/><circle cx="110" cy="${y+48}" r="10" fill="#d9a43a"/><path d="M110 ${y+30} L110 ${y+66} M92 ${y+48} L128 ${y+48}" stroke="#233b6c" stroke-width="3"/>`+table(160,y+54,40)+table(214,y+54,40)+win(280,y+28)
      : table(120,y+52,60)+table(210,y+52,60)+win(80,y+26)+win(290,y+26);
    const keep = [7,6,5,4,3,2].filter(a => roomsOf(a).length);
    let y = 150; const bands = [];
    keep.forEach(a => { const h = areaReached(a) ? FH : LH; bands.push({ a, y, h }); y += h + GAP; });
    bands.push({ a: 1, y, h: FH }); y += FH;
    const moatY = y, H = moatY + 30 + 150;
    const pct = (v, of) => (v / of * 100).toFixed(3) + '%';
    const stonewall = (x, y0, w, h) => {
      let o = `<rect x="${x}" y="${y0}" width="${w}" height="${h}" fill="#a39c8f"/>`;
      for (let r = 0; r < Math.floor(h / 16); r++) { const off = r % 2 ? 0 : 14;
        for (let cx = x - off; cx < x + w; cx += 28) { const xx = Math.max(cx, x), ww = Math.min(cx + 26, x + w) - xx; if (ww > 2) o += `<rect x="${xx}" y="${y0 + r*16 + 2}" width="${ww}" height="12" rx="3" fill="${(r + Math.floor(cx/28)) % 3 ? '#978f83' : '#857e72'}" opacity=".55"/>`; } }
      return o; };
    let svg = '', btns = '';
    // night sky, moon and side towers
    svg += `<rect x="0" y="0" width="${W}" height="${moatY}" fill="#1e2a44"/><circle cx="300" cy="62" r="22" fill="#f1e3c2"/><circle cx="310" cy="55" r="20" fill="#1e2a44"/>`;
    svg += [[140,40],[200,96],[30,150],[360,170],[110,110]].map(([sx,sy]) => `<path d="M${sx} ${sy-6} L${sx+1.6} ${sy-1.6} L${sx+6} ${sy} L${sx+1.6} ${sy+1.6} L${sx} ${sy+6} L${sx-1.6} ${sy+1.6} L${sx-6} ${sy} L${sx-1.6} ${sy-1.6} Z" fill="#d9a43a"/>`).join('');
    for (const tx of [18, 332]) svg += stonewall(tx, 180, 40, moatY - 180) + `<path d="M${tx-8} 182 L${tx+20} 120 L${tx+48} 182 Z" fill="#a8353a"/><path d="M${tx+20} 120 L${tx+48} 182 L${tx+32} 182 Z" fill="#842629"/><path d="M${tx+20} 120 L${tx+20} 98 L${tx+38} 104 L${tx+20} 110" fill="#d9a43a"/>`
      + [230, 330, 430, 530].filter(wy => wy < moatY - 40).map(wy => win(tx + 10, wy)).join('');
    svg += stonewall(50, 136, 290, moatY - 136) + Array.from({length: 9}, (_, k) => `<rect x="${50 + k*36}" y="120" width="22" height="20" rx="3" fill="#a39c8f"/>`).join('');
    // the tower top: a padlock until it's reached, then a lit window and a button to its map (Matt: in developer mode
    // it couldn't be picked)
    const topA = 8, topReached = roomsOf(topA).length > 0 && areaReached(topA);
    svg += stonewall(160, 40, 70, 96) + `<path d="M150 44 L195 -6 L240 44 Z" fill="#a8353a"/><path d="M195 -6 L240 44 L216 44 Z" fill="#842629"/>` + (topReached ? `<rect x="183" y="62" width="24" height="36" rx="12" fill="#f2c25b"/><rect x="194" y="62" width="2" height="36" fill="#857e72"/>`
      : `<rect x="183" y="62" width="24" height="36" rx="12" fill="#3a3340"/><g transform="translate(184 70)"><path d="M6 10 L6 6 C6 0 16 0 16 6 L16 10" fill="none" stroke="#857e72" stroke-width="3"/><rect x="2" y="9" width="18" height="13" rx="4" fill="#d9a43a"/></g>`);
    // the floors
    const prevReachedOf = a => a === 1 || areaReached(a === 2 ? 1 : a - 1);
    for (const { a, y: fy, h } of bands) {
      const A = AREAS[a], rs = roomsOf(a), reached = areaReached(a), done = areaCleared(a), here = mouseRoom !== null && room(mouseRoom).area === a;
      const box = `left:${pct(X0, W)};top:${pct(fy, H)};width:${pct(X1 - X0, W)};height:${pct(h, H)}`;
      if (!reached) {
        svg += `<clipPath id="lk${a}"><rect x="${X0}" y="${fy}" width="${X1-X0}" height="${h}"/></clipPath><g clip-path="url(#lk${a})"><rect x="${X0}" y="${fy}" width="${X1-X0}" height="${h}" fill="#2e2830"/>`
          + [[-5, 0.3], [4, 0.72]].map(([ang, py]) => `<g transform="rotate(${ang} ${(X0+X1)/2} ${fy + h*py})"><rect x="${X0-6}" y="${fy + h*py - 9}" width="${X1-X0+12}" height="18" rx="4" fill="#8a5432"/><rect x="${X0-6}" y="${fy + h*py + 2}" width="${X1-X0+12}" height="7" rx="3" fill="#6e4126"/></g>`).join('')
          + `</g><g transform="translate(${(X0+X1)/2 - 13} ${fy + h/2 - 15})"><path d="M7 13 L7 8 C7 1 19 1 19 8 L19 13" fill="none" stroke="#a39c8f" stroke-width="4"/><rect x="1" y="12" width="24" height="18" rx="5" fill="#d9a43a"/><rect x="11" y="17" width="4" height="7" rx="2" fill="#2b1d14"/></g>`;
        const soon = !roomExists(rs[0]);
        btns += `<div class="band-floor locked" style="${box}"><span class="cb-tag">${soon ? 'Coming soon' : (prevReachedOf(a) ? 'Next floor' : '')}</span></div>`;
        continue;
      }
      const [wall, wall2, boards, kind] = CASTLE_FLOOR_LOOK[a] || CASTLE_FLOOR_LOOK[7];
      svg += `<rect x="${X0}" y="${fy}" width="${X1-X0}" height="${h}" fill="${wall}"/><rect x="${X0}" y="${fy+h-14}" width="${X1-X0}" height="14" fill="${boards}"/><rect x="${X0}" y="${fy}" width="${X1-X0}" height="8" fill="${wall2}"/>` + furniture(kind, fy);
      const fresh = !seenAreas.includes(a) ? ' reveal' : '';
      btns += `<button class="band-floor${done ? ' done' : ''}${here ? ' here' : ''}${fresh}" data-a="${a}" style="${box}">
        <span class="cb-label">${A.name} <small>${done ? '✓' : `${areaSolved(a)}/${areaSize(a)}`}</small></span>
        ${here ? `<span class="pr-mouse">${art('mouse', 34)}</span>` : ''}${fresh ? '<span class="fog lift"></span>' : ''}</button>`;
    }
    // moat, drawbridge and the Outside
    svg += `<rect x="0" y="${moatY}" width="${W}" height="30" fill="#2f4f8f"/><path d="M0 ${moatY+8} ${Array.from({length: 10}, () => 'q20 -6 40 0').join(' ')}" stroke="#4a6aa8" stroke-width="3" fill="none"/>`
      + `<path d="M166 ${moatY} L166 ${moatY-44} C166 ${moatY-62} 224 ${moatY-62} 224 ${moatY-44} L224 ${moatY} Z" fill="#2a1a14"/><rect x="164" y="${moatY-4}" width="62" height="40" fill="#8a5432"/>`
      + Array.from({length: 7}, (_, k) => `<rect x="${164 + k*10}" y="${moatY-4}" width="2" height="40" fill="#6e4126"/>`).join('')
      + `<rect x="0" y="${moatY+30}" width="${W}" height="150" fill="#7a9a4a"/><path d="M195 ${moatY+36} C180 ${moatY+74} 220 ${moatY+104} 190 ${H} L230 ${H} C250 ${moatY+114} 214 ${moatY+74} 225 ${moatY+36} Z" fill="#f1e3c2"/>`
      + [[40,74,22],[90,124,16],[330,84,24],[290,144,14],[360,154,12]].map(([tx,dy,r]) => `<circle cx="${tx}" cy="${moatY+dy}" r="${r}" fill="#3f6b3a"/><circle cx="${tx+r*.35}" cy="${moatY+dy+r*.25}" r="${r*.6}" fill="#2f5530"/><rect x="${tx-3}" y="${moatY+dy+r-4}" width="6" height="12" fill="#6e4126"/>`).join('');
    { const a = 0, done = areaCleared(0), here = mouseRoom !== null && room(mouseRoom).area === 0, fresh = !seenAreas.includes(0) ? ' reveal' : '';
      btns += `<button class="band-floor outside${done ? ' done' : ''}${here ? ' here' : ''}${fresh}" data-a="0" style="left:0;top:${pct(moatY + 30, H)};width:100%;height:${pct(150, H)}">
        <span class="cb-label">Outside <small>${done ? '✓' : `${areaSolved(0)}/${areaSize(0)}`}</small></span>${here ? `<span class="pr-mouse">${art('mouse', 34)}</span>` : ''}</button>`; }
    if (topReached) { const done = areaCleared(topA), here = mouseRoom !== null && room(mouseRoom).area === topA, fresh = !seenAreas.includes(topA) ? ' reveal' : '';
      btns += `<button class="band-floor top-tower${done ? ' done' : ''}${here ? ' here' : ''}${fresh}" data-a="${topA}" style="left:${pct(150, W)};top:0;width:${pct(90, W)};height:${pct(136, H)}">
        <span class="cb-label">${AREAS[topA].name} <small>${done ? '✓' : `${areaSolved(topA)}/${areaSize(topA)}`}</small></span>${here ? `<span class="pr-mouse">${art('mouse', 34)}</span>` : ''}</button>`; }
    return `<div class="castle-view castle-cut"><svg viewBox="0 0 ${W} ${H}" width="100%" style="display:block">${svg}</svg>${btns}</div>`;
  }

  // ---------- Drawn rooms ----------
  // Each room is a flat drawing (the approved mockups): the back wall with the door out at the top,
  // then the floor, with the road winding up from the bottom. The drawings (the back wall of every
  // room and every piece of furniture) are in room-art.json; how each room is laid out is here.
  // Coordinates: the room is 390 units wide; the back wall fills y 0-214; the road's shape depends on
  // the room. Furniture goes wherever it fits clear of the road.
  let ROOM_ART = null;
  fetch('room-art.json').then(r => r.ok ? r.json() : null).then(a => { ROOM_ART = a; if ($('picker').classList.contains('show')) renderDots(); }).catch(() => {});
  const RW = 390, WALL = 214;
  const ROOM_SCENES = {
    'Meadow':      { ground:'grass', shape:'waves', wave:200, path:'dirt',    props:['blanket','tree_apple','pond','skep','hay','tree','fence','mushrooms','bush_cream','signpost'], deco:['flowers_pink','flowers_cream','rock','tuft','tuft','tuft','flowers_pink'], fly:['butterfly_pink','butterfly_cream'] },
    'Orchard':     { ground:'grass', shape:'zigzag',   path:'ruts',    props:['tree_apple','apple_crate','cart_apples','pear_tree','well','ladder','pear_crate','tree_apple','tree'], deco:['rock','flowers_cream','tuft','tuft','apple_crate'], fly:['butterfly_cream'] },
    'Stables':     { ground:'yard',  shape:'hairpins', path:'planks',  props:['stall','bale','trough','cart_hay','sack','pitchfork','stall','sack_gold','bale'], deco:['chicken','hen','bucket','chicken'] },
    'Moat bridge': { ground:'water', shape:'islands',  path:'bridge',  props:['rowboat','island_reeds','island_bush'], deco:['lily','lily_plain','frog','fish','lily','fish'] },
    'Gate':        { ground:'field', shape:'bigC',     path:'cobbles', props:['tent_red','campfire','tent_blue','shields','barrel','pear_crate','pine','cart_hay','signpost','pine'], deco:['rock','tuft','tuft','barrel'] },
    'Storeroom':   { ground:'stone',  side:'#857e72', shape:'switchback', path:'rug',    props:['crate','cheese_stack','chest','sack','crate_big','barrel_s','sack_gold','crate'], deco:['rope','barrel_s','sack','crate'] },
    'Wine cellar': { ground:'slate',  side:'#6a3a2c', shape:'sweep',      path:'sand',   props:['wine_rug','tun','rack','grape_crate','tun','rack','barrel_s'], deco:['grapes','barrel_s','barrel_s','grapes'] },
    'Dungeon':     { ground:'dark',   side:'#4a4652', shape:'corridor',   path:'cobble', props:['cell_lion','cell_bear','chest','bench','cell_lion','cell_bear'], deco:['rubble','ball_chain','bucket','barrel_s','crate_s','rubble'], moss:1, sconces:1 },
    'Library':     { ground:'library', side:'#4a2e1c', shape:'stairs', path:'navy', decoEvery:220, props:['bookshelf0','armchair_navy','reading_table','bookshelf1','globe','armchair_red','bookshelf2','bookshelf3'], deco:['books','books3','books'] },
    'Study':       { ground:'greyparquet', side:'#7d5030', shape:'question', path:'green', decoEvery:220, props:['study_desk','drawers','globe','telescope','scrolls','armchair_green','chair','study_desk'], deco:['books','books3','chair'] },
    'Great hall':  { ground:'hall', side:'#857e72', shape:'straight', path:'royal', columns:[['bench_v', 36, 330], ['feast_table', 62, 330], ['feast_table', 270, 330], ['bench_v', 336, 330]], top:[['armor', 4, 230], ['armor', 346, 230]], props:['dog_bed','barrel_h','barrel_h'], maxProps:3, deco:[] },
    'Ballroom':    { ground:'marble', side:'#c4b6b2', shape:'wiggle', path:'gold', columns:[['pillar', 14, 250], ['pillar', 332, 250]], props:['piano','harp','punch_table','vase_pink','vase_coral','vase_cream'], deco:['vase_pink','vase_cream'] },
    'Gallery':     { ground:'honeyparquet', side:'#7d5030', shape:'chamfer', path:'green', props:['bust','ropes','urn','easel','bench','bust','ropes','urn','easel'], deco:['urn','bust'] },
    'Chapel':      { ground:'chapel', side:'#a39c8f', shape:'cross', path:'purple', decoEvery:160, props:['pew','pew','pew_s','pew','pew','pew_s','font','lectern','candle_stand','vase_pink','vase_cream'], deco:['candle_stand','vase_cream'] },
    'Secret passage': { ground:'cave', side:'#2a2630', shape:'jagged', path:'lantern', props:['chest','brazier','glowshrooms','barrel_p','brazier','glowshrooms'], deco:['rubble','puddle','key','rock','glowshrooms','rubble'] },
    'Map room':    { ground:'map', side:'#7d5030', shape:'loops', path:'route', avoidCrossings:1, decoEvery:170, props:['ship_model','treasure_chest','globe','ship_model','scrolls'], deco:['compass_rose','serpent','x_mark','serpent'] },
    'Armory':      { ground:'armory', side:'#857e72', shape:'hairpins', cols:[[330, 196, 60], [60, 196, 330]], r:0, path:'track', props:['weapon_rack','armor','target','arrow_barrel','shields','anvil','weapon_rack','armor','target'], deco:['barrel_h','arrow_barrel'] },
    'Guard room':  { ground:'boards', side:'#857e72', shape:'crenel', path:'slabs', props:['bunk_bed','card_table','halberds','drum','bunk_bed','halberds','card_table'], deco:['boots','mug','helmet_s','guard_stool'], sconces:1 },
    'Toy room':    { ground:'playmat', side:'#c58a55', shape:'tracks', path:'rails', decoEvery:170, props:['rocking_horse','dollhouse','blocks_cat','toy_train','jack_box','toy_castle','blocks_dog','xylophone','toy_chest','toy_boat','pull_duck'], deco:['blocks_mouse','ball','blocks_lion','toy_soldier','blocks_bear','marbles','blocks_play'] },
    'Hall of mirrors': { ground:'mirrorfloor', side:'#244650', shape:'diagonal', path:'silver', decoEvery:260, props:['triple_mirror','chaise','stand_mirror','gold_clock','palm','vanity','wide_mirror','candelabra','ottoman','ottoman_navy'], deco:['sparkle','sparkle_s'] },
    'Bathhouse':   { ground:'bathtiles', side:'#9cc6ca', shape:'snake', path:'duckboard', props:['pool','bath_tub','towel_rack','fern','pool_s','bench_bath','bath_tub','fern'], deco:['duck','soap','bubbles','bucket_brush'] },
    'Trophy room': { ground:'redparquet', side:'#2f5530', shape:'chevron', path:'teal', maxProps:7, props:['podium','trophy_cabinet','statue','cup_plinth','crest_stand','pennants','display_case','trophy_cabinet'], deco:[] },
    'Treasury':    { ground:'vault', side:'#26403a', shape:'greekkey', path:'ivory', propsEvery:120, decoEvery:150, props:['hoard','lion_statue','armor_gold','chest_open','gem_dome','vault_shelves','scales','crown_cushion','gold_stack','strongbox','jewel_case','sacks_pile','coin_heap'], deco:['coin_pile','small_chest','coin_spill'] },
    'Music room':  { ground:'plumcarpet', side:'#4a2e4c', shape:'melody', path:'keys', propsEvery:120, decoEvery:170, props:['quartet','harpsichord','double_bass','conductor_podium','gong','timpani','tuba','bass_drum','accordion_stool','music_stand'], deco:['violin_case','instrument_case','metronome_table','tambourine'] },
    'Sewing room': { ground:'gingham', side:'#c9a08f', shape:'stitch', path:'tape', decoEvery:130, props:['spinning_wheel','sewing_table','dress_form','yarn_basket','loom','bolt_stand','ironing_board','dress_form'], deco:['spools_s','pincushion','buttons','scissors_s','yarn_s'] },
    'Guest bedrooms': { ground:'bluecarpet', side:'#3f4a5a', shape:'bays', path:'runner', decoEvery:140, props:['four_poster','wardrobe','washstand','quilt_bed','nightstand','trunks','dressing_screen','four_poster','quilt_bed'], deco:['slippers','pillow_s','candle_s','hatbox'] },
    'Clock tower': { ground:'beams', side:'#4a4440', shape:'pendulum', path:'catwalk', decoEvery:130, props:['big_gear','pendulum_case','gear_train','workbench','hourglass','weights_stand','cog_crate','big_gear'], deco:['cog_s','oilcan','cog_s2'] },
    'Royal chambers': { ground:'damask', side:'#5c3646', shape:'swags', path:'velvet', propsEvery:120, decoEvery:260, props:['royal_bed','fireplace','cradle','royal_armchair','orange_tree','dresser','writing_desk','pet_bed','royal_bed','orange_tree'], deco:['footstool_s','tea_stand','floor_vase'] },
    'Wardrobe':    { ground:'basketweave', side:'#4a3a52', shape:'hangers', path:'satin', propsEvery:120, decoEvery:560, props:['robe_rail','gown_stand','open_closet','hat_boxes','cobbler_bench','hat_stand','travel_trunk','shoe_shelf','cheval_mirror','robe_rail','gown_stand'], deco:['folded_s'] },
    'Sitting room': { ground:'sagetiles', side:'#3f5a52', shape:'knight', path:'sagerunner', propsEvery:120, decoEvery:420, props:['sofa','tea_table','chess_table','rocking_chair','fish_tank','games_table','curio_cabinet','sofa','fish_tank'], deco:['fern_stand','lamp_table'] },
    'Tower stairs': { ground:'towerstone', side:'#454049', shape:'stairwell', path:'staircarpet', propsEvery:120, props:['hoist','portrait_mouse','banner_stand','landing_bench','portrait_lion','statue_niche','portrait_elephant','lantern_post','ivy_pot'], deco:[] },
    'Throne room': { ground:'goldmarble', side:'#5e2f35', shape:'processional', path:'throne', columns:[['throne_pillar', 14, 230], ['throne_pillar', 332, 230]], propsEvery:150, maxProps:7, props:['lion_plinth','gold_candelabra','court_bench','regalia_case','trumpet_stand','palm_tub','gift_chest'], deco:[] },
    'Battlements': { ground:'wallwalk', side:'#85827c', parapet:1, shape:'turrets', path:'planks', propsEvery:130, maxProps:8, props:['cannon','catapult','sentry_box','signal_fire','quiver_rack','lookout_scope','cannonballs','flag_pole'], deco:[] },
    'Aviary':      { ground:'clovergrass', side:'#4a5a48', shape:'flight', path:'gravel', propsEvery:130, maxProps:7, props:['tall_birdcage','parrot_perch','bird_bath','nest_post','feeder_table','bird_tree','hook_cage'], deco:[], fly:['bird_fly_blue','bird_fly_red'], flyClear:[40,48] },
    'Watchtower':  { ground:'sandflags', side:'#8f7a55', shape:'slalom', pillar:'watch_pillar', path:'ropeedge', propsEvery:130, maxProps:7, props:['map_table','spyglass_rack','signal_horn','beacon_lamp','log_desk','weathervane','watch_bench'], deco:[] },
    'Belfry':      { ground:'loftboards', side:'#1e140e', shape:'bellswing', path:'bellrope', propsEvery:130, maxProps:7, props:['old_bell','bell_frame','loft_ladder','rope_coil','bat_post','handbell_table','clapper_crate'], deco:[] },
    'Tower top':   { ground:'nightroof', side:'#2a2f48', shape:'constellation', pillar:'lantern_post', path:'moonstone', propsEvery:120, maxProps:6, props:['telescope','star_globe','stargaze_rug','star_easel','rain_barrel','star_desk'], deco:[] },
    'Crown vault': { ground:'jewelcheck', side:'#3a2c20', shape:'queue', path:'velvet', posts:60, propsEvery:130, maxProps:7, props:['crown_plinth','orb_sceptre','sword_case','tiara_cabinet','ring_tray','ermine_robe','crowned_bust'], deco:[] },
    'Kitchens':    { ground:'terracotta', side:'#857e72', shape:'waves', wave:130, path:'cream', props:['kitchen_table','barrel_k','cat_bed','tub','crate_cabbage','logs','keg','crate_carrot','sack','kitchen_table'], deco:['stool','sack_gold','flour_spill','bucket','barrel_k'], sconces:1 },
  };
  const DEFAULT_ROOM = { ground:'stone', side:'#857e72', shape:'waves', path:'sand', props:[], deco:[] };
  // A plain stone back wall with a door, for a room that has no drawing of its own.
  const plainWall = () => `<rect x="0" y="0" width="${RW}" height="${WALL}" fill="#a39c8f"/>` + Array.from({ length: 9 }, (_, r) => Array.from({ length: 9 }, (_, k) => `<rect x="${(r % 2) * 22 + k * 44 - 20}" y="${8 + r * 23}" width="40" height="18" rx="3" fill="#978f83" opacity=".55"/>`).join('')).join('')
    + `<rect x="150" y="104" width="90" height="110" fill="#857e72"/><path d="M164 214 L164 150 C164 118 226 118 226 150 L226 214 Z" fill="#8a5432"/><path d="M195 122 C214 124 226 136 226 150 L226 214 L195 214 Z" fill="#6e4126"/>`
    + `<rect x="152" y="208" width="86" height="9" rx="3" fill="#a39c8f"/><rect x="152" y="214" width="86" height="5" rx="2" fill="#857e72"/>`;
  // The road's shape for a vertical span V (top of the road at yt, bottom at yt+V).
  // Returns control points and how to join them: 'curve' (smooth) or 'poly' (straight legs, corners rounded by r).
  const ROAD_SHAPES = {
    waves(V, yt, H, sc) { const m = Math.max(1, Math.round(V / (sc.wave || 150))), pts = [[120, H + 30], [96, yt + V]];
      for (let k = 1; k <= m; k++) pts.push([k % 2 ? 300 : 84, yt + V - V * k / m]);
      return { kind:'curve', pts: [...pts, [196, WALL + 22], [195, WALL - 18]] }; },
    zigzag(V, yt, H) { const R = 116, S = 40, legs = Math.max(1, Math.round((V - S) / (R + S))), r = (V - S) / legs - S;
      const pts = [[96, H + 30], [96, yt + V]]; let y = yt + V, x = 96;
      for (let k = 0; k < legs; k++) { x = x === 96 ? 312 : 96; y -= r; pts.push([x, y]); y -= S; pts.push([x, y]); }
      return { kind:'poly', r: 8, pts: [...pts, [x, WALL + 46], [196, WALL + 46], [196, WALL - 18]] }; },
    hairpins(V, yt, H, sc) { const cols = sc.cols || [[64, 160, 256], [326, 230, 134]], tiers = Math.max(1, Math.round(V / 380)), T = V / tiers - 60, pts = [[cols[0][0], H + 30]]; let y = yt + V;
      for (let k = 0; k < tiers; k++) { const c = cols[k % 2];
        pts.push([c[0], y], [c[0], y - T], [c[1], y - T], [c[1], y - T * 0.35], [c[2], y - T * 0.35], [c[2], y - T - 60]);
        y -= T + 60; }
      const x = pts[pts.length - 1][0];
      return { kind:'poly', r: sc.r ?? 34, pts: [...pts, [x, WALL + 46], [196, WALL + 46], [196, WALL - 18]] }; },
    islands(V, yt, H) { const U = 100, D = 84, n = Math.max(1, Math.round(V / (U + D))), u = V / n - D, pts = [[110, H + 30], [110, yt + V]]; let y = yt + V, x = 110;
      for (let k = 0; k < n; k++) { y -= u; pts.push([x, y]); x = x === 110 ? 290 : 110; y -= D; pts.push([x, y]); }
      return { kind:'poly', r: 0, pts: [...pts, [x, WALL + 40], [196, WALL + 40], [196, WALL - 18]] }; },
    bigC(V, yt, H) { const rows = Math.max(2, Math.round(V / 170)), pts = [[330, H + 30]];
      for (let k = 0; k <= rows; k++) { const y = yt + V - V * k / rows; pts.push(...(k % 2 ? [[60, y], [330, y]] : [[330, y], [60, y]])); }
      pts[pts.length - 1] = [196, yt];
      return { kind:'poly', r: 56, pts: [...pts, [196, WALL - 18]] }; },
    // across the room and back, in rows, with round turns at the walls
    switchback(V, yt, H) { const rows = Math.max(2, Math.round(V / 130)), gap = V / rows, pts = [[320, H + 30], [306, yt + V]];
      for (let k = 0; k < rows; k++) { const y = yt + V - gap * k, left = k % 2 === 0;
        pts.push(...(left ? [[196, y - gap * 0.12], [96, y - gap * 0.22], [56, y - gap * 0.5], [96, y - gap * 0.78]] : [[196, y - gap * 0.12], [296, y - gap * 0.22], [334, y - gap * 0.5], [296, y - gap * 0.78]])); }
      return { kind:'curve', pts: [...pts, [196, yt - 8], [196, WALL + 22], [195, WALL - 18]] }; },
    // one long sweep up the left side and across the top, leaving the middle of the room open
    sweep(V, yt, H) { const pts = [[120, H + 30], [86, yt + V]], m = Math.max(2, Math.round(V / 220));
      for (let k = 1; k < m; k++) pts.push([k % 2 ? 50 : 116, yt + V - (V - 120) * k / m]);
      return { kind:'curve', pts: [...pts, [72, yt + 110], [130, yt + 50], [222, yt + 24], [300, yt - 10], [250, WALL + 30], [198, WALL + 12], [195, WALL - 18]] }; },
    // a corridor with square turns; the space between its legs holds the cells
    corridor(V, yt, H) { const rows = Math.max(1, Math.round(V / 180)), gap = V / rows, yb = yt + V, pts = [[300, H + 30], [300, yb], [74, yb]]; let side = 74;
      for (let k = 1; k <= rows; k++) { const y = yb - gap * k; pts.push([side, y]); if (k < rows) { side = side === 74 ? 316 : 74; pts.push([side, y]); } }
      return { kind:'poly', r: 0, pts: [...pts, [196, yt], [196, WALL - 18]] }; },
    // square steps climbing one way, then the other
    stairs(V, yt, H) { const SX = 90, flights = [], pts = [[60, H + 30]]; let x = 60, y = yt + V, dir = 1;
      const steps = Math.max(3, Math.round(V / 104)), SY = V / steps;
      pts.push([x, y]);
      for (let k = 0; k < steps; k++) { y -= SY; pts.push([x, y]); if (k < steps - 1) { if ((dir > 0 && x >= 330) || (dir < 0 && x <= 60)) dir = -dir; x += SX * dir; pts.push([x, y]); } }
      return { kind:'poly', r: 8, pts: [...pts, [196, y], [196, WALL - 18]] }; },
    // up one side, a loop over the top and down the far side, then a hook back up: a question mark, repeated
    question(V, yt, H) { const U = 540, units = Math.max(1, Math.round(V / U)), u = V / units, pts = [[210, H + 30]]; let y0 = yt + V;
      for (let k = 0; k < units; k++) { const f = u / U;
        pts.push(...[[210,0],[280,60],[336,150],[336,260],[280,350],[190,380],[100,360],[60,290],[52,380],[84,460],[150,504]].map(([x, dy]) => [x, y0 - dy * f]));
        y0 -= u; }
      return { kind:'curve', pts: [...pts, [196, WALL + 30], [195, WALL - 18]] }; },
    // one straight carpet up the middle
    straight(V, yt, H) { return { kind:'poly', r: 0, pts: [[195, H + 30], [195, WALL - 18]] }; },
    // a tight wiggle up the middle
    wiggle(V, yt, H) { const m = Math.max(2, Math.round(V / 92)), pts = [[195, H + 30], [195, yt + V]];
      for (let k = 1; k <= m; k++) pts.push([k % 2 ? 251 : 139, yt + V - V * k / m]);
      return { kind:'curve', pts: [...pts, [195, WALL + 22], [195, WALL - 18]] }; },
    // a serpentine whose corners are cut off at 45 degrees
    chamfer(V, yt, H) { const rows = Math.max(1, Math.round(V / 166)), gap = V / rows, C = 32, yb = yt + V, pts = [[300, H + 30], [300, yb + C], [300 - C, yb]];
      let side = 64, from = 300 - C;
      for (let k = 0; k < rows; k++) { const y = yb - gap * k, inward = side === 64 ? 1 : -1;
        pts.push([side + C * inward, y], [side, y - C], [side, y - gap + C]);
        if (k < rows - 1) { pts.push([side + C * inward, y - gap]); side = side === 64 ? 326 : 64; }
        else pts.push([side + C * inward, y - gap]); }
      return { kind:'poly', r: 0, pts: [...pts, [196, yt], [196, WALL - 18]] }; },
    // up one aisle, across, up the other aisle; then up the middle to the altar door
    cross(V, yt, H) { const legs = Math.max(2, Math.round(V / 250)), gap = V / legs, pts = [[300, H + 30]]; let x = 300, y = yt + V;
      pts.push([x, y]);
      for (let k = 0; k < legs; k++) { y -= gap; pts.push([x, y]); if (k < legs - 1) { x = x === 300 ? 90 : 300; pts.push([x, y]); } }
      return { kind:'poly', r: 0, pts: [...pts, [196, y], [196, WALL - 18]] }; },
    // a rough tunnel: short straight legs at odd angles
    jagged(V, yt, H, sc, rnd) { const pts = [[110, H + 30], [120, yt + V]]; let y = yt + V, left = false;
      while (y > yt + 60) { y -= 70 + rnd() * 60; left = !left; pts.push([left ? 56 + rnd() * 90 : 250 + rnd() * 84, Math.max(yt, y)]); }
      return { kind:'poly', r: 0, pts: [...pts, [196, yt - 6], [196, WALL - 18]] }; },
    // a treasure route that meanders with a loop-de-loop now and then
    loops(V, yt, H) { const U = 680, units = Math.max(1, Math.round(V / U)), u = V / units, pts = [[330, H + 30]]; let y0 = yt + V;
      for (let k = 0; k < units; k++) { const f = u / U;
        pts.push(...[[330,0],[330,80],[296,160],[220,214],[130,270],[108,360],[160,424],[250,424],[300,360],[290,270],[236,212],[150,172],[76,210],[52,310],[60,440],[100,530],[160,590],[250,630]].map(([x, dy]) => [x, y0 - dy * f]));
        y0 -= u; }
      return { kind:'curve', pts: [...pts, [196, WALL + 30], [195, WALL - 18]] }; },
    // the guards' patrol: across the room and back, each leg with square battlement teeth
    crenel(V, yt, H) { const rows = Math.max(2, Math.round(V / 220)), gap = V / rows, T = 62, pts = [[330, H + 30], [330, yt + V]]; let x = 330;
      for (let k = 0; k < rows; k++) { const y = yt + V - gap * k, xs = x === 330 ? [244, 146, 60] : [146, 244, 330];
        pts.push([xs[0], y], [xs[0], y - T], [xs[1], y - T], [xs[1], y], [xs[2], y]);
        x = xs[2]; pts.push([x, y - gap + T * 0.4]); }
      return { kind:'poly', r: 6, pts: [...pts, [x, yt - 6], [196, yt - 6], [196, WALL - 18]] }; },
    // a toy train track: long straights up each side, joined by wide sweeping bends
    tracks(V, yt, H) { const legs = Math.max(2, Math.round(V / 230)), u = V / legs, pts = [[70, H + 30], [70, yt + V]]; let x = 70, y = yt + V;
      for (let k = 0; k < legs; k++) { const o = x === 70 ? 320 : 70; pts.push([x, y - u * 0.3], [(x + o) / 2, y - u * 0.62], [o, y - u * 0.9]); y -= u; x = o; pts.push([x, y]); }
      return { kind:'curve', pts: [...pts, [(x + 196) / 2, yt - 14], [196, WALL + 22], [195, WALL - 18]] }; },
    // straight beams bouncing from wall to wall, like light between mirrors
    diagonal(V, yt, H) { const n = Math.max(2, Math.round(V / 170)), d = V / n, pts = [[90, H + 30], [90, yt + V]]; let x = 90;
      for (let k = 0; k < n; k++) { x = x === 90 ? 310 : 90; pts.push([x, yt + V - d * (k + 1)]); }
      return { kind:'poly', r: 4, pts: [...pts, [196, yt - 30], [196, WALL - 18]] }; },
    // a boardwalk snaking between the pools, with wide round turns
    snake(V, yt, H) { const rows = Math.max(1, Math.round(V / 150)), gap = V / rows, yb = yt + V, pts = [[300, H + 30], [300, yb], [72, yb]]; let side = 72;
      for (let k = 1; k <= rows; k++) { const y = yb - gap * k; pts.push([side, y]); if (k < rows) { side = side === 72 ? 318 : 72; pts.push([side, y]); } }
      return { kind:'poly', r: 46, pts: [...pts, [196, yt - 10], [196, WALL - 18]] }; },
    // stacked chevrons, like the stripes on a medal ribbon
    chevron(V, yt, H) { const U = 240, n = Math.max(2, Math.round(V / U)), u = V / n, pts = [[60, H + 30], [60, yt + V]]; let y = yt + V, left = true;
      for (let k = 0; k < n; k++) { const x0 = left ? 60 : 330, x1 = left ? 330 : 60;
        pts.push([195, y - u * 0.75], [x1, y - u * 0.25], [x1, y - u]); y -= u; left = !left; }
      return { kind:'poly', r: 34, pts: [...pts, [pts[pts.length - 1][0], yt - 10], [196, yt - 10], [196, WALL - 18]] }; },
    // a key pattern, like the border on a treasure chest: across, up, a step back in, up again
    greekkey(V, yt, H) { const rows = Math.max(2, Math.round(V / 210)), gap = V / rows, pts = [[60, H + 30], [60, yt + V]]; let x = 60, y = yt + V;
      for (let k = 0; k < rows; k++) { const o = x < RW / 2 ? 330 : 60, inX = o === 330 ? 206 : 184;
        pts.push([o, y], [o, y - gap * 0.5], [inX, y - gap * 0.5], [inX, y - gap]); y -= gap; x = inX; }
      return { kind:'poly', r: 6, pts: [...pts, [196, y], [196, WALL - 18]] }; },
    // a tune: each line runs across the room bobbing up and down like notes on a stave
    melody(V, yt, H) { const rows = Math.max(2, Math.round(V / 270)), gap = V / rows, bob = [22, -28, 10, -34], pts = [[70, H + 30], [70, yt + V]]; let x = 70, y = yt + V;
      for (let k = 0; k < rows; k++) { const o = x === 70 ? 320 : 70;
        for (let j = 1; j <= 4; j++) pts.push([x + (o - x) * j / 5, y + bob[(j + k) % 4]]);
        pts.push([o, y - 40], [o, y - gap + 40]); y -= gap; x = o; }
      return { kind:'curve', pts: [...pts, [(x + 196) / 2, yt - 10], [196, WALL + 22], [195, WALL - 18]] }; },
    // zigzag stitching up one side of the room, straight across, and zigzag up the other side
    stitch(V, yt, H) { const legs = Math.max(1, Math.round(V / 280)), u = V / legs, pts = [[70, H + 30], [70, yt + V]]; let x = 70, y = yt + V;
      for (let k = 0; k < legs; k++) { const o = x === 70 ? 320 : 70, inward = o === 320 ? -1 : 1, n = Math.max(3, Math.round(u / 46));
        pts.push([o, y]);
        for (let j = 1; j <= n; j++) pts.push([o + (j % 2 ? inward * 30 : 0), y - u * j / n]);
        y -= u; x = o; }
      return { kind:'poly', r: 4, pts: [...pts, [196, y], [196, WALL - 18]] }; },
    // a corridor up the middle with a little bay out to a bedroom door on one side, then the other
    bays(V, yt, H) { const n = Math.max(2, Math.round(V / 170)), d = V / n, pts = [[195, H + 30], [195, yt + V]]; let y = yt + V;
      for (let k = 0; k < n; k++) { const side = k % 2 ? 326 : 64, y1 = y - d * 0.3;
        pts.push([195, y1], [side, y1], [side, y1 - 72], [195, y1 - 72]); y -= d; }
      return { kind:'poly', r: 14, pts: [...pts, [195, WALL - 18]] }; },
    // swings from side to side, each dipping in the middle like a pendulum, climbing at the ends
    pendulum(V, yt, H) { const n = Math.max(2, Math.round(V / 160)), d = V / n, pts = [[80, H + 30], [80, yt + V]]; let x = 80, y = yt + V;
      for (let k = 0; k < n; k++) { const o = x === 80 ? 310 : 80, dir = o > x ? 1 : -1;
        pts.push([x + dir * 50, y + 30], [(x + o) / 2, y + 46], [o - dir * 50, y + 30], [o, y], [o, y - d * 0.5]); y -= d; x = o; }
      return { kind:'curve', pts: [...pts, [x, y], [(x + 196) / 2, y - 24], [196, WALL + 22], [195, WALL - 18]] }; },
    // across the room in drooping swags, like the valance over a royal bed, then up the side
    swags(V, yt, H) { const rows = Math.max(2, Math.round(V / 210)), gap = V / rows, pts = [[70, H + 30], [70, yt + V]]; let x = 70, y = yt + V;
      for (let k = 0; k < rows; k++) { const o = x === 70 ? 320 : 70;
        for (let j = 0; j < 3; j++) { const xa = x + (o - x) * j / 3, xb = x + (o - x) * (j + 1) / 3;
          for (const t of [0.2, 0.4, 0.6, 0.8]) pts.push([xa + (xb - xa) * t, y + 34 * Math.sin(Math.PI * t)]);
          pts.push([xb, y]); }
        pts.push([o, y - gap * 0.5]); y -= gap; x = o; pts.push([x, y + 10]); }
      return { kind:'poly', r: 6, pts: [...pts, [x, yt - 10], [196, yt - 10], [196, WALL - 18]] }; },
    // coat hangers on a rail: along the bar, up the shoulder to the hook, round the hook, and up the other shoulder
    hangers(V, yt, H) { const n = Math.max(2, Math.round(V / 240)), u = V / n, pts = [[330, H + 30], [330, yt + V]]; let y = yt + V;
      for (let k = 0; k < n; k++) { const ny = y - u * 0.62, cy = ny - 22;
        pts.push([60, y], [195, ny]);
        for (const a of [180, 135, 90, 45, 0]) pts.push([212 + 17 * Math.cos(a * Math.PI / 180), cy - 17 * Math.sin(a * Math.PI / 180)]);
        pts.push([330, y - u + 20], [330, y - u]); y -= u; }
      return { kind:'poly', r: 8, pts: [...pts, [196, y], [196, WALL - 18]] }; },
    // a processional carpet: wide sweeps side to side between two rows of pillars, then straight up the middle to the thrones
    processional(V, yt, H) { const m = Math.max(2, Math.round((V - 120) / 190)), pts = [[195, H + 30], [195, yt + V]];
      for (let k = 1; k <= m; k++) pts.push([k % 2 ? 300 : 90, yt + V - (V - 120) * (k - 0.5) / m]);
      return { kind:'curve', pts: [...pts, [195, yt + 100], [195, yt + 20], [195, WALL + 22], [195, WALL - 18]] }; },
    // the wall-walk: up one side of the wall, across, up the other side, swinging round a round turret platform at each corner
    turrets(V, yt, H) { const rows = Math.max(2, Math.round(V / 200)), gap = V / rows, yb = yt + V, pts = [[300, H + 30], [300, yb]], landings = []; let side = 300;
      for (let k = 1; k <= rows; k++) { const y = yb - gap * k; pts.push([side, y]); landings.push([side, y]); if (k < rows) { side = side === 300 ? 90 : 300; pts.push([side, y]); landings.push([side, y]); } }
      return { kind:'poly', r: 34, pts: [...pts, [196, yt], [196, WALL - 18]], landings, round: 1 }; },
    // a bird's flight: long gliding swoops from side to side up the room (it never crosses itself)
    flight(V, yt, H) { const U = 520, units = Math.max(1, Math.round(V / U)), u = V / units, pts = [[195, H + 30]]; let y0 = yt + V;
      const unit = [[195,0],[290,70],[322,150],[270,230],[150,300],[78,370],[85,450],[195,520]];
      for (let k = 0; k < units; k++) { const f = u / U, flip = k % 2;
        pts.push(...unit.slice(k ? 1 : 0).map(([x, dy]) => [flip ? 390 - x : x, y0 - dy * f])); y0 -= u; }
      return { kind:'curve', pts: [...pts, [196, WALL + 30], [195, WALL - 18]] }; },
    // the lookout room: winding round sandstone pillars down the middle of the room, one side then the other
    slalom(V, yt, H) { const n = Math.max(2, Math.round(V / 230)), d = V / n, A = 118, yb = yt + V, pts = [[195, H + 30], [195, yb + 20]], pillars = [];
      for (let k = 0; k < n; k++) { const s = k % 2 ? 1 : -1;
        for (let j = 1; j <= 8; j++) pts.push([195 + s * A * Math.sin(Math.PI * j / 8), yb - d * k - d * j / 8]);
        pillars.push([195, yb - d * (k + 0.5)]); }
      return { kind:'curve', pts: [...pts, [195, WALL + 30], [195, WALL - 18]], pillars }; },
    // the bell rope: across the room in big arches, like a rope swung high, then up the side
    bellswing(V, yt, H) { const rows = Math.max(2, Math.round(V / 200)), gap = V / rows, pts = [[70, H + 30], [70, yt + V]]; let x = 70, y = yt + V;
      for (let k = 0; k < rows; k++) { const o = x === 70 ? 320 : 70; if (k) pts.push([x, y]);
        for (let j = 1; j < 8; j++) { const t = j / 8; pts.push([x + (o - x) * t, y - 62 * Math.sin(Math.PI * t)]); }
        pts.push([o, y], [o, y - gap * 0.5]); y -= gap; x = o; }
      pts.push([x, y]); for (let j = 1; j < 4; j++) { const t = j / 4; pts.push([x + (196 - x) * t, y - 40 * Math.sin(Math.PI / 2 * t)]); }   // the last half arch swings up to the door
      return { kind:'curve', pts: [...pts, [196, y - 40], [196, WALL + 22], [195, WALL - 18]] }; },
    // the starry roof: straight from star to star like a constellation, a lantern on the outside of every third turn (so they swap sides)
    constellation(V, yt, H) { const XS = [96, 296, 150, 318, 74, 250, 112, 304, 82, 236], n = Math.max(3, Math.round(V / 130)), d = V / n, yb = yt + V, pts = [[195, H + 30], [195, yb]], pillars = [];
      for (let k = 1; k < n; k++) { const x = XS[(k - 1) % XS.length]; pts.push([x, yb - d * k]); if (k % 3 === 1) pillars.push([x < 195 ? Math.max(36, x - 50) : Math.min(354, x + 50), yb - d * k - 4]); }
      return { kind:'poly', r: 16, pts: [...pts, [195, yt], [195, WALL - 18]], pillars }; },
    // the crown jewels' queue: back and forth between velvet ropes, stepping round the middle of each row
    queue(V, yt, H) { const rows = Math.max(2, Math.round(V / 210)), gap = V / rows, pts = [[320, H + 30], [320, yt + V]]; let x = 320, y = yt + V;
      for (let k = 0; k < rows; k++) { const o = x === 320 ? 70 : 320, dir = o > x ? 1 : -1, up = k % 2 ? -1 : 1, b = 48;
        pts.push([195 - dir * 50, y], [195 - dir * 50, y - up * b], [195 + dir * 50, y - up * b], [195 + dir * 50, y], [o, y]); y -= gap; pts.push([o, y]); x = o; }
      return { kind:'poly', r: 22, pts: [...pts, [196, y], [196, WALL - 18]] }; },
    // knight's moves, like the knight on the chess table: two across and one up, then two up and one across, twice
    knight(V, yt, H) { const n = Math.max(1, Math.round(V / 560)), u = V / (5 * n), pts = [[64, H + 30], [64, yt + V]]; let y = yt + V;
      for (let k = 0; k < n; k++) { pts.push([326, y]); y -= u; pts.push([326, y], [195, y]); y -= 2 * u; pts.push([195, y], [64, y]); y -= 2 * u; pts.push([64, y]); }
      return { kind:'poly', r: 10, pts: [...pts, [196, y], [196, WALL - 18]] }; },
    // flights of stairs up the walls of a square tower, with a stone landing at each turn
    stairwell(V, yt, H) { const rows = Math.max(2, Math.round(V / 190)), gap = V / rows, yb = yt + V, pts = [[326, H + 30], [326, yb]], landings = []; let side = 326;
      for (let k = 1; k <= rows; k++) { const y = yb - gap * k; pts.push([side, y]); landings.push([side, y]); if (k < rows) { side = side === 326 ? 64 : 326; pts.push([side, y]); landings.push([side, y]); } }
      return { kind:'poly', r: 0, pts: [...pts, [196, yt], [196, WALL - 18]], landings }; },
  };
  // A path (SVG d) and a fine list of points along it, for curve or poly roads.
  function roadGeometry(g) {
    const P = g.pts.filter((p, i, a) => !i || Math.hypot(p[0] - a[i-1][0], p[1] - a[i-1][1]) > 0.5), dense = []; g.pts = P;
    let d = `M ${P[0][0]} ${P[0][1]}`;
    if (g.kind === 'curve') {
      for (let i = 0; i < P.length - 1; i++) { const a = P[i-1] || P[i], b = P[i], c = P[i+1], e = P[i+2] || c;
        const c1 = [b[0] + (c[0]-a[0])/6, b[1] + (c[1]-a[1])/6], c2 = [c[0] - (e[0]-b[0])/6, c[1] - (e[1]-b[1])/6];
        d += ` C ${c1[0].toFixed(1)} ${c1[1].toFixed(1)}, ${c2[0].toFixed(1)} ${c2[1].toFixed(1)}, ${c[0]} ${c[1].toFixed(1)}`;
        for (let s = 0; s < 24; s++) { const t = s / 24, m = 1 - t; dense.push([m*m*m*b[0] + 3*m*m*t*c1[0] + 3*m*t*t*c2[0] + t*t*t*c[0], m*m*m*b[1] + 3*m*m*t*c1[1] + 3*m*t*t*c2[1] + t*t*t*c[1]]); } }
    } else {
      const r = g.r || 0;
      for (let i = 1; i < P.length; i++) {
        const a = P[i-1], b = P[i], c = P[i+1];
        if (!c || !r) { d += ` L ${b[0]} ${b[1].toFixed(1)}`; for (let s = 0; s < 30; s++) { const t = s / 30; dense.push([a[0] + (b[0]-a[0])*t, a[1] + (b[1]-a[1])*t]); } continue; }
        const l1 = Math.hypot(b[0]-a[0], b[1]-a[1]), l2 = Math.hypot(c[0]-b[0], c[1]-b[1]), rr = Math.min(r, l1/2, l2/2);
        const p1 = [b[0] - (b[0]-a[0])/l1*rr, b[1] - (b[1]-a[1])/l1*rr], p2 = [b[0] + (c[0]-b[0])/l2*rr, b[1] + (c[1]-b[1])/l2*rr];
        d += ` L ${p1[0].toFixed(1)} ${p1[1].toFixed(1)} Q ${b[0]} ${b[1].toFixed(1)} ${p2[0].toFixed(1)} ${p2[1].toFixed(1)}`;
        const prev = dense.length ? dense[dense.length-1] : a;
        for (let s = 0; s < 30; s++) { const t = s / 30; dense.push([a[0] + (p1[0]-a[0])*t, a[1] + (p1[1]-a[1])*t]); }
        for (let s = 0; s < 12; s++) { const t = s / 12, m = 1 - t; dense.push([m*m*p1[0] + 2*m*t*b[0] + t*t*p2[0], m*m*p1[1] + 2*m*t*b[1] + t*t*p2[1]]); }
        P[i] = p2.slice(); P[i].orig = b;
      }
    }
    dense.push(P[P.length-1].slice());
    const L = [0]; for (let i = 1; i < dense.length; i++) L.push(L[i-1] + Math.hypot(dense[i][0]-dense[i-1][0], dense[i][1]-dense[i-1][1]));
    return { d, dense, L };
  }
  // The road's look: drawn over the floor, under the back wall (so it ends at the door's step).
  const ROAD_LOOKS = {
    dirt: d => `<path d="${d}" fill="none" stroke="#b39260" stroke-width="44" stroke-linecap="round" stroke-linejoin="round" transform="translate(0 3)"/><path d="${d}" fill="none" stroke="#cfae78" stroke-width="40" stroke-linecap="round" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#dcc08e" stroke-width="14" stroke-linecap="round" stroke-linejoin="round"/>`,
    ruts: d => `<path d="${d}" fill="none" stroke="#5f7d38" stroke-width="46" stroke-linejoin="round" stroke-linecap="round" transform="translate(0 3)"/><path d="${d}" fill="none" stroke="#a4bf6e" stroke-width="42" stroke-linejoin="round" stroke-linecap="round"/><path d="${d}" fill="none" stroke="#cfae78" stroke-width="30" stroke-linejoin="round" stroke-linecap="round"/><path d="${d}" fill="none" stroke="#a4bf6e" stroke-width="12" stroke-linejoin="round" stroke-linecap="round"/>`,
    planks: d => `<path d="${d}" fill="none" stroke="#2a140a" stroke-opacity=".2" stroke-width="46" stroke-linejoin="round" transform="translate(0 6)"/><path d="${d}" fill="none" stroke="#7d5030" stroke-width="46" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#c58a55" stroke-width="40" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#a06a3e" stroke-width="40" stroke-dasharray="2.5 11" stroke-linejoin="round"/>`,
    bridge: d => ROAD_LOOKS.planks(d),
    rug: d => `<path d="${d}" fill="none" stroke="#2a140a" stroke-opacity=".18" stroke-width="46" stroke-linejoin="round" transform="translate(0 4)"/><path d="${d}" fill="none" stroke="#6e1f22" stroke-width="44" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#d9a43a" stroke-width="36" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#a8353a" stroke-width="30" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#c4554a" stroke-width="6" stroke-dasharray="8 10" stroke-linejoin="round"/>`,
    sand: d => `<path d="${d}" fill="none" stroke="#7d6a48" stroke-width="44" stroke-linejoin="round" stroke-linecap="round" transform="translate(0 3)"/><path d="${d}" fill="none" stroke="#dcc28c" stroke-width="40" stroke-linejoin="round" stroke-linecap="round"/><path d="${d}" fill="none" stroke="#b89e68" stroke-width="40" stroke-dasharray="2.5 30" stroke-linejoin="round"/>`,
    cobble: d => `<path d="${d}" fill="none" stroke="#1a1620" stroke-opacity=".5" stroke-width="46" stroke-linejoin="round" transform="translate(0 4)"/><path d="${d}" fill="none" stroke="#55515e" stroke-width="44" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#b9b6c2" stroke-width="38" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#9a97a4" stroke-width="38" stroke-dasharray="2 13" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#9a97a4" stroke-width="2" stroke-linejoin="round"/>`,
    navy: d => carpetLook(d, '#16264a', '#2f4f8f', '#d9a43a', '#233b6c'),
    green: d => carpetLook(d, '#1f3a28', '#3f6b3a', '#d9a43a', '#2f5530'),
    purple: d => carpetLook(d, '#3a1e3c', '#7a4a7a', '#d9a43a', '#5e3460'),
    royal: d => carpetLook(d, '#5a1a1c', '#a8353a', '#d9a43a', '#c4554a', 'butt'),
    gold: d => `<path d="${d}" fill="none" stroke="#5a3a24" stroke-opacity=".3" stroke-width="44" stroke-linecap="round" transform="translate(0 4)"/><path d="${d}" fill="none" stroke="#b8862a" stroke-width="42" stroke-linecap="round"/><path d="${d}" fill="none" stroke="#d9a43a" stroke-width="36" stroke-linecap="round"/><path d="${d}" fill="none" stroke="#f0d07a" stroke-width="10" stroke-linecap="round" transform="translate(-5 -4)" opacity=".8"/><path d="${d}" fill="none" stroke="#b8862a" stroke-width="36" stroke-dasharray="1.6 22"/>`,
    lantern: d => `<path d="${d}" fill="none" stroke="#d9a43a" stroke-opacity=".10" stroke-width="80" stroke-linejoin="round" stroke-linecap="round"/><path d="${d}" fill="none" stroke="#1a1620" stroke-width="46" stroke-linejoin="round" stroke-linecap="round" transform="translate(0 4)"/><path d="${d}" fill="none" stroke="#8f7a56" stroke-width="44" stroke-linejoin="round" stroke-linecap="round"/><path d="${d}" fill="none" stroke="#cdb487" stroke-width="38" stroke-linejoin="round" stroke-linecap="round"/><path d="${d}" fill="none" stroke="#dcc49a" stroke-width="12" stroke-linejoin="round" stroke-linecap="round" transform="translate(-4 -3)"/>`,
    route: d => `<path d="${d}" fill="none" stroke="#2a140a" stroke-opacity=".18" stroke-width="44" stroke-linecap="round" stroke-linejoin="round" transform="translate(0 4)"/><path d="${d}" fill="none" stroke="#c9a77a" stroke-width="42" stroke-linecap="round" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#f1e3c2" stroke-width="36" stroke-linecap="round" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#a8353a" stroke-width="4" stroke-dasharray="8 7" stroke-linecap="round"/>`,
    track: d => `<path d="${d}" fill="none" stroke="#5a4a32" stroke-opacity=".5" stroke-width="46" stroke-linejoin="round" transform="translate(0 4)"/><path d="${d}" fill="none" stroke="#b39a68" stroke-width="44" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#e3cf9e" stroke-width="38" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#d2bc88" stroke-width="18" stroke-dasharray="5 14" stroke-linejoin="round"/>`,
    cream: d => `<path d="${d}" fill="none" stroke="#c9a77a" stroke-width="44" stroke-linecap="round" stroke-linejoin="round" transform="translate(0 3)"/><path d="${d}" fill="none" stroke="#f1e3c2" stroke-width="40" stroke-linecap="round" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#f6ecd4" stroke-width="14" stroke-linecap="round" stroke-linejoin="round"/>`,
    cobbles: d => `<path d="${d}" fill="none" stroke="#5a5664" stroke-width="46" stroke-linecap="round" stroke-linejoin="round" transform="translate(0 3)"/><path d="${d}" fill="none" stroke="#a39c8f" stroke-width="42" stroke-linecap="round" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#bdb6a9" stroke-width="34" stroke-dasharray="11 4" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#a39c8f" stroke-width="2" stroke-linejoin="round"/>`,
    slabs: d => `<path d="${d}" fill="none" stroke="#2a2630" stroke-opacity=".4" stroke-width="46" stroke-linejoin="round" transform="translate(0 4)"/><path d="${d}" fill="none" stroke="#6e685f" stroke-width="44" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#b9b2a6" stroke-width="38" stroke-linejoin="round" stroke-dasharray="34 5"/><path d="${d}" fill="none" stroke="#cfc8bb" stroke-width="20" stroke-linejoin="round" stroke-dasharray="34 5" opacity=".5"/>`,
    rails: d => `<path d="${d}" fill="none" stroke="#2a140a" stroke-opacity=".18" stroke-width="44" stroke-linejoin="round" stroke-linecap="round" transform="translate(0 3)"/><path d="${d}" fill="none" stroke="#d6c4a0" stroke-width="42" stroke-linejoin="round" stroke-linecap="round"/><path d="${d}" fill="none" stroke="#8a5432" stroke-width="40" stroke-dasharray="7 9"/><path d="${d}" fill="none" stroke="#9a97a4" stroke-width="30" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#c4c1cc" stroke-width="28" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#d6c4a0" stroke-width="22" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#8a5432" stroke-width="22" stroke-dasharray="7 9"/>`,
    silver: d => `<path d="${d}" fill="none" stroke="#173a42" stroke-opacity=".3" stroke-width="46" stroke-linejoin="round" transform="translate(0 4)"/><path d="${d}" fill="none" stroke="#8fa9b4" stroke-width="44" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#dbe8ec" stroke-width="38" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#fff" stroke-width="10" stroke-linejoin="round" stroke-dasharray="2 22" stroke-linecap="round" opacity=".9"/><path d="${d}" fill="none" stroke="#d9a43a" stroke-width="40" stroke-linejoin="round" stroke-dasharray="1.5 40" opacity=".0"/>`,
    duckboard: d => `<path d="${d}" fill="none" stroke="#2a140a" stroke-opacity=".2" stroke-width="46" stroke-linejoin="round" transform="translate(0 4)"/><path d="${d}" fill="none" stroke="#6e4126" stroke-width="44" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#c58a55" stroke-width="40" stroke-linejoin="round" stroke-dasharray="9 4"/>`,
    teal: d => carpetLook(d, '#123236', '#2f6f74', '#d9a43a', '#245a5e', 'butt'),
    ivory: d => carpetLook(d, '#1f3a33', '#efe3c4', '#d9a43a', '#d9a43a'),
    keys: d => `<path d="${d}" fill="none" stroke="#1a0c06" stroke-opacity=".3" stroke-width="46" stroke-linejoin="round" transform="translate(0 4)"/><path d="${d}" fill="none" stroke="#2b1d14" stroke-width="44" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#f6f1e6" stroke-width="38" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#b9b2a6" stroke-width="38" stroke-dasharray="1.4 11"/><path d="${d}" fill="none" stroke="#2b1d14" stroke-width="16" stroke-dasharray="6.4 18.4" stroke-dashoffset="3.2"/>`,
    tape: d => `<path d="${d}" fill="none" stroke="#5a3a24" stroke-opacity=".25" stroke-width="44" stroke-linejoin="round" transform="translate(0 4)"/><path d="${d}" fill="none" stroke="#b8862a" stroke-width="42" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#f0d07a" stroke-width="38" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#5a3a24" stroke-width="38" stroke-dasharray="1.2 7"/><path d="${d}" fill="none" stroke="#5a3a24" stroke-width="38" stroke-dasharray="2 39.2"/><path d="${d}" fill="none" stroke="#f0d07a" stroke-width="22" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#a8353a" stroke-width="2" stroke-dasharray="6 6" stroke-linejoin="round"/>`,
    runner: d => `<path d="${d}" fill="none" stroke="#1a0c06" stroke-opacity=".2" stroke-width="46" stroke-linejoin="round" transform="translate(0 4)"/><path d="${d}" fill="none" stroke="#233b6c" stroke-width="44" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#efe6d2" stroke-width="38" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#a8353a" stroke-width="28" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#efe6d2" stroke-width="22" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#2f4f8f" stroke-width="5" stroke-dasharray="10 8" stroke-linejoin="round"/>`,
    velvet: d => carpetLook(d, '#4a1020', '#8e2a40', '#d9a43a', '#b0405a') + `<path d="${d}" fill="none" stroke="#f0d07a" stroke-width="5" stroke-dasharray="0.1 24" stroke-linecap="round" stroke-linejoin="round"/>`,
    satin: d => carpetLook(d, '#3a2650', '#b9a0cf', '#d9a43a', '#7a5f98'),
    // the processional carpet: deep red with a double gold border and a row of gold studs down the middle
    throne: d => ['#1a0c06|46|.2|translate(0 4)', '#4a1020|44', '#d9a43a|38', '#a8353a|32', '#f0d07a|22', '#a8353a|18'].map(t => { const [c, w, o, tr] = t.split('|'); return `<path d="${d}" fill="none" stroke="${c}" stroke-width="${w}"${o ? ` stroke-opacity="${o}"` : ''}${tr ? ` transform="${tr}"` : ''} stroke-linejoin="round"/>`; }).join('') + `<path d="${d}" fill="none" stroke="#f0d07a" stroke-width="5" stroke-dasharray="0.1 22" stroke-linecap="round"/>`,
    gravel: d => `<path d="${d}" fill="none" stroke="#6f7d5a" stroke-opacity=".45" stroke-width="46" stroke-linecap="round" stroke-linejoin="round" transform="translate(0 3)"/><path d="${d}" fill="none" stroke="#d9d2bf" stroke-width="42" stroke-linecap="round" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#b9b09a" stroke-width="30" stroke-dasharray="1.5 7" stroke-linecap="round"/><path d="${d}" fill="none" stroke="#efe9da" stroke-width="14" stroke-dasharray="1 9" stroke-linecap="round"/>`,
    ropeedge: d => `<path d="${d}" fill="none" stroke="#2a140a" stroke-opacity=".18" stroke-width="50" stroke-linecap="round" stroke-linejoin="round" transform="translate(0 4)"/><path d="${d}" fill="none" stroke="#7a5428" stroke-width="52" stroke-linecap="round" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#e0b46a" stroke-width="52" stroke-dasharray="5 4" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#f6eedc" stroke-width="40" stroke-linecap="round" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#ddcfae" stroke-width="40" stroke-dasharray="2 34" stroke-linejoin="round"/>`,
    bellrope: d => `<path d="${d}" fill="none" stroke="#2a140a" stroke-opacity=".25" stroke-width="44" stroke-linecap="round" stroke-linejoin="round" transform="translate(0 5)"/><path d="${d}" fill="none" stroke="#9a7038" stroke-width="42" stroke-linecap="round" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#f3dcaa" stroke-width="36" stroke-linecap="round" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#d8b47a" stroke-width="36" stroke-dasharray="4 10" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#fff6e2" stroke-width="5" stroke-dasharray="8 6" stroke-linejoin="round" transform="translate(-5 -4)"/>`,
    velvet: d => `<path d="${d}" fill="none" stroke="#1a0e0a" stroke-opacity=".3" stroke-width="54" stroke-linejoin="round" transform="translate(0 4)"/><path d="${d}" fill="none" stroke="#a8304a" stroke-width="54" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#f0c860" stroke-width="46" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#c8445e" stroke-width="42" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#d9b25a" stroke-opacity=".5" stroke-width="30" stroke-dasharray="2 22" stroke-linejoin="round"/>`,
    moonstone: d => `<path d="${d}" fill="none" stroke="#0e1226" stroke-opacity=".4" stroke-width="52" stroke-linecap="round" stroke-linejoin="round" transform="translate(0 5)"/><path d="${d}" fill="none" stroke="#9ca2c4" stroke-width="50" stroke-linecap="round" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#eceef6" stroke-width="42" stroke-linecap="round" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#cdd1e4" stroke-width="42" stroke-dasharray="2 30" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#e0b84a" stroke-width="6" stroke-dasharray="0.1 28" stroke-linecap="round" stroke-linejoin="round"/>`,
    sagerunner: d => carpetLook(d, '#2f4a40', '#f6ecd4', '#8fae98', '#8fae98', 'butt'),
    // a red stair carpet with a brass rod across each step, over pale stone steps
    staircarpet: d => `<path d="${d}" fill="none" stroke="#1a1620" stroke-opacity=".35" stroke-width="48" transform="translate(0 5)"/><path d="${d}" fill="none" stroke="#5e5866" stroke-width="48"/><path d="${d}" fill="none" stroke="#b9b3be" stroke-width="44"/><path d="${d}" fill="none" stroke="#8a8392" stroke-width="44" stroke-dasharray="3 19"/><path d="${d}" fill="none" stroke="#6a1e2e" stroke-width="32"/><path d="${d}" fill="none" stroke="#b0405a" stroke-width="28"/><path d="${d}" fill="none" stroke="#d9a43a" stroke-width="36" stroke-dasharray="3 19"/>`,
    catwalk: d => `<path d="${d}" fill="none" stroke="#1a1620" stroke-opacity=".35" stroke-width="46" stroke-linejoin="round" transform="translate(0 5)"/><path d="${d}" fill="none" stroke="#45484f" stroke-width="44" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#8a8f97" stroke-width="36" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="#5f636b" stroke-width="36" stroke-dasharray="2.4 6"/><path d="${d}" fill="none" stroke="#b8903e" stroke-width="44" stroke-dasharray="3 57"/>`,
  };
  // A carpet: a dark edge, a gold border, the body, and a dashed line of stitching.
  const carpetLook = (d, edge, body, border, inner, cap = 'round') => `<path d="${d}" fill="none" stroke="#1a0c06" stroke-opacity=".2" stroke-width="46" stroke-linejoin="round" stroke-linecap="${cap}" transform="translate(0 4)"/><path d="${d}" fill="none" stroke="${edge}" stroke-width="44" stroke-linejoin="round" stroke-linecap="${cap}"/><path d="${d}" fill="none" stroke="${border}" stroke-width="36" stroke-linejoin="round" stroke-linecap="${cap}"/><path d="${d}" fill="none" stroke="${body}" stroke-width="30" stroke-linejoin="round" stroke-linecap="${cap}"/><path d="${d}" fill="none" stroke="${inner}" stroke-width="4" stroke-dasharray="3 9" stroke-linejoin="round"/>`;
  // The floor: a base colour with soft patches, plus anything the room's ground needs.
  function roomGround(kind, H, rnd) {
    const top = WALL, h = H - WALL;
    const patches = (c, op, n, rx0, rx1) => Array.from({ length: n }, () => { const rx = rx0 + rnd() * (rx1 - rx0);
      return `<ellipse cx="${(rnd() * RW).toFixed(0)}" cy="${(top + 20 + rnd() * (h - 30)).toFixed(0)}" rx="${rx.toFixed(0)}" ry="${(rx * 0.36).toFixed(0)}" fill="${c}" opacity="${op}"/>`; }).join('');
    const n = Math.round(h / 90);
    if (kind === 'grass') return `<rect x="0" y="${top}" width="${RW}" height="${h}" fill="#7a9a4a"/>` + patches('#86a654', .55, n, 40, 74);
    if (kind === 'field') return `<rect x="0" y="${top}" width="${RW}" height="${h}" fill="#8a9a52"/>` + patches('#9aa860', .5, n, 40, 74);
    if (kind === 'yard') return `<rect x="0" y="${top}" width="${RW}" height="${h}" fill="#c9a46a"/>` + patches('#d6b27a', .7, n + 2, 30, 60)
      + Array.from({ length: n }, () => { const x = rnd() * RW, y = top + 20 + rnd() * (h - 30); return `<path d="M${x.toFixed(0)} ${y.toFixed(0)} l9 -3 M${(x+4).toFixed(0)} ${(y+4).toFixed(0)} l10 1" stroke="#e6c47a" stroke-width="2" stroke-linecap="round"/>`; }).join('');
    if (kind === 'water') return `<rect x="0" y="${top}" width="${RW}" height="${h}" fill="#6f9bb3"/>` + patches('#5a879f', .6, n, 50, 70)
      + Array.from({ length: n + 3 }, () => { const x = rnd() * (RW - 20), y = top + 20 + rnd() * (h - 30); return `<path d="M${x.toFixed(0)} ${y.toFixed(0)} q8 -4 16 0" stroke="#a9cbe0" stroke-width="2.4" fill="none" stroke-linecap="round"/>`; }).join('');
    const FLAGS = { stone: ['#77736a', '#8e897d', '#918c80', '#8b8679'], slate: ['#3e434e', '#4f5562', '#525866', '#4c5260'],
      dark: ['#2e2a36', '#3e3a48', '#403c4a', '#3c3846'], terracotta: ['#a85e36', '#b2673d', '#ad633a', '#b2673d'],
      library: ['#3e4a46', '#4f5d58', '#52605b', '#4c5a55'], hall: ['#85786e', '#9c8f84', '#a39589', '#978a7f'],
      chapel: ['#ada6b5', '#c9c2d0', '#c4bdcb', '#cdc6d4'], armory: ['#767b83', '#8f949c', '#94999f', '#8a8f97'],
      towerstone: ['#5e5866', '#746d7c', '#787181', '#6f6878'], wallwalk: ['#8e8a84', '#a7a39b', '#aba79f', '#a39f97'],
      sandflags: ['#4f4438', '#655849', '#6a5d4d', '#605446'], nightroof: ['#1f2440', '#2e3452', '#323857', '#2b314e'] }[kind];
    const PARQUET = { greyparquet: ['#b3ada2', '#aaa499'], honeyparquet: ['#d1ad7c', '#c8a272'], redparquet: ['#a8613f', '#9a5536'] }[kind];
    if (kind === 'boards') { let g = `<rect x="0" y="${top}" width="${RW}" height="${h}" fill="#8f6240"/>`;
      for (let y = top, r = 0; y < top + h; y += 24, r++) { g += `<rect x="0" y="${y + 1}" width="${RW}" height="22" fill="${r % 2 ? '#a3714b' : '#9c6b46'}"/>`;
        for (let x = (rnd() * 120) | 0; x < RW; x += 110 + ((rnd() * 80) | 0)) g += `<rect x="${x}" y="${y + 1}" width="2" height="22" fill="#7d5434"/>`; }
      return g; }
    if (kind === 'playmat') { const C = ['#f1e3c2', '#f0cfc4', '#cddcea', '#dde8c2', '#f3e1a6']; let g = `<rect x="0" y="${top}" width="${RW}" height="${h}" fill="#e8dcc0"/>`;
      for (let y = top, r = 0; y < top + h; y += 56, r++) for (let c = 0; c < 7; c++) g += `<rect x="${c * 56 - 3}" y="${y + 2}" width="52" height="52" rx="8" fill="${C[(r * 2 + c) % 5]}"/>`;
      return g; }
    if (kind === 'mirrorfloor') { let g = `<rect x="0" y="${top}" width="${RW}" height="${h}" fill="#cfe0e3"/>`;
      for (let y = top - 30, r = 0; y < top + h; y += 30, r++) for (let x = (r % 2) * 30 - 30; x < RW + 30; x += 60) g += `<path d="M${x} ${y + 30} l30 -30 l30 30 l-30 30 Z" fill="#b2ccd2"/>`;
      return g; }
    if (kind === 'bathtiles') { let g = `<rect x="0" y="${top}" width="${RW}" height="${h}" fill="#e3eff0"/>`;
      for (let y = top, r = 0; y < top + h; y += 26, r++) for (let x = 0, c = 0; x < RW; x += 26, c++) g += `<rect x="${x + 1}" y="${y + 1}" width="24" height="24" rx="3" fill="${(r + c) % 2 ? '#cfe4e6' : '#d9ebec'}"/>`;
      return g; }
    if (PARQUET) { let g = `<rect x="0" y="${top}" width="${RW}" height="${h}" fill="${PARQUET[0]}"/>`;
      for (let r = 0, y = top; y < top + h; r++, y += 20) for (let x = -40 + (r % 2) * 20; x < RW + 40; x += 40) g += `<path d="M${x} ${y} l20 0 l20 20 l-20 0 Z" fill="${PARQUET[1]}"/>`;
      return g; }
    if (kind === 'marble') { let g = `<rect x="0" y="${top}" width="${RW}" height="${h}" fill="#efe3e0"/>`;
      for (let r = 0, y = top; y < top + h; r++, y += 48) for (let c = 0; c < 10; c++) if ((r + c) % 2) g += `<rect x="${c * 48 - 12}" y="${y}" width="48" height="48" fill="#d9c3c6"/>`;
      return g; }
    if (kind === 'vault') { let g = `<rect x="0" y="${top}" width="${RW}" height="${h}" fill="#3a5850"/>`;
      for (let y = top, r = 0; y < top + h; y += 48, r++) for (let x = (r % 2) * 24 - 24, c = 0; x < RW; x += 48, c++) g += `<rect x="${x + 2}" y="${y + 2}" width="44" height="44" rx="4" fill="${(r + c) % 2 ? '#41625a' : '#3f5f57'}"/>`;
      return g; }
    if (kind === 'plumcarpet') return `<rect x="0" y="${top}" width="${RW}" height="${h}" fill="#6b5671"/>`;
    if (kind === 'gingham') { let g = `<rect x="0" y="${top}" width="${RW}" height="${h}" fill="#f4e9df"/>`;
      for (let x = 0; x < RW; x += 36) g += `<rect x="${x}" y="${top}" width="18" height="${h}" fill="#e3a998" opacity=".35"/>`;
      for (let y = top; y < top + h; y += 36) g += `<rect x="0" y="${y}" width="${RW}" height="18" fill="#e3a998" opacity=".35"/>`;
      return g; }
    if (kind === 'bluecarpet') { let g = `<rect x="0" y="${top}" width="${RW}" height="${h}" fill="#8b9fc0"/>`;
      for (let y = top + 20, r = 0; y < top + h; y += 40, r++) for (let x = 20 + (r % 2) * 20; x < RW; x += 40) g += `<path d="M${x} ${y - 6} l6 6 l-6 6 l-6 -6 Z" fill="#a3b4d2"/>`;
      return g; }
    if (kind === 'beams') { let g = `<rect x="0" y="${top}" width="${RW}" height="${h}" fill="#5e4a38"/>`;
      for (let x = 0, c = 0; x < RW; x += 32, c++) { g += `<rect x="${x + 1}" y="${top}" width="30" height="${h}" fill="${c % 2 ? '#735e48' : '#6c5843'}"/>`;
        for (let y = top + ((c * 53) % 150); y < top + h; y += 150 + ((c * 37) % 70)) g += `<rect x="${x + 1}" y="${y}" width="30" height="2" fill="#5e4a38"/><circle cx="${x + 6}" cy="${y + 7}" r="1.6" fill="#45484f"/><circle cx="${x + 26}" cy="${y + 7}" r="1.6" fill="#45484f"/>`; }
      return g; }
    if (kind === 'damask') { let g = `<rect x="0" y="${top}" width="${RW}" height="${h}" fill="#c69ba3"/>`;
      for (let x = -h; x < RW + h; x += 44) g += `<path d="M${x} ${top} l${h} ${h} M${x + h} ${top} l${-h} ${h}" stroke="#d1abb2" stroke-width="2"/>`;
      for (let y = top + 22, r = 0; y < top + h; y += 22, r++) for (let x = (r % 2) * 22; x < RW; x += 44) g += `<circle cx="${x}" cy="${y}" r="2.4" fill="#ddb98a" opacity=".8"/>`;
      return g; }
    if (kind === 'clovergrass') return `<rect x="0" y="${top}" width="${RW}" height="${h}" fill="#8fb36a"/>` + patches('#9cbf76', .6, n, 40, 74)
      + Array.from({ length: n * 3 }, () => { const x = rnd() * RW, y = top + 16 + rnd() * (h - 30); return `<g fill="#b6d58e"><circle cx="${(x - 2.6).toFixed(0)}" cy="${y.toFixed(0)}" r="2.6"/><circle cx="${(x + 2.6).toFixed(0)}" cy="${y.toFixed(0)}" r="2.6"/><circle cx="${x.toFixed(0)}" cy="${(y - 3.6).toFixed(0)}" r="2.6"/></g>`; }).join('');
    if (kind === 'loftboards') { let g = `<rect x="0" y="${top}" width="${RW}" height="${h}" fill="#2a1d14"/>`;
      for (let y = top, r = 0; y < top + h; y += 34, r++) { g += `<rect x="0" y="${y + 1}" width="${RW}" height="32" fill="${r % 2 ? '#45301f' : '#3f2c1d'}"/>`;
        for (let x = (r * 97) % 160 - 40; x < RW; x += 170) g += `<rect x="${x}" y="${y + 1}" width="2" height="32" fill="#2a1d14"/><circle cx="${x + 8}" cy="${y + 9}" r="1.8" fill="#2a1d14"/><circle cx="${x + 8}" cy="${y + 25}" r="1.8" fill="#2a1d14"/>`; }
      return g; }
    if (kind === 'jewelcheck') { let g = `<rect x="0" y="${top}" width="${RW}" height="${h}" fill="#211c19"/>`;
      for (let y = top, r = 0; y < top + h; y += 44, r++) for (let x = (r % 2) * 44 - 44; x < RW; x += 88) g += `<rect x="${x + 1}" y="${y + 1}" width="42" height="42" fill="#3a3026"/><path d="M${x + 22} ${y + 17} l5 5 l-5 5 l-5 -5 Z" fill="#6e5a32" opacity=".6"/>`;
      return g; }
    if (kind === 'goldmarble') { let g = `<rect x="0" y="${top}" width="${RW}" height="${h}" fill="#efe3c4"/>`;
      for (let y = top - 24, r = 0; y < top + h; y += 24, r++) for (let x = (r % 2) * 24 - 24; x < RW + 24; x += 48) g += `<path d="M${x} ${y + 24} l24 -24 l24 24 l-24 24 Z" fill="${r % 4 < 2 ? '#e6d3a6' : '#f4ecdc'}" stroke="#d9a43a" stroke-width="1" stroke-opacity=".6"/>`;
      return g; }
    if (kind === 'sagetiles') { let g = `<rect x="0" y="${top}" width="${RW}" height="${h}" fill="#c9b994"/>`;
      for (let y = top, r = 0; y < top + h; y += 36, r++) for (let x = 0, c = 0; x < RW; x += 36, c++) g += `<rect x="${x + 1}" y="${y + 1}" width="34" height="34" rx="2" fill="${(r + c) % 2 ? '#a9c4b0' : '#ece2c8'}"/>`;
      return g; }
    if (kind === 'basketweave') { let g = `<rect x="0" y="${top}" width="${RW}" height="${h}" fill="#d9c29c"/>`;
      for (let y = top, r = 0; y < top + h; y += 32, r++) for (let x = 0, c = 0; x < RW; x += 32, c++)
        g += (r + c) % 2 ? `<path d="M${x} ${y + 10.7} h32 M${x} ${y + 21.3} h32" stroke="#c9ae86" stroke-width="1.6"/>` : `<path d="M${x + 10.7} ${y} v32 M${x + 21.3} ${y} v32" stroke="#c9ae86" stroke-width="1.6"/><rect x="${x}" y="${y}" width="32" height="32" fill="#cfb68e" opacity=".5"/>`;
      return g; }
    if (kind === 'cave') return `<rect x="0" y="${top}" width="${RW}" height="${h}" fill="#2e2a34"/>` + patches('#36323d', 1, Math.round(h / 24), 22, 48);
    if (kind === 'map') { let g = `<rect x="0" y="${top}" width="${RW}" height="${h}" fill="#6f9bb3"/>`;
      for (let x = 0; x < RW; x += 48) g += `<rect x="${x}" y="${top}" width="1.4" height="${h}" fill="#86a5b8"/>`;
      for (let y = top; y < top + h; y += 48) g += `<rect x="0" y="${y}" width="${RW}" height="1.4" fill="#86a5b8"/>`;
      for (let y = top + 30; y < top + h - 60; y += 190 + rnd() * 90) { const left = rnd() < .5, cx = left ? -10 + rnd() * 60 : 300 + rnd() * 70, w = 110 + rnd() * 60, hh = 90 + rnd() * 60;
        const dd = `M${cx - w/2} ${y + hh/2} Q${cx - w/2} ${y} ${cx} ${y} Q${cx + w/2} ${y + 6} ${cx + w/2} ${y + hh/2} Q${cx + w/3} ${y + hh} ${cx} ${y + hh} Q${cx - w/2} ${y + hh} ${cx - w/2} ${y + hh/2} Z`;
        g += `<path d="${dd}" fill="#d9c08a" transform="translate(3 5)" opacity=".5"/><path d="${dd}" fill="#e3cf9e"/><path d="${dd}" fill="none" stroke="#a4bf6e" stroke-width="8" opacity=".7"/>`
          + `<g transform="translate(${cx - 8} ${y + hh/2 - 10})"><path d="M0 12 L7 0 L14 12 Z" fill="#7a9a4a"/><path d="M7 0 L14 12 L9 12 Z" fill="#5f7d38"/></g>`; }
      return g; }
    if (FLAGS) { let g = `<rect x="0" y="${top}" width="${RW}" height="${h}" fill="${FLAGS[0]}"/>`;
      for (let row = 0, y = top; y < top + h; row++, y += 46) { let x = -(row % 2) * 30;
        while (x < RW) { const w = [52, 60, 68][Math.floor(rnd() * 3)]; g += `<rect x="${x + 2}" y="${y + 2}" width="${w - 4}" height="42" rx="5" fill="${FLAGS[1 + Math.floor(rnd() * 3)]}"/>`; x += w; } }
      return g; }
    return `<rect x="0" y="${top}" width="${RW}" height="${h}" fill="#857e72"/>`;
  }
  // Puts pieces of furniture wherever they fit: clear of the road, the levels and each other.
  function placeProps(names, count, geo, nodes, taken, H, rnd, opts = {}) {
    const P = ROOM_ART.props, out = [], clearRoad = opts.clearRoad ?? 24, clearNode = opts.clearNode ?? 28;
    const far = (box) => {
      const [x0, y0, x1, y1] = box;
      if (x0 < 12 || x1 > RW - 12 || y0 < WALL + 8 || y1 > H - 6) return false;
      const dist = (px, py) => Math.hypot(Math.max(x0 - px, 0, px - x1), Math.max(y0 - py, 0, py - y1));
      for (let i = 0; i < geo.dense.length; i += 2) if (dist(geo.dense[i][0], geo.dense[i][1]) < clearRoad) return false;
      for (const [nx, ny] of nodes) if (dist(nx, ny) < clearNode) return false;
      for (const t of taken) if (x0 < t[2] + 6 && x1 > t[0] - 6 && y0 < t[3] + 6 && y1 > t[1] - 6) return false;
      return true; };
    for (let k = 0; k < count; k++) {
      const name = names[k % names.length], art = P[name]; if (!art) continue;
      const [bx, by, bw, bh] = art[0];
      for (let tries = 0; tries < 160; tries++) {
        const x = 8 + rnd() * (RW - bw - 16), y = WALL + 12 + rnd() * (H - WALL - bh - 20);
        const box = [x + bx, y + by, x + bx + bw, y + by + bh];
        if (far(box)) { taken.push(box); out.push({ y: box[3], svg: `<g transform="translate(${x.toFixed(1)} ${y.toFixed(1)})">${art[1]}</g>` }); break; }
      }
    }
    return out;
  }
  // Spreads n levels evenly along the road, starting a little way in and stopping short of the door.
  function nodesAlong(geo, n, startAt, endAt) {
    const out = [], T = geo.L[geo.L.length - 1];
    for (let k = 0; k < n; k++) { const target = startAt + (T - startAt - endAt) * (n === 1 ? 0.5 : k / (n - 1));
      let i = 1; while (i < geo.L.length - 1 && geo.L[i] < target) i++;
      const p = geo.dense[i-1], q = geo.dense[i], f = (target - geo.L[i-1]) / Math.max(1e-6, geo.L[i] - geo.L[i-1]);
      out.push([p[0] + (q[0] - p[0]) * f, p[1] + (q[1] - p[1]) * f]); }
    return out;
  }
  // Where the road crosses itself, nudge any level sitting on the crossing along the road until it is clear.
  function nodesClearOfCrossings(geo, nodes) {
    const D = geo.dense, L = geo.L, near = i => D.some((q, j) => Math.abs(L[j] - L[i]) > 120 && Math.hypot(q[0] - D[i][0], q[1] - D[i][1]) < 46);
    const idx = p => { let best = 0, bd = 1e9; D.forEach((q, i) => { const d = Math.hypot(q[0] - p[0], q[1] - p[1]); if (d < bd) { bd = d; best = i; } }); return best; };
    return nodes.map(p => { let i = idx(p); if (!near(i)) return p;
      for (let s = 1; s < 60; s++) for (const j of [i + s, i - s]) if (j > 0 && j < D.length && !near(j)) return D[j].slice(0, 2);
      return p; });
  }
  // Lays out one room for n levels: grows the road until the levels sit about GAP apart.
  function roomLayout(sc, n) {
    const GAP = 64, END = 64, YT = WALL + 96, FOOT = 90;
    const build = V => { const H = YT + V + FOOT, shape = ROAD_SHAPES[sc.shape](V, YT, H, sc, mulberry(Math.round(V))), geo = roadGeometry(shape);
      let s0 = 0; while (s0 < geo.dense.length - 1 && geo.dense[s0][1] > H - 40) s0++;   // the first level sits just inside the room
      return { H, shape, geo, start: geo.L[s0] + 14 }; };
    let V = Math.max(320, GAP * (n + 1) * 0.55), b;
    for (let it = 0; it < 8; it++) { b = build(V); const usable = b.geo.L[b.geo.L.length - 1] - b.start - END;
      V *= Math.max(0.5, Math.min(2, (GAP * Math.max(1, n - 1)) / Math.max(1, usable))); }
    b = build(V);
    // Levels sit an even step apart along the road. On a tight bend two can land on top of each other,
    // so if any pair is closer than a spot's width, use the largest even step that keeps every pair
    // apart, and make the room a little longer if none does. Rooms with no close pairs keep their layout.
    const APART = 48;
    const place = (bb, f) => { const T = bb.geo.L[bb.geo.L.length - 1], step = (T - bb.start - END) / Math.max(1, n - 1);
      const ns = nodesAlong(bb.geo, n, bb.start, f === 1 ? END : T - bb.start - step * f * (n - 1));
      return sc.avoidCrossings ? nodesClearOfCrossings(bb.geo, ns) : ns; };
    const apart = ns => ns.every((p, i) => ns.every((q, j) => j <= i || Math.hypot(p[0] - q[0], p[1] - q[1]) >= APART));
    let nodes = place(b, 1);
    for (let grow = 0; !apart(nodes) && grow < 16; grow++) {
      if (grow) b = build(V *= 1.06);
      for (let f = 1; f >= 0.7; f -= 0.01) { const ns = place(b, f); if (apart(ns)) { nodes = ns; break; } }
      if (!apart(nodes)) nodes = place(b, 1);
    }
    return { H: b.H, geo: b.geo, shape: b.shape, nodes };
  }
  function roomScene(r) {
    const rm = room(r), from = rm.start, to = Math.min(LEVELS.length, rm.end), n = Math.max(1, to - from);
    const sc = ROOM_SCENES[rm.name] || DEFAULT_ROOM, rnd = mulberry(r * 7919 + 13);
    const { H, geo, nodes, shape } = roomLayout(sc, n);
    const taken = [[150, WALL, 240, WALL + 30]];   // keep the door's step clear
    let under = '';
    // the moat's islands sit under each straight bit of the boardwalk
    if (sc.ground === 'water') {
      const P = shape.pts; for (let i = 1; i < P.length - 3; i++) { const a = P[i].orig || P[i], b = P[i-1].orig || P[i-1];
        if (Math.abs(a[0] - b[0]) < 2 && Math.abs(a[1] - b[1]) > 40 && Math.min(a[1], b[1]) > WALL + 60) {
          const cy = (a[1] + b[1]) / 2, hh = Math.abs(a[1] - b[1]) + 46, ww = 120;
          under += `<ellipse cx="${a[0]}" cy="${cy + 6}" rx="${ww/2}" ry="${hh/2}" fill="#3f5f6a"/><ellipse cx="${a[0]}" cy="${cy}" rx="${ww/2}" ry="${hh/2}" fill="#7a9a4a"/><ellipse cx="${a[0]-8}" cy="${cy-4}" rx="${ww/2-16}" ry="${hh/2-8}" fill="#86a654" opacity=".55"/>`;
          const side = a[0] < RW / 2 ? a[0] - ww/2 + 4 : a[0] + 18;
          under += `<g transform="translate(${side} ${cy - 30})">${ROOM_ART.props.reeds[1]}</g>`;
          taken.push([a[0] - ww/2, cy - hh/2, a[0] + ww/2, cy + hh/2]);
        } }
      under += geo.dense.filter((_, i) => i % 40 === 20).map(([px, py]) => py > WALL + 20 ? `<rect x="${px - 24}" y="${py + 12}" width="6" height="14" fill="#7d5030"/><rect x="${px + 18}" y="${py + 12}" width="6" height="14" fill="#7d5030"/>` : '').join('');
    }
    if (shape.round) for (const [lx, ly] of shape.landings || []) under += `<circle cx="${lx}" cy="${ly + 4}" r="46" fill="#2a2630" opacity=".22"/><circle cx="${lx}" cy="${ly}" r="46" fill="#85827c"/><circle cx="${lx}" cy="${ly}" r="40" fill="#b9b6b0"/>` + Array.from({ length: 8 }, (_, k) => { const a = k * Math.PI / 4; return `<rect x="${(lx + 43 * Math.cos(a) - 5).toFixed(1)}" y="${(ly + 43 * Math.sin(a) - 5).toFixed(1)}" width="10" height="10" rx="2" fill="#a09d97"/>`; }).join('');
    else for (const [lx, ly] of shape.landings || []) under += `<rect x="${lx - 34}" y="${ly - 30}" width="68" height="68" rx="4" fill="#3a3540" opacity=".5"/><rect x="${lx - 34}" y="${ly - 34}" width="68" height="68" rx="4" fill="#5e5866"/><rect x="${lx - 30}" y="${ly - 30}" width="60" height="60" rx="3" fill="#a39cab"/>`;
    if (sc.moss) under += Array.from({ length: Math.round((H - WALL) / 110) }, () => `<path d="M${(14 + rnd() * 350).toFixed(0)} ${(WALL + 30 + rnd() * (H - WALL - 60)).toFixed(0)} q6 -6 12 0 q6 -4 10 2" fill="#2f5530" opacity=".8"/>`).join('');
    let sides = '';
    if (sc.side) { sides = `<rect x="0" y="${WALL}" width="10" height="${H - WALL}" fill="${sc.side}"/><rect x="${RW - 10}" y="${WALL}" width="10" height="${H - WALL}" fill="${sc.side}"/>`;
      if (sc.parapet) for (let y = WALL + 8; y < H - 10; y += 30) sides += `<rect x="8" y="${y}" width="10" height="16" rx="1" fill="${sc.side}"/><rect x="${RW - 18}" y="${y}" width="10" height="16" rx="1" fill="${sc.side}"/>`;
      if (sc.sconces) for (let y = WALL + 120, k = 0; y < H - 80; y += 210, k++) sides += `<g transform="translate(${k % 2 ? RW - 12 : 0} ${y})">${ROOM_ART.props.sconce[1]}</g>`; }
    let fixed = [];
    for (const [name, x, step] of sc.columns || []) { const art = ROOM_ART.props[name]; if (!art) continue; const [bx, by, bw, bh] = art[0];
      for (let y = WALL + 96; y + bh < H - 70; y += step) { taken.push([x + bx, y + by, x + bx + bw, y + by + bh]); fixed.push({ y: y + by + bh, svg: `<g transform="translate(${x} ${y})">${art[1]}</g>` }); } }
    for (const [name, x, y] of sc.top || []) { const art = ROOM_ART.props[name]; if (!art) continue; const [bx, by, bw, bh] = art[0];
      taken.push([x + bx, y + by, x + bx + bw, y + by + bh]); fixed.push({ y: y + by + bh, svg: `<g transform="translate(${x} ${y})">${art[1]}</g>` }); }
    if (shape.pillars && ROOM_ART.props[sc.pillar]) { const [bx, by, bw, bh] = ROOM_ART.props[sc.pillar][0];
      for (const [px, py] of shape.pillars) { const x = px - bx - bw / 2, y = py - by - bh / 2; taken.push([x + bx, y + by, x + bx + bw, y + by + bh]);
        fixed.push({ y: y + by + bh, svg: `<g transform="translate(${x.toFixed(1)} ${y.toFixed(1)})">${ROOM_ART.props[sc.pillar][1]}</g>` }); } }
    if (sc.posts) for (let L0 = sc.posts / 2, i = 1; i < geo.dense.length - 1; i++) { if (geo.L[i] < L0) continue; L0 += sc.posts;
      const [px0, py0] = geo.dense[i], [ax, ay] = geo.dense[i - 1], [cx, cy] = geo.dense[i + 1], len = Math.hypot(cx - ax, cy - ay) || 1;
      if (py0 < WALL + 40 || py0 > H - 16) continue;
      for (const sd of [-1, 1]) { const px = px0 - sd * 29 * (cy - ay) / len, py = py0 + sd * 29 * (cx - ax) / len;
        if (geo.dense.some((q, j) => Math.abs(geo.L[j] - geo.L[i]) > 40 && Math.hypot(q[0] - px, q[1] - py) < 27)) continue;   // not on the road where it turns back
        fixed.push({ y: py + 2, svg: `<g transform="translate(${px.toFixed(1)} ${py.toFixed(1)})"><ellipse cx="0" cy="2" rx="5" ry="2" fill="#1a0e0a" opacity=".35"/><rect x="-1.6" y="-14" width="3.2" height="16" fill="#d9b25a"/><circle cx="0" cy="-15" r="3.8" fill="#f6d77a"/></g>` }); } }
    const props = placeProps(sc.props, Math.min(sc.maxProps ?? 99, Math.round((H - WALL) / (sc.propsEvery || 150))), geo, nodes, taken, H, rnd);
    const deco = placeProps(sc.deco, Math.round((H - WALL) / (sc.decoEvery || 70)), geo, nodes, taken, H, rnd, { clearRoad: 16, clearNode: 22 });
    const [flyRoad, flyNode] = sc.flyClear || [6, 20];   // the Aviary's birds keep to open grass, clear of the path and the levels
    const fly = sc.fly ? placeProps(sc.fly, 2, geo, nodes, taken, H, rnd, { clearRoad: flyRoad, clearNode: flyNode }) : [];
    const items = [...fixed, ...props, ...deco].sort((a, b) => a.y - b.y).map(p => p.svg).join('') + fly.map(p => p.svg).join('');
    const pos = ([x, y]) => `left:${(x / RW * 100).toFixed(3)}%;top:${(y / H * 100).toFixed(3)}%`;
    let nodeHtml = '';
    nodes.forEach((p, k) => { const i = from + k, boss = isBoss(i) ? ' boss' : isHard(i) ? ' hard' : '';
      nodeHtml += isOpen(i) ? `<div class="node${boss} ${i===li?'cur':''} ${isDone(i)?'done':''}" data-i="${i}" style="${pos(p)}">${i+1}</div>`
        : `<div class="node locked${boss}" data-i="${i}" title="Locked" style="${pos(p)}">${i+1}</div>`; });
    if (li >= from && li < to) nodeHtml += `<div class="walker" style="${pos(nodes[li - from])}"><span>${art('mouse', 30)}</span></div>`;
    // the door out: a padlock until the room is cleared, then it swings open
    let exit;
    if (rm.end <= LEVELS.length) {
      const next = room(r+1), cleared = roomCleared(r), seen = doorsSeen.includes(r);   // the Tower top's door leads out of the castle (Matt): it says so, whatever comes next
      exit = `<div class="doorway drawn ${cleared && seen ? 'open' : ''} ${cleared && !seen ? 'to-open' : ''}" data-r="${r}" style="left:${(164/RW*100).toFixed(3)}%;top:${(118/H*100).toFixed(3)}%;width:${(62/RW*100).toFixed(3)}%;height:${(96/H*100).toFixed(3)}%">
        <div class="arch"><div class="leaf"></div>${cleared ? '' : `<span class="lock">${icon('lock', 26)}</span>`}</div></div>
        <div class="door-label" style="top:${(84/H*100).toFixed(3)}%">${cleared ? (r === ROOMS.length - 1 ? 'Beyond the castle' : `To the ${next.name}`) : `Solve all ${rm.end - rm.start} levels to open the door`}</div>`;
    } else exit = `<div class="door-label" style="top:${(84/H*100).toFixed(3)}%">More levels coming soon</div>`;
    const came = r > 0 ? `From the ${room(r-1).name}` : 'Start here';
    return `<section class="room drawn-room" data-room="${r}">
      <div class="room-head"><span class="ic">${icon(rm.name, 22)}</span><b>${rm.name}</b><small>${LEVELS[from].w}×${LEVELS[from].h} · ${solvedIn(r)}/${rm.end-rm.start}</small>
        ${/*<dev>*/DEV && rm.end <= LEVELS.length ? `<button class="devtest" data-r="${r}">Test</button>` : /*</dev>*/''}</div>
      <div class="room-body drawn" style="aspect-ratio:${RW}/${H.toFixed(0)}">
        <svg viewBox="0 0 ${RW} ${H.toFixed(0)}" preserveAspectRatio="xMidYMin meet">${roomGround(sc.ground, H, rnd)}${under}${ROAD_LOOKS[sc.path](geo.d)}${ROOM_ART.heads[rm.name] || plainWall()}<rect x="0" y="${WALL}" width="${RW}" height="10" fill="#2a140a" opacity=".1"/>${items}${sides}</svg>
        ${exit}<div class="entry-label">${came}</div>${nodeHtml}
      </div></section>`;
  }
  // One room's scene (the level picker's room view). The drawings arrive with room-art.json.
  function roomRoad(r) {
    if (!ROOM_ART) return '<div class="room-loading">Drawing the room…</div>';
    return roomScene(r);
  }
  // Small seeded random numbers, so each room's scattered bits stay put between visits.
  function mulberry(a) { return () => { a |= 0; a = a + 0x6D2B79F5 | 0; let t = Math.imul(a ^ a >>> 15, 1 | a); t = t + Math.imul(t ^ t >>> 7, 61 | t) ^ t; return ((t ^ t >>> 14) >>> 0) / 4294967296; }; }

  function renderDots(){
    if (mouseRoom === null) mouseRoom = roomIndexOf(li);
    const m = $('dots');
    let title, back = null;
    pickedLevel = null; $('playLevel').hidden = true;
    if (view.kind === 'room') {
      const rm = room(view.r);
      title = rm.name; back = { kind:'area', a: rm.area, label: AREAS[rm.area].name };
      m.className = 'map room-view'; m.innerHTML = roomRoad(view.r);
    } else if (view.kind === 'area') {
      title = AREAS[view.a].name; back = { kind:'castle', label: 'Castle' };
      m.className = 'map area-view'; m.innerHTML = areaMap(view.a);
    } else {
      title = 'The castle';
      m.className = 'map castle-view-wrap'; m.innerHTML = castleMap();
    }
    // Start at the top; the castle scrolls to where the mouse is (or to a floor that just opened)
    m.scrollTop = 0;
    if (view.kind === 'castle') centerOn('.band-floor.reveal') || centerOn('.band-floor.here');
    $('pickTitle').textContent = title;
    // Castle button on every map but the castle; in a room, a second button back to its floor
    // the top row: Home (not on the tester link, which has no home screen), Castle (except on the castle itself) and Back
    $('pickNav').hidden = DEMO && view.kind === 'castle'; $('pickHome').hidden = DEMO; $('pickCastle').hidden = view.kind === 'castle';
    $('howToWrap').hidden = view.kind !== 'castle';
    $('pickCastle').onclick = () => { view = { kind:'castle' }; renderDots(); };
    $('pickBack').hidden = !back || back.kind === 'castle';
    if (back) { $('pickBack').textContent = `‹ ${back.label}`; $('pickBack').onclick = () => { view = back; renderDots(); }; }
    // taps: areas open their map, rooms their road, levels load
    m.querySelectorAll('.band-floor[data-a], .stairs[data-a]:not([disabled])').forEach(b => b.onclick = () => { view = { kind:'area', a: +b.dataset.a }; renderDots(); });
    m.querySelectorAll('.plan-room[data-r]').forEach(b => b.onclick = () => { view = { kind:'room', r: +b.dataset.r }; renderDots(); centerOn('.node.cur') || (m.scrollTop = 0); });
    // tapping a level picks it; its "Level N" button opens it
    m.querySelectorAll('.node:not(.locked)').forEach(d=>d.onclick=()=>pickLevel(+d.dataset.i));
    /*<dev>*/
    // Developer mode: solve every level in a room but the last, and go to the last one, to try clearing it.
    m.querySelectorAll('.devtest').forEach(btn => btn.onclick = () => {
      const r = +btn.dataset.r, rm = room(r);
      for (let i = rm.start; i < rm.end - 1; i++) solved[levelKey(LEVELS[i])] = LEVELS[i].solution.map(p=>({...p}));
      delete solved[levelKey(LEVELS[rm.end-1])]; store.set('cm_solved', solved);
      doorsSeen = doorsSeen.filter(x => x !== r); store.set('cm_doors2', doorsSeen);
      $('picker').classList.remove('show'); load(rm.end - 1);
      toast(`Developer: the ${rm.name} is solved except level ${rm.end}. Solve it to clear the room.`);
    });
    /*</dev>*/
    if (view.kind !== 'room') setTimeout(markSeen, 1200);  // play each room's and area's flourish once
    $('progress').textContent = `${doneCount()} solved` + (/*<dev>*/DEV ? ' · developer mode' : /*</dev>*/'');
    /*<dev>*/$('resetProgress').classList.toggle('hidden', !DEV);/*</dev>*/
    $('lvlBtn').textContent = `Level ${li+1} ▾`;
  }
  // The level tapped on the map (null: none). It gets a ring, and the button by Close opens it.
  let pickedLevel = null;
  function pickLevel(i) {
    pickedLevel = i; const m = $('dots');
    m.querySelectorAll('.node.picked').forEach(n => n.classList.remove('picked'));
    const n = i === null ? null : m.querySelector(`.node[data-i="${i}"]`); if (n) n.classList.add('picked');
    $('playLevel').hidden = i === null;
    if (i !== null) $('playLevel').innerHTML = `${icon('play', 18)} Level ${i + 1}`;
  }
  $('playLevel').onclick = () => { if (pickedLevel === null) return; const i = pickedLevel; endTrip(); $('picker').classList.remove('show'); load(i); };
  // Scrolls the map so the first element matching sel is in the middle; false if there is none.
  function centerOn(sel){
    const m = $('dots'), el = m.querySelector(sel); if (!el) return false;
    let y=0; for (let e=el; e && e!==m; e=e.offsetParent) y+=e.offsetTop;
    m.style.scrollBehavior='auto'; m.scrollTop = y - m.clientHeight/2; m.style.scrollBehavior=''; return true;
  }

  // How-to-play cards. INTRO runs before level 1 (and from "How to play" in the level picker);
  // NEW_CARDS show once, the first time you open the level where something new appears.
  const scares = (a, b) => `<span>${art(a,44)}</span><i>scares</i><span>${art(b,44)}</span>`;
  // The story (Matt, 8 December 2026): Pip, a little mouse with a big dream. STORY runs before the how-to-play cards at
  // level 1, and FLOOR_LINES gives each floor a line as you step onto its first level. All drawn, no emoji.
  // The castle as it looks on the castle map: a wide stone keep, red-roofed corner turrets with gold pennants, and the
  // squat top tower up in the clouds (Matt: match the map, and no lone narrow spire)
  const CASTLE_SCENE = `<svg class="scene" viewBox="0 0 160 110" width="200" height="138" aria-hidden="true">
    <circle cx="136" cy="16" r="8" fill="#f1e3c2"/><circle cx="140" cy="13" r="7" fill="#2e4f8e"/>
    <g fill="#d9a43a"><path d="M22 20 l1.5 4 4 1.5 -4 1.5 -1.5 4 -1.5 -4 -4 -1.5 4 -1.5 Z"/><path d="M118 38 l1 3 3 1 -3 1 -1 3 -1 -3 -3 -1 3 -1 Z"/></g>
    <ellipse cx="80" cy="110" rx="86" ry="10" fill="#55703f"/>
    <rect x="62" y="14" width="36" height="30" fill="#aaa194"/>
    <path d="M57 15 L80 0 L103 15 Z" fill="#a8353a"/><path d="M80 0 L103 15 L80 15 Z" fill="#842629"/>
    <rect x="75" y="22" width="10" height="13" rx="5" fill="#2b3f6b"/>
    <path d="M44 44 h72 v-5 h-6 v-4 h-6 v4 h-6 v-4 h-6 v4 h-6 v-4 h-6 v4 h-6 v-4 h-6 v4 h-6 v-4 h-6 v4 h-6 v-4 h-6 v4 h-6 Z" fill="#aaa194"/>
    <rect x="44" y="44" width="72" height="64" fill="#aaa194"/>
    <g fill="#9b9285"><rect x="54" y="52" width="7" height="3" rx="1"/><rect x="66" y="60" width="7" height="3" rx="1"/><rect x="96" y="56" width="7" height="3" rx="1"/><rect x="58" y="76" width="7" height="3" rx="1"/><rect x="90" y="82" width="7" height="3" rx="1"/><rect x="72" y="92" width="7" height="3" rx="1"/><rect x="100" y="70" width="7" height="3" rx="1"/><rect x="56" y="94" width="7" height="3" rx="1"/><rect x="80" y="70" width="7" height="3" rx="1"/><rect x="74" y="48" width="7" height="3" rx="1"/></g>
    <g fill="#2b3f6b"><rect x="54" y="56" width="7" height="11" rx="3.5"/><rect x="99" y="56" width="7" height="11" rx="3.5"/><rect x="54" y="78" width="7" height="11" rx="3.5"/><rect x="99" y="78" width="7" height="11" rx="3.5"/></g>
    <path d="M70 108 L70 92 Q80 82 90 92 L90 108 Z" fill="#2b1d14"/>
    <rect x="32" y="52" width="16" height="56" fill="#aaa194"/><rect x="112" y="52" width="16" height="56" fill="#9b9285"/>
    <path d="M29 53 L40 34 L51 53 Z" fill="#a8353a"/><path d="M40 34 L51 53 L40 53 Z" fill="#842629"/>
    <path d="M109 53 L120 34 L131 53 Z" fill="#a8353a"/><path d="M120 34 L131 53 L120 53 Z" fill="#842629"/>
    <path d="M40 34 v-8 l8 3 -8 3" fill="#d9a43a" stroke="#d9a43a" stroke-width="1"/><path d="M120 34 v-8 l8 3 -8 3" fill="#d9a43a" stroke="#d9a43a" stroke-width="1"/>
    <rect x="37" y="66" width="6" height="10" rx="3" fill="#2b3f6b"/><rect x="117" y="66" width="6" height="10" rx="3" fill="#2b3f6b"/>
    <g fill="#f1e3c2"><ellipse cx="54" cy="30" rx="15" ry="5"/><ellipse cx="64" cy="27" rx="8" ry="5"/><ellipse cx="106" cy="22" rx="14" ry="5"/><ellipse cx="97" cy="25" rx="8" ry="4"/><ellipse cx="18" cy="44" rx="11" ry="4"/></g>
  </svg>`;
  // Pip standing side-on, head tipped up to look at the castle: the home screen's drawing (Matt OK'd it, 9 December 2026)
  const PIP_LOOKING_UP = `<svg class="pip" viewBox="0 0 100 100" aria-hidden="true">
    <path d="M22 76 C8 78 4 66 12 60 C16 57 20 60 17 64" fill="none" stroke="#d4917f" stroke-width="3.4" stroke-linecap="round"/>
    <ellipse cx="42" cy="72" rx="24" ry="18" fill="#b9b2a6"/><path d="M66 72 A24 18 0 0 1 42 90 A24 18 0 0 0 60 72 Z" fill="#9d968a"/>
    <ellipse cx="50" cy="77" rx="11" ry="9" fill="#f1e3c2"/>
    <ellipse cx="34" cy="90" rx="7" ry="3.4" fill="#d4917f"/><ellipse cx="55" cy="90" rx="7" ry="3.4" fill="#b87666"/>
    <path d="M58 66 C62 62 66 62 67 66" fill="none" stroke="#9d968a" stroke-width="5" stroke-linecap="round"/>
    <g transform="rotate(-28 60 54)">
      <circle cx="50" cy="34" r="12" fill="#9d968a"/><circle cx="50" cy="35" r="6.5" fill="#b87666"/>
      <ellipse cx="62" cy="48" rx="16" ry="14" fill="#b9b2a6"/><path d="M70 41 C82 42 90 46 90 50 C90 54 80 56 70 55 Z" fill="#b9b2a6"/>
      <circle cx="90" cy="50" r="3.6" fill="#a8353a"/>
      <circle cx="66" cy="33" r="11" fill="#b9b2a6"/><circle cx="66" cy="34" r="6" fill="#d4917f"/>
      <ellipse cx="72" cy="45" rx="2.8" ry="4.6" fill="#2b1d14"/><circle cx="73" cy="43.5" r="1" fill="#fff"/>
      <ellipse cx="73" cy="53" rx="4.6" ry="2.8" fill="#d4917f"/>
      <path d="M84 54 L94 58 M84 52 L95 53" stroke="#857e72" stroke-width="1.1" stroke-linecap="round"/>
    </g></svg>`;
  const DREAM_BUBBLE = `<svg class="scene" viewBox="0 0 70 70" width="70" height="70" aria-hidden="true">
    <circle cx="6" cy="64" r="3" fill="#f1e3c2"/><circle cx="14" cy="54" r="5" fill="#f1e3c2"/>
    <ellipse cx="42" cy="30" rx="27" ry="26" fill="#f1e3c2"/>
    <rect x="38" y="14" width="8" height="30" fill="#9d968a"/><path d="M35 15 L42 5 L49 15 Z" fill="#a8353a"/>
    <rect x="28" y="38" width="28" height="10" fill="#b9b2a6"/><path d="M28 38 v-3 h4 v3 h4 v-3 h4 v3 h8 v-3 h4 v3 h4 v-3 h0 v3 Z" fill="#b9b2a6"/>
  </svg>`;
  // The finale: Pip on the tower top at night (the Tower top is a night room), fireworks over the kingdom below
  const KINGDOM_SCENE = `<svg class="scene" viewBox="0 0 160 100" width="200" height="125" aria-hidden="true">
    <rect x="0" y="0" width="160" height="100" rx="8" fill="#1e2a48"/>
    <circle cx="140" cy="16" r="8" fill="#f1e3c2"/><circle cx="144" cy="13" r="7" fill="#1e2a48"/>
    <g fill="#d9a43a"><path d="M8 10 l1 3 3 1 -3 1 -1 3 -1 -3 -3 -1 3 -1 Z"/><path d="M76 6 l1 2.5 2.5 1 -2.5 1 -1 2.5 -1 -2.5 -2.5 -1 2.5 -1 Z"/><path d="M152 36 l1 2.5 2.5 1 -2.5 1 -1 2.5 -1 -2.5 -2.5 -1 2.5 -1 Z"/><circle cx="58" cy="6" r=".9"/><circle cx="96" cy="10" r=".9"/><circle cx="122" cy="30" r=".9"/><circle cx="6" cy="34" r=".9"/></g>
    <g stroke="#d9a43a" stroke-width="1.6" stroke-linecap="round"><line x1="33.9" y1="24.0" x2="41.0" y2="24.0"/><line x1="33.3" y1="25.9" x2="39.5" y2="29.5"/><line x1="31.9" y1="27.3" x2="35.5" y2="33.5"/><line x1="30.0" y1="27.9" x2="30.0" y2="35.0"/><line x1="28.1" y1="27.3" x2="24.5" y2="33.5"/><line x1="26.7" y1="25.9" x2="20.5" y2="29.5"/><line x1="26.1" y1="24.0" x2="19.0" y2="24.0"/><line x1="26.7" y1="22.1" x2="20.5" y2="18.5"/><line x1="28.1" y1="20.7" x2="24.5" y2="14.5"/><line x1="30.0" y1="20.1" x2="30.0" y2="13.0"/><line x1="31.9" y1="20.7" x2="35.5" y2="14.5"/><line x1="33.3" y1="22.1" x2="39.5" y2="18.5"/></g><g fill="#d9a43a"><circle cx="42.2" cy="27.3" r="1.1"/><circle cx="38.9" cy="32.9" r="1.1"/><circle cx="33.3" cy="36.2" r="1.1"/><circle cx="26.7" cy="36.2" r="1.1"/><circle cx="21.1" cy="32.9" r="1.1"/><circle cx="17.8" cy="27.3" r="1.1"/><circle cx="17.8" cy="20.7" r="1.1"/><circle cx="21.1" cy="15.1" r="1.1"/><circle cx="26.7" cy="11.8" r="1.1"/><circle cx="33.3" cy="11.8" r="1.1"/><circle cx="38.9" cy="15.1" r="1.1"/><circle cx="42.2" cy="20.7" r="1.1"/></g><g stroke="#d4917f" stroke-width="1.6" stroke-linecap="round"><line x1="115.2" y1="22.0" x2="121.0" y2="22.0"/><line x1="114.7" y1="23.6" x2="119.8" y2="26.5"/><line x1="113.6" y1="24.7" x2="116.5" y2="29.8"/><line x1="112.0" y1="25.1" x2="112.0" y2="31.0"/><line x1="110.4" y1="24.7" x2="107.5" y2="29.8"/><line x1="109.3" y1="23.6" x2="104.2" y2="26.5"/><line x1="108.8" y1="22.0" x2="103.0" y2="22.0"/><line x1="109.3" y1="20.4" x2="104.2" y2="17.5"/><line x1="110.4" y1="19.3" x2="107.5" y2="14.2"/><line x1="112.0" y1="18.9" x2="112.0" y2="13.0"/><line x1="113.6" y1="19.3" x2="116.5" y2="14.2"/><line x1="114.7" y1="20.4" x2="119.8" y2="17.5"/></g><g fill="#d4917f"><circle cx="122.0" cy="24.7" r="1.1"/><circle cx="119.3" cy="29.3" r="1.1"/><circle cx="114.7" cy="32.0" r="1.1"/><circle cx="109.3" cy="32.0" r="1.1"/><circle cx="104.7" cy="29.3" r="1.1"/><circle cx="102.0" cy="24.7" r="1.1"/><circle cx="102.0" cy="19.3" r="1.1"/><circle cx="104.7" cy="14.7" r="1.1"/><circle cx="109.3" cy="12.0" r="1.1"/><circle cx="114.7" cy="12.0" r="1.1"/><circle cx="119.3" cy="14.7" r="1.1"/><circle cx="122.0" cy="19.3" r="1.1"/></g><g stroke="#f1e3c2" stroke-width="1.6" stroke-linecap="round"><line x1="66.5" y1="30.0" x2="71.0" y2="30.0"/><line x1="66.1" y1="31.2" x2="70.1" y2="33.5"/><line x1="65.2" y1="32.1" x2="67.5" y2="36.1"/><line x1="64.0" y1="32.5" x2="64.0" y2="37.0"/><line x1="62.8" y1="32.1" x2="60.5" y2="36.1"/><line x1="61.9" y1="31.2" x2="57.9" y2="33.5"/><line x1="61.5" y1="30.0" x2="57.0" y2="30.0"/><line x1="61.9" y1="28.8" x2="57.9" y2="26.5"/><line x1="62.8" y1="27.9" x2="60.5" y2="23.9"/><line x1="64.0" y1="27.6" x2="64.0" y2="23.0"/><line x1="65.2" y1="27.9" x2="67.5" y2="23.9"/><line x1="66.1" y1="28.8" x2="70.1" y2="26.5"/></g><g fill="#f1e3c2"><circle cx="71.8" cy="32.1" r="1.1"/><circle cx="69.7" cy="35.7" r="1.1"/><circle cx="66.1" cy="37.8" r="1.1"/><circle cx="61.9" cy="37.8" r="1.1"/><circle cx="58.3" cy="35.7" r="1.1"/><circle cx="56.2" cy="32.1" r="1.1"/><circle cx="56.2" cy="27.9" r="1.1"/><circle cx="58.3" cy="24.3" r="1.1"/><circle cx="61.9" cy="22.2" r="1.1"/><circle cx="66.1" cy="22.2" r="1.1"/><circle cx="69.7" cy="24.3" r="1.1"/><circle cx="71.8" cy="27.9" r="1.1"/></g>
    <path d="M0 58 Q24 48 48 56 Q76 46 104 55 Q132 46 160 54 L160 100 L0 100 Z" fill="#2f4a3a"/>
    <path d="M0 70 Q30 62 64 68 Q100 60 160 66 L160 100 L0 100 Z" fill="#243b2e"/>
    <path d="M150 100 Q132 84 140 74 Q146 66 128 60" stroke="#6f86b8" stroke-width="3" fill="none"/>
    <g fill="#f2c45a"><rect x="16" y="58" width="2" height="2"/><rect x="28" y="52" width="2" height="2"/><rect x="40" y="56" width="2" height="2"/><rect x="54" y="50" width="2" height="2"/><rect x="64" y="57" width="2" height="2"/><rect x="98" y="55" width="2" height="2"/><rect x="110" y="50" width="2" height="2"/><rect x="124" y="56" width="2" height="2"/><rect x="136" y="52" width="2" height="2"/><rect x="148" y="57" width="2" height="2"/></g>
    <rect x="40" y="70" width="80" height="30" fill="#aaa194"/><rect x="80" y="70" width="40" height="30" fill="#9b9285"/>
    <path d="M40 70 v-6 h8 v6 h8 v-6 h8 v6 h32 v-6 h8 v6 h8 v-6 h8 v6 Z" fill="#aaa194"/>
    <path d="M42 66 Q80 74 118 66" stroke="#7d5030" stroke-width=".8" fill="none"/><path d="M42 67 L48 67 L45 72 Z" fill="#a8353a"/><path d="M50 67 L56 67 L53 72 Z" fill="#d9a43a"/><path d="M58 69 L64 69 L61 74 Z" fill="#f1e3c2"/><path d="M66 69 L72 69 L69 74 Z" fill="#a8353a"/><path d="M74 69 L80 69 L77 74 Z" fill="#d9a43a"/><path d="M82 69 L88 69 L85 74 Z" fill="#f1e3c2"/><path d="M90 69 L96 69 L93 74 Z" fill="#a8353a"/><path d="M98 69 L104 69 L101 74 Z" fill="#d9a43a"/><path d="M106 69 L112 69 L109 74 Z" fill="#f1e3c2"/><path d="M114 67 L120 67 L117 72 Z" fill="#a8353a"/>
    <g transform="translate(64 34) scale(.32)">${ART.mouse}</g>
    <path d="M73 47 L74.5 40 L80 44 L85.5 40 L87 47 Z" fill="#d9a43a"/>
  </svg>`;
  const STORY = [
    { art: `<span>${art('mouse',72)}</span>${DREAM_BUBBLE}`, title: 'Meet Pip',
      text: 'This is Pip. Pip is small, but Pip has a big dream.' },
    { art: CASTLE_SCENE, title: 'The tallest tower',
      text: 'Far away stands a castle with a tower so tall it touches the clouds. Pip wants to see the whole world from the very top.' },
    { art: `<span>${art('bear',52)}</span><span>${art('dog',46)}</span><span>${art('cat',40)}</span><span>${art('mouse',30)}</span>`, title: 'The way up',
      text: 'But the way up is full of cats, dogs and bigger beasts. Luckily, every animal is scared of someone. Can you help Pip find the way?' },
  ];
  // One line as you step onto each floor (its first level, by index). The floor's first room's drawing goes with it.
  const FLOOR_LINES = {
    100: 'The castle gate! It smells like cheese in here...',
    200: 'Up the cellar stairs. Pip can hear music somewhere above.',
    350: 'Halfway up the walls. The windows are getting smaller.',
    500: 'These floors are tricky. Some tiles make animals turn!',
    650: 'Pip can see the treetops from here.',
    800: 'The royal rooms! Careful: someone has set mousetraps.',
    950: "Out on the roof, wind in Pip's whiskers. Watch for trapdoors.",
    1075: 'Just one more climb. The sky is right there.',
  };
  const floorCard = i => { const r = room(roomIndexOf(i)), a = AREAS[r.area];
    return { art: `<span>${art('mouse',44)}</span><span>${icon('up',26)}</span><span>${icon(r.name,48)}</span>`, title: a.name === 'Cellars' ? 'The cellars' : a.name, text: FLOOR_LINES[i] }; };
  const INTRO = [
    { art: `<span>${art('mouse',48)}</span><span>${icon('arrow',30)}</span><span>${holeArt(56)}</span>`, title: 'Help Pip escape!',
      text: 'Scare Pip so they run into the hole.' },
    { art: `<div class="g-row">${scares('cat','mouse')}</div><div class="g-row">${scares('dog','cat')}</div><div class="g-row">${scares('bear','dog')}</div>`,
      title: 'Animals scare each other',
      text: 'Each animal scares just one other. A scared animal runs straight away, and it can scare the next animal on its way.' },
    { art: `<span>${icon('tap',40)}</span><span>${art('cat',44)}</span><span>${icon('arrow',26)}</span><span class="g-sq"></span><i>then</i><span class="g-go">Go!</span>`, title: 'Set up a chain reaction',
      text: 'Tap an animal in your hand, then tap a square to place it. When you\'re ready, press Go and watch!' },
    { art: `<span class="g-wall"></span><span>${art('cat',44)}</span><span>${icon('snow',34)}</span>`, title: 'Good to know',
      text: 'Running animals stop at walls and at the edge of the board. An animal touching two animals it fears freezes until one of them moves away.' },
  ];
  // The castle's first level brings in cheese and hints (Matt): its card gives the gift, once.
  const CHEESE_CARD = { art: `<span>${icon('cheese',44)}</span><span class="g-gift">+${CHEESE_GIFT}</span><span>${icon('arrow',26)}</span><span class="g-go">Hint</span>`, title: 'Cheese!',
    text: `Welcome to the castle! Here are ${CHEESE_GIFT} cheese to start. From here on, hints cost cheese: ${HINT_PRICE[0]} shades where an animal goes, and ${HINT_PRICE[1]} more shows the exact square. Solve levels without hints to earn more.` };
  // Standoffs (rule 4) aren't a new piece, but a level that needs one on purpose would be unfair without it (Matt):
  // the card shows on the first such level. STANDOFF_AT is that level's index; it's set when the castle is rebuilt.
  const STANDOFF_CARD = { art: `<span>${art('dog',40)}</span><span>${icon('arrow',22)}</span><span class="g-sq"></span><span class="g-flip">${icon('arrow',22)}</span><span>${art('bear',40)}</span>`,
    title: 'Standoff!', text: 'When two animals run for the same square at the same moment, neither can get in. Both stop and stay put.' };
  const STANDOFF_AT = 65;    // level 66, the first standoff on purpose (LevelsTest checks it)
  const NEW_CARDS = {
    12: { art: scares('lion','bear'), title: 'New animal: the lion!', text: 'Lions scare bears.' },
    25: { art: `<div class="g-row">${scares('elephant','lion')}</div><div class="g-row">${scares('mouse','elephant')}</div>`, title: 'New animal: the elephant!',
          text: 'Elephants scare lions. And elephants are scared of mice!' },
    500: { art: `<span>${art('dog',44)}</span><span>${icon('arrow',26)}</span><span class="g-turn"><svg viewBox="0 0 24 24">${[2.4,7.6,12.8].map((y,k)=>`<path d="M4.5 ${y+6.4} L12 ${y} L19.5 ${y+6.4} L19.5 ${y+10.2} L12 ${y+3.8} L4.5 ${y+10.2} Z" opacity="${[1,.72,.45][k]}"/>`).join('')}</svg></span>`, title: 'New: turn tiles!',
           text: 'An animal that runs onto a turn tile turns and runs the way its arrows point. You can\'t put animals on them.' },
    800: { art: `<span>${art('mouse',44)}</span><span>${icon('arrow',26)}</span><span class="g-trap">${trapSvg('set')}</span>`, title: 'New: mousetraps!',
           text: 'A mousetrap catches Pip, but other animals can run over it safely. You can\'t put animals on traps.' },
    807: { art: `<span>${art('cat',40)}</span><span>${icon('arrow',22)}</span><span class="g-trap">${trapSvg('sprung')}</span><span>${art('mouse',40)}</span>`, title: 'Sprung traps are safe!',
           text: 'When another animal runs over a trap, it snaps shut. After that, it\'s safe for Pip.' },
    950: { art: `<span>${art('mouse',40)}</span><span>${icon('arrow',22)}</span><span class="g-door">${trapdoorSvg()}</span><span class="g-door">${trapdoorSvg()}</span><span>${icon('arrow',22)}</span>`, title: 'New: trapdoors!',
           text: 'Trapdoors come in pairs. An animal that runs onto one drops through and comes out of the other, still running the same way. You can\'t put animals on trapdoors.' },
  };
  // The finale: clearing the Tower top, the top of the castle. A card says so, and that more is on the way beyond the castle (Matt).
  const FINALE_CARD = { art: `${KINGDOM_SCENE}`, title: 'Pip made it to the top!',
    text: 'From the top of the tower, Pip can see the whole kingdom: forests, rivers and hills, all the way to the sea. The dream came true, thanks to you! And a door up here leads beyond the castle, to more adventures.' };
  function showGuide(cards, done) {
    let k = 0;
    const close = () => { $('guide').classList.remove('show'); if (done) done(); };
    const draw = () => {
      const c = cards[k];
      $('guideArt').innerHTML = c.art; $('guideTitle').textContent = c.title; $('guideText').textContent = c.text;
      $('guideDots').innerHTML = cards.length > 1 ? cards.map((_, j) => `<b class="${j === k ? 'on' : ''}"></b>`).join('') : '';
      $('guideNext').textContent = k < cards.length - 1 ? 'Next' : (cards.includes(INTRO[0]) ? "Let's play!" : 'Got it');
      $('guideSkip').hidden = cards.length < 2 || k === cards.length - 1;
    };
    $('guideNext').onclick = () => { if (k < cards.length - 1) { k++; draw(); } else close(); };
    $('guideSkip').onclick = close;
    draw(); $('guide').classList.add('show');
  }
  // A level that brings in something new shows its card every time you open it, so someone who skipped it,
  // or came back later, can read it again. The same goes for the finale card: once the Tower top is cleared,
  // opening its last level (1100) shows it again (Matt's review of #66).
  function showNewCard(i) {
    const top = ROOMS.length - 1;
    // level 1: the story, then how to play (also the very first time); a floor's first level: its line first
    if (i === 0) return showGuide(STORY.concat(INTRO), () => store.set('cm_intro', true));
    const lead = FLOOR_LINES[i] ? [floorCard(i)] : [];
    if (NEW_CARDS[i]) showGuide(lead.concat(NEW_CARDS[i]));
    else if (i === CHEESE_FROM) showGuide(lead.concat(CHEESE_CARD), () => { if (!store.get('cm_gift', false)) { store.set('cm_gift', true); addCheese(CHEESE_GIFT); } });
    else if (STANDOFF_AT !== null && i === STANDOFF_AT) showGuide([STANDOFF_CARD]);
    else if (!DEMO && i === room(top).end - 1 && roomCleared(top)) showGuide([FINALE_CARD]);
    else if (lead.length) showGuide(lead);
  }

  // The level's name above the board, after its number ("102 · Pantry Ledger": players and testers go by the number,
  // and the header has no Level button any more): the crown on a boss or the flame on an extra-hard level before it,
  // a tick after it once solved.
  function levelTitle() {
    const h = $('lvlName'); h.innerHTML = (isBoss(li) ? icon('crown', 20) : isHard(li) ? icon('flame', 20) : '') + `<b class="lvnum">${li + 1} · </b>` + '<span></span>' + (isDone(li) ? '<span class="tick">✓</span>' : '');
    h.querySelector('span').textContent = L.name;
  }
  // The room bar under the header: one segment per level in the room, filled up to where you are (your place in the
  // room, not levels solved, since developer mode can skip around), with a crown at the end of a room that ends in a
  // boss and a door otherwise. "Boss next!" on the level before a boss. Clearing a room fills it with a shine.
  function renderRoomBar(full) {
    const r = room(roomIndexOf(li)), n = r.end - r.start, at = li - r.start, boss = isBoss(r.end - 1);
    let h = '<span class="rb-track">';
    for (let k = 0; k < n; k++) h += `<b class="${full || k < at ? 'on' : k === at ? 'cur' : ''}"></b>`;
    h += '</span>' + (boss && at === n - 2 && !full ? '<span class="rb-next">Boss next!</span>' : '');
    h += `<span class="rb-end${boss ? ' boss' : ''}">${icon(boss ? 'crown' : 'door', 16)}</span>`;
    const bar = $('roomBar'); bar.innerHTML = h; bar.classList.toggle('full', !!full);
  }
  function load(i, quiet){   // quiet: don't show the level's card (the map is about to open over it)
    if(!isOpen(i)) i=unlockedUpTo();
    clearTimeout(timer); clearTimeout(backTimer); leaveDaily();
    li=i; store.set('cm_level',li); L=LEVELS[li]; mapFromHome = false;
    const saved = solved[levelKey(L)];
    goes = 0; checkedAt = null; placed = Array.isArray(saved) ? saved.map(p=>({...p})) : []; selected=0; mode='edit'; hintPlan=null; selPlaced=null; hints = hintBook[levelKey(L)] || { h: L.solution.map(() => 0), c: L.solution.map(() => false) }; hintShown = helpUsed(hints);
    levelTitle();
    const boss = isBoss(li);
    const areaName = AREAS[areaOf(li)].name;
    $('tip').textContent = L.tip || (isHard(li) ? `Extra hard: one of the toughest puzzles ${areaName === 'Outside' ? 'outside the castle' : (areaName === 'Cellars' ? 'in the cellars' : 'on the ' + areaName.toLowerCase())}.` : boss ? `Boss level: the toughest puzzle ${areaName === 'Outside' ? 'outside the castle' : (areaName === 'Cellars' ? 'in the cellars' : 'on the ' + areaName.toLowerCase())}.`
      : L.inv.length>1 ? `Place your ${L.inv.length} animals, then press Go.` : 'Get Pip into the hole.');
    $('tip').classList.toggle('boss', boss); $('tip').classList.remove('hinting');
    { const j = hints.h.map((n, k) => n > 0 && !hints.c[k] ? k : -1).filter(k => k >= 0).pop(); if (j !== undefined) { $('tip').textContent = `Hint: ${hintText(j, hints.h[j])}`; $('tip').classList.add('hinting'); } }
    showCheese(); renderRoomBar();
    renderDots(); buildBoard(); renderTray(); renderAnimals(); updateButtons();
    if (!quiet) showNewCard(li);
  }

  function buildBoard(){
    const b=$('board'); const W=L.w+2, H=L.h+2;
    const maxW = Math.min(window.innerWidth - 28, 492);
    // The board takes the height the other rows leave, so the level screen fits a phone without scrolling
    // (tools/screens/fit.js checks 390x664 and 360x640). The text keeps its size; the board shrinks.
    const app = b.closest('.app'), cs = getComputedStyle(app), wrap = b.parentElement;
    const rows = [...app.children].filter(e => e !== wrap && e.getClientRects().length);
    const outer = e => { const m = getComputedStyle(e); return e.offsetHeight + parseFloat(m.marginTop) + parseFloat(m.marginBottom); };   // margins count (the room bar tucks into the spacing on short screens)
    const others = rows.reduce((n, e) => n + outer(e), 0) + parseFloat(cs.rowGap) * rows.length + parseFloat(cs.paddingTop) + parseFloat(cs.paddingBottom);
    const maxH = Math.max(200, window.innerHeight - others - 4);
    const ef = (L.w>7||L.h>7) ? 0.3 : 1;
    cell = Math.floor(Math.min(maxW/(L.w+2*ef), maxH/(L.h+2*ef)));
    edge = Math.round(cell*ef);
    b.style.width=(cell*L.w+2*edge)+'px'; b.style.height=(cell*L.h+2*edge)+'px';
    // dress the board for the room this level is in
    const theme = BOARDS[daily ? daily.look : room(roomIndexOf(li)).name];
    ['--floor-a','--floor-b','--stone-l','--stone','--stone-d'].forEach((v,k)=> theme ? b.style.setProperty(v, theme[k]) : b.style.removeProperty(v));
    boardTheme = theme && theme[5] ? ` walls-${theme[5]}` : '';
    b.className='board edit armed' + boardTheme;
    const walls=new Set(L.walls.map(w=>w.join(',')));
    const turns=new Map((L.turns||[]).map(t=>[t[0]+','+t[1], t[2]]));   // turn tiles: square -> arrow (0 up, 1 right, 2 down, 3 left)
    const traps=new Map((L.traps||[]).map((t,k)=>[t[0]+','+t[1], k]));
    const doors=new Set((L.trapdoors||[]).map(t=>t[0]+','+t[1]));   // trapdoors: one linked pair   // mousetraps: square -> index (the engine reports sprung traps by index)
    let html='';
    for(let y=-1;y<=L.h;y++) for(let x=-1;x<=L.w;x++){
      const side = (v,n) => v<0||v>=n;
      const pos=`left:${x<0?0:P(x)}px;top:${y<0?0:P(y)}px;width:${side(x,L.w)?edge:cell}px;height:${side(y,L.h)?edge:cell}px`;
      const border = x<0||y<0||x>=L.w||y>=L.h;
      if(x===L.hole[0]&&y===L.hole[1]){
        const side = border ? (y<0?'t':y>=L.h?'b':x<0?'l':'r') : `in ${(x+y)%2?'alt':''}`;
        html+=`<div class="tile hole ${side}" style="${pos}"><i></i></div>`;
      } else if(border) html+=`<div class="tile border" style="${pos}"></div>`;
      else if(walls.has(x+','+y)) html+=`<div class="tile floor ${(x+y)%2?'alt':''}" style="${pos}"><div class="tile wall" style="left:4%;top:4%;width:92%;height:92%;position:absolute"></div></div>`;
      else if(turns.has(x+','+y)) html+=`<div class="tile floor turn ${(x+y)%2?'alt':''}" data-x="${x}" data-y="${y}" style="${pos}"><span class="mark" style="transform:rotate(${turns.get(x+','+y)*90}deg)"><svg viewBox="0 0 24 24">${[2.4,7.6,12.8].map((y,k)=>`<path d="M4.5 ${y+6.4} L12 ${y} L19.5 ${y+6.4} L19.5 ${y+10.2} L12 ${y+3.8} L4.5 ${y+10.2} Z" opacity="${[1,.72,.45][k]}"/>`).join('')}</svg></span></div>`;
      else if(doors.has(x+','+y)) html+=`<div class="tile floor trapdoor ${(x+y)%2?'alt':''}" data-x="${x}" data-y="${y}" style="${pos}"><span class="mark">${trapdoorSvg()}</span></div>`;
      else if(traps.has(x+','+y)) html+=`<div class="tile floor trap ${(x+y)%2?'alt':''}" data-k="${traps.get(x+','+y)}" style="${pos}"><span class="mark">${trapSvg('set')}${trapSvg('sprung')}</span></div>`;
      else html+=`<div class="tile floor placeable ${(x+y)%2?'alt':''}" data-x="${x}" data-y="${y}" style="${pos}"></div>`;
    }
    b.innerHTML=html;
    b.querySelectorAll('.placeable').forEach(t=>t.onclick=()=>tapCell(+t.dataset.x,+t.dataset.y));
  }

  // Shows which traps are sprung after step f of a run (none at the start).
  function setTraps(res, f){
    const sprung = new Set(); for (let k = 0; k <= f; k++) ((res && res.snaps || [])[k] || []).forEach(t => sprung.add(t));
    $('board').querySelectorAll('.tile.trap').forEach(t => { t.classList.remove('snap'); t.classList.toggle('sprung', sprung.has(+t.dataset.k)); });
  }
  // Cartoon stars bursting out of a square.
  function stars(x, y, count){
    const s = document.createElement('div'); s.className = 'stars';
    s.style.cssText = `left:${P(x)}px;top:${P(y)}px;width:${cell}px;height:${cell}px`;
    for (let k = 0; k < count; k++) { const a = (k / count) * Math.PI * 2 - Math.PI / 2, i = document.createElement('i');
      i.style.setProperty('--sx', `${Math.round(Math.cos(a) * cell * 0.85)}px`); i.style.setProperty('--sy', `${Math.round(Math.sin(a) * cell * 0.85)}px`);
      i.innerHTML = `<svg viewBox="0 0 24 24">${ICONS.sparkle}</svg>`; s.appendChild(i); }
    $('board').appendChild(s); setTimeout(() => s.remove(), 900);
  }

  function occupied(x,y){ return L.fixed.some(a=>a.x===x&&a.y===y) || placed.some(a=>a.x===x&&a.y===y); }
  function remaining(){ const inv=[...L.inv]; placed.forEach(p=>{ const k=inv.indexOf(p.t); if(k>=0) inv.splice(k,1); }); return inv; }

  function tapCell(x,y){
    if(mode==='failed') backToStart();
    if(mode!=='edit') return;
    if(occupied(x,y)) return;
    const rem=remaining();
    if(!rem.length){ toast('All your animals are placed. Tap one twice to pick it up.'); return; }
    if (isSwept(x, y)) { toast('No animal goes on a swept square.'); return; }
    const want = revealedSquares().find(s=>s.x===x&&s.y===y);
    // placing an animal leaves nothing picked: you pick the next one yourself (Matt: it shouldn't pick it for you)
    if (selected === null && !(want && rem.includes(want.t))) { toast('Pick an animal from your tray first.'); return; }
    const t = want && rem.includes(want.t) ? want.t : rem[Math.max(0, Math.min(selected, rem.length-1))];
    placed.push({t,x,y}); selected=null; selPlaced=null; Sound.place(); Native.haptic('place');
    renderTray(); renderAnimals(); updateButtons();
  }

  function renderTray(){
    const rem=remaining(); const tr=$('tray');
    if(!L.inv.length){ tr.innerHTML='<span class="empty">No animals to place.</span>'; return; }
    tr.innerHTML = '<div class="lbl">Your animals</div>' + rem.map((t,i)=>`<div class="piece ${i===selected&&selPlaced===null?'sel':''}" data-i="${i}">${art(t,40)}</div>`).join('')
      + placed.map(p=>`<div class="piece used">${art(p.t,40)}</div>`).join('');
    tr.querySelectorAll('.piece:not(.used)').forEach(p=>p.onpointerdown=e=>startDrag(e,{t:rem[+p.dataset.i], tray:+p.dataset.i}));
    $('board').classList.toggle('armed', mode==='edit' && rem.length>0 && selected!==null);
  }

  function renderAnimals(frame){
    const b=$('board'); b.querySelectorAll('.animal').forEach(e=>e.remove()); animalEls={};
    const list = frame || [...L.fixed.map(a=>({...a})), ...placed.map(a=>({...a, placed:true}))];
    list.forEach((a,i)=>{
      const el=document.createElement('div');
      const pi0 = a.placed ? placed.findIndex(p=>p.x===a.x&&p.y===a.y) : -1;
      el.className='animal'+(a.placed&&mode==='edit'?' placed':'')+(a.placed&&mode==='edit'&&pi0===selPlaced?' sel':'');
      el.style.width=el.style.height=cell+'px';
      el.style.transform=`translate(${P(a.x)}px,${P(a.y)}px)`;
      el.innerHTML=`<span>${art(a.t,Math.round(cell*0.84))}</span>`;
      if(a.placed&&mode==='edit'){ const pi=placed.findIndex(p=>p.x===a.x&&p.y===a.y); el.onpointerdown=e=>startDrag(e,{t:a.t, placedIdx:pi, el}); }
      b.appendChild(el); animalEls[a.id!=null?a.id:i]=el;
    });
    drawHints();
  }

  function updateButtons(){
    $('goBtn').disabled = mode==='running' || mode==='replay';
    const free = freeHints(li), edit = mode === 'edit' || mode === 'failed';
    $('controls').classList.toggle('outside', free && !daily);
    // under each help button: "free", a held count ("x3"), the price, or "ad" when neither is enough
    const sub = (kind, price) => free ? 'free' : held[kind] ? `x${held[kind]}` : cheese >= price ? `${price} ${icon('cheese', 14)}` : offersAds() ? `${icon('play', 11)} ad` : `${price} ${icon('cheese', 14)}`;
    const btn = (id, ic, name, kind, price, off, note) => { const b = $(id); b.disabled = off;
      const s = note !== undefined ? note : off ? '' : sub(kind, price);
      b.innerHTML = `<span class="hi">${icon(ic, 22)}</span>${name}<small class="${!off && !free && !held[kind] && cheese < price && offersAds() ? 'ad' : ''}">${s}</small>`; };
    const j = hintTarget(), price = j === null ? 0 : hintPrice(j);
    btn('hintBtn', 'bulb', 'Hint', 'hint', price, !edit || !price);
    const sameBoard = checkedAt !== null && checkedAt === boardNow();
    btn('checkBtn', 'checked', 'Check', 'check', CHECK_PRICE, !edit || !placed.length || sameBoard, sameBoard ? 'checked' : undefined);
    btn('sweepBtn', 'broom', 'Sweep', 'sweep', SWEEP_PRICE, !edit || !!hints.s, hints.s ? 'done' : undefined);
    $('resetBtn').disabled = mode==='running' || mode==='replay' || (mode==='edit' && !placed.length);
    $('goBtn').textContent = mode==='running' ? 'Running…' : 'Go!';
  // a daily that's solved or out of runs can't be played again
    if (daily && mode !== 'running' && dailyOver()) $('goBtn').disabled = $('resetBtn').disabled = true;
  }

  // Shows step f of a run (moving every animal from where it was at step f-1). The animals glide for
  // `glide` ms, which matches the time between steps.
  function showStep(res, f, glide){
    $('board').style.setProperty('--glide', `${Math.round(glide)}ms`);
    const prev=res.frames[f-1], cur=res.frames[f];
    const stuckNow=new Set((res.bumps||[])[f]||[]), stuckBefore=new Set((res.bumps||[])[f-1]||[]);
    let voice=null, bumped=false, turned=false;
    const dropped=new Set((res.drops||[])[f]||[]);
    cur.forEach(a=>{
      const el=animalEls[a.id]; const p=prev[a.id];
      if(dropped.has(a.id)){ dropThrough(el, a, glide); return; }
      el.style.transform=`translate(${P(a.x)}px,${P(a.y)}px)`;
      const startedMoving = (p.x!==a.x||p.y!==a.y) && (f===1 || (res.frames[f-2][a.id].x===p.x && res.frames[f-2][a.id].y===p.y));
      if(startedMoving){ el.classList.remove('scared'); void el.offsetWidth; el.classList.add('scared'); voice = a.t; }
      el.classList.toggle('stuck', stuckNow.has(a.id));
      if(stuckNow.has(a.id) && !stuckBefore.has(a.id)){ el.classList.remove('bump'); void el.offsetWidth; el.classList.add('bump'); bumped=true; }
      if(a.gone) setTimeout(()=>el.classList.add('gone'),140);
      // ran onto a turn tile: the tile flashes as it turns the animal
      if((p.x!==a.x||p.y!==a.y) && !a.gone){ const t=$('board').querySelector(`.tile.turn[data-x="${a.x}"][data-y="${a.y}"]`);
        if(t){ t.classList.remove('flash'); void t.offsetWidth; t.classList.add('flash'); turned=true; } }
    });
    // a set mousetrap snaps: any other animal springs it and keeps going; the mouse gets caught by the tail
    ((res.snaps||[])[f]||[]).forEach(k=>{ const t=$('board').querySelector(`.tile.trap[data-k="${k}"]`); if(!t) return;
      t.classList.add('sprung'); t.classList.remove('snap'); void t.offsetWidth; t.classList.add('snap');
      const caught = res.caught && f===res.frames.length-1 && cur[0].x===L.traps[k][0] && cur[0].y===L.traps[k][1];
      stars(L.traps[k][0], L.traps[k][1], caught ? 6 : 4); Sound.snap(); if (mode !== 'replay') Native.haptic('snap');
      if(caught){ const m=animalEls[cur[0].id]; m.classList.add('caught'); m.insertAdjacentHTML('beforeend', `<i class="snapbar"><svg viewBox="0 0 24 8" preserveAspectRatio="none"><path d="M2 1.5V6.5H22V1.5" fill="none" stroke="#4d535c" stroke-width="2.2" stroke-linejoin="round"/></svg></i>`); voice=null; }
    });
    if(turned) Sound.turn();
    if(voice) Sound.scared(voice);
    if(bumped) Sound.bump();
  }
  // Rule 9: the animal glides onto the trapdoor it ran onto, shrinking into it, and grows back out of the other one.
  function dropThrough(el, a, glide){
    const out=[a.x,a.y], into=L.trapdoors.find(t=>t[0]!==a.x||t[1]!==a.y);
    el.classList.remove('stuck');
    el.style.transform=`translate(${P(into[0])}px,${P(into[1])}px) scale(.2)`;
    $('board').querySelectorAll('.tile.trapdoor').forEach(t=>{ t.classList.remove('flash'); void t.offsetWidth; t.classList.add('flash'); });
    Sound.drop();
    setTimeout(()=>{ el.style.transition='none'; el.style.transform=`translate(${P(out[0])}px,${P(out[1])}px) scale(.2)`; void el.offsetWidth;
      el.style.transition=''; el.style.transform=`translate(${P(out[0])}px,${P(out[1])}px)`; }, glide*0.5);
  }
  const showStart = res => { setTraps(res, 0); renderAnimals(res.frames[0].map(a=>({...a, placed: a.id>=L.fixed.length}))); };

  // Plays a whole run, then calls done.
  function animate(res, stepMs, done){
    showStart(res);
    let f=1;
    const tick=()=>{
      if(f>=res.frames.length){ timer=null; done(); return; }
      showStep(res, f++, stepMs()*0.9);
      timer=setTimeout(tick, stepMs());
    };
    timer=setTimeout(tick, stepMs());
  }

  let lastRun = null;   // the winning run, for the instant replay
  let goes = 0;         // Go presses since the level was opened (for the level stats)
  function go(){
    if(mode==='running' || mode==='won' || mode==='replay') return;
    if (daily) { if (dailyOver()) return; daily.rec.runs++; saveDaily(); dailyTip(); }   // every Go uses one of the daily's runs
    clearTimeout(backTimer);
    clearHint();
    mode='running'; updateButtons(); renderTray();
    $('board').className='board running' + boardTheme;
    Sound.go();
    const res = simulate(L, placed);
    lastRun = res; goes++;
    animate(res, ()=>170, ()=>finish(res));
  }

  // Instant replay: a replay screen with play/pause and 1x or half speed at the bottom. It opens paused at
  // the start, at half speed.
  const rp = { f: 1, playing: false, slow: true };
  const rpStep = () => rp.slow ? 340 : 170;
  function rpShow(){
    $('playBtn').innerHTML = rp.playing ? `${icon('pause', 18)} Pause` : rp.f >= lastRun.frames.length ? `${icon('again', 18)} Again` : `${icon('play', 18)} Play`;
    $('speed1').classList.toggle('on', !rp.slow); $('speedHalf').classList.toggle('on', rp.slow);
  }
  function rpTick(){
    if(rp.f >= lastRun.frames.length){ rp.playing=false; rpShow(); return; }
    showStep(lastRun, rp.f++, rpStep()*0.9);
    timer=setTimeout(rpTick, rpStep());
  }
  function rpPlay(){
    if(rp.playing){ rp.playing=false; clearTimeout(timer); rpShow(); return; }
    if(rp.f >= lastRun.frames.length){ rp.f=1; showStart(lastRun); }
    rp.playing=true; rpShow(); timer=setTimeout(rpTick, 120);
  }
  function replay(){
    if(!lastRun || mode!=='won') return;
    clearTimeout(timer);
    $('win').classList.remove('show');
    mode='replay';
    document.body.classList.add('replaying');
    $('board').className='board running' + boardTheme;
    rp.f=1; rp.playing=false; rp.slow=true;
    showStart(lastRun); rpShow();
  }
  function endReplay(){
    if(mode!=='replay') return;
    clearTimeout(timer); rp.playing=false;
    document.body.classList.remove('replaying');
    // back on the last step of the run, then the win card again
    renderAnimals(lastRun.frames[lastRun.frames.length-1].map(a=>({...a, placed: a.id>=L.fixed.length})));
    setTraps(lastRun, lastRun.frames.length-1);
    mode='won'; updateButtons();
    $('win').classList.add('show');
  }

  let clearedRoom;   // set when the last win cleared a room: the map then plays the door opening
  function confetti(card = $('win').querySelector('.card')){
    for (let k=0;k<26;k++){ const c=document.createElement('span'); c.className='confetti';
      c.innerHTML=[`<svg width="12" height="18"><rect width="12" height="18" rx="2" fill="#a8353a"/></svg>`, icon('sparkle', 18), icon('cheese', 18), `<svg width="14" height="14"><circle cx="7" cy="7" r="7" fill="#2f4f8f"/></svg>`, `<svg width="16" height="10"><rect width="16" height="10" rx="2" fill="#7a9a4a"/></svg>`][k%5]; c.style.left=`${Math.random()*100}%`;
      c.style.animationDelay=`${300+Math.random()*700}ms`; card.appendChild(c); setTimeout(()=>c.remove(),3000); }
  }

  // Why a run failed, and how long to leave the board before it goes back to the start.
  function failNote(res){
    const last=(res.bumps||[])[res.frames.length-1]||[];
    return [res.caught ? 'Pip got caught!'
        : res.loop ? 'The animals are stuck going back and forth.'
        : last.length ? 'Stuck! Two animals tried to move into the same square.'
        : 'Pip is still in the castle.', last.length || res.caught ? 2600 : 1400];
  }
  function finish(res){
    if (daily) return finishDaily(res);
    if(res.win){
      mode='won';
      const rIdx = roomIndexOf(li), wasCleared = roomCleared(rIdx), first = !isDone(li);
      solved[levelKey(L)] = placed.map(p=>({t:p.t,x:p.x,y:p.y})); store.set('cm_solved',solved); levelTitle();
      renderDots(); Native.haptic('win');
      if (first) Native.signal('Level.solved', { level: li + 1, goes, hintSteps: hints.h.reduce((a, b) => a + b, 0) });
      reportAchievements(); startAds();
      const last = li===LEVELS.length-1, cleared = !wasCleared && roomCleared(rIdx);
      // Cheese for a first solve: 1 with no hints (3 on a boss level), none with; +2 for clearing a room.
      const paid = hasCheese(li), forLevel = paid && first && !hintShown ? (isBoss(li) ? 3 : 1) : 0, earned = forLevel + (paid && cleared ? 2 : 0);
      if (earned) setTimeout(() => addCheese(earned), 600);
      const cheeseLine = !first || !paid ? '' : earned ? ` +${earned} cheese` + (cleared && forLevel ? ` (${forLevel} + 2 for the room)` : cleared ? ' for the room' : '')
        : ' Solve without hints to earn cheese.';
      const badge = isBoss(li) ? icon('crown', 40) : isHard(li) ? icon('flame', 40) : '';
      $('winBig').innerHTML = cleared ? badge + icon('door', 72) + icon('sparkle', 30) : badge + art('mouse', 64) + holeArt(70);
      clearedRoom = cleared ? rIdx : undefined;
      $('nextBtn').style.display = cleared ? 'none' : '';
      $('winLevelsBtn').textContent = cleared ? 'Open the door' : 'All levels';
      $('winLevelsBtn').classList.toggle('go', cleared);
      if (cleared) {
        const next = room(rIdx+1), top = rIdx === ROOMS.length - 1;
        $('winTitle').textContent = isBoss(li) ? `Boss beaten! ${room(rIdx).name} cleared!` : `${room(rIdx).name} cleared!`;
        $('winText').textContent = (DEMO && last ? 'The door is open.' : top ? 'The door beyond the castle is open.' : `The door to the ${next.name} is open.`) + cheeseLine + (last && !DEMO ? ' More puzzles are on the way.' : '');
        confetti(); Sound.cheer(); renderRoomBar(true);
        if (top && !DEMO) setTimeout(() => showGuide([FINALE_CARD]), 1200);
      } else {
        Sound.win();
        $('winTitle').textContent = last ? 'Castle cleared!' : isBoss(li) ? 'Boss beaten!' : isHard(li) ? 'Extra hard, solved!' : 'Pip escaped!';
        $('winText').textContent = (last ? 'You finished every level. More puzzles are on the way.' : `Level ${li+1} solved.`) + cheeseLine;
      }
      $('nextBtn').textContent = last ? 'Play again' : 'Next level';
      setTimeout(()=>$('win').classList.add('show'), 350);
    } else {
      mode='failed'; Sound.fail();
      const [msg, wait] = failNote(res); toast(msg);
      backTimer=setTimeout(()=>{ if(mode==='failed') backToStart(); }, wait);
    }
    updateButtons();
  }

  function backToStart(){
    clearTimeout(timer); clearTimeout(backTimer);
    mode='edit'; $('board').className='board edit' + boardTheme;
    setTraps(null, 0); renderTray(); renderAnimals(); updateButtons();
  }
  function reset(){ if (daily && dailyOver()) return; placed=[]; selected=0; selPlaced=null; clearHint(); backToStart(); }

  // Drag and drop (tap still works: tap a tray animal to select it, tap a placed animal to send it back).
  let drag=null;
  function startDrag(e,info){
    if(mode==='failed') backToStart();
    if(mode!=='edit') return;
    e.preventDefault();
    drag={...info, sx:e.clientX, sy:e.clientY, moved:false, ghost:null, target:null};
    document.addEventListener('pointermove',moveDrag,{passive:false});
    document.addEventListener('pointerup',endDrag);
    document.addEventListener('pointercancel',cancelDrag);
  }
  function cellAt(cx,cy){
    const r=$('board').getBoundingClientRect();
    const x=Math.floor((cx-r.left-edge)/cell), y=Math.floor((cy-r.top-edge)/cell);
    if(x<0||y<0||x>=L.w||y>=L.h) return null;
    return {x,y};
  }
  function canDrop(c){
    if(!c) return false;
    if(L.walls.some(w=>w[0]===c.x&&w[1]===c.y)) return false;
    if(c.x===L.hole[0]&&c.y===L.hole[1]) return false;
    if(L.fixed.some(a=>a.x===c.x&&a.y===c.y)) return false;
    if([...(L.turns||[]), ...(L.traps||[]), ...(L.trapdoors||[])].some(t=>t[0]===c.x&&t[1]===c.y)) return false;
    if(isSwept(c.x,c.y)) return false;
    return !placed.some((p,i)=>p.x===c.x&&p.y===c.y&&i!==drag.placedIdx);
  }
  function markTarget(c){
    $('board').querySelectorAll('.floor.target').forEach(t=>t.classList.remove('target','bad'));
    if(!c) return;
    const t=$('board').querySelector(`.floor[data-x="${c.x}"][data-y="${c.y}"]`) || [...$('board').querySelectorAll('.floor')].find(f=>f.style.left===`${P(c.x)}px`&&f.style.top===`${P(c.y)}px`);
    if(t){ t.classList.add('target'); if(!canDrop(c)) t.classList.add('bad'); }
  }
  function moveDrag(e){
    if(!drag) return;
    e.preventDefault();
    if(!drag.moved && Math.hypot(e.clientX-drag.sx,e.clientY-drag.sy)<6) return;
    if(!drag.moved){
      drag.moved=true;
      const g=document.createElement('div'); g.className='ghost';
      g.innerHTML=`<span>${art(drag.t,Math.round(cell*0.9))}</span>`;
      document.body.appendChild(g); drag.ghost=g;
      if(drag.el) drag.el.classList.add('lifted');
      // the hint marks go while dragging; the sweep's stay, so it still shows where to put the animal
      $('board').querySelectorAll('.hint-ring,.hint-area').forEach(e=>e.remove());
    }
    drag.ghost.style.left=e.clientX+'px'; drag.ghost.style.top=e.clientY+'px';
    // aim at the square just above the finger, where the ghost is drawn
    drag.target=cellAt(e.clientX, e.clientY-cell*0.5);
    markTarget(drag.target);
  }
  function stopListening(){
    document.removeEventListener('pointermove',moveDrag);
    document.removeEventListener('pointerup',endDrag);
    document.removeEventListener('pointercancel',cancelDrag);
    if(drag&&drag.ghost) drag.ghost.remove();
    markTarget(null);
  }
  function cancelDrag(){ stopListening(); if(drag&&drag.el) drag.el.classList.remove('lifted'); drag=null; }
  function endDrag(){
    const d=drag; stopListening(); drag=null;
    if(!d) return;
    if(!d.moved){ // a tap
      if(d.tray!=null){ selected=d.tray; selPlaced=null; renderTray(); renderAnimals(); updateButtons(); }
      else if(d.placedIdx!=null){ if (selPlaced===d.placedIdx) { placed.splice(d.placedIdx,1); selPlaced=null; selected=null; } else selPlaced=d.placedIdx;
        renderTray(); renderAnimals(); updateButtons(); }
      return;
    }
    drag=d; const ok=canDrop(d.target); drag=null;
    if(ok){
      if(d.placedIdx!=null){ placed[d.placedIdx]={t:d.t,x:d.target.x,y:d.target.y}; selPlaced=d.placedIdx; }
      else { placed.push({t:d.t,x:d.target.x,y:d.target.y}); selPlaced=null; }
      Sound.place(); Native.haptic('place');
      selected=null;
    } else if(d.placedIdx!=null && !d.target){ placed.splice(d.placedIdx,1); selPlaced=null; } // dragged off the board: back to the tray
    renderTray(); renderAnimals(); updateButtons();
  }

  // Hints are about the animal you've picked (see HINT_PRICE). Each animal in the solution has its patch of
  // board (shaded by the first hint) and its square (lit by the second). Bought hints stay through runs and
  // Reset. The words go in the tip box.
  function plan(){
    if (hintPlan) return hintPlan;
    hintPlan = L.solution.map(s => {
      const k = 3, w = Math.min(k, L.w), h = Math.min(k, L.h);
      // the patch doesn't always centre on the square
      const ax = Math.max(0, Math.min(L.w - w, s.x - (s.x*7 + s.y*3 + li) % w));
      const ay = Math.max(0, Math.min(L.h - h, s.y - (s.x*5 + s.y*11 + li) % h));
      return { ax, ay, w, h };
    });
    return hintPlan;
  }
  const onItsSquare = (p, j) => p.t === L.solution[j].t && p.x === L.solution[j].x && p.y === L.solution[j].y;
  const slotFilled = j => placed.some(p => onItsSquare(p, j));
  const revealedSquares = () => L.solution.filter((_, j) => hints.h[j] >= 2 || hints.c[j]);
  // Which animal of the solution a hint is about: the picked placed animal's own square if it's on one,
  // otherwise a square of its kind that isn't filled yet (one that already has a hint, if there is one).
  function hintTarget(){
    const sol = L.solution, pick = selPlaced !== null ? placed[selPlaced] : null;
    const t = pick ? pick.t : remaining()[Math.max(0, Math.min(selected, remaining().length - 1))];
    // Every animal placed and none picked: the first animal of the solution that isn't on its square yet and
    // still has a hint to give (the tip names it).
    if (!t) { const j = sol.findIndex((_, k) => !slotFilled(k) && hintPrice(k) > 0); return j >= 0 ? j : null; }
    if (pick) { const j = sol.findIndex((_, k) => onItsSquare(pick, k)); if (j >= 0) return j; }
    const open = sol.map((s, k) => s.t === t && !slotFilled(k) ? k : -1).filter(k => k >= 0);
    if (!open.length) return null;
    return open.slice().sort((x, y) => hints.h[y] - hints.h[x])[0];
  }
  const hintPrice = j => hints.c[j] || hints.h[j] >= 2 ? 0 : HINT_PRICE[hints.h[j]];
  function clearHint(){ $('board').querySelectorAll('.hint-ring,.hint-area,.swept,.in-play').forEach(e=>e.remove()); }
  function drawHints(){
    clearHint();
    if(mode!=='edit') return;
    const add = (cls, css, html='') => { const e=document.createElement('div'); e.className=cls; e.style.cssText=css; e.innerHTML=html; $('board').appendChild(e); };
    // after a sweep: the swept squares fade out and the squares still in play glow gold (Matt picked "L", 10 December
    // 2026: marking both reads calmer than greying the swept ones alone)
    const swept = sweptSquares();
    if (swept.length) {
      const out = new Set(swept.map(([x, y]) => x + ',' + y)), taken = new Set(placed.map(p => p.x + ',' + p.y));
      for (const [x, y] of swept) add('swept', `left:${P(x)}px;top:${P(y)}px;width:${cell}px;height:${cell}px`);
      for (const [x, y] of openSquares()) if (!out.has(x + ',' + y) && !taken.has(x + ',' + y))
        add('in-play', `left:${P(x)+cell*.06}px;top:${P(y)+cell*.06}px;width:${cell*.88}px;height:${cell*.88}px`);
    }
    L.solution.forEach((s, j) => {
      if (hints.c[j] || hints.h[j] >= 2) add('hint-ring' + (hints.c[j] ? ' confirmed' : ''), `left:${P(s.x)+cell*.06}px;top:${P(s.y)+cell*.06}px;width:${cell*.88}px;height:${cell*.88}px`, `<b>${art(s.t,20)}</b>`);
      else if (hints.h[j] === 1) { const r = plan()[j]; add('hint-area', `left:${P(r.ax)}px;top:${P(r.ay)}px;width:${cell*r.w}px;height:${cell*r.h}px`); }
    });
  }
  function hintText(j, step){
    const n = NAME[L.solution[j].t], your = L.solution.length > 1 ? 'your ' : 'the ';
    return step >= 2 ? `put ${your}${n} on the glowing square.` : `${your}${n} goes somewhere in the shaded squares.`;
  }
  // Paying for one hint step, check or sweep: a held item first, then cheese. When neither is enough, the "Need
  // more cheese" panel offers an ad or the shop, and once the player has it, again() gives the help they tapped
  // (docs/APP_STORE.md, "The cheese flow"). Developer mode gets help free.
  function payFor(kind, cost, again){
    if (held[kind] > 0) { held[kind]--; saveHeld(); return true; }
    if (cheese >= cost) { addCheese(-cost); return true; }
    if (/*<dev>*/DEV || /*</dev>*/false) return true;
    needCheese(kind, cost, again); return false;
  }
  const saveHints = () => { hintBook[levelKey(L)] = hints; store.set('cm_hints3', hintBook); };
  // Check: how many of the placed animals are on a square of the solution with their kind, never which ones.
  function check(){
    if (mode === 'failed') backToStart();
    if (mode !== 'edit' || !placed.length || checkedAt === boardNow()) { updateButtons(); return; }
    if (!freeHints(li) && !payFor('check', CHECK_PRICE, check)) return;
    checkedAt = boardNow();
    const right = placed.filter(p => L.solution.some(s => s.t === p.t && s.x === p.x && s.y === p.y)).length, n = placed.length;
    $('tip').textContent = n === 1 ? `Check: your animal is ${right ? '' : 'not '}on the right square.`
      : `Check: ${right === n ? 'all' : right ? right : 'none'} of the ${n} animals you placed ${right === 1 ? 'is' : 'are'} on the right square.`;
    $('tip').classList.add('hinting');
    hintShown = true; hints.k = (hints.k || 0) + 1; saveHints();
    Native.signal('Level.check', { level: li + 1, placed: n, right });
    updateButtons();
  }
  // Sweep: greys out about half of the empty squares that no animal goes on (not walls, traps, turn tiles or
  // trapdoors, and never a square of the solution), once per level. Which half is fixed for each level.
  // the squares an animal could go on: not a wall, trap, turn tile, trapdoor, the hole or a fixed animal's square
  function openSquares(){
    const fixed = new Set(L.fixed.map(a => a.x + ',' + a.y));
    const special = new Set([...L.walls, ...(L.turns || []), ...(L.traps || []), ...(L.trapdoors || [])].map(a => a[0] + ',' + a[1]));
    const out = [];
    for (let y = 0; y < L.h; y++) for (let x = 0; x < L.w; x++) { const k = x + ',' + y;
      if (!fixed.has(k) && !special.has(k) && !(x === L.hole[0] && y === L.hole[1])) out.push([x, y]); }
    return out;
  }
  function sweptSquares(){
    if (!hints.s) return [];
    const sol = new Set(L.solution.map(a => a.x + ',' + a.y));
    const free = openSquares().filter(([x, y]) => !sol.has(x + ',' + y));
    const rnd = mulberry([...levelKey(L)].reduce((a, c) => (a * 31 + c.charCodeAt(0)) | 0, 7));
    for (let k = free.length - 1; k > 0; k--) { const m = Math.floor(rnd() * (k + 1)); [free[k], free[m]] = [free[m], free[k]]; }
    return free.slice(0, Math.floor(free.length / 2));
  }
  const isSwept = (x, y) => sweptSquares().some(([a, b]) => a === x && b === y);
  function sweep(){
    if (mode === 'failed') backToStart();
    if (mode !== 'edit' || hints.s) { updateButtons(); return; }
    if (!freeHints(li) && !payFor('sweep', SWEEP_PRICE, sweep)) return;
    hints.s = true; hintShown = true; saveHints();
    // any animal of yours on a swept square goes back to the tray
    const back = placed.filter(p => isSwept(p.x, p.y)).length;
    placed = placed.filter(p => !isSwept(p.x, p.y)); selPlaced = null;
    $('tip').textContent = 'Sweep: nothing goes on the faded squares. Every animal goes on a gold one.' + (back ? ` ${back === 1 ? 'One of your animals was' : back + ' of your animals were'} on one, so ${back === 1 ? 'it went' : 'they went'} back.` : '');
    $('tip').classList.add('hinting');
    Native.signal('Level.sweep', { level: li + 1 });
    renderTray(); renderAnimals(); updateButtons();
  }
  function hint(){
    const free = freeHints(li);
    if(mode==='failed') backToStart();
    if(mode!=='edit') return;
    const sol=L.solution, j = hintTarget();
    if (j === null || !hintPrice(j)) { updateButtons(); return; }
    if (!free && !payFor('hint', hintPrice(j), hint)) return;
    hintShown = true;
    if (slotFilled(j)) {
      // already right: the hint confirms it, and this animal needs no more hints
      hints.c[j] = true;
      $('tip').textContent = `Hint: ${sol.length > 1 ? 'your' : 'the'} ${NAME[sol[j].t]} is on the right square.`;
    } else {
      hints.h[j]++;
      if (hints.h[j] >= 2) {
        const s=sol[j];
        // A different animal sitting on the hinted square goes back to the tray.
        const here=placed.findIndex(p=>p.x===s.x&&p.y===s.y);
        if(here>=0 && placed[here].t!==s.t) { placed.splice(here,1); selPlaced=null; }
        // If every animal of the hinted kind is placed somewhere wrong, send one back so it can be placed.
        const onSolution = p => sol.some(q=>q.t===p.t&&q.x===p.x&&q.y===p.y);
        if(!placed.some(p=>p.t===s.t&&p.x===s.x&&p.y===s.y) && !remaining().includes(s.t)){
          let k = selPlaced !== null && placed[selPlaced].t === s.t ? selPlaced : placed.findIndex(p=>p.t===s.t&&!onSolution(p));
          if(k<0) k=placed.findIndex(p=>p.t===s.t);
          if(k>=0) { placed.splice(k,1); selPlaced=null; }
        }
      }
      $('tip').textContent = `Hint: ${hintText(j, hints.h[j])}`;
    }
    $('tip').classList.add('hinting');
    saveHints();
    Native.signal('Level.hint', { level: li + 1, step: hints.c[j] ? 'confirmed' : hints.h[j] >= 2 ? 'square' : 'patch' });
    renderTray(); renderAnimals(); updateButtons();
  }

  // Opens the castle map at the current level's room. After you clear a room (cleared = that room's
  // number) its door swings open and the mouse travels to the next room (see travel).
  function openPicker(cleared){
    $('picker').classList.add('show');
    mouseRoom = roomIndexOf(li);
    const later = (ms, f) => setTimeout(f, ms);
    const openDoor = dw => { dw.classList.remove('to-open'); dw.classList.add('open'); Sound.door();
      for (let k=0;k<8;k++){ const sp=document.createElement('span'); sp.className='spark'; sp.innerHTML=`<svg viewBox="0 0 24 24" width="${k%2?14:18}" height="${k%2?14:18}"><path d="M12 1 L14.6 9.4 L23 12 L14.6 14.6 L12 23 L9.4 14.6 L1 12 L9.4 9.4 Z" fill="${k%2?'#f1e3c2':'#d9a43a'}"/></svg>`;
        const a=k/8*Math.PI*2; sp.style.setProperty('--dx',`${Math.cos(a)*46}px`); sp.style.setProperty('--dy',`${Math.sin(a)*34}px`);
        dw.querySelector('.arch').appendChild(sp); setTimeout(()=>sp.remove(),1300); }
      doorsSeen = [...new Set([...doorsSeen, +dw.dataset.r])]; store.set('cm_doors2', doorsSeen); };
    if (cleared !== undefined) { travel(cleared, openDoor); return; }
    view = { kind:'room', r: mouseRoom }; renderDots();
    const m = $('dots');
    if (!centerOn('.node.cur')) m.scrollTop = 0;
    // The door of a room you've cleared swings open (once).
    const opening = [...m.querySelectorAll('.doorway.to-open')];
    if (opening.length) later(450, () => opening.forEach(openDoor));
    // Your mouse walks the road from the level it last stood on to the current one.
    const from = store.get('cm_map_at', li), walker = m.querySelector('.walker');
    store.set('cm_map_at', li);
    if (walker && from < li && li - from <= 8 && roomIndexOf(from) === roomIndexOf(li)) {
      const at = i => m.querySelector(`.node[data-i="${i}"]`);
      const place = i => { const n=at(i); if (!n) return false; walker.style.left=n.style.left; walker.style.top=n.style.top; return true; };
      walker.style.transition='none'; place(from); walker.offsetWidth; walker.style.transition='';
      let i = from;
      later(opening.length ? 1300 : 450, function step(){
        if (i >= li) { walker.classList.remove('walking'); return; }
        // (stops if you've left the room view meanwhile)
        walker.classList.add('walking'); if (place(++i)) later(280, step);
      });
    }
  }
  // After a room is cleared: its door opens, then the mouse travels to the next room. On the same
  // floor it walks the corridor on the floor's map; to a new floor it first climbs the castle map,
  // then comes up the stairs on the new floor's map. Then the new room opens with the mouse walking
  // in to its first level, picked, with its "Level N" button showing. A tap on the map skips ahead.
  let tripTimers = [], tripSkip = null;
  function endTrip() {
    tripTimers.forEach(clearTimeout); tripTimers = [];
    if (tripSkip) $('dots').removeEventListener('click', tripSkip, true); tripSkip = null;
  }
  // where el's middle is, in px from the top left of box
  const spotIn = (el, box) => { const r = el.getBoundingClientRect(), b = box.getBoundingClientRect(); return { x: r.left - b.left + r.width/2, y: r.top - b.top + r.height/2 }; };
  // a hopping mouse in box that walks through the points (px), then calls done
  function walkMouse(box, pts, px, done) {
    const w = document.createElement('div'); w.className = 'trip-mouse walking'; w.innerHTML = `<span>${art('mouse', px)}</span>`;
    w.style.left = pts[0].x + 'px'; w.style.top = pts[0].y + 'px'; box.appendChild(w);
    let k = 0;
    const step = () => {
      if (++k >= pts.length) { w.classList.remove('walking'); tripTimers.push(setTimeout(() => done(w), 650)); return; }
      const d = Math.hypot(pts[k].x - pts[k-1].x, pts[k].y - pts[k-1].y), ms = d < 1 ? 0 : Math.max(220, d / 0.2);
      w.style.transitionDuration = ms + 'ms'; w.style.left = pts[k].x + 'px'; w.style.top = pts[k].y + 'px';
      tripTimers.push(setTimeout(step, ms));
    };
    w.offsetWidth; tripTimers.push(setTimeout(step, 450));
    return w;
  }
  function travel(cleared, openDoor) {
    endTrip();
    const at = (ms, f) => tripTimers.push(setTimeout(f, ms));
    const m = $('dots'), next = cleared + 1, from = room(cleared);
    view = { kind:'room', r: cleared }; renderDots();
    const dw = m.querySelector(`.doorway[data-r="${cleared}"]`);
    if (dw) { centerOn('.doorway'); at(500, () => openDoor(dw)); }
    if (!roomExists(next)) {   // no next room yet: just the floor's map, as before
      at(1900, () => { view = { kind:'area', a: from.area }; renderDots(); store.set('cm_map_at', LEVELS.length - 1); });
      if (DEMO) at(3000, () => { endTrip(); $('picker').classList.remove('show'); $('demoEnd').classList.add('show'); Sound.cheer(); });
      return;
    }
    const to = room(next), newFloor = to.area !== from.area;
    store.set('cm_map_at', to.start);
    // the new room, with the mouse walking in from the bottom to its first level
    const enterRoom = () => {
      endTrip(); mouseRoom = next; view = { kind:'room', r: next }; renderDots();
      const n = m.querySelector(`.node[data-i="${to.start}"]`); if (!n) return;
      centerOn(`.node[data-i="${to.start}"]`); pickLevel(to.start);
      const w = document.createElement('div'); w.className = 'walker walking'; w.innerHTML = `<span>${art('mouse', 30)}</span>`;
      w.style.transition = 'none'; w.style.left = n.style.left; w.style.top = '100%'; n.parentNode.appendChild(w);
      w.offsetWidth; w.style.transition = 'top 1s linear'; w.style.top = n.style.top;
      setTimeout(() => w.classList.remove('walking'), 1000);
    };
    // the floor's map: along the corridor from the room you cleared, or up the stairs on a new floor
    const floorWalk = () => {
      mouseRoom = cleared; view = { kind:'area', a: to.area }; renderDots();
      const plan = m.querySelector('.plan'), b1 = plan && plan.querySelector(`.plan-room[data-r="${next}"]`);
      if (!b1) return at(800, enterRoom);
      // it ends where the map's mouse stands: the room's top right corner
      const c1 = spotIn(b1, plan), r1 = b1.getBoundingClientRect(), pb = plan.getBoundingClientRect(), end = { x: r1.right - pb.left - 14, y: r1.top - pb.top + 12 }; let pts;
      if (newFloor) {
        const st = m.querySelector('.stairs.down'), p0 = st ? spotIn(st, plan) : { x: c1.x, y: plan.offsetHeight + 20 };
        pts = [p0, { x: c1.x, y: p0.y }, c1, end];
      } else {
        const b0 = plan.querySelector(`.plan-room[data-r="${cleared}"]`), pm = b0 && b0.querySelector('.pr-mouse');
        if (!b0) return at(800, enterRoom);
        const c0 = spotIn(b0, plan), p0 = pm ? spotIn(pm, plan) : c0; if (pm) pm.remove();
        pts = [p0, c0, { x: c1.x, y: c0.y }, c1, end];
      }
      walkMouse(plan, pts, 22, () => enterRoom());
      at(pts.length * 400, () => { plan.querySelectorAll('.plan-room.here').forEach(b => b.classList.remove('here')); b1.classList.add('here'); });
    };
    // the castle map: the mouse climbs from the floor it finished to the new one
    const castleClimb = () => {
      mouseRoom = cleared; view = { kind:'castle' }; renderDots();
      const cut = m.querySelector('.castle-cut'), f0 = cut && cut.querySelector(`.band-floor[data-a="${from.area}"]`), f1 = cut && cut.querySelector(`.band-floor[data-a="${to.area}"]`);
      if (!f0 || !f1) return at(800, floorWalk);
      const pm = f0.querySelector('.pr-mouse'), b = cut.getBoundingClientRect(), r1 = f1.getBoundingClientRect();
      const p0 = pm ? spotIn(pm, cut) : spotIn(f0, cut), p1 = { x: r1.right - b.left - 33, y: r1.bottom - b.top - 27 }, mid = cut.offsetWidth / 2;
      if (pm) pm.remove();
      m.style.scrollBehavior = 'auto'; m.scrollTop = cut.offsetTop + (p0.y + p1.y) / 2 - m.clientHeight / 2; m.style.scrollBehavior = '';
      walkMouse(cut, [p0, { x: mid, y: p0.y }, { x: mid, y: p1.y }, p1], 34, () => floorWalk());
      at(1500, () => { f0.classList.remove('here'); f1.classList.add('here'); });
    };
    at(1900, newFloor ? castleClimb : floorWalk);
    // a tap anywhere on the map skips ahead to the new room
    tripSkip = e => { e.stopPropagation(); e.preventDefault(); enterRoom(); };
    m.addEventListener('click', tripSkip, true);
  }
  const showSound = () => ['soundBtn', 'homeSound'].forEach(id => { $(id).innerHTML = icon(Sound.on ? 'speaker' : 'mute', 20); $(id).classList.toggle('off', !Sound.on);
    $(id).setAttribute('aria-label', Sound.on ? 'Sound on' : 'Sound off'); });
  $('soundBtn').onclick = $('homeSound').onclick = () => { Sound.toggle(); showSound(); };
  showSound();
  // Phones only allow sound after the first tap, so wake the audio up then.
  document.addEventListener('pointerdown', () => Sound.unlock(), { once: true });
  $('lvlBtn').onclick=()=>{ if(mode!=='running' && mode!=='replay') openPicker(); };
  $('replayBtn').onclick=replay;
  // The tester link's thank-you screen: Play again wipes the tester progress and starts over at level 1.
  if (DEMO) {
    $('demoArt').innerHTML = icon('door', 72) + art('mouse', 64) + icon('sparkle', 30);
    $('demoAgain').onclick = () => { try { Object.keys(localStorage).filter(k => k.startsWith(KEY)).forEach(k => localStorage.removeItem(k)); } catch(e) {} location.reload(); };
  }
  $('replayDone').onclick=endReplay;
  $('playBtn').onclick=rpPlay;
  $('speed1').onclick=()=>{ rp.slow=false; rpShow(); };
  $('speedHalf').onclick=()=>{ rp.slow=true; rpShow(); };
  const closePicker = () => { endTrip(); $('picker').classList.remove('show'); if (mapFromHome) { mapFromHome = false; showHome(); } };
  $('closePick').onclick = closePicker;
  $('howTo').onclick=()=>showGuide(INTRO);
  /*<dev>*/
  // Developer mode only (hidden for players). Two taps to confirm.
  $('resetProgress').onclick=()=>{
    const b=$('resetProgress');
    if(!b.classList.contains('armed')){ b.classList.add('armed'); b.textContent='Tap again to erase all progress'; clearTimeout(b._t); b._t=setTimeout(()=>{ b.classList.remove('armed'); b.textContent='Reset progress (testing)'; },3000); return; }
    clearTimeout(b._t); b.classList.remove('armed'); b.textContent='Reset progress (testing)';
    solved={}; store.set('cm_solved',solved); hintBook={}; store.set('cm_hints3',hintBook); cheese=START_CHEESE; store.set('cm_cheese',cheese); store.set('cm_gift',false); dailyLog={}; streak={n:0,last:0,one:DAILY_ONE.join('-')}; solving={...streak}; bestStreak=0; bestSolving=0; saveDaily(); doorsSeen=[]; store.set('cm_doors2',doorsSeen); store.set('cm_map_at',0); $('picker').classList.remove('show'); load(0); toast('Progress erased.');
  };
  /*</dev>*/
  $('picker').onclick=e=>{ if(e.target.id==='picker') closePicker(); };
  $('goBtn').onclick=go; $('resetBtn').onclick=reset; $('hintBtn').onclick=hint; $('checkBtn').onclick=check; $('sweepBtn').onclick=sweep;
  $('resetBtn').innerHTML = icon('again', 24);
  // After a win: back to the level picker instead of the next level. Reloading the level first
  // puts it back in normal play, showing the winning setup, if the picker is closed without choosing.
  $('winLevelsBtn').onclick=()=>{ $('win').classList.remove('show'); const r=clearedRoom; clearedRoom=undefined; load(li, true); openPicker(r); };
  $('nextBtn').onclick=()=>{ $('win').classList.remove('show'); load(li===LEVELS.length-1?0:li+1); };
  let rz; window.addEventListener('resize',()=>{ clearTimeout(rz); rz=setTimeout(()=>{ if(mode==='edit'){ buildBoard(); renderAnimals(); renderTray(); } },150); });
  // The board fits the height the other rows leave; fit it again once the web fonts have loaded, in case the
  // fallback font made a row a different height.
  if (document.fonts && document.fonts.ready) document.fonts.ready.then(() => { if (mode === 'edit') { buildBoard(); renderAnimals(); renderTray(); } });
  /*<dev>*/
  // #dev=<passphrase> turns developer mode on for this browser; #dev=off turns it off.
  async function checkDevLink(){
    const m=/^#dev=(.+)$/.exec(location.hash);
    if(!m) return;
    history.replaceState(null,'',location.pathname+location.search); // don't leave the passphrase in the address bar
    if(DEMO) return;   // no developer mode on the tester link
    const code=decodeURIComponent(m[1]);
    if(code==='off'){ devFlag.set(false); DEV=false; load(Math.min(li,unlockedUpTo())); toast('Developer mode off.'); return; }
    try{
      const buf=await crypto.subtle.digest('SHA-256', new TextEncoder().encode(code));
      const hex=[...new Uint8Array(buf)].map(b=>b.toString(16).padStart(2,'0')).join('');
      if(hex===DEV_HASH){ devFlag.set(true); DEV=true; renderDots(); toast('Developer mode on: every level is open.'); }
    }catch(e){}
  }
  /*</dev>*/

  // The daily puzzle (docs/APP_STORE.md, "Home screen and the daily puzzle"): one puzzle a day from data/dailies.json,
  // kept apart from the castle, played from the home screen's card once the castle gate (level 101) is reached. The
  // dailies are stored in weekday order from a Monday (easy Monday, hard Sunday), so Daily #1 is launch day and must be
  // a Monday. A new puzzle comes at midnight, local time. Each day's puzzle gets 3 runs (each Go is one).
  // The streak counts days played, not days won (Matt, 14 December 2026): today counts as soon as one run ends, solved
  // or not, and only a day with no run at all ends it (or uses a streak saver). Solving today's puzzle earns 1 cheese,
  // or 2 once the streak (today included) is 3 days or more; a day played but not solved earns none.
  // The daily screen has the weekday as its title, no room bar and no Hint: just Reset and Go. Ads ("another run") and
  // streak savers come with the store, so for now they show greyed out as coming soon.
  const DAILY_ONE = [2026, 12, 28];   // Daily #1 (year, month, day): launch day, a Monday (Matt, 14 December 2026)
  const DAILY_RUNS = 3;
  const STREAK_BONUS_AT = 3;   // from this many days in a row, a solved daily gives 2 cheese instead of 1
  const dailyCheese = days => days >= STREAK_BONUS_AT ? 2 : 1;
  const WEEKDAYS = ['Sunday', 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday'];
  // Each weekday's board looks like the part of the castle it's as hard as (Monday the cellars ... Sunday the throne room)
  const DAILY_BOARD = ['Throne room', 'Storeroom', 'Library', 'Chapel', 'Guard room', 'Royal chambers', 'Battlements'];
  /*<dev>*/
  // Developer mode only: ?day=2026-12-16 plays as if today were that day (the time of day stays real), for screenshots
  // and checks.
  const TEST_DAY = (/^(\d{4})-(\d\d)-(\d\d)$/.exec(new URLSearchParams(location.search).get('day') || '') || []).slice(1).map(Number);
  /*</dev>*/
  const clock = () => { const t = new Date();
    return /*<dev>*/DEV && TEST_DAY.length ? new Date(TEST_DAY[0], TEST_DAY[1] - 1, TEST_DAY[2], t.getHours(), t.getMinutes(), t.getSeconds()) : /*</dev>*/t; };
  const dayNo = d => Math.round(Date.UTC(d.getFullYear(), d.getMonth(), d.getDate()) / 864e5);   // whole days, so summer time doesn't matter
  const dateOf = n => new Date(DAILY_ONE[0], DAILY_ONE[1] - 1, DAILY_ONE[2] + n - 1);
  const todayNo = () => dayNo(clock()) - dayNo(dateOf(1)) + 1;
  const dailyOf = n => n >= 1 && n <= DAILIES.length ? DAILIES[n - 1] : null;
  const dailyOpen = () => !DEMO && unlockedUpTo() >= CHEESE_FROM;
  const untilMidnight = () => { const t = clock(), m = new Date(t.getFullYear(), t.getMonth(), t.getDate() + 1);
    const mins = Math.max(1, Math.ceil((m - t) / 60000)), h = Math.floor(mins / 60); return h ? `${h}h ${mins % 60}m` : `${mins}m`; };
  const nextText = () => daily && todayNo() > daily.n ? "Today's puzzle is ready." : dailyOf(todayNo() + 1) ? `Next puzzle in ${untilMidnight()}` : 'New puzzles are on the way.';
  const longDate = d => `${WEEKDAYS[d.getDay()]} ${d.getDate()} ${MONTHS[d.getMonth()]}`;   // "Monday 28 December"
  const runsText = k => `${k} run${k === 1 ? '' : 's'}`;
  // Saved: each daily's runs and result (by the puzzle's layout, like the castle's levels), and the streak:
  // n days played in a row, the last one daily number `last`, counted from the Daily #1 in `one`.
  const ONE = DAILY_ONE.join('-');
  let dailyLog = store.get('cm_daily', {}), streak = store.get('cm_streak', { n: 0, last: 0 });
  // The longest streak ever (Matt, 9 December 2026), so a streak achievement added in a later update still goes to
  // players who already got there.
  let bestStreak = Math.max(store.get('cm_streak_best', 0), streak.n);
  // The solving streak (Matt, 14 December 2026): days solved in a row, the same shape as the streak. The player never
  // sees it; only the streak achievements use it, so they stay about solving. A day played but not solved ends it, as
  // does a missed day (a streak saver keeps it, since it covers a missed day); archive puzzles don't count. Old saves
  // start it from the streak, and its best from the best streak: before 14 December 2026 every streak day was solved.
  let solving = store.get('cm_solve_streak', null) || { ...streak };
  let bestSolving = Math.max(store.get('cm_solve_best', null) ?? store.get('cm_streak_best', 0), solving.n);
  const saveDaily = () => { store.set('cm_daily', dailyLog); store.set('cm_streak', streak);
    bestStreak = Math.max(bestStreak, streak.n); store.set('cm_streak_best', bestStreak);
    store.set('cm_solve_streak', solving); bestSolving = Math.max(bestSolving, solving.n); store.set('cm_solve_best', bestSolving); };
  // Before launch the dailies were played from a placeholder Daily #1 (7 December 2026), so the numbers saved then mean
  // other days now. Progress saved against another Daily #1 starts the daily log again, and the streak keeps its length
  // but carries on from the day before Daily #1, so it shows what it showed and goes on with launch day's puzzle.
  // (A cloud copy from an older version gets the same.) The cheese and the best streak are kept.
  function anchorDaily() {
    if (streak.one === ONE && solving.one === ONE) return;
    const old = streak.n || streak.last || Object.keys(dailyLog).length;
    if (streak.one !== ONE) streak = { n: streak.n || 0, last: 0, one: ONE };
    if (solving.one !== ONE) solving = { n: solving.n || 0, last: 0, one: ONE };
    if (old) { dailyLog = {}; saveDaily(); }
  }
  anchorDaily();
  const setStreak = (n, last) => { streak = { n, last, one: ONE }; };
  // Today counts for the streak (once one run of today's daily has ended, solved or not)
  const countToday = n => { if (streak.last >= n) return; setStreak(streak.last === n - 1 ? streak.n + 1 : 1, n); };
  // Today's daily solved: the solving streak goes on from yesterday's solve, or starts again. A day played but not
  // solved, or missed, leaves a gap, so the next solve starts it again at 1.
  const countSolved = n => { if (solving.last >= n) return; solving = { n: solving.last === n - 1 ? solving.n + 1 : 1, last: n, one: ONE }; };
  const beforeLaunch = () => todayNo() < 1;

  // Game Center achievements (docs/APP_STORE.md, step 3; Matt picked the list, 9 December 2026). Each is worked out
  // from saved progress, never counted as it happens, so one added in a later update also goes to players who had
  // already earned it. Only the phone app sends them (js/native.js): after each win and at launch, the whole list
  // earned so far, and the app skips any Game Center already has. The IDs are fixed for good once they're in App
  // Store Connect: never rename one.
  const FLOOR_IDS = ['outside', 'cellars', 'first_floor', 'second_floor', 'third_floor', 'fourth_floor', 'royal_floor', 'towers', 'top'];
  const bossLevels = () => LEVELS.map((_, i) => i).filter(isBoss);
  const ACHIEVEMENTS = [
    ...FLOOR_IDS.map((id, a) => ['floor.' + id, () => areaCleared(a)]),
    ['boss.first', () => bossLevels().some(isDone)],
    ['boss.all', () => { const b = bossLevels(); return b.length === FLOOR_IDS.length && b.every(isDone); }],
    ['flame.first', () => LEVELS.some((_, i) => isHard(i) && isDone(i))],
    ['flame.ten', () => LEVELS.filter((_, i) => isHard(i) && isDone(i)).length >= 10],
    // a boss solved with no help at all: no hint, check or sweep (hintBook keeps them all)
    ['boss.clean', () => bossLevels().some(i => isDone(i) && !helpUsed(hintBook[levelKey(LEVELS[i])]))],
    ['daily.first', () => bestSolving >= 1],
    // days solved in a row (the solving streak), not days played
    ...[7, 30, 100, 365].map(n => ['streak.' + n, () => bestSolving >= n]),
  ];
  const earnedAchievements = () => DEMO ? [] : ACHIEVEMENTS.filter(([, got]) => got()).map(([id]) => 'pipsqueak.' + id);
  // Nothing is sent before the castle gate (level 100 solved), so Game Center's sign-in never interrupts the Outside;
  // anything earned there (an Outside flame level) arrives at the gate.
  const reportAchievements = () => { if (Native.app && reached() >= 100) Native.achievements(earnedAchievements()); };
  const dailyRec = n => { const k = levelKey(dailyOf(n)); return dailyLog[k] || (dailyLog[k] = { n, runs: 0 }); };
  // the runs are used up (never with the Daily pass: unlimited runs)
  // (each ad watched for another run adds one: r.ads)
  const runsOut = r => !passOwned && r.runs >= DAILY_RUNS + (r.ads || 0);
  const dailyOver = () => daily.rec.won || runsOut(daily.rec);
  // The streak is about to end: the day after its last day was missed, with no run at all (and there was a puzzle that
  // day). Until the player lets it end (or uses a streak saver) it still shows.
  const streakAtRisk = () => streak.n > 0 && !!dailyOf(streak.last + 1) && streak.last < todayNo() - 1;
  // The furthest level reached in the castle (developer mode aside): a daily with a piece the player hasn't met there
  // yet shows that piece's card first.
  const reached = () => { let hi = -1; LEVELS.forEach((_, i) => { if (isDone(i)) hi = i; }); return hi + 1; };
  const PIECE_CARDS = [[l => l.turns, 500], [l => l.traps, 800], [l => l.traps, 807], [l => l.trapdoors, 950]];
  const newPieceCards = l => PIECE_CARDS.filter(([has, at]) => (has(l) || []).length && reached() < at).map(([, at]) => NEW_CARDS[at]);
  // A little calendar page with the day of the month: the daily card's picture.
  const calendarArt = d => `<svg viewBox="0 0 24 24" width="40" height="40" aria-hidden="true"><rect x="2.5" y="4.5" width="19" height="17.5" rx="2.6" fill="#e0cb9c"/>
    <rect x="2.5" y="3.5" width="19" height="17" rx="2.6" fill="#fffaf0"/><path d="M2.5 9 V6.1 A2.6 2.6 0 0 1 5.1 3.5 H18.9 A2.6 2.6 0 0 1 21.5 6.1 V9 Z" fill="#a8353a"/>
    <rect x="6.5" y="1.5" width="2" height="4" rx="1" fill="#857e72"/><rect x="15.5" y="1.5" width="2" height="4" rx="1" fill="#857e72"/>
    <text x="12" y="18.4" text-anchor="middle" font-family="Fredoka, system-ui, sans-serif" font-weight="600" font-size="9.5" fill="#2b1d14">${d.getDate()}</text></svg>`;
  const streakChip = n => `<span class="streak-chip">${icon('paws', 16)}${n}</span>`;

  function renderDailyCard() {
    const n = todayNo(), D = dailyOf(n), open = dailyOpen() && !!D, c = $('homeDaily');
    c.classList.toggle('locked', !open); c.classList.toggle('open', open); $('homeDailyMain').onclick = open ? () => openDaily() : null;
    $('homeDailyAct').innerHTML = '';
    // the archive row, under a dashed line: the last 3 days (a tick on solved ones) and "More", locked without the pass
    const past = archiveDays().slice(0, ARCHIVE_FREE);
    $('homeArch').hidden = !dailyOpen() || !past.length;
    $('homeArch').innerHTML = '<span class="ha-lbl">Archive</span>' + past.map(k => `<span class="ha-chip">#${k}${dayWon(k) ? icon('tick', 14) : ''}</span>`).join('')
      + `<span class="ha-chip more">${dailyPass() ? 'All' : icon('lock', 14) + 'More'}</span>`;
    $('homeArch').onclick = openArchive;
    if (!open) {
      // before launch day: the date it starts; after the last daily in this version: more are coming (with an update)
      const soon = dailyOpen() && beforeLaunch();
      $('homeDailyArt').innerHTML = soon ? calendarArt(dateOf(1)) : icon('lock', 30); $('homeDailyTitle').textContent = 'Daily puzzle';
      $('homeDailyNote').textContent = !dailyOpen() ? 'Opens at the castle gate' : soon ? `Starts on ${longDate(dateOf(1))}` : 'New puzzles are on the way';
      return;
    }
    const r = dailyLog[levelKey(D)] || {};
    $('homeDailyArt').innerHTML = calendarArt(dateOf(n));
    $('homeDailyTitle').innerHTML = `<span class="hd-title">Daily #${n}${streak.n ? ' ' + streakChip(streak.n) : ''}</span>`;
    $('homeDailyNote').innerHTML = `${WEEKDAYS[dateOf(n).getDay()]}<br>Next puzzle in ${untilMidnight()}`;
    $('homeDailyAct').innerHTML = r.won ? `<span class="hd-done">${icon('tick', 20)}</span>Solved` : r.lost || runsOut(r) ? 'Out of runs' : '<button class="hd-play">Play</button>';
  }

  // Today's daily, or (arch) a past one from the archive: that gets 3 runs of its own (Matt, 9 December 2026), even on a
  // day that was lost, and earns no streak or cheese.
  function openDaily(n = todayNo(), arch = false) {
    const D = dailyOf(n); if (!D || !dailyOpen() || (arch && !archiveOpen(n))) return;
    hideHome(); $('archive').classList.remove('show'); homeCard = false; clearTimeout(timer); clearTimeout(backTimer);
    const day = dateOf(n).getDay();
    let rec = dailyRec(n); if (arch) { rec = rec.a || (rec.a = { runs: 0 }); }
    daily = { n, rec, arch, look: DAILY_BOARD[day] };
    L = D; mapFromHome = false; selected = 0; selPlaced = null; hintPlan = null; hintShown = false;
    placed = rec.won && rec.placed ? rec.placed.map(p => ({ ...p })) : [];
    hints = { h: L.solution.map(() => 0), c: L.solution.map(() => false) };
    mode = dailyOver() ? 'won' : 'edit';
    document.body.classList.add('daily');
    $('lvlName').textContent = `${WEEKDAYS[day]}'s puzzle`;
    $('tip').classList.remove('boss', 'hinting'); dailyTip();
    showCheese(); buildBoard(); renderTray(); renderAnimals(); updateButtons();
    if (rec.won) showDailyWin();
    else if (runsOut(rec)) showDailyOut();
    else { const cards = newPieceCards(L); if (cards.length) showGuide(cards); }
  }
  function leaveDaily() {
    if (!daily) return;
    daily = null; document.body.classList.remove('daily');
    ['dailyWin', 'dailyOut'].forEach(id => $(id).classList.remove('show'));
  }
  function dailyTip() {
    const r = daily.rec, left = Math.max(0, DAILY_RUNS + (r.ads || 0) - r.runs);
    $('tip').textContent = `Daily #${daily.n} · ` + (daily.arch ? 'archive · ' : '') + (r.won ? `solved in ${runsText(r.runs)}` : passOwned ? 'unlimited runs (Daily pass)' : left ? (r.ads ? `${left} run${left === 1 ? '' : 's'} left` : `${left} of ${DAILY_RUNS} runs left`) : 'no runs left');
  }
  function finishDaily(res) {
    const r = daily.rec;
    if (res.win) {
      mode = 'won'; r.won = true; r.placed = placed.map(p => ({ t: p.t, x: p.x, y: p.y }));
      if (!daily.arch) { countToday(daily.n); countSolved(daily.n); r.cheese = dailyCheese(streak.n); }
      saveDaily(); dailyTip(); Sound.win(); Native.haptic('win');
      if (!daily.arch) { setTimeout(() => addCheese(r.cheese), 600); Native.signal('Daily.solved', { daily: daily.n, runs: r.runs }); reportAchievements(); }
      setTimeout(() => { showDailyWin(); confetti($('dailyWin').querySelector('.card')); }, 350);
    } else {
      Sound.fail();
      // a run that ended counts the day for the streak, solved or not: the first one says so
      const today = !daily.arch, first = today && streak.last !== daily.n;
      if (today) { countToday(daily.n); saveDaily(); reportAchievements(); }
      const [msg, wait] = failNote(res); toast(first && streak.n > 1 && !runsOut(r) ? `${msg} Your streak is safe for today.` : msg);
      if (!runsOut(r)) { mode = 'failed'; backTimer = setTimeout(() => { if (mode === 'failed') backToStart(); }, wait); }
      else { mode = 'won'; backTimer = setTimeout(showDailyOut, wait); }   // that was the last run
    }
    updateButtons();
  }
  // The result card: also what reopening a solved daily shows.
  function showDailyWin() {
    const r = daily.rec, s = streak.last === daily.n ? streak.n : 0;
    $('dwBig').innerHTML = art('mouse', 64) + holeArt(70);
    $('dwTitle').textContent = `Solved in ${runsText(r.runs)}!`;
    $('dwStreak').innerHTML = `${icon('paws', 26)}<span></span>`;
    $('dwStreak').querySelector('span').textContent = s > 1 ? `${s} days in a row` : 'Day 1 of a new streak';
    const c = r.cheese || 2;   // a daily solved before this rule gave 2
    $('dwCheese').innerHTML = `${icon('cheese', 24)}<span>+${c} cheese${c > 1 ? ', streak bonus' : ''}</span>`;
    $('dwShare').textContent = 'Share'; $('dwNext').textContent = nextText();
    // from the archive: no streak, no cheese and nothing to share, and a way back to the archive
    $('dwStreak').hidden = $('dwCheese').hidden = daily.arch;
    if (daily.arch) { $('dwShare').textContent = 'Daily archive'; $('dwNext').textContent = 'Archive puzzles don\'t count for your streak or earn cheese.'; }
    $('dailyWin').classList.add('show');
  }
  const shareText = () => `${GAME_NAME} Daily #${daily.n}: solved in ${runsText(daily.rec.runs)}, streak ${streak.last === daily.n ? streak.n : 1}`;
  function copyText(t) {
    const old = () => { try { const a = document.createElement('textarea'); a.value = t; a.setAttribute('readonly', ''); a.style.cssText = 'position:fixed;opacity:0';
      document.body.appendChild(a); a.select(); const ok = document.execCommand('copy'); a.remove(); return ok; } catch (e) { return false; } };
    return navigator.clipboard && navigator.clipboard.writeText ? navigator.clipboard.writeText(t).then(() => true, old) : Promise.resolve(old());
  }
  $('dwShare').onclick = () => daily.arch ? (showHome(), openArchive()) : copyText(shareText()).then(ok => { const b = $('dwShare'); b.textContent = ok ? 'Copied!' : "Couldn't copy";
    clearTimeout(b._t); b._t = setTimeout(() => { b.textContent = 'Share'; }, 2000); });
  $('dwHome').innerHTML = icon('home', 18) + ' Home';
  $('dwHome').onclick = () => showHome();
  // Out of runs: first the offer of another run (an ad, with the store), then "Not now" ends the day's puzzle.
  // Reopening it later just says so.
  function showDailyOut() {
    const r = daily.rec;
    $('doBig').innerHTML = art('mouse', 64);
    // today's daily: playing it kept the streak going, solved or not
    const safe = !daily.arch && streak.last === daily.n && streak.n > 1 ? ' Your streak is safe. Come back tomorrow!' : '';
    $('doText').textContent = !r.lost ? "Pip didn't make it out this time." + safe : daily.arch ? `You used all ${r.runs} runs on this puzzle.` : `You used all ${r.runs} runs on today's puzzle.${safe || ' ' + nextText()}`;
    $('doAd').hidden = !!r.lost || !offersAds(); $('doAd').innerHTML = `${icon('play', 16)} Watch an ad for another run`;
    $('doPass').hidden = !!r.lost || passOwned || !sells(); $('doPass').innerHTML = `Daily pass: unlimited runs, forever${prices[PASS] ? `<small>${prices[PASS]}</small>` : ''}`;
    $('doNo').innerHTML = r.lost ? icon('home', 18) + ' Home' : 'Not now';
    $('dailyOut').classList.add('show');
  }
  // an ad watched to the end gives one more run (as many as they like: Matt, 10 December 2026)
  $('doAd').onclick = () => watchAd('run', $('doAd'), () => {
    daily.rec.ads = (daily.rec.ads || 0) + 1; saveDaily();
    $('dailyOut').classList.remove('show'); mode = 'edit'; backToStart(); dailyTip(); updateButtons(); toast('One more run. Go again!'); });
  $('doNo').onclick = () => { const arch = daily.arch; if (!daily.rec.lost) { daily.rec.lost = true; saveDaily(); } showHome(); if (arch) openArchive(); };

  // The archive (docs/APP_STORE.md, "The archive"): every past daily, a month at a time, newest first. Free players can
  // play the last 3 days; the Daily pass (with the store) opens them all. A day solved as that day's daily stays
  // "Solved" without the pass.
  const ARCHIVE_FREE = 3;
  const dailyPass = () => passOwned;   // the Daily pass, from the store (below)
  const MONTHS = ['January', 'February', 'March', 'April', 'May', 'June', 'July', 'August', 'September', 'October', 'November', 'December'];
  const archiveDays = () => { const out = []; for (let k = Math.min(todayNo() - 1, DAILIES.length); k >= 1; k--) out.push(k); return out; };   // newest first
  const archiveOpen = n => n >= 1 && n < todayNo() && !!dailyOf(n) && (dailyPass() || todayNo() - n <= ARCHIVE_FREE);
  const dayWon = n => { const r = dailyLog[levelKey(dailyOf(n))] || {}; return !!(r.won || (r.a && r.a.won)); };
  let arAt = null;   // the month showing: [year, month]
  const monthOf = n => { const d = dateOf(n); return [d.getFullYear(), d.getMonth()]; };
  function openArchive() {
    const days = archiveDays(); if (!dailyOpen() || !days.length) return;
    arAt = monthOf(days[0]); renderArchive(); $('archive').classList.add('show');
  }
  function renderArchive() {
    const days = archiveDays(), first = monthOf(days[days.length - 1]), last = monthOf(days[0]);
    const same = (a, b) => a[0] === b[0] && a[1] === b[1];
    $('arNote').textContent = (dailyPass() ? 'Your Daily pass opens every past puzzle.' : `The last ${ARCHIVE_FREE} days are free.` + (sells() ? ' The Daily pass opens every past puzzle.' : ''))
      + " Archive puzzles don't count for your streak or earn cheese.";
    $('arMonth').textContent = `${MONTHS[arAt[1]]} ${arAt[0]}`;
    $('arPrev').style.visibility = same(arAt, first) ? 'hidden' : ''; $('arNext').style.visibility = same(arAt, last) ? 'hidden' : '';
    $('arList').innerHTML = days.filter(k => same(monthOf(k), arAt)).map(k => {
      const d = dateOf(k), r = (dailyLog[levelKey(dailyOf(k))] || {}), a = r.a || {}, open = archiveOpen(k);
      const right = dayWon(k) ? `<span class="ar-done">${icon('tick', 18)}Solved</span>`
        : !open ? icon('lock', 20) : a.lost || runsOut(a) ? '<span class="ar-out">Out of runs</span>' : '<span class="ar-play">Play</span>';
      return `<div class="ar-row${open || dayWon(k) ? '' : ' locked'}" data-n="${k}"><b>#${k}</b><span class="ar-day">${WEEKDAYS[d.getDay()]} ${d.getDate()} ${MONTHS[d.getMonth()].slice(0, 3)}</span>${right}</div>`;
    }).join('');
    $('arList').querySelectorAll('.ar-row').forEach(row => row.onclick = () => { const k = +row.dataset.n;
      if (archiveOpen(k)) openDaily(k, true); else if (!dayWon(k) && sells()) passCard(); });
    $('arPass').hidden = dailyPass() || !sells(); $('arPass').textContent = 'Daily pass: every past puzzle' + (prices[PASS] ? ' ' + prices[PASS] : '');
  }
  const passCard = () => openShop();
  const stepMonth = k => { const d = new Date(arAt[0], arAt[1] + k, 1); arAt = [d.getFullYear(), d.getMonth()]; renderArchive(); };
  $('arPrev').innerHTML = '&lsaquo;'; $('arNext').innerHTML = '&rsaquo;';
  $('arPrev').onclick = () => stepMonth(-1); $('arNext').onclick = () => stepMonth(1);
  $('arPass').onclick = passCard;
  $('arClose').onclick = () => $('archive').classList.remove('show');
  // ---- The store (docs/APP_STORE.md, step 4 and "The cheese flow") ----
  // Products and what each gives. A kit is two products, because a store can't change one player's price: with the
  // Daily pass (a one-time purchase, so restoring brings the pass back, never the kit's items again) and without it
  // (cheaper, bought again and again); the shop shows the one that fits. Prices always come from the store.
  // The IDs are fixed for good once they're in App Store Connect (tools/app/products.js puts them there).
  const PASS = 'pipsqueak.dailypass';
  const PRODUCTS = {
    'pipsqueak.cheese15': { cheese: 15 },
    'pipsqueak.cheese40': { cheese: 40 },
    'pipsqueak.kit.puzzle.pass': { hint: 8, check: 8, sweep: 3, cheese: 15, pass: true },
    'pipsqueak.kit.puzzle': { hint: 8, check: 8, sweep: 3, cheese: 15 },
    'pipsqueak.kit.explorer.pass': { hint: 15, check: 15, sweep: 5, cheese: 30, pass: true },
    'pipsqueak.kit.explorer': { hint: 15, check: 15, sweep: 5, cheese: 30 },
    'pipsqueak.kit.bundle.pass': { hint: 20, check: 20, sweep: 8, cheese: 60, pass: true },
    'pipsqueak.kit.bundle': { hint: 20, check: 20, sweep: 8, cheese: 60 },
    [PASS]: { pass: true },
  };
  const KITS = [['puzzle', 'Puzzle Kit'], ['explorer', 'Explorer Kit', true], ['bundle', 'Big Bundle']];   // true: "Best value"
  const SAVER_PRICE = 10;   // a streak saver, in cheese (no store product)
  let passOwned = !!store.get('cm_pass', false);
  let ledger = store.get('cm_txns', []);   // every transaction already given, so none is ever given twice
  let prices = {};   // product -> its price as the store shows it
  let shopAfter = null;   // what to do once the player can afford the help they tapped
  let redeeming = false;   // Apple's offer code sheet is open (or just closed): what it brings gets its own card
  const online = () => navigator.onLine !== false;
  /*<dev>*/
  // Developer mode on the website: a pretend store, so the shop can be tried on a preview. Every purchase goes through
  // at once. Release builds strip it, and the app always uses the real store.
  const FAKE_PRICES = { 'pipsqueak.cheese15': '$0.99', 'pipsqueak.cheese40': '$1.99', 'pipsqueak.kit.puzzle.pass': '$2.99', 'pipsqueak.kit.puzzle': '$1.99',
    'pipsqueak.kit.explorer.pass': '$3.99', 'pipsqueak.kit.explorer': '$2.99', 'pipsqueak.kit.bundle.pass': '$5.99', 'pipsqueak.kit.bundle': '$4.99', [PASS]: '$1.99' };
  const fakeStore = DEV && !Native.store.available ? {
    products: ids => Promise.resolve(ids.map(id => ({ id, price: FAKE_PRICES[id] }))),
    buy: id => Promise.resolve({ status: 'purchased', txn: { id: 'fake-' + Date.now() + '-' + Math.random().toString(36).slice(2, 7), product: id } }),
    finish: () => Promise.resolve(true), owned: () => Promise.resolve(passOwned ? [PASS] : []), restore: () => Promise.resolve(passOwned ? [PASS] : []),
    // a code redeemed on the pretend sheet: the Daily pass arrives a moment later, as a transaction does in the app
    redeem: () => { setTimeout(() => { if (grant({ id: 'fake-code-' + Date.now(), product: PASS })) afterGrant(); }, 400); return Promise.resolve({ available: true }); },
  } : null;
  /*</dev>*/
  const Store = /*<dev>*/fakeStore || /*</dev>*/Native.store;
  const storeOn = () => /*<dev>*/!!fakeStore || /*</dev>*/Native.store.available;
  // the Android app has no store or ads yet (docs/APP_STORE.md, "Android"): it leaves out what it can't do. The website
  // keeps the buttons, which say they work in the app.
  const sells = () => storeOn() || !Native.app, offersAds = () => adsOn() || !Native.app;
  const loadPrices = () => storeOn() ? Store.products(Object.keys(PRODUCTS)).then(list => { if (list) list.forEach(p => { prices[p.id] = p.price; }); }) : Promise.resolve();
  const setPass = () => { if (!passOwned) { passOwned = true; store.set('cm_pass', true); } };
  // Gives one confirmed transaction, once: everything is saved before the store is told it's done, so a purchase is
  // never lost, even if the game closes half way.
  function grant(txn) {
    const p = txn && PRODUCTS[txn.product];
    if (!p) return false;
    if (ledger.includes(txn.id)) { Store.finish(txn.id); return false; }
    ['hint', 'check', 'sweep'].forEach(k => { if (p[k]) held[k] += p[k]; });
    saveHeld();
    if (p.cheese) addCheese(p.cheese);
    if (p.pass) setPass();
    ledger.push(txn.id); store.set('cm_txns', ledger);
    Store.finish(txn.id);
    return true;
  }
  // After a purchase, or one that arrived on its own: refresh what's showing, and give the help that was waiting.
  function afterGrant() {
    updateButtons(); showCheese(true);
    if ($('notice').classList.contains('show') && $('ntTitle').textContent === 'Still checking') $('notice').classList.remove('show');
    if ($('shop').classList.contains('show')) renderShop();
    if ($('archive').classList.contains('show')) renderArchive();
    if ($('home').classList.contains('show')) renderDailyCard();
    if (daily && !daily.rec.won && passOwned && $('dailyOut').classList.contains('show')) {
      $('dailyOut').classList.remove('show'); mode = 'edit'; backToStart(); dailyTip(); updateButtons(); toast('Daily pass: unlimited runs. Go again!'); }
    if (shopAfter && shopAfter.ready()) { const f = shopAfter.give; shopAfter = null; $('shop').classList.remove('show'); f(); }
  }
  // A transaction that arrives on its own (Ask to Buy approved later, one confirmed while the game was closed, one not
  // finished last time), and at launch the Daily pass if it's owned (never a kit's items: those only come from a new
  // transaction).
  Native.store.listen(txn => { if (grant(txn)) { afterGrant(); if (!redeeming) toast('Your purchase has arrived.'); } });
  // back from another app (a password manager, Settings, the App Store): any purchase finished meanwhile
  document.addEventListener('visibilitychange', () => { if (!document.hidden) Native.store.recheck(); });
  if (Native.store.available) Native.store.owned().then(ids => { if (ids && ids.some(id => PRODUCTS[id] && PRODUCTS[id].pass)) { setPass(); afterGrant(); } });
  // Plain panels with one or more buttons: [label, class, action]
  function notice(title, text, buttons = [['OK', 'go']]) {
    $('ntTitle').textContent = title; $('ntText').textContent = text;
    $('ntBtns').innerHTML = buttons.map(([t, c], k) => `<button class="btn ${c || ''}" data-k="${k}">${t}</button>`).join('');
    $('ntBtns').querySelectorAll('button').forEach(b => b.onclick = () => { $('notice').classList.remove('show'); const f = buttons[+b.dataset.k][2]; if (f) f(); });
    $('notice').classList.add('show');
  }
  const offlineNotice = () => notice("You're offline", 'Ads and the shop need an internet connection.');
  async function buy(id) {
    if (!online()) { offlineNotice(); return; }
    if (!storeOn()) { notice('The cheese shop', 'Purchases work in the Pipsqueak app.'); return; }
    if (!prices[id]) await loadPrices();
    if (!prices[id]) { notice('Just a moment', "The store isn't answering right now. Try again in a moment."); return; }
    $('shop').classList.add('busy');
    const r = await Store.buy(id);
    $('shop').classList.remove('busy');
    if (r.status === 'purchased' && grant(r.txn)) { toast('Thank you! It has been added.'); afterGrant(); }
    else if (r.status === 'pending') notice('Waiting for approval', 'Someone needs to OK this purchase. Your cheese arrives as soon as they do, even if you close the game.');
    else if (r.status === 'cancelled') { notice("That didn't go through", 'The purchase was cancelled, so nothing was charged.'); Native.store.recheck(); }
    else if (r.status !== 'purchased') {
      // Apple can still finish a purchase after the sheet gives up on it here (Matt, build 7: leaving for a password
      // manager to sign in), so look for it now and whenever the game comes back; it's given once, as always
      notice('Still checking', "Apple didn't confirm the purchase here. If it went through, it arrives on its own in a moment, and nothing is ever charged twice.");
      Native.store.recheck();
    }
  }
  // The shop: what you have, then cheese, the kits, the Daily pass and streak savers. It only ever opens when the
  // player asks (the market stall, the cheese count, "Get cheese"). after: the help to give once it's affordable.
  function openShop(after) {
    if (!online() && storeOn()) { offlineNotice(); return; }
    shopAfter = after || null;
    $('needCheese').classList.remove('show');
    renderShop(); $('shop').classList.add('show');
    loadPrices().then(() => { if ($('shop').classList.contains('show')) renderShop(); });
  }
  function renderShop() {
    const have = [[icon('cheese', 16), cheese], [icon('bulb', 16), `${held.hint} hint${held.hint === 1 ? '' : 's'}`],
      [icon('checked', 16), `${held.check} check${held.check === 1 ? '' : 's'}`], [icon('broom', 16), `${held.sweep} sweep${held.sweep === 1 ? '' : 's'}`]];
    if (held.saver) have.push([icon('paws', 16), `${held.saver} streak saver${held.saver === 1 ? '' : 's'}`]);
    if (passOwned) have.push([icon('tick', 16), 'Daily pass']);
    $('shopHave').innerHTML = '<b class="shop-sec" style="width:100%">You have</b>' + have.map(([i, t]) => `<span>${i}${t}</span>`).join('');
    const price = id => prices[id] || (storeOn() ? '…' : '');
    const row = (id, title, what, opt = {}) => `<div class="shop-row${opt.best ? ' best' : ''}">${opt.best ? '<span class="tag">Best value</span>' : ''}
      <div class="what">${title}<small>${what}</small></div><button class="buy" data-id="${id}"${storeOn() ? '' : ' disabled'}>${price(id) || 'App'}</button></div>`;
    const kitWhat = p => `${p.hint} hints, ${p.check} checks, ${p.sweep} sweeps, ${p.cheese} cheese${p.pass ? ' + the Daily pass' : ''}`;
    // before the castle gate help is free, so the shop says when cheese starts to matter
    let h = (unlockedUpTo() < CHEESE_FROM ? '<p class="shop-note">Help is free in the first 100 levels. Cheese pays for help in the castle, from level 101.</p>' : '')
      + (sells() ? '<div class="shop-sec">Cheese</div>'
      + row('pipsqueak.cheese15', '15 cheese', "About 5 hints' worth") + row('pipsqueak.cheese40', '40 cheese', "About 13 hints' worth")
      + '<div class="shop-sec">Kits: kept until you use them</div>'
      + KITS.map(([k, name, best]) => { const id = `pipsqueak.kit.${k}${passOwned ? '' : '.pass'}`; return row(id, name, kitWhat(PRODUCTS[id]), { best }); }).join('') : '<p class="shop-note">Cheese packs and the Daily pass are coming soon.</p>');
    if (!passOwned && sells()) h += '<div class="shop-sec">Daily puzzle</div>' + row(PASS, 'Daily pass', 'Unlimited daily runs and every past puzzle, forever');
    h += '<div class="shop-sec">Streak saver</div><div class="shop-row"><div class="what">Streak saver<small>Keeps your daily streak going after a missed day</small></div>'
      + `<button class="buy cheesy" id="buySaver"${cheese >= SAVER_PRICE ? '' : ' disabled'}>${SAVER_PRICE} ${icon('cheese', 14)}</button></div>`;
    if (!storeOn() && sells()) h += '<p class="shop-note">Purchases work in the Pipsqueak app.</p>';
    $('shopList').innerHTML = h;
    $('shopPrivacy').hidden = !adPrivacy;
    $('shopRedeem').hidden = !storeOn(); $('shopRestore').hidden = !sells();
    $('shopList').querySelectorAll('.buy[data-id]').forEach(b => b.onclick = () => buy(b.dataset.id));
    $('buySaver').onclick = () => { if (cheese < SAVER_PRICE) return; addCheese(-SAVER_PRICE); held.saver++; saveHeld(); toast('Streak saver added.'); renderShop();
      if (shopAfter && shopAfter.saver) { const f = shopAfter.give; shopAfter = null; $('shop').classList.remove('show'); f(); } };
  }
  // Offer codes (Matt, 14 December 2026): the Daily pass given away free with Apple's codes (our own codes aren't
  // allowed). Apple's sheet; the code arrives as a transaction, given once like a purchase. After the sheet closes,
  // look for it, give it a moment, and say so if the pass came.
  $('shopRedeem').onclick = async () => {
    if (!online()) { offlineNotice(); return; }
    if (redeeming) return;
    const had = passOwned; redeeming = true;
    const r = await Store.redeem();
    if (r && r.available === false) { redeeming = false;
      notice('Redeem a code', 'You can redeem it in the App Store: tap your picture at the top right, then Redeem Gift Card or Code.'); return; }
    await Native.store.recheck();
    for (let k = 0; k < 10 && passOwned === had; k++) await new Promise(res => setTimeout(res, 300));
    redeeming = false;
    if (!had && passOwned) notice('Daily pass', 'Your Daily pass is here: unlimited daily runs and every past puzzle, forever.');
  };
  $('shopPrivacy').onclick = () => Native.ads.privacy().then(r => { if (r) adPrivacy = !!r.privacy; renderShop(); });
  $('shopClose').onclick = () => { shopAfter = null; $('shop').classList.remove('show'); };
  $('shopRestore').onclick = async () => {
    if (!online()) { offlineNotice(); return; }
    if (!storeOn()) { notice('The cheese shop', 'Purchases work in the Pipsqueak app.'); return; }
    const ids = await Store.restore();
    if (ids === null) { notice("That didn't go through", "Couldn't reach the App Store. Try again in a moment."); return; }
    if (ids.some(id => PRODUCTS[id] && PRODUCTS[id].pass)) { setPass(); afterGrant(); notice('Restored', 'Your Daily pass is back.'); }
    else notice('Nothing to restore', 'There are no earlier purchases to bring back. Cheese and kits come back with your progress through iCloud.');
  };
  // Rewarded ads (docs/APP_STORE.md, step 5): only ever when the player taps "Watch an ad", for one hint step, check,
  // sweep or daily run. Only an ad watched to the end gives it: nothing is free when no ad plays.
  /*<dev>*/
  // Developer mode on the website: a pretend ad (a moment's wait), so the flow can be tried on a preview.
  const fakeAds = DEV && !Native.ads.available ? { show: () => new Promise(res => setTimeout(() => res('rewarded'), 700)) } : null;
  /*</dev>*/
  const Ads = /*<dev>*/fakeAds || /*</dev>*/Native.ads;
  const adsOn = () => /*<dev>*/!!fakeAds || /*</dev>*/Native.ads.available;
  let adPrivacy = false;   // the player can change their ad choices (Google's consent screen was shown): the shop links to it
  // Ads start once the castle opens (Google's consent screen first, where the law asks for it), never in the Outside.
  const startAds = () => { if (Native.ads.available && reached() >= 100) Native.ads.start().then(r => { adPrivacy = !!(r && r.privacy); }); };
  let adBusy = false;
  async function watchAd(what, btn, give) {
    if (adBusy) return;
    if (!online()) { offlineNotice(); return; }
    if (!adsOn()) { notice('Watch an ad', 'Ads work in the Pipsqueak app.'); return; }
    adBusy = true; const label = btn.innerHTML; btn.disabled = true; btn.textContent = 'Loading an ad…';
    const r = await Ads.show();
    adBusy = false; btn.disabled = false; btn.innerHTML = label;
    Native.signal('Ad.' + r, { for: what });
    if (r === 'rewarded') give();
    else if (r === 'closed') notice('The ad ended early', "Only an ad watched to the end counts. You can try again whenever you like.");
    else notice('No ad right now', "There's no ad to show right now. Try again in a little while, or get cheese in the shop.");
  }
  // Not enough cheese for the help they tapped (never in the Outside, where help is free): an ad or the shop.
  const HELP_NAME = { hint: 'a hint', check: 'a check', sweep: 'a sweep' };
  function needCheese(kind, cost, again) {
    $('ncStrip').innerHTML = `${icon('cheese', 24)}<span>${cheese} of ${cost} for ${HELP_NAME[kind]}</span>`;
    $('ncText').textContent = `Need ${cost} cheese. You have ${cheese}.` + (sells() ? '' : ' Solve levels without hints to earn more.');
    $('ncAd').hidden = !offersAds(); $('ncShop').hidden = !sells();
    $('ncAd').innerHTML = `${icon('play', 16)} Watch an ad for ${HELP_NAME[kind]}`;
    // the ad gives one held item of that kind, then the help they tapped uses it (kept if it can't be used right now)
    $('ncAd').onclick = () => watchAd(kind, $('ncAd'), () => { held[kind]++; saveHeld(); $('needCheese').classList.remove('show'); updateButtons(); again(); });
    $('ncShop').onclick = () => openShop({ ready: () => held[kind] > 0 || cheese >= cost, give: again });
    $('needCheese').classList.add('show');
  }
  $('ncNo').onclick = () => $('needCheese').classList.remove('show');
  $('doPass').onclick = () => buy(PASS);
  $('market').innerHTML = icon('stall', 20);
  $('market').onclick = $('cheese').onclick = () => openShop();

  // Keep your streak? After a missed day (a day with no run at all). A streak saver (10 cheese in the shop) keeps it going: the streak
  // carries on from yesterday.
  function showStreakSave() {
    $('ssBar').innerHTML = icon('paws', 26) + streak.n;
    $('ssText').textContent = `Your ${streak.n}-day streak is about to end. Use a streak saver?`;
    $('ssGet').disabled = false; $('ssGet').classList.remove('soon');
    $('ssGet').innerHTML = held.saver ? `Use a streak saver<small>You have ${held.saver}</small>` : 'Get a streak saver<small>In the cheese shop</small>';
    $('streakSave').classList.add('show');
  }
  $('ssGet').onclick = () => {
    if (!held.saver) { $('streakSave').classList.remove('show'); openShop({ saver: true, give: () => streakAtRisk() && showStreakSave() }); return; }
    // the solving streak is kept too if it was still going on the streak's last day (that day was solved)
    held.saver--; saveHeld(); if (solving.n && solving.last === streak.last) solving = { ...solving, last: todayNo() - 1 };
    setStreak(streak.n, todayNo() - 1); saveDaily();
    $('streakSave').classList.remove('show'); renderDailyCard(); toast(`Streak saved: ${streak.n} days and counting.`);
  };
  $('ssEnd').onclick = () => { setStreak(0, streak.last); solving = { ...solving, n: 0 }; saveDaily(); $('streakSave').classList.remove('show'); renderDailyCard(); };
  // the countdowns stay current
  setInterval(() => {
    if ($('home').classList.contains('show')) renderDailyCard();
    if ($('dailyWin').classList.contains('show')) $('dwNext').textContent = nextText();
  }, 20000);

  // The home screen (docs/APP_STORE.md, "Home screen and the daily puzzle"): Pip and the castle, Continue, the daily
  // puzzle's card (greyed with a lock before level 101: it opens at the castle gate),
  // the castle map and the sound button. The level stays loaded underneath, so Continue carries on where you were.
  // The game always opens here (Matt, 9 December 2026), even the very first time: a new player's Continue reads
  // "Play" and starts level 1 with its story. The tester link (?demo) never shows it, and keeps the Level button for
  // the map. The Home button at the top right of a level (where the Level button was; the map is on home), or the
  // game's name, comes back here. The shop button beside the sound button opens the cheese shop, from level 1.
  let homeCard = false;   // the level's card still to show when Continue is tapped (the game opened on home)
  // Continue's level: the one you're on, or, once it's solved, the next one (Matt, 9 December 2026: after a win,
  // home offers the next level, as the win card's "Next level" does). The last level stays put.
  const continueTo = () => isDone(li) && li + 1 < LEVELS.length && isOpen(li + 1) ? li + 1 : li;
  function showHome() {
    if (DEMO || mode === 'running' || mode === 'replay') return;
    endTrip(); ['picker', 'win', 'guide', 'dailyWin', 'dailyOut', 'archive'].forEach(id => $(id).classList.remove('show'));
    const to = continueTo();
    $('homeContinue').querySelector('b').textContent = Object.keys(solved).length || li > 0 ? 'Continue' : 'Play';
    $('homeLevel').textContent = `Level ${to + 1}, ${LEVELS[to].name}`;
    renderDailyCard();
    $('home').classList.add('show');
    if (dailyOpen() && streakAtRisk()) showStreakSave();
  }
  const hideHome = () => $('home').classList.remove('show');
  $('homeScene').innerHTML = CASTLE_SCENE + PIP_LOOKING_UP;
  $('homeMap').innerHTML = icon('castle', 22) + ' Castle map';
  $('homeContinue').onclick = () => { hideHome(); const to = continueTo();
    if (to !== li || daily) { homeCard = false; load(to); }   // the next level, with its card (or back from the daily)
    else if (homeCard) { homeCard = false; showNewCard(li); } };
  $('homeMap').onclick = () => { hideHome(); homeCard = false; openPicker(); mapFromHome = true; };
  // the map's own Home button, on every view of the map (Matt, 9 December 2026)
  $('pickHome').innerHTML = icon('home', 22);
  $('pickHome').onclick = () => { mapFromHome = false; homeCard = false; showHome(); };
  $('homeShop').innerHTML = icon('stall', 24);
  // the shop opens from level 1 (Matt, 14 December 2026), so a player who reinstalled can reach Restore purchases
  $('homeShop').onclick = () => openShop();
  $('homeBtn').innerHTML = icon('home', 18) + ' Home';
  if (DEMO) { $('homeBtn').hidden = true; $('lvlBtn').hidden = false; }
  else { $('homeBtn').onclick = showHome; $('brand').classList.add('home-link'); $('brand').onclick = showHome; }
  // Android's back button and back gesture (Matt, 16 December 2026): first whatever is open closes, the top one first,
  // then a level or the daily goes home, and home leaves the app. The map closes in one go, from any view of it. Back never
  // gives anything up: it leaves the offer of another run and the streak's question for next time, where "Not now" and
  // "Let it end" would end them. While a chain runs, or in the moment before the win card, it waits.
  function goBack() {
    const up = id => $(id).classList.contains('show');
    if (up('notice')) $('notice').classList.remove('show');
    else if (up('guide')) $('guideSkip').onclick();
    else if (up('shop')) $('shopClose').onclick();
    else if (up('archive')) $('arClose').onclick();
    else if (up('streakSave')) $('streakSave').classList.remove('show');
    else if (up('home')) Native.leave();
    else if (up('needCheese')) $('ncNo').onclick();
    else if (up('picker')) closePicker();
    else if (up('win') || up('dailyWin') || up('dailyOut')) showHome();
    else if (mode === 'replay') endReplay();
    else if (mode !== 'running' && mode !== 'won') showHome();
  }
  Native.back(goBack);
  // The phone app keeps progress in the player's iCloud too (js/native.js, Cloud): when another phone with the same
  // Apple ID changes it while the game runs, the merged progress is saved here and the game takes it in. The level on
  // screen stays as it is. Never on the website.
  window.progressSynced = () => {
    solved = store.get('cm_solved', solved); hintBook = store.get('cm_hints3', hintBook);
    cheese = store.get('cm_cheese', cheese); held = { hint: 0, check: 0, sweep: 0, saver: 0, ...store.get('cm_held', {}) };
    passOwned = !!store.get('cm_pass', false); ledger = store.get('cm_txns', ledger);
    doorsSeen = store.get('cm_doors2', doorsSeen); seenRooms = store.get('cm_seen_rooms', seenRooms); seenAreas = store.get('cm_seen_areas', seenAreas);
    dailyLog = store.get('cm_daily', dailyLog); streak = store.get('cm_streak', streak); solving = store.get('cm_solve_streak', solving); anchorDaily();
    bestStreak = Math.max(bestStreak, store.get('cm_streak_best', 0), streak.n); bestSolving = Math.max(bestSolving, store.get('cm_solve_best', 0), solving.n);
    showCheese();
    if (mode === 'running' || mode === 'replay') return;
    updateButtons(); levelTitle();
    if ($('home').classList.contains('show')) showHome();
    if ($('shop').classList.contains('show')) renderShop();
    reportAchievements();
  };
  if (DEMO) load(li);
  else { load(li, true); homeCard = true; showHome(); reportAchievements(); }
  startAds();
  /*<dev>*/
  checkDevLink();
  window.addEventListener('hashchange', checkDevLink);
  /*</dev>*/
})(); }).catch(e => {
  document.body.innerHTML = '<p style="padding:24px;font-family:system-ui">Sorry, the game failed to load: ' + e.message + '</p>';
});
