# MinePhone 0.1.0 (not compiled or tested yet)

Minecraft 26.2, Fabric Loader 0.19.3+, Fabric API, Java 25.

## Get the jar with GitHub
1. Make a new GitHub repo. Upload everything in this folder, including the hidden `.github` folder.
   If the web upload skips it: Add file > Create new file, name it `.github/workflows/build.yml`, paste its contents.
2. Actions tab > build > wait > download `minephone-jar`. Unzip it.
3. If the run is red, copy the error lines into the chat.

## Or build on your PC
Install JDK 25 and Gradle 9.5.1, run `gradle build`. Jar is in `build/libs/` (not `-sources`).

## Install
Put the jar and Fabric API in `mods`, on your game AND on the server. Press P.

## Using it
* Calls have mic voice. Use headphones. Your OS may need mic permission for Java.
* Texts only go to online players. History is saved on your PC.
* AI: Setup > AI setup, paste your own key (or set MINEPHONE_API_KEY). Works with OpenAI style chat completions APIs.
* Wallpapers: drop PNG files in `config/minephone/wallpapers`, then Setup > Next wallpaper.
* Games: get them in Store. They ship inside the jar, installing unlocks them.
* Ops: `/minephone mute <player>` and `unmute`.
