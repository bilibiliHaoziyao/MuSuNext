---
description: The MuSu Next manager ships four interface styles — Miuix, Material, Life Design and COUI — switchable at any time in Settings.
---

# Interface Styles

> Life Design arrived in 0.0.13, COUI in 0.0.14. All four are native UI, not WebViews.

One manager, four looks. A style changes appearance only, never behaviour — each one covers all 19 screens, including dialogs, the bottom bar and module WebUIs.

## The four styles

| Style | Visual origin | Characteristics | Suits |
|---|---|---|---|
| Miuix | Xiaomi HyperOS | Default, grouped lists, light grey background | Users who like system settings |
| Material | Material Design 3 | Rounded cards, M3 components and semantic colour | Google's native design language |
| Life Design (Beta) | This website | Deep ink-blue ground, teal accents, tabular numerals | Dark, technical aesthetics |
| COUI (Beta) | ColorOS 17 | Bright blue `#0080FF`, 24dp grouped cards, three-step label greys | OPPO / OnePlus / realme users |

## Switching

**Settings → UI Style**, a four-segment selector. The change applies immediately.

- No restart, no re-login.
- Switching a style does **not** touch dark / light / AMOLED mode — every style adapts to all three colour modes, and round-tripping keeps your choice.
- The selection is persisted and restored on next launch.

## Design constraints

A style is not a recolour — each is a separate visual layer:

- Each has its own token source as the single origin of colours; no raw colour literals in screens. Change one token and every screen follows.
- Content gutters are a uniform 16dp, so content does not jump sideways when you switch styles.
- Top bars respect the status bar height; titles never collide with the clock or a punch-hole camera.

## What Beta means

Life Design and COUI are marked Beta: screen coverage and interaction are complete and fit for daily use, but visual details may still be tuned between releases (spacing, motion duration, the occasional corner radius). If something looks off, open an issue on GitHub with a screenshot.
