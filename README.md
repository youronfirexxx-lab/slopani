# Slopani

Client-side Fabric mod for Minecraft 26.3 (Fabric Loader 0.20.1). Animates the item you pull out
(hotbar switch): spins, flips, throws, bounces, jelly wobble and more.

## Build (or push to GitHub: the included workflow builds the jar for you)
Needs JDK 25.
1. `gradle wrapper --gradle-version 9.7.1`   (once, to create the wrapper)
2. `./gradlew build`
3. Put `build/libs/slopani-1.0.0.jar` and Fabric API 0.170.0+26.3 in your mods folder.

## Use
- `/slopani`            open settings (2 pages: general + motion sliders)
- `/slopani preset <n>` switch preset, `/slopani list`, `/slopani toggle`, `/slopani test`
- `/slopani status`     tells you if the hand-render hook attached (see below)
- Config file: `config/slopani.json`

## Known risk
Written without access to the 26.3 game jar. If a build error appears, it will be an API rename.
If `/slopani status` says the hook has not run, the mixin target name in
`mixin/HandRenderMixin.java` needs updating to the 26.3 name of the first-person hand renderer.
