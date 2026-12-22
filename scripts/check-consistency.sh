#!/bin/sh
# SPDX-License-Identifier: GPL-3.0-only
# Check that versions, submodules and synced constants agree. Run from the repo root.
set -eu

fail() {
  echo "error: $*" >&2
  exit 1
}

build=$(sed -n 's/^set(MINDUSTRY_BUILD "\([^"]*\)").*/\1/p' CMakeLists.txt)
rev=$(sed -n 's/^set(UT_REVISION "\([^"]*\)").*/\1/p' CMakeLists.txt)
[ -n "$build" ] && [ -n "$rev" ] || fail "cannot read MINDUSTRY_BUILD/UT_REVISION from CMakeLists.txt"
version="${build}-ut${rev}"

changelog_version=$(sed -n 's/^## \([^ ]*\).*/\1/p' CHANGELOG.md | head -n 1)
[ "$changelog_version" = "$version" ] || fail "CHANGELOG.md top version is '$changelog_version', expected '$version'"

if [ "${GITHUB_REF_TYPE:-}" = "tag" ]; then
  tag_version="${GITHUB_REF_NAME#v}"
  [ "$tag_version" = "$version" ] || fail "tag '${GITHUB_REF_NAME}' does not match APP_VERSION '$version'"
fi

mindustry_tag=$(git -C Mindustry describe --tags --exact-match 2>/dev/null || true)
[ "$mindustry_tag" = "v$build" ] || fail "Mindustry submodule tag is '${mindustry_tag:-unknown}', expected 'v$build'"

patches_lwjgl=$(sed -n 's/^def lwjglVersion = "\([^"]*\)".*/\1/p' patches/build.gradle)
arc_lwjgl=$(sed -n 's/^versions\.lwjgl = "\([^"]*\)".*/\1/p' Arc/build.gradle)
[ -n "$patches_lwjgl" ] && [ -n "$arc_lwjgl" ] || fail "cannot read LWJGL versions"
[ "$patches_lwjgl" = "$arc_lwjgl" ] || fail "patches lwjglVersion '$patches_lwjgl' != Arc versions.lwjgl '$arc_lwjgl'"

dirty=$(git submodule status | grep -E '^[-+U]' || true)
[ -z "$dirty" ] || fail "submodules are missing, uninitialized or at the wrong commit: $dirty"

echo "versions and submodules OK ($version)"
