cmake_minimum_required(VERSION 3.16)
project(mindustry-ut NONE)

set(MINDUSTRY_BUILD "160.8")   # match the Mindustry submodule tag
set(UT_REVISION "1")           # raise for port-only releases
set(APP_VERSION "${MINDUSTRY_BUILD}-ut${UT_REVISION}")

set(GRADLE_PROJECT_DIR "${CMAKE_SOURCE_DIR}/Mindustry" CACHE PATH "Mindustry checkout")
set(GRADLE_TASK        "desktop:dist" CACHE STRING "Gradle task producing the fat jar")
set(GRADLE_JAR         "${GRADLE_PROJECT_DIR}/desktop/build/libs/Mindustry.jar"
                       CACHE FILEPATH "Fat jar produced by GRADLE_TASK")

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

add_custom_target(gradle ALL
  COMMAND ${CMAKE_COMMAND} -E env ${GRADLE_ENV}
          sh ./gradlew --no-daemon -PversionModifier=UT -Pbuildversion=${MINDUSTRY_BUILD} ${GRADLE_TASK}
  WORKING_DIRECTORY "${GRADLE_PROJECT_DIR}"
  USES_TERMINAL VERBATIM
  COMMENT "Building Mindustry with Gradle (${GRADLE_TASK})")

install(FILES "${GRADLE_JAR}" DESTINATION lib)

# ---- OpenGL ES backend: patches.jar (Arc's SDL3 backend with GLES 2.0 classes) + LWJGL natives -------------------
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
add_dependencies(patches gradle)

install(FILES "${PATCHES_OUT}/libs/patches.jar" DESTINATION lib)
install(DIRECTORY "${PATCHES_OUT}/natives/" DESTINATION lib/natives)
configure_file(click/run.sh "${CMAKE_CURRENT_BINARY_DIR}/run.sh" @ONLY)
install(PROGRAMS "${CMAKE_CURRENT_BINARY_DIR}/run.sh" DESTINATION .)


set(JRE_SRC "/usr/lib/jvm/java-17-openjdk-${CLICK_ARCH}" CACHE PATH "JRE to bundle")
install(CODE "
  if(NOT EXISTS \"${JRE_SRC}\")
    message(FATAL_ERROR \"JRE not found at ${JRE_SRC} (is openjdk-17-jre-headless:${CLICK_ARCH} installed?)\")
  endif()
  set(_dest \"\$ENV{DESTDIR}\${CMAKE_INSTALL_PREFIX}/jre\")
  file(MAKE_DIRECTORY \"\${_dest}\")
  execute_process(COMMAND sh -c \"tar -C '${JRE_SRC}' -h --exclude=./lib/src.zip --exclude=./jmods --exclude=./include -cf - . | tar -C '\${_dest}' -xf -\" RESULT_VARIABLE _rc)
  if(NOT _rc EQUAL 0)
    message(FATAL_ERROR \"Copying the JRE failed (\${_rc})\")
  endif()
")

configure_file(click/manifest.json.in "${CMAKE_CURRENT_BINARY_DIR}/manifest.json" @ONLY)
install(FILES "${CMAKE_CURRENT_BINARY_DIR}/manifest.json"
              click/mindustry.desktop
              click/mindustry.apparmor
              click/mindustry.png
              LICENSE
              THIRD-PARTY-NOTICES.md
        DESTINATION .)
install(FILES LICENSES/Apache-2.0.txt DESTINATION LICENSES)

