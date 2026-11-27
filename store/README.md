# Google Play listing images

| File | Play Console field | Size |
|---|---|---|
| `images/icon-512.png` | App icon | 512 × 512, 32-bit PNG |
| `images/en/feature-graphic.png` | Feature graphic (English) | 1024 × 500 |
| `images/en/screenshot-1-apps.png` … `screenshot-6-bangla.png` | Phone screenshots (English), in this order | 1080 × 1920 |
| `images/bn/…` | The same, for the Bangla (bn-BD) store listing | |

In Play Console, add Bangla under **Grow > Store presence > Main store listing >
Manage translations**, then upload the `bn` images to the Bangla listing.

The apps shown in the screenshots (Tunely, Streamo, PicBook…) are made-up names, so the
listing doesn't show other companies' brands.

`logo-ideas/logo-ideas.png` shows six icon concepts (A–F).

To regenerate: `cd store/source && node build.js` (screenshots, feature graphics, icon)
and `node logos.js` (logo sheet). Needs Playwright with Chromium. Output lands in
`store/source/out/`.
