#!/usr/bin/env bash

# Script for stripping JREs and packing jar with packr
#
# If download links or jlink modules change, delete the `jdk` folder

set -e

if [[ -z "$1" ]]; then
    printf "Pass compiled desktop .jar file to this script, like:\n$ ./pack_jre.sh ./desktop.jar"
    exit 1
fi

COMPILED_DESKTOP_JAR="$(realpath -e "$1")"

# Download URLs, should be the same as the ones in desktop/build.gradle
WINDOWS_JDK_URL=https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.20.1%2B1/OpenJDK17U-jdk_x64_windows_hotspot_17.0.20.1_1.zip
LINUX_JDK_URL=https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.20.1%2B1/OpenJDK17U-jdk_x64_linux_hotspot_17.0.20.1_1.tar.gz

# jdeps --ignore-missing-deps --print-module-deps ./build/desktop.jar
JLINK_MODULES="java.base,java.desktop,java.management,jdk.unsupported"

SCRIPT_DIR=$( cd -- "$( dirname -- "${BASH_SOURCE[0]}" )" &> /dev/null && pwd )

# Folder to store downloaded JDK and stripped JREs
JDK_FOLDER="$SCRIPT_DIR/../jdk"
# Folder for build artifacts
BUILD_FOLDER="$SCRIPT_DIR/../build"

EXECUTABLE_NAME="Too Cruel Pixel Dungeon Trials"

PACKR_PATH="$SCRIPT_DIR/packr-all-4.0.0.jar"
EXE_ICON_EDITOR_PATH="$SCRIPT_DIR/exe_icon_editor"

ICON_PATH="$SCRIPT_DIR/../desktop/src/main/assets/icons/windows.ico"

WINDOWS_JDK_FOLDER="$JDK_FOLDER/windows"
LINUX_JDK_FOLDER="$JDK_FOLDER/linux"

WINDOWS_CROPPED_JRE="$JDK_FOLDER/windows-cropped"
LINUX_CROPPED_JRE="$JDK_FOLDER/linux-cropped"

WINDOWS_PACKED_OUTPUT="$BUILD_FOLDER/windows-out"
LINUX_PACKED_OUTPUT="$BUILD_FOLDER/linux-out"

WINDOWS_ARTIFACT="$BUILD_FOLDER/windows.zip"
LINUX_ARTIFACT="$BUILD_FOLDER/linux.tar.gz"

WINDOWS_DOWNLOAD_PATH="$JDK_FOLDER/windows.zip"
LINUX_DOWNLOAD_PATH="$JDK_FOLDER/linux.tar.gz"

# Download and extract JDKs
ensureJDK() {
	mkdir -p "$JDK_FOLDER"

	if test -d "$WINDOWS_JDK_FOLDER" && test -d "$LINUX_JDK_FOLDER"; then
	  printf "JDK folders are already present\n"
	  return 0
	fi

	printf "Downloading JDK folders\n"
  curl --parallel -L -o "$WINDOWS_DOWNLOAD_PATH" -o "$LINUX_DOWNLOAD_PATH" "$WINDOWS_JDK_URL" "$LINUX_JDK_URL";

  rm -rf "$WINDOWS_JDK_FOLDER"
  rm -rf "$LINUX_JDK_FOLDER"
  rm -rf "$WINDOWS_CROPPED_JRE"
  rm -rf "$LINUX_CROPPED_JRE"

	printf "Extracting JDK folders\n"
  unzip -q "$WINDOWS_DOWNLOAD_PATH" -d "$JDK_FOLDER"
  mv "$JDK_FOLDER/jdk-17.0.20.1+1" "$WINDOWS_JDK_FOLDER"
  tar -C "$JDK_FOLDER" -xzf "$LINUX_DOWNLOAD_PATH"
  mv "$JDK_FOLDER/jdk-17.0.20.1+1" "$LINUX_JDK_FOLDER"

	printf "JDK folders ready\n"
}


jlinkJRE() {
	if test -d "$WINDOWS_CROPPED_JRE" && test -d "$LINUX_CROPPED_JRE"; then
	  printf "Cropped JRE folders are already present\n"
	  return 0
	fi

	printf "Cropping JREs\n"
  rm -rf "$WINDOWS_CROPPED_JRE"
  rm -rf "$LINUX_CROPPED_JRE"
  "$LINUX_JDK_FOLDER/bin/jlink" --module-path "$WINDOWS_JDK_FOLDER/jmods:build/modules" --add-modules "$JLINK_MODULES" --output "$WINDOWS_CROPPED_JRE"
  "$LINUX_JDK_FOLDER/bin/jlink" --module-path "$LINUX_JDK_FOLDER/jmods:build/modules" --add-modules "$JLINK_MODULES" --output "$LINUX_CROPPED_JRE"

	printf "Cropped JREs ready\n"
}

runPackr() {
  printf "Packing %s\n" "$1"
	java -jar "$PACKR_PATH" \
		--platform "$1" \
		--jdk "$2" \
    	--useZgcIfSupportedOs \
    	--removelibs \
    	--executable "$EXECUTABLE_NAME" \
    	--classpath "$COMPILED_DESKTOP_JAR" \
    	--mainclass com.shatteredpixel.shatteredpixeldungeon.desktop.DesktopLauncher \
    	--output "$3"
}

ensureJDK
jlinkJRE

rm -rf "$WINDOWS_PACKED_OUTPUT"
rm -rf "$LINUX_PACKED_OUTPUT"

runPackr "windows64" "$WINDOWS_CROPPED_JRE" "$WINDOWS_PACKED_OUTPUT"
runPackr "linux64" "$LINUX_CROPPED_JRE" "$LINUX_PACKED_OUTPUT"

printf "Adding icon to windows executable\n"
"$EXE_ICON_EDITOR_PATH" -e "$WINDOWS_PACKED_OUTPUT/$EXECUTABLE_NAME.exe" -i "$ICON_PATH"

rm -f "$WINDOWS_ARTIFACT"
rm -f "$LINUX_ARTIFACT"

printf "Creating archives\n"

cd "$WINDOWS_PACKED_OUTPUT" && zip -q -r "$WINDOWS_ARTIFACT" .
cd "$LINUX_PACKED_OUTPUT" && tar -czf "$LINUX_ARTIFACT" .

printf "Done\n"
