## 160.8-ut1

### Added
- OpenGL ES 3.0 support, with automatic fallback to ES 2.0
- Lighter graphics settings (bloom, animated water, atmosphere, dynamic lighting, effects, destroyed blocks and weather disabled) and a 60 FPS cap, applied once on first start (this also happens when updating from 0.0.2)
- A Java class data cache to speed up later starts
- Changelog added
- GPL-3.0 license and third-party notices, bundled in the click package

### Changed
- Versions now follow the Mindustry build (`160.8-ut1`)
- Disabled the Discord integration
- Removed the C1-only JIT cap (`-XX:TieredStopAtLevel=1`) for better sustained performance
- Heap sizes (`MINDUSTRY_XMS`, `MINDUSTRY_XMN`) and GC (`MINDUSTRY_GC`) are tunable via environment variables
- The bundled runtime is now a minimal, stripped JRE built with `jlink`
- Updated the README

### Fixed
- The game no longer identifies as a "custom build", so servers that reject custom clients should accept it

## Version 0.0.2

### Added
- Multi-touch support.
- Small optimizations.

## Versions 0.0.1
- First working version!
