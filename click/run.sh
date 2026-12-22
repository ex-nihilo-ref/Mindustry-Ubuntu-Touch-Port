#!/bin/sh
# SPDX-License-Identifier: GPL-3.0-only
# Launcher: starts the bundled JRE with Mindustry, using the OpenGL ES backend from patches.jar.
DIR="$(cd "$(dirname "$0")" 2>/dev/null && pwd)"
[ -x "$DIR/jre/bin/java" ] || DIR="$PWD"
APP_ID="mindustry.ex-nihilo"
APP_VERSION="@APP_VERSION@" # filled in by CMake

# Confined apps may only write below these directories
export XDG_DATA_HOME="$HOME/.local/share/$APP_ID"
export XDG_CACHE_HOME="$HOME/.cache/$APP_ID"
export XDG_CONFIG_HOME="$HOME/.config/$APP_ID"
mkdir -p "$XDG_DATA_HOME" "$XDG_CACHE_HOME/tmp" "$XDG_CONFIG_HOME"

# Video driver: Wayland on the phone (Lomiri), X11 for `clickable desktop`. SDL3 tries the list in order.
# MINDUSTRY_FORCE_WAYLAND=1 only stops Arc from overriding this list (it would otherwise prefer x11).
export SDL_VIDEODRIVER="${SDL_VIDEODRIVER:-wayland,x11}"
export SDL_TOUCH_MOUSE_EVENTS="${SDL_TOUCH_MOUSE_EVENTS:-0}"
export MINDUSTRY_FORCE_WAYLAND=1

# Fullscreen on the phone, a normal window in `clickable desktop`.
if [ -n "$CLICKABLE_DESKTOP_MODE" ]; then
  export MINDUSTRY_FULLSCREEN="${MINDUSTRY_FULLSCREEN:-0}"
else
  export MINDUSTRY_FULLSCREEN="${MINDUSTRY_FULLSCREEN:-1}"
fi

# Class data cache, one per app version. Java writes it on a clean exit and reuses it on later starts.
JSA="$XDG_CACHE_HOME/cds-$APP_VERSION.jsa"
for f in "$XDG_CACHE_HOME"/cds-*.jsa; do
  [ "$f" = "$JSA" ] || rm -f "$f"
done
if [ -f "$JSA" ]; then
  CDS="-XX:SharedArchiveFile=$JSA"
else
  CDS="-XX:ArchiveClassesAtExit=$JSA"
fi

# Heap and GC: SerialGC has the least overhead on phones' few cores; set MINDUSTRY_GC=g1 to try G1.
# An empty MINDUSTRY_XMN (e.g. `MINDUSTRY_XMN=`) lets the JVM/GC size the young generation itself.
case "${MINDUSTRY_GC:-serial}" in
  serial) GC_OPT="-XX:+UseSerialGC" ;;
  g1)     GC_OPT="-XX:+UseG1GC" ;;
  *)      echo "Unknown MINDUSTRY_GC='$MINDUSTRY_GC', using serial" >&2
          GC_OPT="-XX:+UseSerialGC" ;;
esac
XMS="${MINDUSTRY_XMS-512m}"
XMX="${MINDUSTRY_XMX-1g}"
XMN="${MINDUSTRY_XMN-192m}"
# G1 picks a young generation size itself unless explicitly requested.
if [ "${MINDUSTRY_GC:-serial}" = g1 ] && [ -z "${MINDUSTRY_XMN+x}" ]; then
  XMN=""
fi

# patches.jar must come first: it shadows the desktop-GL backend classes inside Mindustry.jar.
# -testMobile switches Mindustry to its touch UI; remove it if you use a mouse.
# The JIT is left unrestricted (no -XX:TieredStopAtLevel=1) so hot code reaches C2 for better sustained FPS.
exec "$DIR/jre/bin/java" \
  -Xms"$XMS" \
  -Xmx"$XMX" \
  ${XMN:+-Xmn"$XMN"} \
  "$CDS" \
  -Dnodiscord \
  "$GC_OPT" \
  -XX:-UsePerfData \
  -Djava.io.tmpdir="$XDG_CACHE_HOME/tmp" \
  -Dorg.lwjgl.librarypath="$DIR/lib/natives" \
  -Dorg.lwjgl.util.NoChecks=true \
  -cp "$DIR/lib/patches.jar:$DIR/lib/Mindustry.jar" \
  mindustry.desktop.DesktopLauncher \
  -testMobile "$@"
