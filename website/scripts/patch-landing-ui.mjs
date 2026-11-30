// Add the MuSu Next nav UI that the taste-skill landing dropped:
//   real logo, GitHub icon, dark-mode toggle, 4-language switcher,
//   and root-path browser-language auto-redirect.
// Idempotent: skips a page if the nav UI is already present.
import { readFileSync, writeFileSync } from 'node:fs';
import { dirname, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const HERE = dirname(fileURLToPath(import.meta.url));
const LANDINGS = resolve(HERE, '..', '.taste-skill');

const PAGES = [
  { dir: 'en',    lang: 'en',    short: 'EN' },
  { dir: 'zh_CN', lang: 'zh-CN', short: '简' },
  { dir: 'zh_TW', lang: 'zh-TW', short: '繁' },
  { dir: 'ja_JP', lang: 'ja',    short: '日' },
];

const FAVICON_OLD = '<link rel="icon" href="/assets/favicon.svg" type="image/svg+xml">';
const FAVICON_NEW = [
  '<link rel="icon" href="/favicon.ico" sizes="any">',
  '<link rel="icon" href="/assets/favicon.svg" type="image/svg+xml">',
  '<link rel="apple-touch-icon" href="/logo.png">',
].join('\n');

const LOGO_OLD = '<span class="mark" data-mark="wordmark" aria-hidden="true"></span>';
const LOGO_NEW = '<img src="/logo.png" alt="" width="24" height="24">';

const GH_PATH = 'M12 .297c-6.63 0-12 5.373-12 12 0 5.303 3.438 9.8 8.205 11.385.6.113.82-.258.82-.577 0-.285-.01-1.04-.015-2.04-3.338.724-4.042-1.61-4.042-1.61C4.422 18.07 3.633 17.7 3.633 17.7c-1.087-.744.084-.729.084-.729 1.205.084 1.838 1.236 1.838 1.236 1.07 1.835 2.809 1.305 3.495.998.108-.776.417-1.305.76-1.605-2.665-.3-5.466-1.332-5.466-5.93 0-1.31.465-2.38 1.235-3.22-.135-.303-.54-1.523.105-3.176 0 0 1.005-.322 3.3 1.23.96-.267 1.98-.399 3-.405 1.02.006 2.04.138 3 .405 2.28-1.552 3.285-1.23 3.285-1.23.645 1.653.24 2.873.12 3.176.765.84 1.23 1.91 1.23 3.22 0 4.61-2.805 5.625-5.475 5.92.42.36.81 1.096.81 2.22 0 1.606-.015 2.896-.015 3.286 0 .315.21.69.825.57C20.565 22.092 24 17.592 24 12.297c0-6.627-5.373-12-12-12';

function navIcons(short) {
  return [
    '      <a class="nav-ico" href="https://github.com/bilibiliHaoziyao/MuSuNext" target="_blank" rel="noopener" aria-label="GitHub" title="GitHub">',
    `        <svg class="ic-gh" viewBox="0 0 24 24" aria-hidden="true"><path d="${GH_PATH}"/></svg>`,
    '      </a>',
    '      <button class="nav-ico nav-ico--theme" type="button" id="theme-toggle" aria-label="Toggle dark mode" title="Toggle dark mode">',
    '        <svg class="ic-sun" viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="4"/><path d="M12 2v2M12 20v2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M2 12h2M20 12h2M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4"/></svg>',
    '        <svg class="ic-moon" viewBox="0 0 24 24" aria-hidden="true"><path d="M20.5 14.5A8.6 8.6 0 0 1 9.5 3.5a8.6 8.6 0 1 0 11 11z"/></svg>',
    '      </button>',
    '      <details class="nav-lang">',
    '        <summary class="nav-lang__btn" aria-label="Change language" title="Change language">',
    '          <svg class="ic-globe" viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="9"/><path d="M3 12h18M12 3c2.5 2.7 3.8 5.7 3.8 9s-1.3 6.3-3.8 9c-2.5-2.7-3.8-5.7-3.8-9S9.5 5.7 12 3z"/></svg>',
    `          <span class="nav-lang__cur">${short}</span>`,
    '          <svg class="ic-chev" viewBox="0 0 24 24" aria-hidden="true"><path d="M6 9l6 6 6-6"/></svg>',
    '        </summary>',
    '        <div class="nav-lang__menu">',
    '          <a href="/" data-lang="en">English</a>',
    '          <a href="/zh_CN/" data-lang="zh-CN">简体中文</a>',
    '          <a href="/zh_TW/" data-lang="zh-TW">繁體中文</a>',
    '          <a href="/ja_JP/" data-lang="ja">日本語</a>',
    '        </div>',
    '      </details>',
  ].join('\n');
}

const CSS = `
/* --- nav controls: brand logo, GitHub, theme toggle, language switcher --- */
.nav__logo img { width: 24px; height: 24px; object-fit: contain; }
.nav-ico { display: inline-flex; align-items: center; justify-content: center; width: 32px; height: 32px; border-radius: 8px; color: var(--muted); transition: background .16s, color .16s; }
.nav-ico:hover { color: var(--ink); background: color-mix(in oklab, var(--ink) 8%, transparent); }
.nav-ico svg { width: 18px; height: 18px; fill: none; stroke: currentColor; stroke-width: 1.7; stroke-linecap: round; stroke-linejoin: round; }
.nav-ico .ic-gh { fill: currentColor; stroke: none; }
.nav-ico--theme .ic-sun, .nav-ico--theme .ic-moon { display: none; }
:root[data-theme="light"] .nav-ico--theme .ic-sun, :root:not([data-theme]) .nav-ico--theme .ic-sun { display: block; }
:root[data-theme="dark"] .nav-ico--theme .ic-moon { display: block; }
.nav-lang { position: relative; }
.nav-lang__btn { display: inline-flex; align-items: center; gap: 6px; height: 32px; padding: 0 8px; border-radius: 8px; color: var(--muted); cursor: pointer; list-style: none; }
.nav-lang__btn::-webkit-details-marker { display: none; }
.nav-lang__btn:hover { color: var(--ink); background: color-mix(in oklab, var(--ink) 8%, transparent); }
.nav-lang__btn svg { width: 16px; height: 16px; fill: none; stroke: currentColor; stroke-width: 1.7; stroke-linecap: round; stroke-linejoin: round; }
.nav-lang__cur { font-size: 13px; font-weight: 500; }
.nav-lang__btn .ic-chev { width: 12px; opacity: .6; transition: transform .16s; }
.nav-lang[open] .ic-chev { transform: rotate(180deg); }
.nav-lang__menu { position: absolute; top: calc(100% + 8px); right: 0; z-index: 60; min-width: 156px; padding: 6px; border-radius: 12px; background: var(--card, var(--bg)); box-shadow: 0 12px 32px rgba(0,0,0,.18), inset 0 0 0 1px var(--line); }
.nav-lang__menu a { display: block; padding: 8px 10px; border-radius: 8px; font-size: 14px; color: var(--ink); white-space: nowrap; }
.nav-lang__menu a:hover { background: color-mix(in oklab, var(--ink) 7%, transparent); }
.nav-lang__menu a.is-current { color: var(--accent); font-weight: 600; }
/* --- dark theme: override brand tokens; dark footer flips back to light --- */
:root[data-theme="dark"] {
  --p-bg: #0b1220; --p-surface: #152032; --p-ink: #e8eef5; --p-muted: #9aa8b8;
  --p-accent: #8fc2f2; --p-accent-ink: #0b1220; --p-action: #5aa6e8; --p-action-ink: #08111e;
  --p-inv-bg: #f7fafd; --p-inv-surface: #e4f1fc; --p-inv-ink: #0b1b2b; --p-inv-muted: #3d4c5a;
  --p-inv-accent: #0b1b2b; --p-inv-accent-ink: #f7fafd; --p-inv-action: #0b1b2b; --p-inv-action-ink: #f7fafd;
  color-scheme: dark;
}
:root[data-theme="dark"] .hero__window { background: linear-gradient(160deg, #111c2b, #0b1220 72%); }
:root[data-theme="dark"] main .panel { background: linear-gradient(150deg, #1a2940, #121d2e); }
:root[data-theme="dark"] main .card { --card: #152032; }
:root[data-theme="dark"] .hero__lead { color: var(--p-ink); }
@media (max-width: 359px) { .nav-ico--theme, .nav-lang { display: none; } }`;

const HEAD_SCRIPT = `<script>
(function(){
  if (location.pathname !== '/') return;
  var forced = null; try { forced = localStorage.getItem('musu-lang'); } catch (e) {}
  if (forced) return;
  var l = (navigator.language || '').toLowerCase();
  var m = {'zh-cn':'/zh_CN/','zh-sg':'/zh_CN/','zh-hans':'/zh_CN/','zh-tw':'/zh_TW/','zh-hk':'/zh_TW/','zh-mo':'/zh_TW/','zh-hant':'/zh_TW/','ja':'/ja_JP/','ja-jp':'/ja_JP/'};
  var t = m[l]; if (!t && l.indexOf('zh') === 0) t = '/zh_CN/';
  if (t) location.replace(t);
})();
</script>`;

const BODY_SCRIPT = `<script>
(function(){
  var root = document.documentElement;
  var saved = null, sysDark = window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches;
  try { saved = localStorage.getItem('musu-theme'); } catch (e) {}
  var mode = saved || (sysDark ? 'dark' : 'light');
  function apply(m){ root.setAttribute('data-theme', m); root.setAttribute('data-tone', m); }
  apply(mode);
  var tt = document.getElementById('theme-toggle');
  if (tt) tt.addEventListener('click', function(){
    var next = root.getAttribute('data-theme') === 'dark' ? 'light' : 'dark';
    apply(next); try { localStorage.setItem('musu-theme', next); } catch (e) {}
  });
  var links = document.querySelectorAll('.nav-lang__menu a[data-lang]');
  var L = (root.lang || '').toLowerCase();
  Array.prototype.forEach.call(links, function(a){
    var l = a.getAttribute('data-lang');
    var ll = l.toLowerCase();
    if (ll === L || (ll === 'ja' && L.indexOf('ja') === 0)) { a.className = 'is-current'; a.setAttribute('aria-current', 'true'); }
    a.addEventListener('click', function(){ try { localStorage.setItem('musu-lang', l); } catch (e) {} });
  });
})();
</script>`;

let failed = false;
for (const page of PAGES) {
  const file = resolve(LANDINGS, page.dir, 'index.html');
  let html = readFileSync(file, 'utf8');
  if (html.includes('id="theme-toggle"')) {
    console.log(`skip (already patched): ${page.dir}/index.html`);
    continue;
  }
  const before = html;

  // 1. favicon set
  html = html.replace(FAVICON_OLD, FAVICON_NEW);
  // 2. logo in nav + footer
  html = html.replaceAll(LOGO_OLD, LOGO_NEW);
  // 3. nav controls before the primary button
  html = html.replace('<div class="nav__actions">\n      <a class="btn btn--primary"',
                      `<div class="nav__actions">\n${navIcons(page.short)}\n      <a class="btn btn--primary"`);
  // 4. CSS before </style>
  html = html.replace('\n</style>', `\n${CSS}\n</style>`);
  // 5. head auto-language script before </head>
  html = html.replace('\n</head>', `\n${HEAD_SCRIPT}\n</head>`);
  // 6. body interaction script before </body>
  html = html.replace('\n</body>', `\n${BODY_SCRIPT}\n</body>`);

  // sanity: every injection landed
  const checks = [
    ['favicon.ico', html.includes('href="/favicon.ico"')],
    ['logo img', html.includes('src="/logo.png"')],
    ['theme toggle', html.includes('id="theme-toggle"')],
    ['lang menu', html.includes('class="nav-lang__menu"')],
    ['dark css', html.includes('[data-theme="dark"]')],
    ['head script', html.includes("localStorage.getItem('musu-lang')")],
  ];
  const bad = checks.filter(([, ok]) => !ok).map(([n]) => n);
  if (bad.length || html === before) {
    console.error(`FAIL ${page.dir}: ${bad.join(', ') || 'no change'}`);
    failed = true;
    continue;
  }
  writeFileSync(file, html, 'utf8');
  console.log(`patched: ${page.dir}/index.html`);
}
if (failed) process.exit(1);
