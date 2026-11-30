{
  pkgs ? import <nixpkgs> { },
}:

with pkgs;

let
  android-nixpkgs = callPackage <android-nixpkgs> { };

  android-sdk = android-nixpkgs.sdk (
    sdkPkgs: with sdkPkgs; [
      cmdline-tools-latest
      build-tools-36-0-0
      platform-tools
      platforms-android-37-0
      emulator
    ]
  );

  dlopen-libs = [
    openal-soft
    glfw
    libGL
    libxkbcommon
    wayland
  ];

in
mkShell {
  nativeBuildInputs = [
    android-studio
    android-sdk
    zulu17
    nushell
    ktlint
  ];
  shellHook = ''
    echo sdk.dir=$ANDROID_HOME > ./local.properties
    export GRADLE_USER_HOME=./.gradle_home
    export LD_LIBRARY_PATH="$LD_LIBRARY_PATH:${lib.makeLibraryPath dlopen-libs}"
  '';
}
