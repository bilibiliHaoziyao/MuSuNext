---
layout: home
title: Home

hero:
  name: MuSu Next
  text: A kernel-based root solution for Android
  tagline: ""
  image:
    src: /logo.png
    alt: MuSu Next
  actions:
    - theme: brand
      text: Get started
      link: /guide/what-is-kernelsu
    - theme: alt
      text: View on GitHub
      link: https://github.com/bilibiliHaoziyao/MuSuNext

features:
  - title: Kernel-based
    details: As the name suggests, MuSu Next runs inside the Linux kernel, giving it more control over userspace apps.
  - title: Root access control
    details: Only permitted apps can access or see su; all other apps remain unaware of it.
  - title: Customizable root privileges
    details: MuSu Next allows customization of su's uid, gid, groups, capabilities, and SELinux rules, hardening root privileges.
  - title: Metamodule system
    details: Pluggable module infrastructure allows systemless /system modifications. Install a metamodule like meta-overlayfs to enable module mounting.
  - title: Two interface styles
    details: COUI (official ColorOS 17 library) and Material — two native styles you can switch at any time without disturbing dark mode.
