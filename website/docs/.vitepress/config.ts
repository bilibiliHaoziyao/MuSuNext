import { defineConfig, SiteConfig } from 'vitepress'
import llmstxt from 'vitepress-plugin-llms'
import locales from './locales'
import { SITE_URL, transformPageData } from './seo'
import { readdir, writeFile } from 'fs/promises'
import { resolve } from 'path'

// Translated docs are left out of llms.txt / llms-full.txt to avoid duplicated content.
// The plugin renames "<locale>/index.md" to "<locale>.md", so match both forms.
const translatedDocs = Object.keys(locales.locales)
    .filter(locale => locale !== 'root')
    .flatMap(locale => [`${locale}/**`, `${locale}.md`])

// The plugin already prefixes {description} with "> ".
const llmsTxtTemplate = `# {title}

{description}

{details}

## Official links

- Website & Documentation: ${SITE_URL}
- Source code: https://github.com/bilibiliHaoziyao/MuSuNext
- Downloads (manager APK and LKM): https://github.com/bilibiliHaoziyao/MuSuNext/releases
- Bilibili: https://b23.tv/6UtmCB0

## Table of Contents

{toc}
`

export default defineConfig( {
    title: 'MuSu Next',
    base: '/',
    locales: locales.locales,
    transformPageData,
    vite: {
        plugins: [
            llmstxt({
                domain: SITE_URL,
                // The hint is hidden text on the home page; leave the page content untouched.
                injectLLMHint: false,
                sidebar: locales.locales.root.themeConfig.sidebar,
                ignoreFilesPerOutput: {
                    llmsTxt: translatedDocs,
                    llmsFullTxt: translatedDocs,
                },
                customLLMsTxtTemplate: llmsTxtTemplate,
                customTemplateVariables: {
                    title: 'MuSu Next',
                    description: 'MuSu Next is an open-source, kernel-based root solution for Android GKI devices, running as a loadable kernel module.',
                    details: 'MuSu Next runs inside the Linux kernel and grants root access to permitted apps directly from kernel space. ' +
                        'It consists of a loadable kernel module (LKM), the userspace daemon `ksud`, and the MuSu Next manager app. ' +
                        'Most Magisk modules work on MuSu Next; modules that modify `/system` require a metamodule such as meta-overlayfs.',
                },
            }),
        ],
    },
    head: [
        // Domain migration: su.novasync.cn -> 慕苏.慕寒.cn (xn--jiu285e.xn--7ct11k.cn).
        // GitHub Pages has no server-side redirect, so fall back to a client one.
        ['script', {}, `(function(){
  var OLD='su.novasync.cn';
  var h=location.hostname.toLowerCase();
  if(h!==OLD&&h!=='www.'+OLD)return;
  location.replace('https://xn--jiu285e.xn--7ct11k.cn'+location.pathname+location.search+location.hash);
})();`],
        // The four home routes are static landing pages written after build,
        // while VitePress's SPA router still holds the stale in-memory home
        // component. Force a full page load for brand-logo links so visitors
        // reach the new landing page instead of the old VitePress home.
        ['script', {}, `(function(){
  var HOMES = ['/', '/zh_CN/', '/zh_TW/', '/ja_JP/'];
  function isHome(href){
    if (!href) return false;
    var p = href;
    try { p = new URL(href, location.href).pathname; } catch (e) {}
    return HOMES.indexOf(p) !== -1;
  }
  document.addEventListener('click', function(e){
    // NOTE: ignore e.defaultPrevented — VitePress's router marks the event in
    // an earlier capture listener; we still need to force the full navigation.
    if (e.button !== 0 || e.metaKey || e.ctrlKey || e.shiftKey || e.altKey) return;
    var t = e.target;
    var a = t && t.closest ? t.closest('a') : null;
    if (!a) return;
    var isTitle = a.classList.contains('title') || (a.closest && a.closest('.VPNavBarTitle'));
    if (!isTitle || !isHome(a.getAttribute('href'))) return;
    e.preventDefault();
    e.stopImmediatePropagation();
    window.location.assign(a.getAttribute('href'));
  }, true);
})();`],
        ['link', { rel: 'icon', type: 'image/x-icon', href: '/favicon.ico' }],
        ['link', { rel: 'icon', type: 'image/png', sizes: '192x192', href: '/logo.png' }],
        ['link', { rel: 'apple-touch-icon', sizes: '192x192', href: '/logo.png' }],
        ['script', {
            async: 'async',
            src: 'https://pagead2.googlesyndication.com/pagead/js/adsbygoogle.js?client=ca-pub-2610070972052494',
            crossorigin: 'anonymous',
        }],
    ],
    sitemap: {
        hostname: SITE_URL
    },
    buildEnd: async (config: SiteConfig) => {
        const templateDir = resolve(config.outDir, 'templates');
        const templateList = resolve(templateDir, "index.json");
        let files = [];
        try {
            files = await readdir(templateDir);
            files = files.filter(file => !file.startsWith('.'));
        } catch(e) {
            // ignore
        }
        await writeFile(templateList, JSON.stringify(files));
    }
})
