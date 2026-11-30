// Docs nav rework (idempotent):
//   1) Desktop Docs dropdown: 3 items -> 2 items (Guide + Features)
//   2) Add a mobile-only Docs dropdown at the TOP of nav__links (inside the
//      hamburger sheet), so the docs entry sits above the main menu instead of
//      in the bottom actions bar.
//   3) Hide the desktop Docs dropdown on small screens to avoid duplication.
import { readFileSync, writeFileSync } from 'node:fs';
import { dirname, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const HERE = dirname(fileURLToPath(import.meta.url));
const LANDINGS = resolve(HERE, '..', '.taste-skill');

const BOOK_SVG = '<svg class="ic-globe" viewBox="0 0 24 24" aria-hidden="true"><path d="M4 5.5A2.5 2.5 0 0 1 6.5 3H11a2 2 0 0 1 2 2v16a2 2 0 0 0-2-2H6.5A2.5 2.5 0 0 1 4 16.5zM20 5.5A2.5 2.5 0 0 0 17.5 3H13a2 2 0 0 0-2 2v16a2 2 0 0 1 2-2h4.5a2.5 2.5 0 0 0 2.5-2.5z"/></svg>';

const PAGES = [
  { dir: 'en', label: 'Docs', guide: 'Guide', features: 'Features', prefix: '' },
  { dir: 'zh_CN', label: '文档', guide: '指南', features: '特色功能', prefix: '/zh_CN' },
  { dir: 'zh_TW', label: '文件', guide: '指南', features: '特色功能', prefix: '/zh_TW' },
  { dir: 'ja_JP', label: 'ドキュメント', guide: 'ガイド', features: '特色機能', prefix: '/ja_JP' },
];

const GUIDE_PATH = '/guide/what-is-kernelsu.html';
const FEATURES_PATH = '/features/root-access-audit.html';

// CSS added once per page: mobile docs dropdown + hide desktop docs on small screens.
const CSS = `
/* docs rework: docs entry at top of mobile sheet, desktop dropdown hidden there */
.nav-docs-mobile { display: none; }
@media (max-width: 1023px) {
  .nav__actions > .nav-docs { display: none; }
  .nav.is-open .nav-docs-mobile { display: block; border-bottom: 1px solid var(--line); }
  .nav.is-open .nav-docs-mobile .nav-lang__btn { height: 56px; width: 100%; padding: 0; border-radius: 0; color: var(--ink); font-size: 20px; }
  .nav.is-open .nav-docs-mobile .nav-lang__menu { position: static; top: auto; right: auto; min-width: 0; width: 100%; box-shadow: none; border: 0; padding: 0 0 var(--s-3); background: none; }
  .nav.is-open .nav-docs-mobile .nav-lang__menu a { padding: 10px 0; font-size: 17px; }
}`;

let failed = false;
for (const page of PAGES) {
  const file = resolve(LANDINGS, page.dir, 'index.html');
  let html = readFileSync(file, 'utf8');
  const before = html;

  // 1) Replace desktop dropdown menu body (between its <div class="nav-lang__menu"> and </div>)
  //    targeting only the .nav-docs details block.
  const guideHref = page.prefix + GUIDE_PATH;
  const featHref = page.prefix + FEATURES_PATH;
  const desktopRe = /(<details class="nav-lang nav-docs">[\s\S]*?<div class="nav-lang__menu">)([\s\S]*?)(\s*<\/div>)/;
  if (!desktopRe.test(html)) { console.error(`FAIL ${page.dir}: desktop docs block not found`); failed = true; continue; }
  const twoLinks = `\n          <a href="${guideHref}">${page.guide}</a>\n          <a href="${featHref}">${page.features}</a>`;
  html = html.replace(desktopRe, (m, a, _body, c) => a + twoLinks + c);

  // 2) Insert mobile-only docs dropdown as first child of nav__links.
  if (!html.includes('nav-docs-mobile')) {
    const mobileBlock = [
      `      <details class="nav-lang nav-docs nav-docs-mobile">`,
      `        <summary class="nav-lang__btn" aria-label="Documentation" title="Documentation">`,
      `          ${BOOK_SVG}`,
      `          <span class="nav-lang__cur">${page.label}</span>`,
      `          <svg class="ic-chev" viewBox="0 0 24 24" aria-hidden="true"><path d="M6 9l6 6 6-6"/></svg>`,
      `        </summary>`,
      `        <div class="nav-lang__menu">`,
      `          <a href="${guideHref}">${page.guide}</a>`,
      `          <a href="${featHref}">${page.features}</a>`,
      `        </div>`,
      `      </details>`,
    ].join('\n');
    const navAnchor = '    <nav class="nav__links" aria-label="Main">\n';
    if (!html.includes(navAnchor)) { console.error(`FAIL ${page.dir}: nav__links anchor missing`); failed = true; continue; }
    html = html.replace(navAnchor, navAnchor + mobileBlock + '\n');
  }

  // 3) Add CSS (once).
  if (!html.includes('.nav-docs-mobile { display: none; }')) {
    html = html.replace('\n</style>', `\n${CSS}\n</style>`);
  }

  const checks = html.includes(`<a href="${featHref}">${page.features}</a>`)
    && html.includes('nav-docs-mobile')
    && !html.includes('<a href="' + page.prefix + '/kmi.html">');
  if (!checks) { console.error(`FAIL ${page.dir}: verification`); failed = true; continue; }
  if (html === before) console.log(`skip (already reworked): ${page.dir}/index.html`);
  else { writeFileSync(file, html, 'utf8'); console.log(`reworked docs nav: ${page.dir}/index.html`); }
}
if (failed) process.exit(1);
