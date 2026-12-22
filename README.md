# Mindustry for Ubuntu Touch

An unofficial, experimental [Clickable](https://clickable-ut.dev/) port of [Mindustry](https://github.com/Anuken/Mindustry) to Ubuntu Touch. 
Mindustry and Arc are used unmodified as git submodules.

## Install

[![OpenStore](https://open-store.io/badges/en_US.svg)](https://open-store.io/app/mindustry.ex-nihilo/)

Install Mindustry from the [OpenStore](https://open-store.io/app/mindustry.ex-nihilo/), or open the OpenStore app on your device and search for "Mindustry". To build it yourself, see [Build and Run](#build-and-run).

## How It Works

Mindustry runs on a minimal OpenJDK 17 runtime built with `jlink`. 
Its desktop backend only requests desktop OpenGL and ships no ARM natives, 
but Ubuntu Touch phones (Halium) only offer OpenGL ES. 
So `patches/` builds a `patches.jar` from Arc's SDL3 backend (LWJGL) 
with five classes replaced for OpenGL ES 
(`SdlApplication`, `SdlGraphics`, `SdlGL20`, `SdlGL30`, `SdlInput`) 
plus a new `UtDefaults` class. ES 3.0 is preferred, with automatic fallback to ES 2.0. 
The jar is placed in front of `Mindustry.jar` on the classpath (see `click/run.sh`).

```
Arc/            git submodule (must stay next to Mindustry/)
Mindustry/      git submodule
patches/        OpenGL ES backend (Gradle project, built by CMake)
click/          manifest, desktop file, AppArmor policy, icon, launcher
CMakeLists.txt  builds Mindustry.jar + patches.jar, bundles the JRE
clickable.yaml
LICENSE         GPL-3.0 (this port and Mindustry)
LICENSES/       Apache-2.0 text for Arc
THIRD-PARTY-NOTICES.md
```

## Build and Run

```sh
git clone --recurse-submodules <this repo>
cd <this repo>
clickable build --arch arm64
clickable install
clickable logs
```

To try it on your PC instead (X11 window, needs Mesa with OpenGL ES): `clickable desktop`.
This works, except audio output is unavailable in the container (unavoidable).

Needs Clickable 8+ and network access during the build (Gradle downloads dependencies). 
Only arm64 and amd64 are supported, because LWJGL has no armhf natives.

## Releasing

For a new port revision, raise `UT_REVISION` in `CMakeLists.txt`, add a matching `## <MINDUSTRY_BUILD>-ut<N>`
section at the top of `CHANGELOG.md`, and push a tag named `v<MINDUSTRY_BUILD>-ut<N>` (for example `v160.8-ut1`).
The build workflow attaches the click packages to a GitHub release, and the publish workflow uploads them to the
OpenStore. OpenStore publishing needs a repository secret named `OPENSTORE_API_KEY` (find your API key on
[open-store.io/manage](https://open-store.io/manage)).

## Configuration

Environment variables recognized by the launcher and backend:

| Variable | Default | Purpose |
| --- | --- | --- |
| `MINDUSTRY_XMS` | `512m` | Initial Java heap |
| `MINDUSTRY_XMX` | `1g` | Maximum Java heap |
| `MINDUSTRY_XMN` | `192m` | Young generation size (empty lets the GC choose) |
| `MINDUSTRY_GC` | `serial` | Garbage collector: `serial` or `g1` |
| `SDL_VIDEODRIVER` | `wayland,x11` | SDL video drivers to try, in order |
| `MINDUSTRY_FORCE_WAYLAND` | `1` (set by `run.sh`) | Keeps Wayland in the SDL driver order instead of letting Arc force X11 |
| `MINDUSTRY_FULLSCREEN` | `1` (`0` in `clickable desktop`) | Creates the window fullscreen |
| `MINDUSTRY_GLES2` | unset | Forces OpenGL ES 2.0 instead of preferring ES 3.0 |

`-testMobile` (touch UI) is passed to Mindustry; remove it in `run.sh` if you use a mouse.

On first start (including when updating from 0.0.2), `UtDefaults` applies lighter graphics settings once:
bloom, animated water, atmosphere, dynamic lighting, effects, destroyed blocks and weather are disabled,
and the FPS cap is set to 60. You can change these freely in Mindustry's settings; they will not be reapplied.

## Known Limitations

- Uses OpenGL ES 3.0 when available, otherwise 2.0. Set `MINDUSTRY_GLES2=1` to force 2.0.
- Multi-touch is supported (up to 10 simultaneous pointers), including pinch-to-zoom.
- Audio is unavailable in `clickable desktop` because the container has no audio output.
- The UI may start out small; raise the UI scale in Mindustry's settings.

## AI

AI was used in this repo :(! Partly because I don't know Java.

## Licenses

This port is distributed under the GPL-3.0 (see `LICENSE`), because it is
combined with Mindustry (GPL-3.0). `patches/src` contains files derived from
Arc (Apache-2.0, see `LICENSES/Apache-2.0.txt`). Third-party components and
their licenses are listed in `THIRD-PARTY-NOTICES.md`.

Source code: https://github.com/ex-nihilo-ref/Mindustry-Ubuntu-Touch-Port
