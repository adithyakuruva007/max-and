# Appearance

**Last verified:** 2026-12-26

Max uses a unified flat dark visual theme designed around a graphite background (`#1A1A1E`), raised card surfaces (`#242428`), crisp outline borders (`#35353B`), high-contrast text (`#F4F4F5`), muted secondary labels (`#96969E`), and warm amber accents (`#F7C65C`). Semantic status indicators use green (`#4CC38A`), amber-orange (`#F08C3A`), and red (`#E5534B`).

The UI avoids shadows, tonal elevation tinting, gradients, and blue accents. Typography uses bundled Geist font weights 400 (Regular) and 500 (Medium) across headings, body text, and labels. Shapes follow consistent radii: `20dp` for grouped cards and dialogs, `24dp` for the chat composer, and fully round pill/circle geometry for buttons, chips, and icon actions.

## Behavior

- **Unified dark palette**: The application renders the flat dark reference palette across mobile and desktop regardless of system light/dark preference. System status and navigation bars always use light icons over transparent bars so controls remain readable against `#1A1A1E`.
- **Pre-Compose launch frame**: Both day and night Android window styles set the window background to `#1A1A1E` to avoid a white or mismatched flash during cold start.
- **Navigation chrome**: Home uses a centered header with round outline buttons (`48dp`), the original Max logo displayed statically (no spinning), a short time-aware 2–3 word greeting when the chat is empty, and a flat composer whose bottom-right controls show the active provider logo button (opening the service selector popup) beside the primary round button that transitions between voice input (empty), send (text entered), and stop (loading). Settings opens a vertical grouped list where each section navigates to its own screen with back navigation; opening Services directly from the chat header's top-right button returns directly to chat on back.
- **Navigation motion**: Screen transitions between chat, Settings, and Notifications use horizontal slide-and-fade animations with Material 3 emphasized easing (no shadows, gradients, or bounce). Moving between the Settings list and its sub-screens uses directional shared-axis horizontal slide-and-fade transitions while header titles cross-fade.
- **Accessibility & menus**: Connection status dots in Services carry explicit content descriptions matching each connection state. All modal bottom sheets and dialogs use flat `#242428` surfaces with zero tonal elevation and normal `20dp` top corners (avoiding arched clipping); dropdown menus use `12dp` corners and respect safe insets.
- **Iconography**: Core navigation and action controls share a single outline stroke icon style (`24×24` viewport, `1.8` stroke weight, rounded caps and joins).

## Component guidance

When adding new surfaces, use the shared card (`#242428`, `20dp` radius), grouped list row (`64dp` min height), round icon button (`48dp`), pill button (`48dp` height), and outline icon components so spacing, borders, and contrast stay consistent without introducing shadows or gradients.

## Key Files

| File | Purpose |
|------|---------|
| `composeApp/.../ui/Theme.kt` | Reference palette tokens, radii, shapes, Geist typography, and flat surface helpers |
| `composeApp/.../ui/MaxMotion.kt` | Shared Material 3 emphasized slide-and-fade navigation transition specs |
| `composeApp/.../ui/components/MaxDesignComponents.kt` | Shared round icon button, top bar (with title cross-fade), section label, grouped card, list row, pill button, status dot, and composer card with previews |
| `composeApp/.../ui/components/MaxSunLogo.kt` | Vector 10-ray sunburst brand mark |
| `composeApp/.../ui/icons/MaxOutlineIcons.kt` | Consistent outline icon set used across navigation and controls |
| `composeApp/.../ui/components/AnimatedGradientBorder.kt` | Flat outline border helper replacing legacy gradient borders |
| `composeApp/.../App.kt` | Root layout, mobile drawer gesture handling, Settings/Notifications overlays, and service route wiring |
| `composeApp/.../ui/settings/SettingsScreen.kt` | Vertical grouped Settings menu, sub-screen routing, scroll reset, and system back handling |
| `composeApp/.../ui/settings/ServicesSettings.kt` | Single grouped Services card with drag-to-reorder, accessible status dots, expand/collapse, and add-service sheet |
| `androidApp/.../MainActivity.kt` | Android entry — always applies dark-background edge-to-edge system bar styling |
| `androidApp/.../res/values/styles.xml` | Pre-Compose window background set to `#FF1A1A1E` |
| `androidApp/.../res/values-night/styles.xml` | Pre-Compose dark window background set to `#FF1A1A1E` |
| `composeApp/.../desktopMain/.../main.kt` | Desktop entry — HiDPI hints and initial 1280×800 window state |
