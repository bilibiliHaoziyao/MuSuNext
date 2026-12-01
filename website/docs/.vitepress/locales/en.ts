import { createRequire } from 'module'
import { defineConfig } from 'vitepress'

const require = createRequire(import.meta.url)
const pkg = require('vitepress/package.json')

export default defineConfig({
  lang: 'en-US',
  description: 'A kernel-based root solution for Android GKI devices.',

  themeConfig: {
    nav: nav(),

    lastUpdatedText: 'Last updated',

    sidebar: {
      '/guide/': sidebarGuide(),
      '/features/': sidebarFeatures()
    },

    socialLinks: [
      { icon: 'github', link: 'https://github.com/bilibiliHaoziyao/MuSuNext' }
    ],

    footer: {
        message: 'Released under the GPL3 License.',
        copyright: 'Copyright © 2022-present MuSu Next developers.'
    },

    editLink: {
        pattern: 'https://github.com/bilibiliHaoziyao/MuSuNext/edit/main/website/docs/:path',
        text: 'Edit this page on GitHub'
    }
  }
})

function nav() {
  return [
    { text: 'Features', link: '/features/root-access-audit' },
    { text: 'Guide', link: '/guide/what-is-kernelsu' },
    {
      text: 'Tools',
      items: [
        { text: 'Kernel module match', link: '/kmi' },
        { text: 'Signature check', link: '/verify' },
      ],
    },
  ]
}

function sidebarGuide() {
  return [
    {
        text: 'Guide',
        items: [
          { text: 'What is MuSu Next?', link: '/guide/what-is-kernelsu' },
          { text: 'Difference with Magisk', link: '/guide/difference-with-magisk' },
          { text: 'Installation', link: '/guide/installation' },
          { text: 'How to build', link: '/guide/how-to-build' },
          { text: 'Unofficially supported devices', link: '/guide/unofficially-support-devices.md' },
          { text: 'Module guide', link: '/guide/module.md' },
          { text: 'Metamodule', link: '/guide/metamodule.md' },
          { text: 'Module WebUI', link: '/guide/module-webui.md' },
          { text: 'Module Configuration', link: '/guide/module-config.md' },
          { text: 'One-shot Scripts', link: '/guide/module-script.md' },
          { text: 'App Profile', link: '/guide/app-profile.md' },
          { text: 'Rescue from bootloop', link: '/guide/rescue-from-bootloop.md' },
          { text: 'x86_64 support', link: '/guide/x86_64-support' },
          { text: 'FAQ', link: '/guide/faq' },
          { text: 'Hidden features', link: '/guide/hidden-features' },
        ]
    }
  ]
}


function sidebarFeatures() {
  return [
    {
      text: 'Features',
      items: [
        { text: 'Interface Styles', link: '/features/ui-styles' },
        { text: 'Settings Without a Kernel', link: '/features/no-root-mode' },
        { text: 'Root Access Audit', link: '/features/root-access-audit' },
        { text: 'MuZygisk (Built-in Zygisk)', link: '/features/muzygisk' },
        { text: 'MuMount (Built-in Metamodule)', link: '/features/mumount' },
        { text: 'Snapshot Backup & Restore', link: '/features/snapshot-backup' },
        { text: 'Environment Check', link: '/features/environment-check' },
      ]
    }
  ]
}
