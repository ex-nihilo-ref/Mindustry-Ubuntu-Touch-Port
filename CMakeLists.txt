cmake_minimum_required(VERSION 3.16)
project(mindustry-ut NONE)

set(MINDUSTRY_BUILD "160.8")   # match the Mindustry submodule tag
set(UT_REVISION "1")           # raise for port-only releases
set(APP_VERSION "${MINDUSTRY_BUILD}-ut${UT_REVISION}")

set(GRADLE_PROJECT_DIR "${CMAKE_SOURCE_DIR}/Mindustry" CACHE PATH "Mindustry checkout")
set(GRADLE_TASK        "desktop:dist" CACHE STRING "Gradle task producing the fat jar")
set(GRADLE_JAR         "${GRADLE_PROJECT_DIR}/desktop/build/libs/Mindustry.jar"
                       CACHE FILEPATH "Fat jar produced by GRADLE_TASK")
option(GRADLE_PREBUILT "Use an existing GRADLE_JAR instead of running Gradle" OFF)

if(NOT CLICK_ARCH)
    set(CLICK_ARCH "$ENV{CLICK_ARCH}")
endif()
if(NOT CLICK_ARCH)
    set(CLICK_ARCH "$ENV{ARCH}")
endif()

if(NOT CLICK_ARCH)
    execute_process(COMMAND dpkg-architecture -qDEB_HOST_ARCH
                  OUTPUT_VARIABLE CLICK_ARCH OUTPUT_STRIP_TRAILING_WHITESPACE)
endif()

if(NOT CLICK_FRAMEWORK)
    set(CLICK_FRAMEWORK "$ENV{CLICK_FRAMEWORK}")
endif()

if(NOT CLICK_FRAMEWORK)
    set(CLICK_FRAMEWORK "ubuntu-sdk-20.04")
endif()

message(STATUS "Click arch: ${CLICK_ARCH}, framework: ${CLICK_FRAMEWORK}")

execute_process(COMMAND dpkg --print-architecture
                OUTPUT_VARIABLE HOST_ARCH OUTPUT_STRIP_TRAILING_WHITESPACE)
set(HOST_JAVA_HOME "/usr/lib/jvm/java-17-openjdk-${HOST_ARCH}")
set(GRADLE_ENV "GRADLE_USER_HOME=${CMAKE_BINARY_DIR}/gradle-home")
if(EXISTS "${HOST_JAVA_HOME}")
    list(APPEND GRADLE_ENV "JAVA_HOME=${HOST_JAVA_HOME}")
endif()

if(GRADLE_PREBUILT)
    if(NOT EXISTS "${GRADLE_JAR}")
        message(FATAL_ERROR "GRADLE_PREBUILT is ON but ${GRADLE_JAR} does not exist")
    endif()
    message(STATUS "Using prebuilt ${GRADLE_JAR}")
else()
    add_custom_target(gradle ALL
      COMMAND ${CMAKE_COMMAND} -E env ${GRADLE_ENV}
              sh ./gradlew --no-daemon -PversionModifier=UT -Pbuildversion=${MINDUSTRY_BUILD} ${GRADLE_TASK}
      WORKING_DIRECTORY "${GRADLE_PROJECT_DIR}"
      USES_TERMINAL VERBATIM
      COMMENT "Building Mindustry with Gradle (${GRADLE_TASK})")
endif()

install(FILES "${GRADLE_JAR}" DESTINATION lib)

# ---- OpenGL ES backend: patches.jar (Arc's SDL3 backend with GLES 2.0/3.0 classes) + LWJGL natives --------------
# Built by a second, small Gradle project in ./patches, after Mindustry.jar exists. See patches/build.gradle.
if(CLICK_ARCH STREQUAL "arm64")
    set(NATIVES_ARCH arm64)
elseif(CLICK_ARCH STREQUAL "amd64")
    set(NATIVES_ARCH x64)
else()
    message(FATAL_ERROR "LWJGL provides no Linux natives for ${CLICK_ARCH}; only arm64 and amd64 are supported")
endif()

set(PATCHES_OUT "${CMAKE_BINARY_DIR}/patches-build")
add_custom_target(patches ALL
  COMMAND ${CMAKE_COMMAND} -E env ${GRADLE_ENV}
          sh ./gradlew --no-daemon -p "${CMAKE_SOURCE_DIR}/patches"
             "-PmindustryJar=${GRADLE_JAR}" "-PnativesArch=${NATIVES_ARCH}" "-PoutDir=${PATCHES_OUT}" assemble
  WORKING_DIRECTORY "${GRADLE_PROJECT_DIR}"
  USES_TERMINAL VERBATIM
  COMMENT "Building the OpenGL ES backend (patches.jar)")
if(NOT GRADLE_PREBUILT)
    add_dependencies(patches gradle)
endif()

install(FILES "${PATCHES_OUT}/libs/patches.jar" DESTINATION lib)
install(DIRECTORY "${PATCHES_OUT}/natives/" DESTINATION lib/natives)
configure_file(click/run.sh "${CMAKE_CURRENT_BINARY_DIR}/run.sh" @ONLY)
install(PROGRAMS "${CMAKE_CURRENT_BINARY_DIR}/run.sh" DESTINATION .)


# ---- Bundled Java runtime: minimal JRE built with jlink ----
# Modules found by jdeps in Mindustry.jar + patches.jar, plus jdk.crypto.ec (TLS provider
# used by HTTPS) and jdk.zipfs (zip filesystems). The target JDK provides the jmods;
# jlink itself runs from the host JDK.
set(JRE_SRC "/usr/lib/jvm/java-17-openjdk-${CLICK_ARCH}" CACHE PATH "Target JDK providing jmods for the bundled runtime")
set(JRE_MODULES "java.base,java.desktop,java.naming,jdk.unsupported,jdk.crypto.ec,jdk.zipfs")
set(JLINK "${HOST_JAVA_HOME}/bin/jlink")
set(JRE_OUT "${CMAKE_CURRENT_BINARY_DIR}/jre")

if(NOT EXISTS "${JLINK}")
    message(FATAL_ERROR "jlink not found at ${JLINK} (is openjdk-17-jdk-headless installed?)")
endif()
if(NOT EXISTS "${JRE_SRC}/jmods")
    message(FATAL_ERROR "JDK jmods not found at ${JRE_SRC}/jmods (is openjdk-17-jdk-headless:${CLICK_ARCH} installed?)")
endif()

# The runtime needs its base CDS archive (jlink does not create one), both for startup and because
# run.sh uses dynamic AppCDS. Generate it by running the target java; cross builds need QEMU.
if(CLICK_ARCH STREQUAL HOST_ARCH)
    set(JRE_JAVA_CMD "${JRE_OUT}/bin/java")
elseif(CLICK_ARCH STREQUAL "arm64" AND HOST_ARCH STREQUAL "amd64")
    find_program(QEMU_AARCH64 NAMES qemu-aarch64-static qemu-aarch64)
    if(NOT QEMU_AARCH64)
        message(FATAL_ERROR "qemu-aarch64 not found (install qemu-user) to generate the arm64 CDS archive")
    endif()
    set(JRE_JAVA_CMD "${QEMU_AARCH64}" -L / "${JRE_OUT}/bin/java")
else()
    message(FATAL_ERROR "Don't know how to run ${CLICK_ARCH} java on ${HOST_ARCH} to generate the CDS archive")
endif()

# Strip symbols from the native libraries (mostly libjvm.so): saves ~5 MB in the click.
if(CLICK_ARCH STREQUAL "arm64" AND NOT HOST_ARCH STREQUAL "arm64")
    find_program(STRIP_EXECUTABLE NAMES aarch64-linux-gnu-strip)
else()
    find_program(STRIP_EXECUTABLE NAMES strip)
endif()

add_custom_command(
  OUTPUT "${JRE_OUT}/release"
  COMMAND "${CMAKE_COMMAND}" -E rm -rf "${JRE_OUT}"
  COMMAND "${JLINK}" --module-path "${JRE_SRC}/jmods"
          --add-modules "${JRE_MODULES}"
          --strip-java-debug-attributes --no-man-pages --no-header-files --compress=2
          --output "${JRE_OUT}"
  COMMAND ${JRE_JAVA_CMD} -Xshare:dump
  COMMAND sh -c "if [ -n '${STRIP_EXECUTABLE}' ]; then find '${JRE_OUT}' -type f -name '*.so*' -exec '${STRIP_EXECUTABLE}' --strip-unneeded {} +; fi"
  COMMENT "Building minimal JRE with jlink"
  VERBATIM)
add_custom_target(jre ALL DEPENDS "${JRE_OUT}/release")
install(DIRECTORY "${JRE_OUT}/" DESTINATION jre USE_SOURCE_PERMISSIONS)

configure_file(click/manifest.json.in "${CMAKE_CURRENT_BINARY_DIR}/manifest.json" @ONLY)
install(FILES "${CMAKE_CURRENT_BINARY_DIR}/manifest.json"
              click/mindustry.desktop
              click/mindustry.apparmor
              click/mindustry.png
              LICENSE
              THIRD-PARTY-NOTICES.md
        DESTINATION .)
install(FILES LICENSES/Apache-2.0.txt DESTINATION LICENSES)

