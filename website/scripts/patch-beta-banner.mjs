// Persistent beta banner on top of the four landing pages (idempotent).
// Inserts a fixed red strip above the nav, shifts the fixed nav and the page
// content down by the strip height, and keeps the mobile sheet aligned.
import { readFileSync, writeFileSync } from 'node:fs';
import { dirname, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const HERE = dirname(fileURLToPath(import.meta.url));
const LANDINGS = resolve(HERE, '..', '.taste-skill');

const PAGES = [
  { dir: 'en',    text: 'This software is in Beta testing and may have various issues.' },
  { dir: 'zh_CN', text: '软件目前处于 Beta 测试阶段，可能存在各种问题' },
  { dir: 'zh_TW', text: '軟體目前處於 Beta 測試階段，可能存在各種問題' },
  { dir: 'ja_JP', text: 'ソフトウェアは現在 Beta テスト段階にあり、様々な問題が発生する可能性があります。' },
];

const START = '/* beta banner:start */';
const END = '/* beta banner:end */';

const CSS = `${START}
:root { --beta-h: 34px; }
.beta-banner {
  position: fixed; inset: 0 0 auto 0; z-index: 70;
  box-sizing: border-box; min-height: var(--beta-h);
  display: flex; align-items: center; justify-content: center;
  padding: 6px 16px; text-align: center;
  background: #c81d25; color: #fff;
  font: 500 13px/1.35 var(--font-text); letter-spacing: .01em;
}
.nav { top: var(--beta-h); }
body { padding-top: var(--beta-h); }
section[id] { scroll-margin-top: var(--beta-h); }
@media (max-width: 1023px) {
  .nav.is-open .nav__links { top: calc(var(--nav) + var(--beta-h)); }
}
@media (max-width: 639px) {
  :root { --beta-h: 46px; }
  .beta-banner { font-size: 12px; padding: 5px 14px; }
}
${END}`;

let failed = false;
for (const page of PAGES) {
  const file = resolve(LANDINGS, page.dir, 'index.html');
  let html = readFileSync(file, 'utf8');
  const before = html;

  // CSS block: replace if present (so future edits to this script propagate).
  const si = html.indexOf(START);
  const ei = html.indexOf(END);
  if (si >= 0 && ei > si) {
    html = html.slice(0, si) + CSS + html.slice(ei + END.length);
  } else {
    if (!html.includes('\n</style>')) { console.error(`FAIL ${page.dir}: </style> anchor missing`); failed = true; continue; }
    html = html.replace('\n</style>', `\n${CSS}\n</style>`);
  }

  // Banner markup: insert right after <body>, before the nav header.
  if (html.includes('class="beta-banner"')) {
    html = html.replace(/(<div class="beta-banner"[^>]*>)[\s\S]*?(<\/div>)/, (m, a, b) => a + page.text + b);
  } else {
    if (!html.includes('<body>\n')) { console.error(`FAIL ${page.dir}: <body> anchor missing`); failed = true; continue; }
    html = html.replace('<body>\n', `<body>\n<div class="beta-banner">${page.text}</div>\n`);
  }

  const checks = html.includes(`<div class="beta-banner">${page.text}</div>`)
    && html.includes(START) && html.includes('--beta-h: 34px');
  if (!checks) { console.error(`FAIL ${page.dir}: verification`); failed = true; continue; }

  if (html === before) console.log(`skip (already patched): ${page.dir}/index.html`);
  else { writeFileSync(file, html, 'utf8'); console.log(`beta banner applied: ${page.dir}/index.html`); }
}
if (failed) process.exit(1);
