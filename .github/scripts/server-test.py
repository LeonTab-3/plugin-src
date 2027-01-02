"""Starts a Paper server with all plugins twice and fails when one of them causes an error.
More servers only have the plugins from PLAYED, ITEMS, WORLD, SURVIVAL, NATURE, EVENTS or
PUZZLES, and a player really uses them there.
On other servers, two players play the games from GAMES, MATCHES and BOARDS against each other or use TOGETHER
and COMMUNITY.

On the first start two players join, and one of them tries every command.
The second start checks that the plugins can read the files they saved.
"""
import hashlib
import json
import pathlib
import re
import shutil
import subprocess
import sys
import threading
import time
import urllib.request
import zipfile

import yaml

import links

START_SECONDS = 240
# Every one has a test in play.js
PLAYED = ["AutoReplant", "Boomerang", "BridgeEgg", "Carry", "Compactor", "DeathChest", "DoubleDoors", "DoubleJump",
          "EggHunt", "Elevator", "FastLeaves", "FastRoads", "ForeverYoung", "Glider", "HalfSlabs", "Hammer", "Hook",
          "HorseStats", "InvisFrames", "JumpPads", "LavaSponge", "LavaWalker", "LuckyBlock", "Magnet", "Mines",
          "MobCatcher", "PocketTotem", "Refill", "Seats", "SilkSpawners", "Soulbound", "ThrowTnt", "ToolSaver",
          "TorchArrows", "VeinMiner", "Wands", "XpBottles", "Zipline"]
# Every one has a test in games.js
GAMES = ["AnvilRain", "BlockParty", "CaptureTheFlag", "Duel", "GunGame", "HideAndSeek", "HotPotato", "KingOfTheHill",
         "LaserTag", "MobArena", "OneArrow", "RedLight", "SnowFight", "Spleef", "Sumo", "TicTacToe", "TntRun", "Tpa",
         "Trade"]
# Every one has a test in items.js
ITEMS = ["AutoPlant", "Bandage", "BearTrap", "BlackHole", "Blowpipe", "CauldronWash", "ConveyorBelt", "DeathCompass",
         "DoorCloser", "EndlessBucket", "ExplosiveBow", "FireworkWand", "FishingNet", "Flamethrower", "Flare",
         "FrostSword", "GravityGun", "HealingTotem", "HighJump", "HomingArrows", "Jetpack", "LadderDrop", "LandMine",
         "LightOrb", "MagicCarpet", "PaintBrush", "PhoenixFeather", "PoisonDagger", "PortableHole", "QuickStack",
         "RecallScroll", "RemoteTnt", "RocketLauncher", "SecretDoors", "ShieldBash", "Sickle", "SlimeBoots",
         "Slingshot", "SmokeBomb", "SneakGrow", "SplashMilk", "SpongeDry", "StickyBomb", "StormHammer", "StreetLights",
         "SwapStick", "TeleportBow", "TeleportPads", "ThrowingKnife", "TimeStone", "Umbrella", "VampireSword",
         "WaterGun", "Wrench"]
# The games with a Match.java. Murder Mystery needs three players.
MATCHES = ["Assassins", "Balloons", "Basketball", "BedRush", "BoatRace", "CakeRace", "ChickenHunt", "CoinRush",
           "Dodgeball", "Domination", "Dropper", "FreezeTag", "GuessTheBuild", "Juggernaut", "LavaRising",
           "LightCycles", "MazeRun", "MicroGames", "MineRace", "MiniGolf", "PigRace", "PillarsOfFortune", "PotionWars",
           "Quake", "QuizShow", "RandomWeapons", "SheepWars", "SkyWars", "SlimeSoccer", "SpeedBuilders", "Splegg",
           "TheBridge", "TowerRace", "TugOfWar", "WoolGather"]
# Every one has a test in survival.js
SURVIVAL = ["AnvilRepair", "ArmorStands", "AutoTool", "BlockText", "CampfireRest", "ChainLightning", "ChestLock",
            "ChestSort", "Disenchanter", "Doorbells", "EnderBag", "EnergyDrink", "FoodPlus", "Holograms",
            "HomeStone", "HotbarRows", "ItemFilter", "ItemNames", "JumpTo", "LunchBox", "NetherCoords",
            "OreCompass", "PinLock", "PortableWorkbench", "QuickHelp", "Recycler", "RepairScroll", "SellHand",
            "Shapes", "SignColors", "SummonStaff", "SupplyDrop", "TargetPractice", "Thirst", "TrashCan", "XpBank"]
# Every one has a test in together.js
TOGETHER = ["Autographs", "Bounty", "ChestLock", "ChestShop", "Cheques", "CoinFlip", "Clans", "Doorbells",
            "Friends", "Gifts", "InvisibilityCloak", "InvSee", "Jail", "Karma", "LifeSteal", "LocalChat", "Marry",
            "Mute", "Nicknames", "Parry", "Party", "PrivateMessages", "PvpToggle", "Revenge", "SafeZones",
            "ShowItem", "TipJar", "Vanish", "Warns"]
# Every one has a test in world.js
WORLD = ["AnimalFeeder", "AutoCrafter", "AutoTorch", "BlockBreaker", "BlockPlacer", "BoneMealPlus", "BuildersWand",
         "ChunkHopper", "CookingPot", "CreeperFireworks", "Decoy", "DivingHelmet", "DogWhistle", "Dreams",
         "ElementArrows", "ExplosionHeal", "FlashBang", "FlowerCopy", "Gravestones", "HeadShots", "HotFurnaces",
         "HotSprings", "IceSkates", "InvisArrow", "KeepLevels", "LeashAll", "LightningGlass", "MinersHelmet",
         "MirrorBuild", "MobStack", "NightGoggles", "NoteTuner", "PaintingSwitch", "PearlRider", "PetRevive", "Pets",
         "Portals", "PowerGloves", "QuickEdit", "QuickSoup", "RopeBridge", "RottenLeather", "Ruler", "SafeItems",
         "SeedBag", "ShopKeepers", "ShulkerOpen", "Sprinkler", "Tornado", "TrainStops", "Turret", "VillagerTalk",
         "VillagerTools", "VoidSaver", "WarpSigns", "WirelessRedstone"]
# Every one has a test in nature.js
NATURE = ["AntiGrief", "Back", "Backpack", "Bleeding", "BoatHome", "BodyHeat", "CaveIns", "CheapAnvil", "ChunkLoader",
          "CustomEnchants", "DamageNumbers", "EggIncubator", "EntityLimit", "ExtraRecipes", "FastRails",
          "FishTrap", "GoodSleep", "HealthBar", "Homes", "HorseWhistle", "LavaFishing", "LostAndFound",
          "MobLevels", "MobRadar", "Muffler", "OreGenerator", "PathMaker", "RainbowSheep", "RedstoneLimit",
          "SafeBeds", "SmartSpyglass", "SonarPulse", "SuperEnchants", "WeatherBottles", "WitherLock"]
# Every one has a test in events.js
EVENTS = ["AdvancementRewards", "BlockLog", "BloodMoon", "BossFight", "Calculator", "ChatBubbles", "ChatGuard",
          "ChestLog", "Counting", "DropParty", "Earthquake", "EliteMobs", "Emoji", "EndlessParkour", "EntityCounter",
          "FastModes", "Hangman", "InventoryRestore", "Jobs", "Loans", "Meteor", "MobArmor", "MobBook", "Parkour",
          "PiggyBank", "Pinata", "Polls", "RandomDrops", "ShrinkingBorder", "SkyIsland", "StaffMode", "TimeLock",
          "TreasureMaps", "Waypoints"]
# Every one has a test in puzzles.js
PUZZLES = ["BinaryPuzzle", "Blackjack", "Breakout", "CardGolf", "ColorSort", "CookieClicker", "FlappyBat", "FloodIt",
           "Frogger", "Game2048", "GameOfLife", "GoldDigger", "HigherLower", "IceSlide", "KnightsTour", "LightsOut",
           "Mastermind", "MatchThree", "MazeMunch", "MemoryGame", "Minesweeper", "Nonogram", "PegSolitaire",
           "ReactionTest", "SameGame", "SimonSays", "SlidePuzzle", "SlotMachine", "Snake", "Sokoban", "SpaceInvaders",
           "Sudoku", "TowerOfHanoi", "VideoPoker", "WhackAMole", "Yahtzee"]
# Two players play them in boards.js
BOARDS = ["Battleship", "Checkers", "ConnectFour", "Domineering", "DotsAndBoxes", "Gomoku", "Isolation", "Ludo",
          "Mancala", "MiniChess", "Nim", "PigDice", "Pong", "Reversi", "RockPaperScissors", "SnakesAndLadders",
          "ThreeMorris"]
# Two players use them in community.js
COMMUNITY = ["Bank", "BuyOrders", "ChatColors", "ChatRooms", "Claims", "CommunityChest", "Countdown", "Coupons",
             "Crates", "DailyReward", "Diary", "ItemFinder", "JobBoard", "LevelRewards", "Lottery", "Mailbox", "News",
             "PlayerWarps", "Prestige", "Ranks", "Spawn", "StockMarket", "TimeCapsule", "TodoList", "Warps"]
TALK = ["Achievements", "Afk", "BeeInfo", "Bingo", "BlockInfo", "BlockStack", "Collections", "CommandAliases",
        "CommandBlocker", "CommandCooldowns", "CommandCosts", "CommandSpy", "DailyDeals", "DailyQuests", "Dice",
        "DimensionLock", "EightBall", "Emotes", "FirstWords", "FlyTime", "Giveaway", "HappyHour", "HelpOp",
        "Horoscope", "InviteOnly", "ItemBan", "Jokes", "KillMessagePlugin", "KillStreak", "Kits", "LastStand", "LightCheck",
        "LoginStreak", "LoveMeter", "LuckyWheel", "Mentions", "MobEggs", "Moods", "NextPlayer", "NumberGuess", "PlayerHeads",
        "PlayerInfo", "PlayerNotes", "PvpRating", "QuietChat", "Quotes", "RareDrops", "Referral",
        "RespawnShield", "Riddles", "RolePlay", "Roulette", "ScratchCards", "SecretChat", "Seen", "ServerGoals",
        "ServerRules", "SpinBottle", "StaffList", "Story", "SuggestionBox", "TypingRace", "VoteKick",
        "VoteTime", "WordChain", "WordGuess", "WouldYouRather"]
# Nobody wants to wait three minutes for an egg in a test
SETTINGS = {
    "Bleeding": "chance: 100", "CaveIns": "chance: 100", "EggIncubator": "seconds: 5\nchance: 100",
    "EliteMobs": "chance: 100", "MobArmor": "chance: 100\nmaterials: {IRON: 1}",
    "EntityLimit": "limit: 3", "FishTrap": "percent: 100",
    "LavaFishing": "min-seconds: 1\nmax-seconds: 1\ncatches: [QUARTZ 3]", "PathMaker": "steps: 3",
    "RedstoneLimit": "changes: 20",
    "Achievements": "goals: {mined: [2]}\ndiamonds: [1]", "Collections": "steps: [1]\nrewards: [3]",
    "CommandCooldowns": "commands: {lovemeter: 30}", "CommandCosts": "commands: {horoscope: 2}",
    "DailyQuests": "quests: [MINE GRASS_BLOCK 2 EMERALD 4]", "Giveaway": "seconds: 5", "HappyHour": "times: []",
    "MobEggs": "chance: 100", "PlayerHeads": "chance: 100", "RareDrops": "drops: {PIG: 100 EMERALD 2}",
    "Riddles": "minutes: 1\nriddles: [\"What has cities but no houses? = map|a map\"]",
    "ServerGoals": "goals: [KILL 1]", "WouldYouRather": "seconds: 6",
}
RUN_SECONDS = 25  # Long enough for the repeating tasks of the plugins


def fetch(url):
    request = urllib.request.Request(url, headers={"User-Agent": "minecraft-plugin-server-test/1.0"})
    with urllib.request.urlopen(request, timeout=60) as response:
        return response.read()


def download_paper(version, target):
    builds = json.loads(fetch(f"https://fill.papermc.io/v3/projects/paper/versions/{version}/builds"))
    build = next(build for build in builds if build["channel"] == "STABLE")
    download = build["downloads"]["server:default"]
    jar = fetch(download["url"])
    if hashlib.sha256(jar).hexdigest() != download["checksums"]["sha256"]:
        sys.exit("The Paper download is broken")
    target.write_bytes(jar)
    print(f"Paper {version} build {build['id']}")


def as_numbers(version):
    return [int(part) for part in version.split(".")]


def install_plugins(version, jars, target, only=None, part=0, parts=1):
    """Installs all plugins, but only returns the commands of every n-th plugin."""
    names, commands = [], []
    for jar in sorted(jars.glob("*.jar")):
        with zipfile.ZipFile(jar) as content:
            config = yaml.safe_load(content.read("plugin.yml"))
        if only and config["name"] not in only:
            continue
        if as_numbers(str(config["api-version"])) > as_numbers(version):
            print(f"{config['name']} needs a newer server, left out")
            continue
        shutil.copy(jar, target)
        names.append(config["name"])
        if len(names) % parts != part:
            continue
        for command, details in (config.get("commands") or {}).items():
            commands += examples_of(command, (details or {}).get("usage", ""))
    return names, commands


def examples_of(command, usage):
    """Turns a usage like "/kit or /kit <name>" into commands that a player can enter."""
    examples = [f"/{command}", f"/{command} Friend", f"/{command} Friend 5", f"/{command} wrong input 1 2 3"]
    for example in re.findall(rf"/{command}\b.*?(?=,| or /|$)", str(usage), re.MULTILINE):
        example = re.sub(r" - .*", "", example)
        example = re.sub(r"[<\[](\w+)\|[^>\]]*[>\]]", r"\1", example)
        example = re.sub(r"(\w)\|[\w|]+", r"\1", example)
        example = re.sub(r"[<\[](player|Spieler|name)[>\]]", "Friend", example, flags=re.IGNORECASE)
        examples.append(re.sub(r"<[^>]*>", "5", example).replace("[", "").replace("]", "").strip())
    return list(dict.fromkeys(examples))


def run_players(script, version, commands):
    """Lets the players do what the script says. Returns the problems."""
    players = subprocess.Popen(["node", ".github/scripts/" + script, version], text=True,
                               stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
    try:
        output = players.communicate("\n".join(commands) + "\n", timeout=1200 + len(commands))[0]
    except subprocess.TimeoutExpired:
        players.kill()
        output = players.communicate()[0]
    print(output)
    problems = [line for line in output.splitlines() if line.startswith("[ERROR]")]
    return problems if "FINISHED" in output else problems + ["[ERROR]: The players did not finish: " + output[-300:]]


def run_server(folder, version, script=None, commands=()):
    """Returns the output of the server, or stops with an error when it does not start."""
    server = subprocess.Popen(["java", "-Xmx4G", "-jar", "paper.jar", "nogui"], cwd=folder, text=True,
                              stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
    lines = []
    started = threading.Event()

    def read():
        for line in server.stdout:
            print(line, end="", flush=True)
            lines.append(line.rstrip())
            if re.search(r"Done \([\d.,]+s\)!", line):
                started.set()

    reader = threading.Thread(target=read)
    reader.start()
    end = time.time() + START_SECONDS
    while not started.wait(1) and server.poll() is None and time.time() < end:
        pass
    if started.is_set():
        if script:
            # Friend too, otherwise /maintenance would kick them
            server.stdin.write("op Tester\nop Friend\n")
            server.stdin.flush()
            lines += run_players(script, version, commands)
        time.sleep(RUN_SECONDS)
        server.stdin.write("stop\n")
        server.stdin.flush()
        try:
            server.wait(90)
        except subprocess.TimeoutExpired:
            lines.append("[ERROR]: The server did not stop")
    else:
        lines.append("[ERROR]: The server did not start")
    server.kill()
    reader.join(10)
    return lines


def find_problems(lines, names):
    problems = [line for line in lines if re.search(r"\bERROR\]", line)]
    for name in names:
        if not any(f"[{name}] Enabling {name} " in line for line in lines):
            problems.append(f"{name} was not enabled")
        # For example when a word in the usual config.yml does not exist in this version
        problems += [line for line in lines if f"WARN]: [{name}] " in line and name != "Maintenance"]
    return problems


def prepare(folder, version, jars, only=None, part=0, parts=1):
    (folder / "plugins").mkdir(parents=True)
    download_paper(version, folder / "paper.jar")
    (folder / "eula.txt").write_text("eula=true\n")
    (folder / "server.properties").write_text("online-mode=false\nlevel-type=minecraft\\:flat\nview-distance=4\n"
        # Always the same world, and no village in the way of the players
        "level-seed=1\ngenerate-structures=false\n"
        'generator-settings={"layers"\\:[{"block"\\:"minecraft\\:bedrock","height"\\:1},'
        '{"block"\\:"minecraft\\:grass_block","height"\\:4}],"biome"\\:"minecraft\\:plains"}\n')
    return install_plugins(version, jars, folder / "plugins", only, part, parts)


def main():
    version, jars = sys.argv[1], pathlib.Path(sys.argv[2])
    # The commands of all plugins take long, so several servers share them: "server-test.py 1.20.4 dist 0 3"
    part, parts = (int(sys.argv[3]), int(sys.argv[4])) if len(sys.argv) > 4 else (0, 1)
    problems = []

    folder = pathlib.Path("server-" + version)
    names, commands = prepare(folder, version, jars, part=part, parts=parts)
    for start in ("first", "second"):
        lines = run_server(folder, version, "players.js", commands) if start == "first" else run_server(folder, version)
        problems += [f"{start} start: {problem}" for problem in find_problems(lines, names)]

    if part == 0:
        # The server unpacks its own classes when it starts
        api = links.read_api(folder)
        for jar in sorted((folder / "plugins").glob("*.jar")):
            problems += [f"{jar.stem} uses {name}, but this version has no such thing"
                         for name in links.missing(api, jar)]

    for number, (script, chosen) in enumerate((("play.js", PLAYED), ("games.js", GAMES), ("items.js", ITEMS),
                                                ("matches.js", MATCHES), ("world.js", WORLD),
                                                ("survival.js", SURVIVAL), ("together.js", TOGETHER),
                                                ("nature.js", NATURE), ("events.js", EVENTS),
                                                ("puzzles.js", PUZZLES), ("boards.js", BOARDS),
                                                ("community.js", COMMUNITY), ("talk.js", TALK))):
        if number % parts != part:
            continue
        folder = pathlib.Path(f"{script}-{version}")
        played = prepare(folder, version, jars, chosen)[0]
        for name in set(played) & set(SETTINGS) if script in ("nature.js", "events.js", "talk.js") else ():
            (folder / "plugins" / name).mkdir()
            (folder / "plugins" / name / "config.yml").write_text(SETTINGS[name])
        problems += [f"{script}: {problem}" for problem in find_problems(run_server(folder, version, script), played)]

    for problem in problems[:40]:
        print(f"::error title=Paper {version}::{problem}")
    print(f"{len(names)} plugins, {len(problems)} problems")
    sys.exit(1 if problems else 0)


main()
