# Mindustry for Ubuntu Touch

An unofficial, experimental [Clickable](https://clickable-ut.dev/) port of [Mindustry](https://github.com/Anuken/Mindustry) to Ubuntu Touch. Mindustry and Arc are used unmodified as git submodules.

## How It Works

Mindustry runs on a bundled OpenJDK 17 JRE. Its desktop backend only requests desktop OpenGL and ships no ARM natives, but Ubuntu Touch phones (Halium) only offer OpenGL ES. So `patches/` builds a `patches.jar` from Arc's SDL3 backend (LWJGL) with three classes swapped for OpenGL ES 2.0 versions (`SdlApplication`, `SdlGraphics`, `SdlGL20`). The jar is placed in front of `Mindustry.jar` on the classpath (see `click/run.sh`).

```
Arc/            git submodule (must stay next to Mindustry/)
Mindustry/      git submodule
patches/        OpenGL ES backend (Gradle project, built by CMake)
click/          manifest, desktop file, AppArmor policy, icon, launcher
CMakeLists.txt  builds Mindustry.jar + patches.jar, bundles the JRE
clickable.yaml
```

## Build and Run

```sh
git clone --recurse-submodules https://github.com/ex-nihilo-ref/Mindustry-Ubuntu-Touch-Port.git
cd Mindustry-Ubuntu-Touch-Port
clickable build --arch arm64
clickable install
clickable logs
```

Needs Clickable 8+ and network access during the build (Gradle downloads dependencies). Only arm64 and amd64 are supported, because LWJGL has no armhf natives.

## Configuration

Environment variables read by `click/run.sh`:

| Variable | Default | Purpose |
| --- | --- | --- |
| `MINDUSTRY_XMX` | `1g` | Maximum Java heap |
| `MINDUSTRY_FORCE_WAYLAND` | `1` | Stops Arc from forcing x11 |
| `MINDUSTRY_FULLSCREEN` | `1` | Creates the window fullscreen |

`-testMobile` (touch UI) is passed to Mindustry; remove it in `run.sh` if you use a mouse.

## Known limitations

- OpenGL ES 2.0 only; there is no GL30 path.
- Single-finger touch only (SDL's synthesized mouse events); no pinch zoom yet.
- The UI may start out small; raise the UI scale in Mindustry's settings.

## Licenses

Mindustry is GPL-3.0. Arc is Apache-2.0, and `patches/src` contains files derived from it.
