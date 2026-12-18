# Client Side Crystal Menu

Made by testmaster7 · [Discord](https://discord.gg/1989xcpvp) · [Latest release](https://github.com/testmaster7/Client-Side-Crystal-Menu/releases/tag/v2026.12.17)

## Fabric downloads

Choose one JAR for your exact Minecraft version. Remove any older copy from your mods folder. Install the matching [Fabric API](https://modrinth.com/mod/fabric-api). Use Java 21 for 1.21.x or Java 25 for 26.x.

[Mod Menu](https://modrinth.com/mod/modmenu) is optional. Open **Mods → Client Side Crystal Menu → Configure** to change settings. The interface follows Minecraft’s language setting for Spanish, French, German and Japanese, with English as the fallback.

Use Mod Menu to edit settings. Without it, the mod runs with saved settings or defaults.

| Minecraft | Download |
| --- | --- |
| 26.4 | [Download 26.4](https://github.com/testmaster7/Client-Side-Crystal-Menu/releases/download/v2026.12.17/client-side-crystal-menu-1.0.1%2B26.4.jar) |
| 26.3 | [Download 26.3](https://github.com/testmaster7/Client-Side-Crystal-Menu/releases/download/v2026.12.17/client-side-crystal-menu-1.0.1%2B26.3.jar) |
| 26.2 | [Download 26.2](https://github.com/testmaster7/Client-Side-Crystal-Menu/releases/download/v2026.12.17/client-side-crystal-menu-1.0.1%2B26.2.jar) |
| 26.1.2 | [Download 26.1.2](https://github.com/testmaster7/Client-Side-Crystal-Menu/releases/download/v2026.12.17/client-side-crystal-menu-1.0.1%2B26.1.2.jar) |
| 26.1.1 | [Download 26.1.1](https://github.com/testmaster7/Client-Side-Crystal-Menu/releases/download/v2026.12.17/client-side-crystal-menu-1.0.1%2B26.1.1.jar) |
| 26.1 | [Download 26.1](https://github.com/testmaster7/Client-Side-Crystal-Menu/releases/download/v2026.12.17/client-side-crystal-menu-1.0.1%2B26.1.jar) |
| 1.21.11 | [Download 1.21.11](https://github.com/testmaster7/Client-Side-Crystal-Menu/releases/download/v2026.12.17/client-side-crystal-menu-1.0.1%2B1.21.11.jar) |
| 1.21.10 | [Download 1.21.10](https://github.com/testmaster7/Client-Side-Crystal-Menu/releases/download/v2026.12.17/client-side-crystal-menu-1.0.1%2B1.21.10.jar) |
| 1.21.9 | [Download 1.21.9](https://github.com/testmaster7/Client-Side-Crystal-Menu/releases/download/v2026.12.17/client-side-crystal-menu-1.0.1%2B1.21.9.jar) |
| 1.21.8 | [Download 1.21.8](https://github.com/testmaster7/Client-Side-Crystal-Menu/releases/download/v2026.12.17/client-side-crystal-menu-1.0.1%2B1.21.8.jar) |
| 1.21.7 | [Download 1.21.7](https://github.com/testmaster7/Client-Side-Crystal-Menu/releases/download/v2026.12.17/client-side-crystal-menu-1.0.1%2B1.21.7.jar) |
| 1.21.6 | [Download 1.21.6](https://github.com/testmaster7/Client-Side-Crystal-Menu/releases/download/v2026.12.17/client-side-crystal-menu-1.0.1%2B1.21.6.jar) |
| 1.21.5 | [Download 1.21.5](https://github.com/testmaster7/Client-Side-Crystal-Menu/releases/download/v2026.12.17/client-side-crystal-menu-1.0.1%2B1.21.5.jar) |
| 1.21.4 | [Download 1.21.4](https://github.com/testmaster7/Client-Side-Crystal-Menu/releases/download/v2026.12.17/client-side-crystal-menu-1.0.1%2B1.21.4.jar) |
| 1.21.3 | [Download 1.21.3](https://github.com/testmaster7/Client-Side-Crystal-Menu/releases/download/v2026.12.17/client-side-crystal-menu-1.0.1%2B1.21.3.jar) |
| 1.21.2 | [Download 1.21.2](https://github.com/testmaster7/Client-Side-Crystal-Menu/releases/download/v2026.12.17/client-side-crystal-menu-1.0.1%2B1.21.2.jar) |
| 1.21.1 | [Download 1.21.1](https://github.com/testmaster7/Client-Side-Crystal-Menu/releases/download/v2026.12.17/client-side-crystal-menu-1.0.1%2B1.21.1.jar) |
| 1.21 | [Download 1.21](https://github.com/testmaster7/Client-Side-Crystal-Menu/releases/download/v2026.12.17/client-side-crystal-menu-1.0.1%2B1.21.jar) |

![Crystal over obsidian](icon.png)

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

## Build from source

On Linux with JDK 25, Bash, Python 3.10+ and curl, run `bash make.sh 1.21.11` or `bash make.sh` for all builds. Set `SMOKE=1` to download the runtime libraries and run headless checks. JARs go to `out/`. The tooling downloads the game for local compilation. No Minecraft binaries or mappings are shipped.

The Java files in `src/` are templates. The build expands version-specific names, descriptors and renderer calls into `work/<version>/`. Minecraft 1.21.x uses Mojang development names and Tiny Remapper for Fabric intermediary output. The 26.x builds target the unobfuscated client directly.
