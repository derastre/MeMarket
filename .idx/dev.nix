{ pkgs, ... }: {
  # Usamos un canal estable reciente
  channel = "stable-23.11"; 

  # 1. Instalamos Java 17 (necesario para las herramientas modernas)
  packages = [
    pkgs.jdk17
    pkgs.unzip
    pkgs.zip
  ];

  # 2. Configuramos las extensiones y el entorno Android
  env = {};
  idx = {
    extensions = [
      "vscjava.vscode-java-pack"
      "vscjava.vscode-gradle"
      "fwcd.kotlin"
    ];

    # AQUÍ ESTÁ LA CLAVE: Activamos el gestor de Android
    previews = {
      enable = true;
      previews = {
        android = {
          command = ["./gradlew" "assembleDebug"];
          manager = "android";
        };
      };
    };
  };
}