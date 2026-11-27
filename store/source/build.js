const { chromium } = require('playwright');
const fs = require('fs');
const I = require('./icons.js');
const css = fs.readFileSync(__dirname + '/common.css', 'utf8');

let bn = false;
const t = (en, b) => (bn ? b : en);
const bnDigits = (s) => String(s).replace(/[0-9]/g, (d) => '০১২৩৪৫৬৭৮৯'[d]);
const num = (s) => (bn ? bnDigits(s) : String(s));

const apps = {
  Tunely: '#7C3AED', Streamo: '#DC2626', Chatter: '#16A34A', PicBook: '#2563EB',
  ShopMart: '#EA580C', Mapit: '#0891B2', CloudPics: '#DB2777', NewsDaily: '#4B5563',
};
const ic = (n, s = 34) => `<div class="ic" style="background:${apps[n]};width:${s}px;height:${s}px;border-radius:${s * .29}px">${n[0]}</div>`;
const seg = (r) => `<div class="seg"><span class="${r === 'both' ? 'both' : ''}">${I.both}</span><span class="${r === 'wifi' ? 'wifi' : ''}">${I.wifi}</span><span class="${r === 'off' ? 'off' : ''}">${I.off}</span></div>`;
const sb = (dark) => `<div class="sb" style="${dark ? 'color:#fff' : ''}"><span>9:41</span><span>${('<i style="' + (dark ? 'background:#fff' : '') + '"></i>').repeat(2)}</span></div>`;
const nav = (on) => {
  const L = [t('Home', 'হোম'), t('Apps', 'অ্যাপ'), t('Settings', 'সেটিংস')];
  return `<div class="nav">${[I.home, I.list, I.gear].map((g, i) => `<div class="${i === on ? 'on' : ''}"><b>${g}</b>${L[i]}</div>`).join('')}</div>`;
};
const shot = (h1, p, screen) => `<div class="shot${bn ? ' bn' : ''}"><div class="head"><h1>${h1}</h1><p>${p}</p></div><div class="phone"><div class="screen">${screen}</div></div></div>`;
const ruleLabels = () => [['both', t('Mobile + Wi-Fi', 'মোবাইল +<br>ওয়াই-ফাই')], ['wifi', t('Wi-Fi only', 'শুধু ওয়াই-ফাই')], ['off', t('Blocked', 'বন্ধ')]];
const ruleCards = (sel, color) => `<div style="display:flex;gap:8px">${ruleLabels().map(([k, l]) => `<div style="flex:1;border-radius:14px;padding:12px 4px;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:6px;font-size:13px;line-height:1.25;text-align:center;${k === sel ? `background:${color};color:#fff;font-weight:700` : 'border:1px solid #C9CFCC;background:#fff;font-weight:500'}">${I[k].replace(/17/g, 22)}<span>${l}</span></div>`).join('')}</div>`;
const shieldNote = (when) => `<div style="display:flex;align-items:center;gap:8px;font-size:12px;color:#A9B3AF">${I.shield('#5EEAD4', '#2A302E', 16)}DataLatch${when ? ' · ' + when : ''}</div>`;

// ---------- Screens ----------
const appsScreen = () => {
  const rows = [
    ['Streamo', t('1.1 GB this month', 'এ মাসে ' + bnDigits('1.1') + ' GB'), 'wifi'], ['Chatter', '', 'both'],
    ['Tunely', t('Offline mode on', 'অফলাইন মোড চালু'), 'both', true], ['PicBook', '', 'off'], ['ShopMart', '', 'off'],
    ['Mapit', '', 'both'], ['CloudPics', '', 'wifi'],
  ];
  return sb() + `<div class="content"><div class="title">${t('Apps', 'অ্যাপ')}</div>
  <div style="height:46px;border:1px solid #8A9490;border-radius:12px;display:flex;align-items:center;gap:10px;padding:0 14px;color:#5B6461;font-size:15px"><svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="11" cy="11" r="7"/><path d="M20 20l-3.5-3.5"/></svg>${t('Search apps', 'অ্যাপ খুঁজুন')}</div>
  <div style="display:flex;gap:6px"><span class="chip on">✓ ${t('Installed', 'ইনস্টল করা')} · ${num(96)}</span><span class="chip">${t('System', 'সিস্টেম')} · ${num(46)}</span><span class="chip">${t('Restricted', 'সীমিত')} · ${num(31)}</span></div>
  <div>${rows.map(([n, sub, r, warn]) => `<div class="row">${ic(n)}<div class="n"><b>${n}</b>${sub ? `<small style="${warn ? 'color:#B45309' : ''}">${sub}</small>` : ''}</div>${seg(r)}</div>`).join('')}</div></div>` + nav(1);
};

const detailScreen = () => sb() + `<div class="content" style="gap:14px">
  <div style="display:flex;align-items:center;gap:10px;margin-top:4px"><svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="#141A18" stroke-width="2"><path d="M19 12H5M11 18l-6-6 6-6"/></svg>${ic('Tunely', 44)}<div><div style="font-size:21px;font-weight:700">Tunely</div><div class="muted" style="font-size:11.5px">com.tunely.music</div></div></div>
  <div class="muted" style="font-size:12px;font-weight:600;letter-spacing:.4px;margin-top:6px">${t('NETWORK ACCESS', 'নেটওয়ার্ক অ্যাক্সেস')}</div>
  ${ruleCards('both', '#0F766E')}
  <div class="card" style="display:flex;align-items:center;gap:12px;outline:3px solid #5EEAD4"><div style="flex:1"><div style="font-weight:600;font-size:16px">${t('Offline mode', 'অফলাইন মোড')}</div><div class="muted" style="font-size:13px;margin-top:3px;line-height:1.4">${t('Cut mobile data for this app until you turn it off.', 'আপনি বন্ধ না করা পর্যন্ত এই অ্যাপের মোবাইল ডেটা বন্ধ থাকবে।')}</div></div><div class="sw"></div></div>
  <div class="card"><div style="font-weight:600;font-size:16px">${t('Blocked today', 'আজ আটকানো হয়েছে')}</div><div class="muted" style="font-size:14px;margin-top:6px">${t('86 connection attempts blocked', bnDigits(86) + 'টি সংযোগের চেষ্টা আটকানো হয়েছে')}</div></div>
  <div style="margin-top:auto;margin-bottom:18px;align-self:center;background:#2A302E;color:#fff;border-radius:22px;padding:10px 18px;font-size:13.5px">Tunely: ${t('mobile data cut', 'মোবাইল ডেটা বন্ধ')}</div></div>`;

const tileScreen = () => {
  const tiles = [
    [t('Internet', 'ইন্টারনেট'), t('Mobile data', 'মোবাইল ডেটা'), '#33403C', '#F2F4F3', I.both],
    [t('Bluetooth', 'ব্লুটুথ'), t('On', 'চালু'), '#33403C', '#F2F4F3', ''],
    [t('Offline mode', 'অফলাইন মোড'), 'Tunely', '#5EEAD4', '#06302B', I.shield('#06302B', '#5EEAD4', 22)],
    [t('Flashlight', 'টর্চ'), t('Off', 'বন্ধ'), '#33403C', '#F2F4F3', ''],
    [t('Do not disturb', 'বিরক্ত করবেন না'), t('Off', 'বন্ধ'), '#33403C', '#F2F4F3', ''],
    [t('Hotspot', 'হটস্পট'), t('Off', 'বন্ধ'), '#33403C', '#F2F4F3', ''],
  ];
  return `<div style="background:#1B1F1E;height:100%;color:#F2F4F3;display:flex;flex-direction:column">${sb(true)}
  <div style="padding:10px 16px;display:flex;flex-direction:column;gap:10px">
  <div style="display:flex;justify-content:space-between;align-items:center;padding:0 6px 6px"><span style="font-size:30px;font-weight:500">9:41</span><span style="font-size:13px;color:#A9B3AF">${t('Mon, 1 Dec', 'সোম, ' + bnDigits(1) + ' ডিসে')}</span></div>
  <div style="display:grid;grid-template-columns:1fr 1fr;gap:9px">
   ${tiles.map(([ti, s, bg, fg, g], i) => `<div style="background:${bg};color:${fg};border-radius:22px;height:66px;display:flex;align-items:center;gap:10px;padding:0 14px;${i === 2 ? 'outline:3px solid #fff;outline-offset:2px' : ''}">${g ? `<span style="display:flex">${g}</span>` : '<span style="width:22px;height:22px;border-radius:50%;border:2px solid currentColor;opacity:.6;flex-shrink:0"></span>'}<span style="display:flex;flex-direction:column"><b style="font-size:13.5px;line-height:1.2">${ti}</b><span style="font-size:12px;opacity:.85">${s}</span></span></div>`).join('')}
  </div>
  <div style="background:#2A302E;border-radius:22px;padding:14px 16px;margin-top:10px;display:flex;flex-direction:column;gap:6px">
   ${shieldNote(t('now', 'এখন'))}
   <b style="font-size:15px">${t('Protection on', 'সুরক্ষা চালু')}</b><span style="font-size:13.5px;color:#D6DDD9">${t('On mobile data · 12 apps blocked', 'মোবাইল ডেটায় · ' + bnDigits(12) + 'টি অ্যাপ বন্ধ')}</span></div>
  <div style="background:#2A302E;border-radius:22px;padding:14px 16px;display:flex;gap:12px;align-items:center">${ic('Tunely', 40)}<div style="flex:1"><b style="font-size:14px">Tunely</b><div style="font-size:12.5px;color:#D6DDD9">${t('Playing downloaded songs', 'ডাউনলোড করা গান বাজছে')}</div></div><span style="font-size:22px">⏸</span></div>
  </div></div>`;
};

const homeScreen = () => sb() + `<div class="content" style="${bn ? 'gap:9px' : ''}">
  <div style="display:flex;align-items:center"><div style="flex:1"><div class="muted" style="font-size:13px">${t('Protection on', 'সুরক্ষা চালু')}</div><div style="font-size:26px;font-weight:700">DataLatch</div></div><div class="sw" style="width:52px;height:32px;border-radius:16px"></div></div>
  <div style="background:#0E2A26;color:#fff;border-radius:20px;padding:${bn ? '14px 18px' : '18px'}"><div style="color:#B7D3CE;font-size:14px">${t('On mobile data', 'মোবাইল ডেটায়')}</div><div style="font-size:${bn ? 32 : 38}px;font-weight:700;margin:${bn ? 0 : 4}px 0">${t('12 apps', bnDigits(12) + 'টি অ্যাপ')}</div><div style="color:#B7D3CE">${t('blocked right now', 'এখন বন্ধ আছে')}</div></div>
  <div class="card"><div style="font-weight:600;font-size:15px">${t('Mobile data today', 'আজকের মোবাইল ডেটা')}</div><div style="font-size:28px;font-weight:700;margin:6px 0 4px">${num(214)} MB</div>
  ${[['Chatter', 96, 100], ['Mapit', 58, 60]].map(([n, mb, w]) => `<div style="display:flex;align-items:center;gap:11px;padding:6px 0">${ic(n, 32)}<div style="flex:1"><div style="display:flex;justify-content:space-between;font-size:14px"><b style="font-weight:500">${n}</b><span class="muted">${num(mb)} MB</span></div><div style="height:6px;border-radius:3px;background:#E3E6E3;margin-top:5px"><div style="width:${w}%;height:100%;border-radius:3px;background:#0F766E"></div></div></div></div>`).join('')}</div>
  <div class="card"><div style="font-weight:600;font-size:15px">${t('Blocked today', 'আজ আটকানো হয়েছে')}</div><div style="color:#0F766E;font-weight:600;font-size:14px;margin:6px 0 4px">${t('1,204 connection attempts blocked', bnDigits('1,204') + 'টি সংযোগের চেষ্টা আটকানো হয়েছে')}</div>
  ${(bn ? [['PicBook', 812]] : [['PicBook', 812], ['Streamo', 296]]).map(([n, c]) => `<div style="display:flex;align-items:center;gap:11px;padding:5px 0">${ic(n, 32)}<b style="flex:1;font-weight:500;font-size:14px">${n}</b><b style="color:#B42318">${num(c)}</b></div>`).join('')}</div></div>` + nav(0);

const newAppScreen = () => `<div style="background:#1B1F1E;height:100%;color:#F2F4F3;display:flex;flex-direction:column">${sb(true)}
  <div style="padding:16px;display:flex;flex-direction:column;gap:10px">
  <div style="font-size:13px;color:#A9B3AF;padding:0 6px">${t('Notifications', 'বিজ্ঞপ্তি')}</div>
  <div style="background:#2A302E;border-radius:22px;padding:16px;display:flex;flex-direction:column;gap:8px;outline:3px solid #5EEAD4">
   ${shieldNote(t('now', 'এখন'))}
   <b style="font-size:15.5px">${t('ShopMart was installed', 'ShopMart ইনস্টল হয়েছে')}</b><span style="font-size:13.5px;color:#D6DDD9">${t('Rule: Wi-Fi only. Allow mobile data?', 'নিয়ম: শুধু ওয়াই-ফাই। মোবাইল ডেটা দেবেন?')}</span>
   <div style="display:flex;gap:18px;margin-top:6px;font-size:13.5px;font-weight:600;color:#5EEAD4"><span>${t('Allow mobile data', 'মোবাইল ডেটা দিন')}</span><span>${t('Keep', 'যেমন আছে রাখুন')}</span></div></div>
  <div style="background:#2A302E;border-radius:22px;padding:16px;display:flex;flex-direction:column;gap:6px">
   ${shieldNote('')}
   <b style="font-size:15px">${t('Protection on', 'সুরক্ষা চালু')}</b><span style="font-size:13.5px;color:#D6DDD9">${t('On mobile data · 13 apps blocked', 'মোবাইল ডেটায় · ' + bnDigits(13) + 'টি অ্যাপ বন্ধ')}</span></div>
  <div style="background:#2A302E;border-radius:22px;padding:16px;display:flex;gap:12px;align-items:center;opacity:.75">${ic('Chatter', 36)}<div><b style="font-size:14px">Chatter</b><div style="font-size:12.5px;color:#D6DDD9">${t('2 new messages', bnDigits(2) + 'টি নতুন মেসেজ')}</div></div></div>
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
  </div>` + (() => { const b = bn; bn = true; const n = nav(2); bn = b; return n; })();

const shots = () => ({
  '1-apps': shot(t('Choose which apps use <em>mobile data</em>', 'কোন অ্যাপ <em>মোবাইল ডেটা</em> পাবে, আপনিই ঠিক করুন'),
    t('Mobile + Wi-Fi, Wi-Fi only or Blocked. For every app, system apps too.', 'মোবাইল + ওয়াই-ফাই, শুধু ওয়াই-ফাই, নাকি বন্ধ। প্রতিটি অ্যাপের জন্য, সিস্টেম অ্যাপসহ।'), appsScreen()),
  '2-offline': shot(t('Offline mode for <em>downloaded music</em>', '<em>ডাউনলোড করা গানের</em> জন্য অফলাইন মোড'),
    t('Cut one app off mobile data while you play what you already downloaded.', 'ডাউনলোড করা গান শোনার সময় একটি অ্যাপের মোবাইল ডেটা বন্ধ রাখুন।'), detailScreen()),
  '3-tile': shot(t('One tap from <em>quick settings</em>', '<em>কুইক সেটিংস</em> থেকে এক চাপে'),
    t('The Offline mode tile acts on the app you are using right now.', 'অফলাইন মোড টাইল কাজ করে আপনি এখন যে অ্যাপ ব্যবহার করছেন তার ওপর।'), tileScreen()),
  '4-home': shot(t('See where your <em>data goes</em>', 'আপনার <em>ডেটা কোথায় যাচ্ছে</em> দেখুন'),
    t('Mobile data per app and every blocked attempt, today.', 'আজ কোন অ্যাপ কত মোবাইল ডেটা নিল, আর কতবার আটকানো হলো।'), homeScreen()),
  '5-newapps': shot(t('New apps <em>ask first</em>', 'নতুন অ্যাপ <em>আগে জিজ্ঞেস করে</em>'),
    t('Fresh installs get your default rule. You decide in one tap.', 'নতুন অ্যাপ আপনার ঠিক করা নিয়ম পায়। এক চাপেই সিদ্ধান্ত নিন।'), newAppScreen()),
  '6-bangla': shot(t('<em>বাংলা</em> ও English', 'বিজ্ঞাপন নেই, <em>ট্র্যাকিং নেই</em>'),
    t('No ads. No tracking. No account. Not even internet permission.', 'কোনো অ্যাকাউন্ট লাগে না। DataLatch-এর ইন্টারনেট অনুমতিই নেই।'), bnScreen()),
});

const feature = () => `<div style="width:1024px;height:500px;background:#0E2A26;position:relative;overflow:hidden;display:flex;align-items:center;padding:0 70px;gap:40px;color:#fff;font-family:${bn ? "'Hind Siliguri'," : ''}Inter,sans-serif">
  <div style="position:absolute;width:760px;height:760px;border-radius:50%;background:#134E48;opacity:.55;right:-240px;top:-300px"></div>
  <div style="position:relative;width:190px;height:190px;border-radius:46px;background:#12332E;display:flex;align-items:center;justify-content:center;box-shadow:0 20px 50px rgba(0,0,0,.35);flex-shrink:0">${I.shield('#5EEAD4', '#0E2A26', 150)}</div>
  <div style="position:relative;display:flex;flex-direction:column;gap:14px">
    <div style="font:700 72px/1 'Space Grotesk',sans-serif;letter-spacing:-1px">DataLatch</div>
    <div style="font-size:30px;line-height:1.3;font-weight:600">${t('Control which apps use<br>your <span style="color:#5EEAD4">mobile data</span>', 'কোন অ্যাপ <span style="color:#5EEAD4">মোবাইল ডেটা</span> পাবে,<br>ঠিক করুন আপনিই')}</div>
    <div style="display:flex;gap:10px;margin-top:8px">${(bn ? ['বিজ্ঞাপন নেই', 'ট্র্যাকিং নেই', 'অ্যাকাউন্ট নেই'] : ['No ads', 'No tracking', 'No account']).map(x => `<span style="border:1.5px solid #5EEAD4;color:#CCFBF1;border-radius:20px;padding:7px 16px;font-size:17px;font-weight:600">${x}</span>`).join('')}</div>
  </div></div>`;

const icon = `<div style="width:512px;height:512px;background:#0E2A26;display:flex;align-items:center;justify-content:center">${I.shield('#5EEAD4', '#0E2A26', 320)}</div>`;

(async () => {
  const browser = await chromium.launch();
  async function render(dir, name, html, w, h, scale) {
    fs.mkdirSync(dir, { recursive: true });
    const page = await browser.newPage({ viewport: { width: w, height: h }, deviceScaleFactor: scale });
    await page.setContent(`<!doctype html><html lang="${bn ? 'bn' : 'en'}"><head><meta charset="utf-8"><style>${css}</style></head><body>${html}</body></html>`, { waitUntil: 'networkidle' });
    await page.evaluate(() => document.fonts.ready);
    await page.screenshot({ path: `${dir}/${name}.png` });
    await page.close();
  }
  for (const lang of ['en', 'bn']) {
    bn = lang === 'bn';
    const dir = `${__dirname}/out/${lang}`;
    for (const [n, h] of Object.entries(shots())) await render(dir, `screenshot-${n}`, h, 540, 960, 2);
    await render(dir, 'feature-graphic', feature(), 1024, 500, 1);
  }
  await render(`${__dirname}/out`, 'icon-512', icon, 512, 512, 1);
  await browser.close();
})();
