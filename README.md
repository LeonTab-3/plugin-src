<div align="center">

# Minecraft Plugins

**167 plugins for Paper servers, made by LeonTabasco**

[![Build](https://github.com/LeonTab-3/plugin-src/actions/workflows/build.yml/badge.svg?branch=main)](https://github.com/LeonTab-3/plugin-src/actions/workflows/build.yml?query=branch%3Amain)
![Paper](https://img.shields.io/badge/tested%20on%20Paper-1.20.4%20%7C%201.21.1-blue)
![Java](https://img.shields.io/badge/Java-17%20%7C%2021-orange)
![Plugins](https://img.shields.io/badge/plugins-167-brightgreen)

[Installation](#installation) · [Plugins](#plugins) · [Configuration](#configuration) · [Building](#building-from-source)

</div>

Minigames, PvP, economy, teleports, staff tools and more. Every plugin works on its own, so you only install the ones you want.

## Installation

1. Open the [latest successful build](https://github.com/LeonTab-3/plugin-src/actions/workflows/build.yml?query=branch%3Amain+is%3Asuccess) and download **plugins** under *Artifacts*. You have to be signed in to GitHub, and GitHub deletes old downloads after a while. You can also [build the jars yourself](#building-from-source).
2. Unzip the file and copy the jars you want into the `plugins` folder of your server.
3. Restart the server.

### Requirements

| | |
|---|---|
| **Server** | [Paper](https://papermc.io/downloads/paper) 1.20.4 or newer. Tested on 1.20.4 and 1.21.1. |
| **Java** | 17 or newer, and 21 for Minecraft 1.20.5 and newer |
| **Only on 1.21 or newer** | `blacklist`, `Killtoken` |
| **Needs [ProtocolLib](https://github.com/dmulloy2/ProtocolLib)** | `InvisArrow` |

### Do not combine

- **`1.20.4gem` and `GemPlugin`** use the same commands.
- **`CustomKillMessages` and `Killmessage`** both change the same death message.

## Plugins

| Category | Plugins |
|---|---:|
| [Minigames & Events](#minigames--events) | 37 |
| [PvP & Combat](#pvp--combat) | 12 |
| [Abilities, Gems & Items](#abilities-gems--items) | 20 |
| [Economy & Rewards](#economy--rewards) | 15 |
| [World & Survival](#world--survival) | 38 |
| [Teleport & Travel](#teleport--travel) | 10 |
| [Chat & Social](#chat--social) | 16 |
| [Storage & Protection](#storage--protection) | 6 |
| [Staff & Server](#staff--server) | 13 |

### Minigames & Events

| Plugin | What it does | Commands |
|---|---|---|
| [AnvilRain](AnvilRain) | Anvils fall from the sky. The last player who is not hit wins. | `/anvilrain` |
| [Bingo](Bingo) | Everyone looks for the same items. Three in a row wins. | `/bingo` |
| [BlockParty](BlockParty) | Run to the right color before the rest of the floor disappears. | `/blockparty` |
| [BlockShuffle](BlockShuffle) | Everyone has to find and stand on a certain block in time. | `/blockshuffle` |
| [BuildBattle](BuildBattle) | Everyone builds the same theme, then all players vote for the best building. | `/buildbattle` |
| [CaptureTheFlag](CaptureTheFlag) | Two teams, two flags. Steal the other flag and bring it home. | `/ctf` |
| [ChatGames](ChatGames) | Small riddles in the chat with rewards for the fastest. | `/chatgame` |
| [ColorWar](ColorWar) | Two teams paint the floor by walking over it. Who has more of it at the end wins. | `/colorwar` |
| [DeathSwap](DeathSwap) | Players swap places again and again. Set traps and survive. | `/deathswap` |
| [DropParty](DropParty) | It rains items for everybody. | `/dropparty` |
| [Duel](Duel) | Fair fights between two players without losing any items. | `/duel` |
| [EggHunt](EggHunt) | Hides eggs all around. Who finds the most of them wins. | `/egghunt` |
| [ElytraRace](ElytraRace) | Fly through rings with your elytra and beat the best times. | `/elytrarace` |
| [FishingContest](FishingContest) | Whoever catches the heaviest fish wins. | `/fishing` |
| [GunGame](GunGame) | Every kill gives you the next weapon. Who gets a kill with the last one wins. | `/gungame` |
| [HideAndSeek](HideAndSeek) | Hide before the seeker finds you. | `/hideandseek` |
| [HotPotato](HotPotato) | Pass on the hot potato before it explodes. | `/hotpotato` |
| [Infection](Infection) | One zombie infects all the others. | `/infection` |
| [KingOfTheHill](KingOfTheHill) | Hold the hill long enough to win. | `/koth` |
| [LaserTag](LaserTag) | Shoot others with a laser. Nobody gets hurt, but every hit is a point. | `/lasertag` |
| [ManHunt](ManHunt) | One player tries to beat the game while everyone else hunts them. | `/manhunt` |
| [MobArena](MobArena) | Fight together against waves of monsters. | `/mobarena` |
| [MusicalChairs](MusicalChairs) | When the music stops, everybody needs a chair. But there is always one too few. | `/musicalchairs` |
| [OneArrow](OneArrow) | Everybody has a bow and one deadly arrow. Every kill gives you a new one. | `/onearrow` |
| [Parkour](Parkour) | Build parkours with checkpoints and best times. | `/parkour` |
| [Pinata](Pinata) | A colorful pinata that everybody can hit until presents fall out. | `/pinata` |
| [RandomDrops](RandomDrops) | A challenge where every block drops something else. | `/randomdrops` |
| [RedLight](RedLight) | Run on green, stand still on red. Who moves goes back to the start. | `/redlight` |
| [RockPaperScissors](RockPaperScissors) | Play rock, paper, scissors against other players. | `/rps` |
| [ServerGoals](ServerGoals) | Goals that the whole server reaches together, with a reward for everybody who helped. | `/goal` |
| [SnowFight](SnowFight) | A snowball fight for the whole server. Every hit is a point. | `/snowfight` |
| [Spleef](Spleef) | Dig the snow away under the other players. | `/spleef` |
| [Sumo](Sumo) | Push the others off a round arena that gets smaller and smaller. | `/sumo` |
| [TicTacToe](TicTacToe) | Play tic-tac-toe against another player in a menu. | `/tictactoe` |
| [TntRun](TntRun) | The floor falls away behind you. The last one on it wins. | `/tntrun` |
| [TreasureHunt](TreasureHunt) | A buried treasure that players find with hot and cold hints. | `/treasure` |
| [untitled2](untitled2) | A dungeon event with a countdown. 🚧 Work in progress, the dungeon itself is still missing. | `/dungeon` |

### PvP & Combat

| Plugin | What it does | Commands |
|---|---|---|
| [Bounty](Bounty) | Put a price in diamonds on another player's head. | `/bounty` |
| [CombatLog](CombatLog) | Punishes players who log out during a fight. | – |
| [CustomKillMessages](CustomKillMessages) | Death messages that name the killer and the weapon. Hides vanished killers. | – |
| [HealthBar](HealthBar) | Shows how much health is left when you hit somebody. | – |
| [InvisArrow](InvisArrow) | Makes arrows invisible for all players. Needs ProtocolLib. | – |
| [Killmessage](Killmessage) | Colored kill messages with the weapon. Hides vanished killers. | – |
| [KillStreak](KillStreak) | Announces and rewards kill streaks. | `/killstreak` |
| [Killtoken](Killtoken) | Gives players a Kill Token for killing another player. | – |
| [LifeSteal](LifeSteal) | Kill players to steal their hearts. | `/withdraw` |
| [NewbieProtection](NewbieProtection) | New players cannot be attacked by other players at first. | `/protection` |
| [PlayerHeads](PlayerHeads) | Killed players can drop their head as a trophy. | – |
| [PvpToggle](PvpToggle) | Every player decides whether to take part in fights. | `/pvp` |

### Abilities, Gems & Items

| Plugin | What it does | Commands |
|---|---|---|
| [1.20.4gem](1.20.4gem) | Pick one of five gems. Each has special abilities, used with `/usegem`. | `/gems` `/gem` `/usegem` |
| [battlepass](battlepass) | Kill 2000 spiders to unlock flying while you carry string. | – |
| [Boomerang](Boomerang) | A craftable boomerang that hits everything on its way and comes back. | `/boomerang` |
| [BridgeEgg](BridgeEgg) | Throw an egg that builds a bridge behind it for some seconds. | `/bridgeegg` |
| [CustomEnchants](CustomEnchants) | Four new enchantments for tools and swords. | `/cenchant` |
| [DoubleJump](DoubleJump) | Jump a second time in the air. | `/doublejump` |
| [GemPlugin](GemPlugin) | The smaller gem plugin: pick one of five gems with `/gem`. | `/gems` `/gem` |
| [Hammer](Hammer) | A craftable hammer that mines 3x3 blocks at once. | `/hammer` |
| [Hook](Hook) | Turns the fishing rod into a grappling hook. | – |
| [ItemNames](ItemNames) | Give your items a colored name and a description. | `/rename` `/lore` |
| [LuckyBlock](LuckyBlock) | Blocks that contain luck or trouble. | `/luckyblock` |
| [Magnet](Magnet) | A craftable magnet that pulls dropped items towards you. | – |
| [MobCatcher](MobCatcher) | Catch mobs in a ball and let them out somewhere else. | `/mobcatcher` |
| [Pets](Pets) | A little animal that follows you everywhere. | `/pet` |
| [PocketTotem](PocketTotem) | A totem of undying also saves you from inside your inventory. | – |
| [Skills](Skills) | Mining, fighting and farming get better with practice. | `/skills` |
| [Soulbound](Soulbound) | Bind tools and armor to you, so that you keep them when you die. | `/bind` |
| [ThrowTnt](ThrowTnt) | Right-click into the air with TNT to throw it. | – |
| [Trails](Trails) | Particles that follow you while you walk. | `/trail` |
| [Wands](Wands) | Three magic wands to craft: blink, frost and healing. | `/wands` |

### Economy & Rewards

| Plugin | What it does | Commands |
|---|---|---|
| [AuctionHouse](AuctionHouse) | Sell items to all players in one big menu. | `/ah` |
| [ChestShop](ChestShop) | Players sell items from a chest with a sign. | – |
| [CoinFlip](CoinFlip) | Bet items against another player. A coin decides who gets everything. | `/coinflip` |
| [Crates](Crates) | Crates that players open with keys to win random prizes. | `/crate` |
| [DailyQuests](DailyQuests) | Three small quests every day. | `/quests` |
| [DailyReward](DailyReward) | A reward for every day a player comes back. | `/daily` |
| [FlyTime](FlyTime) | Players buy minutes in which they can fly. | `/fly` |
| [Giveaway](Giveaway) | Give away an item. One random player wins it. | `/giveaway` |
| [Jobs](Jobs) | Work as a miner, lumberjack, farmer or hunter and get paid. | `/job` |
| [Kits](Kits) | Sets of items that players can get again and again. | `/kit` |
| [Lottery](Lottery) | Buy tickets with diamonds and win the whole pot. | `/lottery` `/lotterydraw` |
| [Recycler](Recycler) | Turn old tools and armor back into materials. | `/recycle` |
| [Trade](Trade) | Two players swap items safely in one window. | `/trade` |
| [XpBank](XpBank) | Keeps experience safe from death. | `/xpbank` |
| [XpBottles](XpBottles) | Fill your experience into bottles and get all of it back. | `/bottlexp` |

### World & Survival

| Plugin | What it does | Commands |
|---|---|---|
| [ArmorStands](ArmorStands) | Give armor stands arms, make them small and let them wave. | `/armorstand` |
| [AutoReplant](AutoReplant) | Ripe crops plant themselves again after the harvest. | – |
| [BloodMoon](BloodMoon) | Some nights are far more dangerous, but also more rewarding. | `/bloodmoon` |
| [BossFight](BossFight) | Spawns a boss that players have to beat together. | `/boss` |
| [Carry](Carry) | Pick up animals and carry them on your head. | – |
| [Compactor](Compactor) | Turns ingots, gems and more in your inventory into blocks. | `/compact` |
| [CoordsHud](CoordsHud) | Shows your coordinates, the direction and the time above the hotbar. | `/coords` |
| [DeathChest](DeathChest) | Keeps the items of dead players safe in a chest. | `/deathchest` |
| [DoubleDoors](DoubleDoors) | Opening one half of a double door also opens the other one. | – |
| [Elevator](Elevator) | Jump or sneak on special blocks to change floors. | – |
| [ExtraRecipes](ExtraRecipes) | Craft things that have no recipe, such as saddles and name tags. | `/recipes` |
| [FastLeaves](FastLeaves) | The leaves of a felled tree fall within seconds. | – |
| [FastRoads](FastRoads) | Players run faster on paths and roads. | – |
| [ForeverYoung](ForeverYoung) | Baby animals stay small when you feed them a poisonous potato. | – |
| [HalfSlabs](HalfSlabs) | Break only the half of a double slab that you look at. | – |
| [HappyHour](HappyHour) | Double experience at certain times of the day. | `/happyhour` |
| [HorseStats](HorseStats) | Shows how fast your horse is, how high it jumps and how healthy it is. | `/horsestats` |
| [InvisFrames](InvisFrames) | Make item frames invisible, so that only the item is left. | – |
| [ItemFilter](ItemFilter) | Decide which items you do not want to pick up. | `/filter` |
| [JumpPads](JumpPads) | Slime blocks with a pressure plate launch players. | – |
| [LavaSponge](LavaSponge) | Dry sponges also soak up lava. | – |
| [LavaWalker](LavaWalker) | Craftable boots that let you walk over lava. | `/lavawalker` |
| [LightCheck](LightCheck) | Flames show where monsters can spawn, so you know where a torch is missing. | `/lightcheck` |
| [Meteor](Meteor) | Meteors full of ore fall from the sky. | `/meteor` |
| [Mines](Mines) | Mines that fill themselves with new ore again and again. | `/mine` |
| [MobLevels](MobLevels) | Monsters get stronger the further away they are from the spawn. | – |
| [OneSleep](OneSleep) | One sleeping player is enough to skip the night. | – |
| [Refill](Refill) | Puts new items in your hand when a stack is used up. | `/refill` |
| [Seats](Seats) | Right-click stairs to sit down. | – |
| [SignColors](SignColors) | Write colored signs with codes like &6. | – |
| [SilkSpawners](SilkSpawners) | Move monster spawners with a Silk Touch pickaxe. | – |
| [SlimeFinder](SlimeFinder) | A map of the chunks around you where slimes can spawn. | `/slimechunk` |
| [SupplyDrop](SupplyDrop) | Drops a chest full of loot somewhere in the world. | `/supplydrop` |
| [Thirst](Thirst) | Players get thirsty and have to drink. | `/thirst` |
| [ToolSaver](ToolSaver) | Stops you before your best tool breaks. | `/toolsaver` |
| [TorchArrows](TorchArrows) | Shoot arrows that place a torch where they land. | – |
| [VeinMiner](VeinMiner) | Mine a whole ore vein or tree at once while sneaking. | – |
| [VoteTime](VoteTime) | Players vote for day or good weather. | `/voteday` `/votesun` |

### Teleport & Travel

| Plugin | What it does | Commands |
|---|---|---|
| [Back](Back) | Go back to the place where you died or teleported away. | `/back` |
| [Glider](Glider) | A craftable glider that carries falling players through the air. | `/glider` |
| [Homes](Homes) | Save places as homes and teleport back to them. | `/sethome` `/home` `/delhome` `/homes` |
| [Portals](Portals) | Build portals that lead to each other. | `/portal` |
| [rtp-gui](rtp-gui) | Random teleport through a GUI. | `/rtp` |
| [Spawn](Spawn) | One place where everybody starts, with /spawn to come back. | `/spawn` `/setspawn` |
| [Tpa](Tpa) | Ask other players if you may teleport to them. | `/tpa` `/tpahere` `/tpaccept` `/tpdeny` |
| [Warps](Warps) | Public places that everyone can teleport to. | `/warp` `/setwarp` `/delwarp` |
| [Waypoints](Waypoints) | Save places and let an arrow show you the way. | `/waypoint` |
| [Zipline](Zipline) | Ropes between two fences that players slide down. | `/zipline` |

### Chat & Social

| Plugin | What it does | Commands |
|---|---|---|
| [Afk](Afk) | Shows who is away from the keyboard. | `/afk` |
| [Announcer](Announcer) | Shows your messages in the chat again and again. | `/announce` |
| [blacklist](blacklist) | Blocks chat messages with blacklisted words and reports them to Discord. | – |
| [ChatCooldown](ChatCooldown) | Players have to wait between two chat messages (5 seconds by default). | – |
| [Clans](Clans) | Players found clans with their own chat and no friendly fire. | `/clan` `/clanchat` |
| [ClearChat](ClearChat) | Clears the chat for everyone. | `/clearchat` |
| [Emotes](Emotes) | Hug, wave, dance and more. | `/emote` |
| [Mailbox](Mailbox) | Send letters and items to players, even when they are offline. | `/mail` |
| [Marry](Marry) | Two players can marry and teleport to each other. | `/marry` `/divorce` `/partner` |
| [Mentions](Mentions) | Write the name of a player in the chat, and they hear a sound. | `/mentions` |
| [Nicknames](Nicknames) | Choose a colored name for the chat. | `/nick` `/realname` |
| [Polls](Polls) | Ask the whole server a question and let everybody vote. | `/poll` |
| [PrivateMessages](PrivateMessages) | Write private messages, answer quickly and ignore players. | `/msg` `/r` `/ignore` |
| [Ranks](Ranks) | Ranks in the chat that players earn by playing. | `/rank` |
| [ShowItem](ShowItem) | Write [item] in the chat to show what you hold in your hand. | – |
| [welcomePl](welcomePl) | Greets players when they join the server. | – |

### Storage & Protection

| Plugin | What it does | Commands |
|---|---|---|
| [AntiGrief](AntiGrief) | Creepers, endermen and jumping players no longer destroy the world. | – |
| [Backpack](Backpack) | A backpack for every player that is safe after death. | `/backpack` |
| [ChestLock](ChestLock) | Lock your chests, barrels and shulker boxes. | `/lock` `/unlock` `/chesttrust` |
| [ChestSort](ChestSort) | Sorts chests and inventories with one click. | `/sort` |
| [Claims](Claims) | Players protect their land chunk by chunk. | `/claim` `/unclaim` |
| [TrashCan](TrashCan) | A menu for everything you do not need anymore. | `/trash` |

### Staff & Server

| Plugin | What it does | Commands |
|---|---|---|
| [AutoRestart](AutoRestart) | Restarts the server every day and warns the players before. | `/autorestart` |
| [Countdown](Countdown) | A countdown for everybody, for example until an event starts. | `/countdown` |
| [InvSee](InvSee) | Lets the team look into inventories and ender chests. | `/invsee` `/endersee` |
| [Maintenance](Maintenance) | Closes the server for everybody but the team. | `/maintenance` |
| [OreAlert](OreAlert) | Tells the staff when somebody finds suspiciously many ores. | – |
| [Playtime](Playtime) | Counts how long everyone plays and rewards it. | `/playtime` |
| [QuickHelp](QuickHelp) | Heal, feed, repair and see in the dark. | `/heal` `/feed` `/repair` `/nightvision` |
| [ServerRules](ServerRules) | New players have to accept the rules before they can play. | `/rules` |
| [Sidebar](Sidebar) | Shows kills, deaths and playtime on the right side of the screen. | `/sidebar` |
| [StaffTools](StaffTools) | Reports, a secret staff chat and freezing for moderators. | `/report` `/reports` `/staffchat` `/freeze` |
| [Stats](Stats) | Shows how well you play: kills, deaths, blocks and more. | `/stats` |
| [Vanish](Vanish) | Become invisible for other players. | `/vanish` |
| [Warns](Warns) | Warnings for players. Too many of them lead to a kick or a ban for some time. | `/warn` `/unwarn` `/warns` |

## Configuration

Most plugins have settings. After the first start you find them in `plugins/<plugin name>/config.yml`. Change the file and restart the server.

To see every setting before you install a plugin, open `src/main/resources/config.yml` in its folder. Its commands and permissions are in `plugin.yml` next to it.

Some plugins use a different name on the server than their folder here:

| Folder | Name on the server |
|---|---|
| `battlepass` | `SpiderAbility` |
| `Killmessage` | `KillMessagePlugin` |
| `rtp-gui` | `RTPGUIPlugin` |
| `untitled2` | `DungeonPlugin` |

`blacklist` can report messages to Discord. Put your own webhook URL into its `config.yml` for that, and never share the URL.

## Building from source

You need Git, JDK 21, Maven and Python 3 with PyYAML.

```bash
git clone https://github.com/LeonTab-3/plugin-src.git
cd plugin-src

# One plugin, the jar ends up in Homes/target/
mvn -f Homes/pom.xml clean package

# All plugins, the jars end up in dist/
bash .github/scripts/build-all.sh
```

`blacklist` and `Killtoken` use Gradle instead of Maven:

```bash
bash Killtoken/gradlew -p Killtoken build
```

### Automatic tests

Every change on `main` and every pull request [builds all plugins](.github/workflows/build.yml) and runs their tests. Then real Paper servers with all plugins that fit the version start on 1.20.4 and 1.21.1, and two test players try the commands. On another server, a player really [uses some of the plugins](.github/scripts/play.js), for example rides a zipline, and two players [play many of the minigames](.github/scripts/games.js) against each other.

## Bugs and ideas

Found a bug or have an idea for a plugin? [Open an issue](https://github.com/LeonTab-3/plugin-src/issues/new) with the plugin name, your server version and the error from the console.

## License

Released under the [MIT License](LICENSE).

---

<div align="center">

Made by **LeonTabasco**

<sub>Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.</sub>

</div>
