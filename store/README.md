# Google Play listing images

| File | Play Console field | Size |
|---|---|---|
| `images/icon-512.png` | App icon | 512 × 512, 32-bit PNG |
| `images/feature-graphic.png` | Feature graphic | 1024 × 500 |
| `images/screenshot-1-apps.png` … `screenshot-6-bangla.png` | Phone screenshots (in this order) | 1080 × 1920 |

The apps shown in the screenshots (Tunely, Streamo, PicBook…) are made-up names, so the
listing doesn't show other companies' brands.

To regenerate after a change: `cd store/source && node build.js` (needs Playwright with
Chromium). Images land in `store/source/out/`.
