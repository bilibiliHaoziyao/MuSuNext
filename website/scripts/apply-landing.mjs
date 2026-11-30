// After `vitepress build`, replace the four home pages with the taste-skill landing pages.
// Documentation, KMI lookup, signature check and all other pages stay untouched.
import { copyFileSync, mkdirSync, existsSync } from 'node:fs';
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
if (!ok) process.exit(1);
