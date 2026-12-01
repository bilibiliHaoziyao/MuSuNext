import { createRequire } from 'module'
import { defineConfig } from 'vitepress'

const require = createRequire(import.meta.url)
const pkg = require('vitepress/package.json')

export default defineConfig({
  lang: 'ja-JP',
  description: 'Android GKI デバイス向けのカーネルベースの root ソリューション',

  themeConfig: {
    nav: nav(),

    lastUpdatedText: '最終更新',

    sidebar: {
      '/ja_JP/guide/': sidebarGuide(),
      '/ja_JP/features/': sidebarFeatures()
    },

    socialLinks: [
      { icon: 'github', link: 'https://github.com/bilibiliHaoziyao/MuSuNext' }
    ],

    footer: {
      message: 'GPL3 ライセンスでリリースされています。',
      copyright: 'Copyright © 2022-現在 MuSu Next 開発者。'
    },

    editLink: {
      pattern: 'https://github.com/bilibiliHaoziyao/MuSuNext/edit/main/website/docs/:path',
      text: 'GitHub でこのページを編集'
    }
  }
})

function nav() {
  return [
    { text: '特色機能', link: '/ja_JP/features/root-access-audit' },
    { text: 'ガイド', link: '/ja_JP/guide/what-is-kernelsu' },
    {
      text: 'ツール',
      items: [
        { text: 'カーネルモジュールの照合', link: '/ja_JP/kmi' },
        { text: '署名の検証', link: '/ja_JP/verify' },
      ],
    },
  ]
}

function sidebarGuide() {
  return [
    {
      text: 'ガイド',
      items: [
        { text: 'MuSu Next とは?', link: '/ja_JP/guide/what-is-kernelsu' },
        { text: 'インストール', link: '/ja_JP/guide/installation' },
        { text: 'ビルドするには?', link: '/ja_JP/guide/how-to-build' },
        { text: '非公式の対応デバイス', link: '/ja_JP/guide/unofficially-support-devices.md' },
        { text: 'モジュールのガイド', link: '/ja_JP/guide/module.md' },
        { text: 'メタモジュール', link: '/ja_JP/guide/metamodule.md' },
        { text: 'モジュール設定', link: '/ja_JP/guide/module-config.md' },
        { text: 'ワンショットスクリプト', link: '/ja_JP/guide/module-script.md' },
        { text: 'ブートループからの復旧', link: '/ja_JP/guide/rescue-from-bootloop.md' },
        { text: 'x86_64 サポート', link: '/ja_JP/guide/x86_64-support' },
        { text: 'よくある質問', link: '/ja_JP/guide/faq' },
        { text: '隠し機能', link: '/ja_JP/guide/hidden-features' },
      ]
    }
  ]
}


function sidebarFeatures() {
  return [
    {
      text: '特色機能',
      items: [
        { text: 'インターフェーススタイル', link: '/ja_JP/features/ui-styles' },
        { text: 'カーネルなしで設定画面へ', link: '/ja_JP/features/no-root-mode' },
        { text: 'Root アクセス監査', link: '/ja_JP/features/root-access-audit' },
        { text: 'MuZygisk（内蔵 Zygisk）', link: '/ja_JP/features/muzygisk' },
        { text: 'MuMount（内蔵メタモジュール）', link: '/ja_JP/features/mumount' },
        { text: 'スナップショットのバックアップと復元', link: '/ja_JP/features/snapshot-backup' },
        { text: '環境チェック', link: '/ja_JP/features/environment-check' },
      ]
    }
  ]
}
