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

# SDL3 on Wayland (Lomiri). Arc would otherwise force x11 when XDG_SESSION_TYPE=wayland.
export SDL_VIDEODRIVER=wayland
export MINDUSTRY_FORCE_WAYLAND=1
export MINDUSTRY_FULLSCREEN=1

# patches.jar must come first: it shadows the desktop-GL backend classes inside Mindustry.jar.
# -testMobile switches Mindustry to its touch UI; remove it if you use a mouse.
exec "$DIR/jre/bin/java" \
  -Xmx"${MINDUSTRY_XMX:-1g}" \
  -XX:+UseSerialGC \
  -Djava.io.tmpdir="$XDG_CACHE_HOME/tmp" \
  -Dorg.lwjgl.librarypath="$DIR/lib/natives" \
  -cp "$DIR/lib/patches.jar:$DIR/lib/Mindustry.jar" \
  mindustry.desktop.DesktopLauncher \
  -testMobile "$@"
