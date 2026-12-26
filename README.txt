COORDS HUD (Fabric, Minecraft 1.21.11)

BUILD IT (once)
1. Install Java 21 (JDK), for example from https://adoptium.net
2. Unzip this folder and open a terminal inside it.
3. Windows: gradlew.bat build      Mac/Linux: ./gradlew build
   The first build downloads Minecraft and takes a while.
4. Your mod is build/libs/coordshud-1.0.0.jar (not the -sources jar).

INSTALL
Install Fabric Loader for 1.21.11, then put the mod jar AND Fabric API
(for 1.21.11) in your .minecraft/mods folder.

USE
Right Shift          open settings (change it under Options > Controls)
Edit HUD Layout      drag to move, scroll to resize
L and V buttons      label color and value color
Copy Key             click, then press a key. Escape clears it.

If the build fails, copy the error text back into the chat.
