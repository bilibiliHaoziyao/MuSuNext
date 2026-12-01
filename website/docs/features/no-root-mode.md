---
description: The manager opens and reaches Settings even before the MuSu Next kernel is installed; available options work, root-only screens say so plainly.
---

# Settings Without a Kernel

> Available since 0.0.14.

Want to see what the manager looks like before flashing? Or the kernel is not ready yet and you only want to change the language or the interface style? Now you can: **the manager reaches Settings on a device with no MuSu Next kernel**, instead of stalling on a splash screen or an empty page.

## What works

| Area | Without the kernel |
|---|---|
| Interface style | Available — pick any of the four |
| Dark / light / AMOLED | Available |
| Language | Available, five languages |
| About, open-source licences | Available |
| Send logs | Available (system and manager logs can still be exported) |
| Templates, built-in components, snapshots, advanced | Hidden — no dead switches |

## Screens that need the kernel

Superuser, Security audit, Snapshots, Sulog and Built-in components show an "MuSu Next is not installed" explanation with an install entry point, rather than a blank page or "no data".

That is deliberate:

- No switch that cannot take effect, so nobody believes a feature is already on;
- No faked success — a failed operation reports failure;
- The empty state points at the next step: flash the kernel.

## After installing

Once the kernel is flashed and the device rebooted, the same manager app needs no reinstall: the hidden sections appear, and your chosen style and language stay as they were.
