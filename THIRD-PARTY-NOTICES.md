# Third-party notices

This project is an unofficial port of Mindustry to Ubuntu Touch. It bundles or
links against the following third-party software.

## Mindustry

- License: GNU General Public License v3.0 (see `LICENSE`)
- Copyright: Anuken and Mindustry contributors
- Source: https://github.com/Anuken/Mindustry (pinned at tag `v160.8` in `Mindustry/`)
- Unmodified build (`Mindustry.jar`) is bundled in the click package; it also
  contains other third-party libraries under their respective licenses.

## Arc

- License: Apache License 2.0 (see `LICENSES/Apache-2.0.txt`)
- Copyright: Anuken and Arc contributors
- Source: https://github.com/Anuken/Arc (pinned at tag `v160.8` in `Arc/`)
- `patches/src/arc/backend/sdl/` contains modified copies of Arc's SDL3 backend
  files (`SdlApplication`, `SdlGraphics`, `SdlGL20`, `SdlGL30`, `SdlInput`),
  ported to OpenGL ES for Ubuntu Touch. Each file's header describes the changes.

## OpenJDK 17

- License: GPL v2 with the Classpath Exception
- Source: https://openjdk.org/
- The bundled JRE (`jre/`) includes its own license texts under `jre/legal/`.

## LWJGL

- License: BSD 3-Clause
- Copyright: Lightweight Java Game Library Project
- Source: https://www.lwjgl.org/
- Bundled in `patches.jar` (classes) and `lib/natives/` (native libraries).

## SDL3

- License: zlib License
- Copyright: Sam Lantinga and SDL contributors
- Source: https://github.com/libsdl-org/SDL
- Bundled as a native library in `lib/natives/`.

## Source code of this port

The source for this port (including the `patches/` Gradle project, build
scripts, and launcher) is available at:

https://github.com/ex-nihilo-ref/Mindustry-Ubuntu-Touch-Port
