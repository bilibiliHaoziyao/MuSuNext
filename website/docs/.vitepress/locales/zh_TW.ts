import { createRequire } from 'module'
import { defineConfig } from 'vitepress'

const require = createRequire(import.meta.url)
const pkg = require('vitepress/package.json')

export default defineConfig({
  lang: 'zh-TW',
  description: '一個基於核心，適用於 Android GKI 的 Root 解決方案。',

  themeConfig: {
    nav: nav(),

    lastUpdatedText: '上次更新',

    sidebar: {
      '/zh_TW/guide/': sidebarGuide(),
      '/zh_TW/features/': sidebarFeatures()
    },

    socialLinks: [
      { icon: 'github', link: 'https://github.com/bilibiliHaoziyao/MuSuNext' }
    ],

    footer: {
        message: '係依據 GPL3 授權發行。',
        copyright: 'Copyright © 2022-目前 MuSu Next 開發人員。'
    },

    editLink: {
        pattern: 'https://github.com/bilibiliHaoziyao/MuSuNext/edit/main/website/docs/:path',
        text: '在 GitHub 中編輯本頁面'
    }
  }
})

function nav() {
  return [
    { text: '特色功能', link: '/zh_TW/features/root-access-audit' },
    { text: '指南', link: '/zh_TW/guide/what-is-kernelsu' },
    {
      text: '工具',
      items: [
        { text: '內核模組匹配', link: '/zh_TW/kmi' },
        { text: '簽章校驗', link: '/zh_TW/verify' },
      ],
    },
  ]
}

function sidebarGuide() {
  return [
    {
        text: 'Guide',
        items: [
          { text: '什麼是 MuSu Next？', link: '/zh_TW/guide/what-is-kernelsu' },
          { text: 'MuSu Next 與 Magisk 的差異', link: '/zh_TW/guide/difference-with-magisk' },
          { text: '安裝', link: '/zh_TW/guide/installation' },
          { text: '如何建置？', link: '/zh_TW/guide/how-to-build' },
          { text: '非官方支援裝置', link: '/zh_TW/guide/unofficially-support-devices.md' },
          { text: '模組指南', link: '/zh_TW/guide/module.md' },
          { text: '元模組', link: '/zh_TW/guide/metamodule.md' },
          { text: '模組 WebUI', link: '/zh_TW/guide/module-webui.md' },
          { text: '模組配置', link: '/zh_TW/guide/module-config.md' },
          { text: '一次性腳本', link: '/zh_TW/guide/module-script.md' },
          { text: 'App Profile', link: '/zh_TW/guide/app-profile.md' },
          { text: '搶救開機迴圈', link: '/zh_TW/guide/rescue-from-bootloop.md' },
          { text: 'x86_64 支援', link: '/zh_TW/guide/x86_64-support' },
          { text: '常見問題', link: '/zh_TW/guide/faq' },
          { text: '隱藏功能', link: '/zh_TW/guide/hidden-features' },
        ]
    }
  ]
}


function sidebarFeatures() {
  return [
    {
      text: '特色功能',
      items: [
        { text: '介面風格', link: '/zh_TW/features/ui-styles' },
        { text: '未安裝也能進設定頁', link: '/zh_TW/features/no-root-mode' },
        { text: 'Root 存取稽核', link: '/zh_TW/features/root-access-audit' },
        { text: 'MuZygisk（內建 Zygisk）', link: '/zh_TW/features/muzygisk' },
        { text: 'MuMount（內建元模組）', link: '/zh_TW/features/mumount' },
        { text: '快照備份與還原', link: '/zh_TW/features/snapshot-backup' },
        { text: '環境檢測', link: '/zh_TW/features/environment-check' },
      ]
    }
  ]
}
