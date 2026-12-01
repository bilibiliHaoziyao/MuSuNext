// After `vitepress build`, replace the four home pages with the taste-skill landing pages.
// Documentation, KMI lookup, signature check and all other pages stay untouched.
import { copyFileSync, cpSync, mkdirSync, existsSync, readdirSync } from 'node:fs';
import { resolve, dirname } from 'node:path';
import { fileURLToPath } from 'node:url';

const HERE = dirname(fileURLToPath(import.meta.url));
const SITE = resolve(HERE, '..');
const LANDINGS = resolve(SITE, '.taste-skill');
const DIST = resolve(SITE, 'docs/.vitepress/dist');

// dist path -> landing source
const targets = [
  ['index.html', 'en/index.html'],
  ['zh_CN/index.html', 'zh_CN/index.html'],
  ['zh_TW/index.html', 'zh_TW/index.html'],
  ['ja_JP/index.html', 'ja_JP/index.html'],
];

let ok = true;
for (const [dest, srcRel] of targets) {
  const src = resolve(LANDINGS, srcRel);
  const destPath = resolve(DIST, dest);
  if (!existsSync(src)) {
    console.error(`missing landing source: ${srcRel}`);
    ok = false;
    continue;
  }
  if (!existsSync(dirname(destPath))) mkdirSync(dirname(destPath), { recursive: true });
  copyFileSync(src, destPath);
  console.log(`landing applied: ${dest}`);
}

// The landing pages ship their own flat /assets tree (system.css, ui/*.css, *.js).
// VitePress only emits hashed bundles into dist/assets, so without this copy the four
// home pages load with every stylesheet and script missing (404) and render unstyled.
const assetsSrc = resolve(LANDINGS, 'assets');
if (existsSync(assetsSrc)) {
  cpSync(assetsSrc, resolve(DIST, 'assets'), { recursive: true });
  console.log('landing assets copied: /assets/**');
} else {
  console.warn('landing assets missing: home pages would render unstyled');
  ok = false;
}

// Root-level files the landing references (/favicon.ico, /logo.png).
const rootSrc = resolve(LANDINGS, '_root');
if (existsSync(rootSrc)) {
  const names = readdirSync(rootSrc);
  for (const name of names) {
    copyFileSync(resolve(rootSrc, name), resolve(DIST, name));
  }
  console.log(`landing root files copied: ${names.join(', ')}`);
}

if (!ok) process.exit(1);
