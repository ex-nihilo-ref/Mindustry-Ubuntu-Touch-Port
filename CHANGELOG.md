## 160.8-ut1

### Added
- OpenGL ES 3.0 support, with automatic fallback to ES 2.0
- Lighter graphics settings (bloom, animated water, atmosphere, dynamic lighting, effects, destroyed blocks and weather disabled) and a 60 FPS cap, applied once on first start (also when updating from 0.0.2)
- A Java class data cache to speed up later starts
- GPL-3.0 license and third-party notices bundled in the click package

### Changed
- Versions now follow the Mindustry build (`160.8-ut1`)
- Disabled the Discord integration
- Removed the C1-only JIT cap for better sustained performance
- Heap sizes and garbage collector are tunable through `MINDUSTRY_XMS`, `MINDUSTRY_XMN` and `MINDUSTRY_GC`
- The bundled runtime is now a minimal, stripped JRE built with `jlink`

### Fixed
- The game no longer identifies as a "custom build", so servers that reject custom clients should accept it

## 0.0.2

### Added
- Multi-touch support.
- Small optimizations.

## 0.0.1
- First working version!
