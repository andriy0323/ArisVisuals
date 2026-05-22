# Aris Visuals

A cosmetic-only Fabric client for **Minecraft 1.21.4**.

> **No combat hacks, no anti-cheats targets.** This mod focuses purely on
> client-side visuals: HUD, ClickGUI, custom menus, zoom, full-bright, fog
> control, animations and similar quality-of-life touches.

## Features

### Visual modules
- **Zoom** — cinematic FOV zoom on a held key (default `C`), configurable amount, ease animation.
- **Full Bright** — boosts in-game gamma to make caves and shaders bearable.
- **No Fog** — pushes the world fog far past the render distance.
- **No HurtCam** — disables the screen tilt on damage.
- **Animations** — placeholder presets for swing/shield animations.
- **Skybox Color** — re-tint the sky / fog with a chosen color.
- **View Model** — offset / scale held-item view.
- **Hit Effects** — purely client-side damage flash.

### HUD
- Watermark with optional rainbow text
- FPS, BPS, Ping, real-time Clock
- Coordinates + facing + dimension
- Armor display with durability
- Active status-effect list

All HUD elements can be moved with the **HUD Editor** (`F4` by default).

### ClickGUI
- Categories (Visual / HUD / Render / Misc)
- Toggles, sliders, mode cyclers, color presets
- Right-click a module to pin its settings panel
- Settings persist across launches in `~/.minecraft/config/arisvisuals.json`

### Menus
- Custom title screen with animated grid and Aris logo
- Pause menu pulse accent (toggleable)

## Default key binds

| Key            | Action                |
|----------------|------------------------|
| `Right Shift`  | Open ClickGUI         |
| `F4`           | Open HUD Editor       |
| `C` (held)     | Activate Zoom         |

All can be rebound in `Options → Controls → Aris Visuals`.

## Build

Requires **JDK 21**.

```bash
./gradlew build
```

The compiled jar lands in `build/libs/arisvisuals-<version>.jar`. Drop it into
your Fabric mods folder along with `fabric-api`.

## Compatibility

- Minecraft **1.21.4** only.
- Fabric Loader `>= 0.16.0`.
- Requires the official **Fabric API** at runtime.
- Client-only — adding it to a server jar is unsupported (and pointless).

## License

[MIT](LICENSE).
