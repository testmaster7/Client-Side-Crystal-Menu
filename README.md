# Client Side Crystal Menu

![Crystal over obsidian](icon.png)

A Fabric client mod by **testmaster7**. [Discord](https://discord.gg/1989xcpvp) · [Download builds](https://github.com/testmaster7/Client-Side-Crystal-Menu/releases/tag/v1.0.0)

## Install

1. Use [Fabric Loader](https://fabricmc.net/use/installer/) 0.19.3 or newer and a [Mod Menu](https://modrinth.com/mod/modmenu/versions) build for your exact Minecraft version. Install any dependencies that Mod Menu lists.
2. Put **one** matching Client Side Crystal Menu JAR in your instance's mods folder. Remove other crystal preview mods to avoid drawing two previews. No YACL or Silicon dependency is needed for this mod.
3. Open **Mods → Client Side Crystal Menu → sliders**. Pick your settings and press **Save**. Escape and Cancel discard edits. There is no settings keybind. With Mod Menu absent the mod uses its saved settings or defaults.

## How it works

| Option | Default | Effect |
| --- | --- | --- |
| Instant | On | Shows a temporary model on locally accepted end crystal use above obsidian or bedrock. It never enters the world's entity list. |
| Seamless | On | Preserves animation phase when the real crystal arrives at that position. |
| Instant Arm Swing | Off | Starts the local swing animation immediately on crystal use or attack. |
| Color Fake Crystal | Off | Tints unconfirmed models with an RGB color. The Color tab displays its hex value. |
| No Bounce | On | Suppresses the hotbar pop when a block or crystal returns to the same slot, item and previous count within one second. The actual count still updates. |
| Crystal Optimizer | Off | Temporarily hides an attacked crystal locally. The server controls its removal. Its hitbox stays active. |
| Spinning Speed / Bobbing Speed | 50% each | Adjust either from still to twice normal speed. Applies to all end crystals. |
| Preview Timeout | 350 ms | Limits both the placement preview and the visual hiding of an attacked crystal to 100–1000 ms. |

Choose **Motion → Slow & Instant** for immediate previews at half speed. **Vanilla Speed** restores both speeds to 100%. Settings are saved in `config/client-side-crystal-menu.properties`.

## Multiplayer

This mod has no server or tier-list endorsement. Ask staff about this exact build before using it in ranked games or on a server with a mod whitelist. Permission for another mod does not cover this one. Leave Crystal Optimizer off unless permitted. The visual option does not remove entities, clear hitboxes, accelerate placement, send extra actions or reduce ping. It differs from optimizers that remove local entities.

Delayed or rejected placements can display briefly. A matching pickup during the correction window may also have its pop suppressed. The mod cannot identify server intent from a count update alone.

## Versions and checks

Fabric builds cover 1.21, 1.21.1–1.21.11, 26.1, 26.1.1, 26.1.2, 26.2, 26.3 and 26.4. Use Java 21 for 1.21.x and Java 25 for 26.x. See [verification results](CHECKS.md). This is an independent implementation inspired by [Client Side Crystals](https://modrinth.com/mod/clientsidecrystals), with its own three-tab vanilla interface.

## Build from source

On Linux with JDK 25, Bash, Python 3.10+ and curl, run `bash make.sh 1.21.11` or `bash make.sh` for all builds. Set `SMOKE=1` to download the runtime libraries and run headless checks. JARs go to `out/`. The tooling downloads the game for local compilation. No Minecraft binaries or mappings are shipped.

The Java files in `src/` are templates. The build expands version-specific names, descriptors and renderer calls into `work/<version>/`. Minecraft 1.21.x uses Mojang development names and Tiny Remapper for Fabric intermediary output. The 26.x builds target the unobfuscated client directly.
