{
  description = "Create: Farm to Factory — industrial livestock farming for Create";

  inputs = {
    nixpkgs.url = "github:NixOS/nixpkgs/nixos-unstable";
  };

  outputs = { self, nixpkgs }:
    let
      systems = [ "x86_64-linux" "aarch64-linux" "x86_64-darwin" "aarch64-darwin" ];
      forAllSystems = f: nixpkgs.lib.genAttrs systems (system: f nixpkgs.legacyPackages.${system});
    in
    {
      devShells = forAllSystems (pkgs:
        let
          jdk = pkgs.temurin-bin-21;
          clientLibs = with pkgs; [
            glfw
            openal
            libx11
            libxcursor
            libxrandr
            libxxf86vm
            libxi
          ];
        in
        {
          default = pkgs.mkShell {
            packages = [
              jdk
              pkgs.gradle
              pkgs.git
              pkgs.gh
              pkgs.python3
            ];

            JAVA_HOME = "${jdk}";
            MINECRAFT_LIBRARY_PATH = pkgs.lib.concatStringsSep ":" [
              (pkgs.lib.makeLibraryPath clientLibs)
              "/run/opengl-driver/lib"
              "/usr/lib64"
              "/usr/lib/x86_64-linux-gnu"
            ];

            shellHook = ''
              echo "Create: Farm to Factory — JDK $(java -version 2>&1 | head -1)"
            '';
          };
        });
    };
}
