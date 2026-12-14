<div align="center">

<img src=".github/assets/logo.png" alt="AKIRA" width="160" />

# AKIRA UHC

The UHC game server and the API every AKIRA UHC game mode was built on: game cycle, scenarios, teams, worlds, and a module system for role-based modes.

<a href="https://github.com/AKIRA-MC/UHC/commits/main"><img src="https://img.shields.io/github/commit-activity/t/AKIRA-MC/UHC?style=for-the-badge&label=commits&color=E8213F&labelColor=18181B" alt="Commits" /></a>
<a href="https://github.com/AKIRA-MC/UHC/graphs/contributors"><img src="https://img.shields.io/github/contributors/AKIRA-MC/UHC?style=for-the-badge&color=E8213F&labelColor=18181B" alt="Contributors" /></a>
<a href="https://github.com/AKIRA-MC/UHC/stargazers"><img src="https://img.shields.io/github/stars/AKIRA-MC/UHC?style=for-the-badge&color=E8213F&labelColor=18181B" alt="Stars" /></a>
<a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-4A63FF?style=for-the-badge&labelColor=18181B" alt="MIT" /></a>
<br/>
<img src="https://img.shields.io/badge/Java_23-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 23" />
<img src="https://img.shields.io/badge/Spigot_1.8.8-F7CF0D?style=for-the-badge" alt="Spigot 1.8.8" />
<a href="https://github.com/AKIRA-MC"><img src="https://img.shields.io/badge/part_of-AKIRA-E8213F?style=for-the-badge&logo=github&logoColor=white&labelColor=18181B" alt="Part of AKIRA" /></a>

</div>

---

Part of [AKIRA](https://github.com/AKIRA-MC). Hosts ran their own UHC games on the network, and each one was an instance of this plugin. Role-based modes (All Stars and others) were separate plugins that registered themselves as modules on top of it. Built on [Bukkit Engine](https://github.com/AKIRA-MC/Bukkit-Engine) and [Shared](https://github.com/AKIRA-MC/Shared).

## Modules

| Module | What it is |
| --- | --- |
| `api` | `GameAPI` and the contracts a game mode compiles against: modules, roles, camps, powers, timers, events. |
| `engine` | The UHC server itself: game lifecycle, worlds, scenarios, configuration menus, sidebar, NPCs. |

## What's inside

- **Game cycle**: waiting, start and teleportation, episodes, day and night, border, end of game.
- **Scenarios**: 23 of them, from CutClean, Timber and NoFall to Blood Diamond, Mystery Teams and Xenophobia, each configurable in game.
- **Configuration**: every setting edited from menus by the host and saved to MongoDB.
- **Teams and whitelist**: team formation, blacklist, and automatic whitelisting of players signed up on [HostMC](https://host-mc.fr).
- **Extras**: tic-tac-toe, connect four and rock-paper-scissors between players, polls, an ore hider against X-ray.
- **Modules**: the API role-based modes plug into.

## Writing a game mode

A mode extends `Module`, describes its camps and roles, and registers itself from its own plugin:

```java
public final class MyModePlugin extends JavaPlugin {
    @Override
    public void onEnable() {
        GameAPI.getModuleHandler().registerModule(new MyModule(this));
    }
}
```

`Module` gives you the hooks (`onStart`, `onEpisode`, `onDay`, `onNight`, `onRoles`, `onEnd`) and the rules (teams, death announcements, stuff drop). Roles get powers with cooldowns and restrictions, timers and custom events.

## Building

Requires JDK 23 (preview features enabled).

```sh
./gradlew build
```

Shaded jars land in `api/build/libs` and `engine/build/libs`.

> [!NOTE]
> The plugin compiles against AKIRA's own artifacts (`shared-*`, `bukkit-*`, `akira-injector`, a patched 1.8.8 Spigot, a custom Citizens build), hosted on a Maven repository that is offline now. To build, install them in `mavenLocal()` yourself. `shared-*` and `bukkit-*` can be built from [Shared](https://github.com/AKIRA-MC/Shared) and [Bukkit Engine](https://github.com/AKIRA-MC/Bukkit-Engine).

## Contributors

<a href="https://github.com/AKIRA-MC/UHC/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=AKIRA-MC/UHC" alt="Contributors" />
</a>

## Star history

<a href="https://star-history.com/#AKIRA-MC/UHC&Date">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=AKIRA-MC/UHC&type=Date&theme=dark" />
    <img src="https://api.star-history.com/svg?repos=AKIRA-MC/UHC&type=Date" alt="Star history" width="600" />
  </picture>
</a>

## License

[MIT](LICENSE).
