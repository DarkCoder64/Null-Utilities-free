# Null Mod (Fabric, Minecraft 1.21.11)

Items: Totem of Null, Null Fishing Rod, Null Sculk (block).
Press **I** in-game for the menu; click an option to receive that item.

Null Fishing Rod (right-click): builds 8 nether portals in a ring (radius 7) around you
and 50 Null Soldiers (iron-armoured zombies) pour out. 30 s cooldown. Best on flat ground.

## Build
JDK 21 required.
1. Generate a template at https://fabricmc.net/develop/template (1.21.11, Yarn, Java) for the Gradle wrapper.
2. Copy this project's `src/` and `gradle.properties` over it.
3. `./gradlew build`  ->  `build/libs/null-mod-1.0.0.jar` (not the -sources jar).
4. Put the jar in `.minecraft/mods/` together with Fabric API.

## No Java/Gradle on your PC? Let GitHub build it
1. Create a free GitHub repo and upload everything in this folder (including the hidden `.github` folder).
2. Open the repo's Actions tab, wait for the "build" run to go green.
3. Download the `null-mod-jar` artifact, unzip it, and you have the .jar.
