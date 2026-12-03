# Dragon Environment

**Dragon Environment v0.3.2** is a cross-platform Lua visual-environment mod for DragonLR. All environmental effects are restricted to active battles; menus and other game screens remain unchanged.

## Installation

Copy the `DragonEnvironment` folder into the game's `mods/` directory. In the Android launcher, the bundled module is available under **Mods → Extra → Dragon Environment**.

## Activating and disabling the module

Use **ACTIVAR MÓDULO** or **DESACTIVAR MÓDULO** in **Launcher → Mods → Extra → Dragon Environment**. Disabling it preserves the installed files but renames the entry script so the Lua mod loader skips it; the environment renderer therefore receives no weather, lighting, fog, lightning or particle updates from this module. The change takes effect the next time the game starts. Re-enable it from the same screen. On desktop builds, it can also be switched on or off under **F1 → Mods**.

```
mods/
  DragonEnvironment/
    mod.lua
    README.md
```

## Features

- A configurable 24-hour cycle, with day, afternoon, dusk, night and dawn phases.
- Battle-only ambient colour transitions and directional sunlight.
- Weather selection for clear skies, rain, storms and snow.
- Native 3D rain and snow particles, depth-tested against the scene depth buffer.
- Temporary scene-wide ambient flashes during storms.
- Depth fog with weather-dependent density.
- Settings for day/night lighting, weather, lightning, cycle duration and visual strength.

## Battle-only behavior

The Lua mod publishes an enabled environment state only while the native game state reports an active battle. The native renderer receives a neutral/reset state outside battle. No environment effects are intended for menus.

The day cycle defaults to five real-time minutes per complete 24-hour cycle. Its clock uses the host's monotonic real-time clock, not the match countdown, so an infinite match timer does not stop it. The clock advances only while both native battle detectors report an active battle; time spent in menus and loading screens is discarded. The cycle starts at 08:00 on the first confirmed battle. The dusk phase runs from 16:00 to 18:00. The cycle can be adjusted in **F1 → Mods**.

The mod logs battle-gate transitions, including both native battle detector values, and reports a rejected or unavailable native environment publication. These messages help distinguish battle-detection problems from renderer problems.

## Native renderer integration

`bt3.environment({...})` publishes the current time, ambient colour, sun colour and direction, fog, weather intensity and wind from the `on_frame` hook. The native environment snapshot is shared with the renderer and is reset each frame before enabled mods publish their battle state.

Rain and snow are submitted as world-space particle geometry and use the scene depth buffer for occlusion. Storm flashes modify the ambient scene-lighting state for a short interval. Directional sunlight is evaluated by the scene fragment shader using the interpolated world normal (or a derived face normal where available).

These effects are cosmetic. They do not modify battle simulation, character stats, hit detection or online battle state. Environmental rendering may vary with stage geometry, renderer backend and graphics settings.

## Compatibility and limitations

The Lua mod is platform-independent. Native visual effects require a DragonLR build that includes the corresponding native environment and renderer integration. This README documents intended integration; successful compilation alone does not constitute visual validation in-game.
