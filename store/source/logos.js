const { chromium } = require('playwright');
const fs = require('fs');
const M = '#5EEAD4', D = '#0E2A26', A = '#FBBF77';
// Each concept: [name, idea, svg body in a 100x100 box, small monochrome version for the status bar]
const C = [
  ['A · Shield & lock', 'Today\'s icon. Safe and familiar, but many VPN and security apps look like this.',
   `<path fill="${M}" d="M50 14 L22 25 v20 c0 18 12 34 28 39 16-5 28-21 28-39 V25z"/><path fill="${D}" d="M40 47v-5a10 10 0 0 1 20 0v5h2a2 2 0 0 1 2 2v17a2 2 0 0 1-2 2H38a2 2 0 0 1-2-2V49a2 2 0 0 1 2-2zm6 0h8v-5a4 4 0 0 0-8 0z"/>`],
  ['B · The latch D', 'The "D" of DataLatch, locked by a sliding door bolt. Unique and tied to the name.',
   `<path d="M34 24 H50 A26 26 0 0 1 50 76 H34" fill="none" stroke="${M}" stroke-width="12" stroke-linejoin="round"/><path d="M34 24 V39 M34 61 V76" stroke="${M}" stroke-width="12" stroke-linecap="square"/><rect x="18" y="44" width="40" height="12" rx="6" fill="${A}"/><circle cx="20" cy="50" r="9" fill="${A}"/>`],
  ['C · Signal padlock', 'A padlock with mobile signal bars for a keyhole. Says "mobile data, locked" at a glance.',
   `<path d="M35 46 V35 a15 15 0 0 1 30 0 V46" fill="none" stroke="${M}" stroke-width="9"/><rect x="22" y="44" width="56" height="40" rx="11" fill="${M}"/><rect x="33" y="68" width="7" height="8" rx="2" fill="${D}"/><rect x="43" y="62" width="7" height="14" rx="2" fill="${D}"/><rect x="53" y="56" width="7" height="20" rx="2" fill="${D}"/><rect x="63" y="50" width="7" height="26" rx="2" fill="${D}" opacity=".35"/>`],
  ['D · Data switch', 'A toggle switch with signal bars on the knob. Says "switch data on or off, app by app".',
   `<rect x="12" y="31" width="76" height="38" rx="19" fill="#134E48" stroke="${M}" stroke-width="5"/><circle cx="66" cy="50" r="15" fill="${M}"/><rect x="58" y="51" width="4" height="6" rx="1" fill="${D}"/><rect x="64" y="47" width="4" height="10" rx="1" fill="${D}"/><rect x="70" y="43" width="4" height="14" rx="1" fill="${D}"/><circle cx="31" cy="50" r="4" fill="${M}" opacity=".5"/>`],
  ['E · Data gate', 'The up/down arrows of mobile data with a bar across. You decide what gets through.',
   `<path d="M36 76 V26 M24 38 L36 26 L48 38" fill="none" stroke="${M}" stroke-width="8" stroke-linecap="round" stroke-linejoin="round"/><path d="M64 24 V74 M52 62 L64 74 L76 62" fill="none" stroke="${M}" stroke-width="8" stroke-linecap="round" stroke-linejoin="round"/><rect x="14" y="45" width="72" height="11" rx="5.5" fill="${A}"/>`],
  ['F · Data dial', 'A knob that turns data up or down. Fits the coming data-pack and daily-limit features.',
   `<path d="M24 66 A30 30 0 1 1 76 66" fill="none" stroke="#134E48" stroke-width="9" stroke-linecap="round"/><path d="M24 66 A30 30 0 0 1 50 21" fill="none" stroke="${M}" stroke-width="9" stroke-linecap="round"/><circle cx="50" cy="51" r="17" fill="${M}"/><path d="M50 51 L40 41" stroke="${D}" stroke-width="5" stroke-linecap="round"/>`],
];
const svg = (body, s, bg = D) => `<svg width="${s}" height="${s}" viewBox="0 0 100 100"><rect width="100" height="100" rx="23" fill="${bg}"/>${body}</svg>`;
const mono = (body, s) => `<svg width="${s}" height="${s}" viewBox="0 0 100 100" style="filter:brightness(0) invert(1)">${body}</svg>`;

const card = ([name, idea, body]) => `<div style="background:#fff;border-radius:22px;padding:24px;display:flex;flex-direction:column;gap:16px">
  <div style="display:flex;gap:20px;align-items:center">
    <div style="filter:drop-shadow(0 10px 20px rgba(0,0,0,.25))">${svg(body, 150)}</div>
    <div style="display:flex;flex-direction:column;gap:14px">
      <div style="display:flex;gap:12px;align-items:center;background:#E8ECEA;border-radius:14px;padding:10px 12px">${svg(body, 48)}<span style="font-size:12px;color:#3D4744">DataLatch</span></div>
      <div style="display:flex;gap:12px;align-items:center;background:#1B1F1E;border-radius:14px;padding:10px 12px">${svg(body, 48)}<span style="font-size:12px;color:#D6DDD9">DataLatch</span></div>
      <div style="display:flex;gap:8px;align-items:center;background:#1B1F1E;border-radius:10px;padding:6px 12px;color:#fff;font-size:12px"><span>9:41</span>${mono(body, 16)}<span style="opacity:.6">status bar</span></div>
    </div>
  </div>
  <div><div style="font:700 20px 'Space Grotesk',sans-serif;color:#0E2A26">${name}</div><div style="font-size:14px;line-height:1.45;color:#3D4744;margin-top:4px">${idea}</div></div>
</div>`;

const page = `<div style="width:1200px;background:#F5F6F4;padding:40px;font-family:Inter,sans-serif">
  <div style="font:700 34px 'Space Grotesk',sans-serif;color:#0E2A26">DataLatch logo ideas</div>
  <div style="font-size:15px;color:#5B6461;margin:6px 0 26px">Each shown as the app icon, on light and dark home screens, and as the small white icon in the status bar.</div>
  <div style="display:grid;grid-template-columns:repeat(3,1fr);gap:20px">${C.map(card).join('')}</div></div>`;

(async () => {
  const b = await chromium.launch();
  const p = await b.newPage({ viewport: { width: 1200, height: 800 }, deviceScaleFactor: 2 });
  await p.setContent(`<!doctype html><html><head><meta charset="utf-8"><link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=Space+Grotesk:wght@700&display=block"><style>body{margin:0}</style></head><body>${page}</body></html>`, { waitUntil: 'networkidle' });
  await p.evaluate(() => document.fonts.ready);
  await p.screenshot({ path: __dirname + '/out/logo-ideas.png', fullPage: true });
  await b.close();
})();
