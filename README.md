# Jett's Client (Fabric, Minecraft 26.4)

Winter-themed client mod. Press RIGHT SHIFT in-game to open the menu (rebindable in Controls).

Modules: Auto Crit, Player ESP, Freecam, Speed, Xray, Inventory HUD.
Utility tab: Dupe + Spawn Item. These just run /dupe and /spawnitem from the HardcoreHacks
server plugin, so they only work on a server where you run that plugin and are op.

Build (needs JDK 25 and internet):
  Windows:   gradlew.bat build
  Mac/Linux: ./gradlew build
Jar: build/libs/jetts-client-1.0.0.jar  ->  put in your .minecraft/mods folder with Fabric API 0.169.3+26.4.
Do not use the "-sources" jar.

No JDK? Upload this folder to a new GitHub repo. The Actions tab builds the jar automatically;
download it from the finished run under "Artifacts" (jetts-client-jar).
