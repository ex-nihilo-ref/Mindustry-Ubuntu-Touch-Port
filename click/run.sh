#!/bin/sh
# Launcher: starts the bundled JRE with Mindustry, using the OpenGL ES backend from patches.jar.
DIR="$(cd "$(dirname "$0")" 2>/dev/null && pwd)"
[ -x "$DIR/jre/bin/java" ] || DIR="$PWD"
APP_ID="mindustry.ex-nihilo"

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

# patches.jar must come first: it shadows the desktop-GL backend classes inside Mindustry.jar.
# -testMobile switches Mindustry to its touch UI; remove it if you use a mouse.
exec "$DIR/jre/bin/java" \
  -Xms512m \
  -Xmx1g \
  -Xmn192m \
  -Xshare:auto \
  -XX:+UseSerialGC \
  -XX:-UsePerfData \
  -XX:TieredStopAtLevel=1 \
  -Djava.io.tmpdir="$XDG_CACHE_HOME/tmp" \
  -Dorg.lwjgl.librarypath="$DIR/lib/natives" \
  -Dorg.lwjgl.util.NoChecks=true \
  -cp "$DIR/lib/patches.jar:$DIR/lib/Mindustry.jar" \
  mindustry.desktop.DesktopLauncher \
  -testMobile "$@"
