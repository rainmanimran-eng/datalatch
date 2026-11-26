const { chromium } = require('playwright');
const fs = require('fs');
const I = require('./icons.js');
const css = fs.readFileSync(__dirname + '/common.css', 'utf8');

const apps = {
  Tunely: '#7C3AED', Streamo: '#DC2626', Chatter: '#16A34A', PicBook: '#2563EB',
  ShopMart: '#EA580C', Mapit: '#0891B2', CloudPics: '#DB2777', NewsDaily: '#4B5563',
};
const ic = (n, s = 34) => `<div class="ic" style="background:${apps[n]};width:${s}px;height:${s}px;border-radius:${s * .29}px">${n[0]}</div>`;
const seg = (r) => `<div class="seg"><span class="${r === 'both' ? 'both' : ''}">${I.both}</span><span class="${r === 'wifi' ? 'wifi' : ''}">${I.wifi}</span><span class="${r === 'off' ? 'off' : ''}">${I.off}</span></div>`;
const sb = (dark) => `<div class="sb" style="${dark ? 'color:#fff' : ''}"><span>9:41</span><span>${('<i style="' + (dark ? 'background:#fff' : '') + '"></i>').repeat(2)}</span></div>`;
const nav = (on, bn) => {
  const L = bn ? ['হোম', 'অ্যাপ', 'সেটিংস'] : ['Home', 'Apps', 'Settings'];
  return `<div class="nav">${[I.home, I.list, I.gear].map((g, i) => `<div class="${i === on ? 'on' : ''}"><b>${g}</b>${L[i]}</div>`).join('')}</div>`;
};
const shot = (h1, p, screen) => `<div class="shot"><div class="head"><h1>${h1}</h1><p>${p}</p></div><div class="phone"><div class="screen">${screen}</div></div></div>`;

// ---------- Screens ----------
const appsScreen = (bn) => {
  const rows = [
    ['Streamo', bn ? '' : '1.1 GB this month', 'wifi'], ['Chatter', '', 'both'], ['Tunely', bn ? 'অফলাইন মোড চালু' : 'Offline mode on', 'both'],
    ['PicBook', '', 'off'], ['ShopMart', '', 'off'], ['Mapit', '', 'both'], ['CloudPics', '', 'wifi'],
  ];
  return sb() + `<div class="content"><div class="title">Apps</div>
  <div style="height:46px;border:1px solid #8A9490;border-radius:12px;display:flex;align-items:center;gap:10px;padding:0 14px;color:#5B6461;font-size:15px"><svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="11" cy="11" r="7"/><path d="M20 20l-3.5-3.5"/></svg>Search apps</div>
  <div style="display:flex;gap:6px"><span class="chip on">✓ Installed · 96</span><span class="chip">System · 46</span><span class="chip">Restricted · 31</span></div>
  <div>${rows.map(([n, sub, r]) => `<div class="row">${ic(n)}<div class="n"><b>${n}</b>${sub ? `<small style="${sub.includes('Offline') ? 'color:#B45309' : ''}">${sub}</small>` : ''}</div>${seg(r)}</div>`).join('')}</div></div>` + nav(1);
};

const detailScreen = () => sb() + `<div class="content" style="gap:14px">
  <div style="display:flex;align-items:center;gap:10px;margin-top:4px"><svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="#141A18" stroke-width="2"><path d="M19 12H5M11 18l-6-6 6-6"/></svg>${ic('Tunely', 44)}<div><div style="font-size:21px;font-weight:700">Tunely</div><div class="muted" style="font-size:11.5px">com.tunely.music</div></div></div>
  <div class="muted" style="font-size:12px;font-weight:600;letter-spacing:.4px;margin-top:6px">NETWORK ACCESS</div>
  <div style="display:flex;gap:8px">${[['both', 'Mobile + Wi-Fi', 1], ['wifi', 'Wi-Fi only'], ['off', 'Blocked']].map(([k, l, s]) => `<div style="flex:1;border-radius:14px;padding:14px 4px;display:flex;flex-direction:column;align-items:center;gap:6px;font-size:13px;${s ? 'background:#0F766E;color:#fff;font-weight:700' : 'border:1px solid #C9CFCC;background:#fff;font-weight:500'}">${I[k].replace(/17/g, 22)}${l}</div>`).join('')}</div>
  <div class="card" style="display:flex;align-items:center;gap:12px;outline:3px solid #5EEAD4"><div style="flex:1"><div style="font-weight:600;font-size:16px">Offline mode</div><div class="muted" style="font-size:13px;margin-top:3px;line-height:1.4">Cut mobile data for this app until you turn it off.</div></div><div class="sw"></div></div>
  <div class="card"><div style="font-weight:600;font-size:16px">Blocked today</div><div class="muted" style="font-size:14px;margin-top:6px">86 connection attempts blocked</div></div>
  <div style="margin-top:auto;margin-bottom:18px;align-self:center;background:#2A302E;color:#fff;border-radius:22px;padding:10px 18px;font-size:13.5px">Tunely: mobile data cut</div></div>`;

const tileScreen = () => `<div style="background:#1B1F1E;height:100%;color:#F2F4F3;display:flex;flex-direction:column">${sb(true)}
  <div style="padding:10px 16px;display:flex;flex-direction:column;gap:10px">
  <div style="display:flex;justify-content:space-between;align-items:center;padding:0 6px 6px"><span style="font-size:30px;font-weight:500">9:41</span><span style="font-size:13px;color:#A9B3AF">Mon, 1 Dec</span></div>
  <div style="display:grid;grid-template-columns:1fr 1fr;gap:9px">
   ${[['Internet', 'Mobile data', '#33403C', '#F2F4F3', I.both], ['Bluetooth', 'On', '#33403C', '#F2F4F3', ''], ['Offline mode', 'Tunely', '#5EEAD4', '#06302B', I.shield('#06302B', '#5EEAD4', 22)], ['Flashlight', 'Off', '#33403C', '#F2F4F3', ''], ['Do not disturb', 'Off', '#33403C', '#F2F4F3', ''], ['Hotspot', 'Off', '#33403C', '#F2F4F3', '']]
    .map(([t, s, bg, fg, g], i) => `<div style="background:${bg};color:${fg};border-radius:22px;height:66px;display:flex;align-items:center;gap:10px;padding:0 14px;${i === 2 ? 'outline:3px solid #fff;outline-offset:2px' : ''}">${g ? `<span style="display:flex">${g}</span>` : '<span style="width:22px;height:22px;border-radius:50%;border:2px solid currentColor;opacity:.6"></span>'}<span style="display:flex;flex-direction:column"><b style="font-size:13.5px">${t}</b><span style="font-size:12px;opacity:.85">${s}</span></span></div>`).join('')}
  </div>
  <div style="background:#2A302E;border-radius:22px;padding:14px 16px;margin-top:10px;display:flex;flex-direction:column;gap:6px">
   <div style="display:flex;align-items:center;gap:8px;font-size:12px;color:#A9B3AF">${I.shield('#5EEAD4', '#2A302E', 16)}DataLatch · now</div>
   <b style="font-size:15px">Protection on</b><span style="font-size:13.5px;color:#D6DDD9">On mobile data · 12 apps blocked</span></div>
  <div style="background:#2A302E;border-radius:22px;padding:14px 16px;display:flex;gap:12px;align-items:center">${ic('Tunely', 40)}<div style="flex:1"><b style="font-size:14px">Tunely</b><div style="font-size:12.5px;color:#D6DDD9">Playing downloaded songs</div></div><span style="font-size:22px">⏸</span></div>
  </div></div>`;

const homeScreen = () => sb() + `<div class="content">
  <div style="display:flex;align-items:center"><div style="flex:1"><div class="muted" style="font-size:13px">Protection on</div><div style="font-size:26px;font-weight:700">DataLatch</div></div><div class="sw" style="width:52px;height:32px;border-radius:16px"></div></div>
  <div style="background:#0E2A26;color:#fff;border-radius:20px;padding:18px"><div style="color:#B7D3CE;font-size:14px">On mobile data</div><div style="font-size:38px;font-weight:700;margin:4px 0">12 apps</div><div style="color:#B7D3CE">blocked right now</div></div>
  <div class="card"><div style="font-weight:600;font-size:15px">Mobile data today</div><div style="font-size:28px;font-weight:700;margin:6px 0 4px">214 MB</div>
  ${[['Chatter', '96 MB', 100], ['Mapit', '58 MB', 60]].map(([n, mb, w]) => `<div style="display:flex;align-items:center;gap:11px;padding:6px 0">${ic(n, 32)}<div style="flex:1"><div style="display:flex;justify-content:space-between;font-size:14px"><b style="font-weight:500">${n}</b><span class="muted">${mb}</span></div><div style="height:6px;border-radius:3px;background:#E3E6E3;margin-top:5px"><div style="width:${w}%;height:100%;border-radius:3px;background:#0F766E"></div></div></div></div>`).join('')}</div>
  <div class="card"><div style="font-weight:600;font-size:15px">Blocked today</div><div style="color:#0F766E;font-weight:600;font-size:14px;margin:6px 0 4px">1,204 connection attempts blocked</div>
  ${[['PicBook', 812], ['Streamo', 296]].map(([n, c]) => `<div style="display:flex;align-items:center;gap:11px;padding:5px 0">${ic(n, 32)}<b style="flex:1;font-weight:500;font-size:14px">${n}</b><b style="color:#B42318">${c}</b></div>`).join('')}</div></div>` + nav(0);

const newAppScreen = () => `<div style="background:#1B1F1E;height:100%;color:#F2F4F3;display:flex;flex-direction:column">${sb(true)}
  <div style="padding:16px;display:flex;flex-direction:column;gap:10px">
  <div style="font-size:13px;color:#A9B3AF;padding:0 6px">Notifications</div>
  <div style="background:#2A302E;border-radius:22px;padding:16px;display:flex;flex-direction:column;gap:8px;outline:3px solid #5EEAD4">
   <div style="display:flex;align-items:center;gap:8px;font-size:12px;color:#A9B3AF">${I.shield('#5EEAD4', '#2A302E', 16)}DataLatch · now</div>
   <b style="font-size:15.5px">ShopMart was installed</b><span style="font-size:13.5px;color:#D6DDD9">Rule: Wi-Fi only. Allow mobile data?</span>
   <div style="display:flex;gap:18px;margin-top:6px;font-size:13.5px;font-weight:600;color:#5EEAD4"><span>Allow mobile data</span><span>Keep</span></div></div>
  <div style="background:#2A302E;border-radius:22px;padding:16px;display:flex;flex-direction:column;gap:6px">
   <div style="display:flex;align-items:center;gap:8px;font-size:12px;color:#A9B3AF">${I.shield('#5EEAD4', '#2A302E', 16)}DataLatch</div>
   <b style="font-size:15px">Protection on</b><span style="font-size:13.5px;color:#D6DDD9">On mobile data · 13 apps blocked</span></div>
  <div style="background:#2A302E;border-radius:22px;padding:16px;display:flex;gap:12px;align-items:center;opacity:.75">${ic('Chatter', 36)}<div><b style="font-size:14px">Chatter</b><div style="font-size:12.5px;color:#D6DDD9">2 new messages</div></div></div>
  </div></div>`;

const bnScreen = () => sb() + `<div class="content" style="font-family:'Hind Siliguri',Inter,sans-serif">
  <div class="title">সেটিংস</div>
  <div class="muted" style="font-size:13px;font-weight:600">ভাষা</div>
  <div style="display:flex;border:1px solid #8A9490;border-radius:22px;overflow:hidden;height:44px;font-size:15px"><div style="flex:1;display:flex;align-items:center;justify-content:center;font-family:Inter">English</div><div style="flex:1;display:flex;align-items:center;justify-content:center;background:#E6F4F1;border-left:1px solid #8A9490;font-weight:600">✓ বাংলা</div></div>
  <div class="muted" style="font-size:13px;font-weight:600;margin-top:4px">নতুন ইনস্টল করা অ্যাপের নিয়ম</div>
  <div style="display:flex;gap:8px">${[['both', 'মোবাইল +<br>ওয়াই-ফাই'], ['wifi', 'শুধু ওয়াই-ফাই', 1], ['off', 'বন্ধ']].map(([k, l, s]) => `<div style="flex:1;border-radius:14px;padding:12px 4px;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:6px;font-size:13.5px;line-height:1.25;text-align:center;${s ? 'background:#B45309;color:#fff;font-weight:700' : 'border:1px solid #C9CFCC;background:#fff;font-weight:500'}">${I[k].replace(/17/g, 22)}<span>${l}</span></div>`).join('')}</div>
  <div style="display:flex;align-items:center;gap:10px;font-size:15px"><span style="flex:1">নতুন অ্যাপ ইনস্টল হলে আমাকে জিজ্ঞেস করুন</span><div class="sw"></div></div>
  <div class="card"><div style="font-weight:700;font-size:16px">DataLatch সবসময় চালু রাখুন</div><div class="muted" style="font-size:13.5px;line-height:1.5;margin-top:4px">Android সেটিংসে VPN খুলুন এবং "Always-on VPN" চালু করুন।</div></div>
  <div class="muted" style="font-size:13px;font-weight:600">আপনার গোপনীয়তা</div>
  <div style="font-size:14.5px;line-height:1.55">কোনো বিজ্ঞাপন নেই। কোনো ট্র্যাকিং নেই। কোনো অ্যাকাউন্ট নেই। DataLatch-এর ইন্টারনেট অনুমতিই নেই।</div>
  </div>` + nav(2, true);

const shots = {
  '1-apps': shot('Choose which apps use <em>mobile data</em>', 'Mobile + Wi-Fi, Wi-Fi only or Blocked. For every app, system apps too.', appsScreen()),
  '2-offline': shot('Offline mode for <em>downloaded music</em>', 'Cut one app off mobile data while you play what you already downloaded.', detailScreen()),
  '3-tile': shot('One tap from <em>quick settings</em>', 'The Offline mode tile acts on the app you are using right now.', tileScreen()),
  '4-home': shot('See where your <em>data goes</em>', 'Mobile data per app and every blocked attempt, today.', homeScreen()),
  '5-newapps': shot('New apps <em>ask first</em>', 'Fresh installs get your default rule. You decide in one tap.', newAppScreen()),
  '6-bangla': shot('<em>বাংলা</em> ও English', 'No ads. No tracking. No account. Not even internet permission.', bnScreen()),
};

const feature = `<div style="width:1024px;height:500px;background:#0E2A26;position:relative;overflow:hidden;display:flex;align-items:center;padding:0 70px;gap:40px;color:#fff">
  <div style="position:absolute;width:760px;height:760px;border-radius:50%;background:#134E48;opacity:.55;right:-240px;top:-300px"></div>
  <div style="position:relative;width:190px;height:190px;border-radius:46px;background:#12332E;display:flex;align-items:center;justify-content:center;box-shadow:0 20px 50px rgba(0,0,0,.35);flex-shrink:0">${I.shield('#5EEAD4', '#0E2A26', 150)}</div>
  <div style="position:relative;display:flex;flex-direction:column;gap:14px">
    <div style="font:700 72px/1 'Space Grotesk',sans-serif;letter-spacing:-1px">DataLatch</div>
    <div style="font-size:30px;line-height:1.25;font-weight:600">Control which apps use<br>your <span style="color:#5EEAD4">mobile data</span></div>
    <div style="display:flex;gap:10px;margin-top:8px">${['No ads', 'No tracking', 'No account'].map(t => `<span style="border:1.5px solid #5EEAD4;color:#CCFBF1;border-radius:20px;padding:7px 16px;font-size:17px;font-weight:600">${t}</span>`).join('')}</div>
  </div></div>`;

const icon = `<div style="width:512px;height:512px;background:#0E2A26;display:flex;align-items:center;justify-content:center">${I.shield('#5EEAD4', '#0E2A26', 300)}</div>`;

(async () => {
  const browser = await chromium.launch();
  const out = __dirname + '/out';
  fs.mkdirSync(out, { recursive: true });
  async function render(name, html, w, h, scale) {
    const page = await browser.newPage({ viewport: { width: w, height: h }, deviceScaleFactor: scale });
    await page.setContent(`<!doctype html><html><head><meta charset="utf-8"><style>${css}</style></head><body>${html}</body></html>`, { waitUntil: 'networkidle' });
    await page.evaluate(() => document.fonts.ready);
    await page.screenshot({ path: `${out}/${name}.png`, omitBackground: false });
    await page.close();
  }
  for (const [n, h] of Object.entries(shots)) await render(`screenshot-${n}`, h, 540, 960, 2);
  await render('feature-graphic', feature, 1024, 500, 1);
  await render('icon-512', icon, 512, 512, 1);
  await browser.close();
})();
