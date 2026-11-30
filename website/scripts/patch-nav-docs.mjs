// Incremental patch on top of patch-landing-ui.mjs:
//   1) add a "Docs" dropdown (Guide / Kernel module match / Signature check), language-prefixed
//   2) fix current-language highlight (case-insensitive match)
import { readFileSync, writeFileSync } from 'node:fs';
import { dirname, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const HERE = dirname(fileURLToPath(import.meta.url));
const LANDINGS = resolve(HERE, '..', '.taste-skill');

const PAGES = [
  {
    dir: 'en', prefix: '', label: 'Docs',
    items: [['Guide', '/guide/what-is-kernelsu.html'], ['Kernel module match', '/kmi.html'], ['Signature check', '/verify.html']],
  },
  {
    dir: 'zh_CN', prefix: '/zh_CN', label: '文档',
    items: [['指南', '/guide/what-is-kernelsu.html'], ['内核模块匹配', '/kmi.html'], ['签名校验', '/verify.html']],
  },
  {
    dir: 'zh_TW', prefix: '/zh_TW', label: '文件',
    items: [['指南', '/guide/what-is-kernelsu.html'], ['內核模塊匹配', '/kmi.html'], ['簽章校驗', '/verify.html']],
  },
  {
    dir: 'ja_JP', prefix: '/ja_JP', label: 'ドキュメント',
    items: [['ガイド', '/guide/what-is-kernelsu.html'], ['カーネルモジュールの照合', '/kmi.html'], ['署名の検証', '/verify.html']],
  },
];

const BOOK_SVG = '<svg class="ic-globe" viewBox="0 0 24 24" aria-hidden="true"><path d="M4 5.5A2.5 2.5 0 0 1 6.5 3H11a2 2 0 0 1 2 2v16a2 2 0 0 0-2-2H6.5A2.5 2.5 0 0 1 4 16.5zM20 5.5A2.5 2.5 0 0 0 17.5 3H13a2 2 0 0 0-2 2v16a2 2 0 0 1 2-2h4.5a2.5 2.5 0 0 0 2.5-2.5z"/></svg>';

const OLD_HIGHLIGHT = "if (l === L || (l === 'ja' && L.indexOf('ja') === 0)) { a.className = 'is-current'; a.setAttribute('aria-current', 'true'); }";
const NEW_HIGHLIGHT = "var ll = l.toLowerCase();\n    if (ll === L || (ll === 'ja' && L.indexOf('ja') === 0)) { a.className = 'is-current'; a.setAttribute('aria-current', 'true'); }";

const DOCS_CSS = '\n.nav-docs .nav-lang__menu { min-width: 210px; }';

let failed = false;
for (const page of PAGES) {
  const file = resolve(LANDINGS, page.dir, 'index.html');
  let html = readFileSync(file, 'utf8');

  if (html.includes('class="nav-lang nav-docs"')) {
    console.log(`skip (docs already present): ${page.dir}/index.html`);
    continue;
  }

  // 1. fix highlight (only if old form still there)
  if (html.includes(OLD_HIGHLIGHT)) {
    html = html.replace(OLD_HIGHLIGHT, NEW_HIGHLIGHT);
  }

  // 2. build docs dropdown
  const links = page.items.map(([text, path]) =>
    `          <a href="${page.prefix}${path}">${text}</a>`).join('\n');
  const docs = [
    '      <details class="nav-lang nav-docs">',
    '        <summary class="nav-lang__btn" aria-label="Documentation" title="Documentation">',
    `          ${BOOK_SVG}`,
    `          <span class="nav-lang__cur">${page.label}</span>`,
    '          <svg class="ic-chev" viewBox="0 0 24 24" aria-hidden="true"><path d="M6 9l6 6 6-6"/></svg>',
    '        </summary>',
    '        <div class="nav-lang__menu">',
    links,
    '        </div>',
    '      </details>',
  ].join('\n');

  const anchor = '      <details class="nav-lang">';
  if (!html.includes(anchor)) { console.error(`FAIL ${page.dir}: lang anchor missing`); failed = true; continue; }
  html = html.replace(anchor, `${docs}\n${anchor}`);

  // 3. widen docs menu CSS
  html = html.replace('\n</style>', `${DOCS_CSS}\n</style>`);

  const ok = html.includes('class="nav-lang nav-docs"') && html.includes('var ll = l.toLowerCase()') && html.includes('min-width: 210px');
  if (!ok) { console.error(`FAIL ${page.dir}: injection check`); failed = true; continue; }

  writeFileSync(file, html, 'utf8');
  console.log(`patched docs: ${page.dir}/index.html`);
}
if (failed) process.exit(1);
