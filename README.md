<div align="center">

# ⛏️ Minecraft Plugins

**600 ready-to-use plugins for Paper servers**<br>
Minigames, PvP, economy, teleports, staff tools and more. Install only the ones you want.

[![Build](https://github.com/LeonTab-3/plugin-src/actions/workflows/build.yml/badge.svg?branch=main)](https://github.com/LeonTab-3/plugin-src/actions/workflows/build.yml?query=branch%3Amain)
[![Downloads](https://img.shields.io/github/downloads/LeonTab-3/plugin-src/total)](https://github.com/LeonTab-3/plugin-src/releases)
[![License](https://img.shields.io/github/license/LeonTab-3/plugin-src)](LICENSE)
![Paper](https://img.shields.io/badge/Paper-1.20.4%20%7C%201.21.1%20%7C%201.21.11-blue)
![Java](https://img.shields.io/badge/Java-17%20%7C%2021-orange)

### [⬇️ Download all plugins](https://github.com/LeonTab-3/plugin-src/releases/latest/download/all-plugins.zip)

[Installation](#installation) · [Plugins](#plugins) · [Configuration](#configuration) · [Building](#building-from-source) · [Contributing](CONTRIBUTING.md)

</div>

## Installation

1. Open the [latest release](https://github.com/LeonTab-3/plugin-src/releases/latest) and download single jars, or `all-plugins.zip` for everything. You can also [build the jars yourself](#building-from-source).
2. If you took the zip, unzip it. Copy the jars you want into the `plugins` folder of your server.
3. Restart the server.

### Requirements

| | |
|---|---|
| **Server** | [Paper](https://papermc.io/downloads/paper) 1.20.4 or newer. Tested on 1.20.4, 1.21.1 and 1.21.11. |
| **Java** | 17 or newer, and 21 for Minecraft 1.20.5 and newer |
| **Only on 1.21 or newer** | `blacklist`, `Killtoken` |

### Do not combine

- **`1.20.4gem` and `GemPlugin`** use the same commands.
- **`CustomKillMessages` and `Killmessage`** both change the same death message.

## Plugins

| Category | Plugins |
|---|---:|
| [Minigames & Events](#minigames--events) | 134 |
| [PvP & Combat](#pvp--combat) | 30 |
| [Abilities, Gems & Items](#abilities-gems--items) | 86 |
| [Economy & Rewards](#economy--rewards) | 47 |
| [World & Survival](#world--survival) | 132 |
| [Teleport & Travel](#teleport--travel) | 24 |
| [Chat & Social](#chat--social) | 63 |
| [Storage & Protection](#storage--protection) | 16 |
| [Staff & Server](#staff--server) | 68 |

### Minigames & Events

| Plugin | What it does | Commands | Release |
|---|---|---|---|
| [AnvilRain](AnvilRain) | Anvils fall from the sky. The last player who is not hit wins. | `/anvilrain` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/AnvilRain-v1.0) |
| [Assassins](Assassins) | Everybody has one secret target. Kill it and get the next one. | `/assassins` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Assassins-v1.0) |
| [Balloons](Balloons) | Colorful balloons rise into the sky. Shoot them before they are gone. | `/balloons` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Balloons-v1.0) |
| [Basketball](Basketball) | Throw balls at the basket. Hits from far away count more, and the basket moves. | `/basketball` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Basketball-v1.0) |
| [Battleship](Battleship) | Two players hide their ships and try to hit the ones of the other. | `/battleship` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Battleship-v1.0) |
| [BedRush](BedRush) | Two islands and two beds. Destroy the bed of the others, then defeat them. | `/bedrush` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/BedRush-v1.0) |
| [BinaryPuzzle](BinaryPuzzle) | Fill the grid with two colors. Never three in a row, and every line has half of each. | `/binarypuzzle` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/BinaryPuzzle-v1.0) |
| [Bingo](Bingo) | Everyone looks for the same items. Three in a row wins. | `/bingo` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Bingo-v1.0) |
| [Blackjack](Blackjack) | Play cards against the server. Come close to 21, but not over it. | `/blackjack` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Blackjack-v1.0) |
| [BlockParty](BlockParty) | Run to the right color before the rest of the floor disappears. | `/blockparty` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/BlockParty-v1.0) |
| [BlockShuffle](BlockShuffle) | Everyone has to find and stand on a certain block in time. | `/blockshuffle` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/BlockShuffle-v1.0) |
| [BlockStack](BlockStack) | Falling blocks in a menu. Turn them and fill whole rows. | `/blockstack` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/BlockStack-v1.0) |
| [BoatRace](BoatRace) | Race over a track of ice in a boat and steer around the blocks. | `/boatrace` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/BoatRace-v1.0) |
| [Breakout](Breakout) | Break all bricks with a ball and a paddle in a menu. | `/breakout` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Breakout-v1.0) |
| [BuildBattle](BuildBattle) | Everyone builds the same theme, then all players vote for the best building. | `/buildbattle` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/BuildBattle-v1.0) |
| [CakeRace](CakeRace) | Eat your cakes faster than everybody else. | `/cakerace` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/CakeRace-v1.0) |
| [CaptureTheFlag](CaptureTheFlag) | Two teams, two flags. Steal the other flag and bring it home. | `/ctf` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/CaptureTheFlag-v1.0) |
| [CardGolf](CardGolf) | A quick card game for one. Take cards that are one higher or one lower. | `/cardgolf` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/CardGolf-v1.0) |
| [ChatGames](ChatGames) | Small riddles in the chat with rewards for the fastest. | `/chatgame` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ChatGames-v1.0) |
| [Checkers](Checkers) | Two players jump over each other's pieces on a small checkers board. | `/checkers` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Checkers-v1.0) |
| [ChickenHunt](ChickenHunt) | Shoot the chickens that fly over the field. Golden ones count five times. | `/chickenhunt` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ChickenHunt-v1.0) |
| [CoinRush](CoinRush) | Coins appear everywhere. Who collects the most before the time is over? | `/coinrush` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/CoinRush-v1.0) |
| [ColorSort](ColorSort) | Pour the colors from glass to glass until every glass has only one color. | `/colorsort` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ColorSort-v1.0) |
| [ColorWar](ColorWar) | Two teams paint the floor by walking over it. Who has more of it at the end wins. | `/colorwar` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ColorWar-v1.0) |
| [ConnectFour](ConnectFour) | Two players drop pieces into a grid. Four in a row wins. | `/connectfour` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ConnectFour-v1.0) |
| [CookieClicker](CookieClicker) | Click the cookie, hire helpers and get more and more cookies. | `/cookieclicker` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/CookieClicker-v1.0) |
| [DeathSwap](DeathSwap) | Players swap places again and again. Set traps and survive. | `/deathswap` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/DeathSwap-v1.0) |
| [Dodgeball](Dodgeball) | Three lives, many snowballs. Who is hit too often is out. | `/dodgeball` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Dodgeball-v1.0) |
| [Domination](Domination) | Two teams fight for three places. Every place that you hold gives points. | `/domination` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Domination-v1.0) |
| [Domineering](Domineering) | Two players fill a board with long tiles. Who has no room for the next one loses. | `/domineering` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Domineering-v1.0) |
| [DotsAndBoxes](DotsAndBoxes) | Draw lines between dots. Who closes a box gets it and goes on. | `/dotsandboxes` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/DotsAndBoxes-v1.0) |
| [DropParty](DropParty) | It rains items for everybody. | `/dropparty` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/DropParty-v1.0) |
| [Dropper](Dropper) | Fall through a tall shaft without touching the bars. Water waits at the bottom. | `/dropper` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Dropper-v1.0) |
| [Duel](Duel) | Fair fights between two players without losing any items. | `/duel` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Duel-v1.0) |
| [EggHunt](EggHunt) | Hides eggs all around. Who finds the most of them wins. | `/egghunt` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/EggHunt-v1.0) |
| [ElytraRace](ElytraRace) | Fly through rings with your elytra and beat the best times. | `/elytrarace` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ElytraRace-v1.0) |
| [EndlessParkour](EndlessParkour) | Jump from block to block high in the air. The next one appears when you land. | `/endlessparkour` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/EndlessParkour-v1.0) |
| [FishingContest](FishingContest) | Whoever catches the heaviest fish wins. | `/fishing` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/FishingContest-v1.0) |
| [FlappyBat](FlappyBat) | Flap through the gaps in the cave walls. One click is one flap. | `/flappybat` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/FlappyBat-v1.0) |
| [FloodIt](FloodIt) | Fill the whole field with one color in as few moves as possible. | `/floodit` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/FloodIt-v1.0) |
| [FreezeTag](FreezeTag) | The catchers freeze everybody they touch, and free players thaw their friends. | `/freezetag` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/FreezeTag-v1.0) |
| [Frogger](Frogger) | Bring the frog over the busy road. Every crossing makes the cars faster. | `/frogger` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Frogger-v1.0) |
| [Game2048](Game2048) | Push equal numbers together until you reach 2048. | `/2048` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Game2048-v1.0) |
| [GameOfLife](GameOfLife) | Conway's famous Game of Life in a menu. Draw some cells and see what they do. | `/gameoflife` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/GameOfLife-v1.0) |
| [GoldDigger](GoldDigger) | Dig for gold with a stake of diamonds. Every gold makes the prize bigger, a creeper takes all. | `/golddigger` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/GoldDigger-v1.0) |
| [Gomoku](Gomoku) | Two players, one big board. Five in a row wins. | `/gomoku` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Gomoku-v1.0) |
| [GuessTheBuild](GuessTheBuild) | One player builds a word, all others guess it in the chat. Then it is the next one's turn. | `/guessthebuild` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/GuessTheBuild-v1.0) |
| [GunGame](GunGame) | Every kill gives you the next weapon. Who gets a kill with the last one wins. | `/gungame` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/GunGame-v1.0) |
| [Hangman](Hangman) | Guess a word letter by letter in the chat before the man hangs. | `/hangman` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Hangman-v1.0) |
| [HideAndSeek](HideAndSeek) | Hide before the seeker finds you. | `/hideandseek` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/HideAndSeek-v1.0) |
| [HigherLower](HigherLower) | Is the next number higher or lower? See how often you are right. | `/higherlower` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/HigherLower-v1.0) |
| [HotPotato](HotPotato) | Pass on the hot potato before it explodes. | `/hotpotato` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/HotPotato-v1.0) |
| [IceSlide](IceSlide) | Slide over the ice until a rock stops you. How do you get to the goal? | `/iceslide` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/IceSlide-v1.0) |
| [Infection](Infection) | One zombie infects all the others. | `/infection` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Infection-v1.0) |
| [Isolation](Isolation) | Every field that a player leaves breaks. Who cannot move any more loses. | `/isolation` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Isolation-v1.0) |
| [Juggernaut](Juggernaut) | One player is very strong. Who beats the juggernaut becomes the next one. | `/juggernaut` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Juggernaut-v1.0) |
| [KingOfTheHill](KingOfTheHill) | Hold the hill long enough to win. | `/koth` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/KingOfTheHill-v1.0) |
| [KnightsTour](KnightsTour) | Jump with a knight over the whole board without visiting a field twice. | `/knightstour` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/KnightsTour-v1.0) |
| [LaserTag](LaserTag) | Shoot others with a laser. Nobody gets hurt, but every hit is a point. | `/lasertag` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/LaserTag-v1.0) |
| [LavaRising](LavaRising) | The lava rises. Build yourself up, because the last one alive wins. | `/lavarising` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/LavaRising-v1.0) |
| [LightCycles](LightCycles) | Everybody leaves a wall of light behind. Do not run into a wall, and never stand still. | `/lightcycles` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/LightCycles-v1.0) |
| [LightsOut](LightsOut) | A puzzle: every click switches five lamps. Turn all of them off. | `/lightsout` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/LightsOut-v1.0) |
| [Ludo](Ludo) | Roll the die and bring your three tokens around the board. Hit the others on your way. | `/ludo` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Ludo-v1.0) |
| [Mahjong](Mahjong) | Take away equal tiles in pairs until the table is empty. | `/mahjong` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Mahjong-v1.0) |
| [Mancala](Mancala) | The old game with seeds in small holes. Collect more of them than the other player. | `/mancala` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Mancala-v1.0) |
| [ManHunt](ManHunt) | One player tries to beat the game while everyone else hunts them. | `/manhunt` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ManHunt-v1.0) |
| [Mastermind](Mastermind) | Crack the secret code of four colors in ten tries. | `/mastermind` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Mastermind-v1.0) |
| [MatchThree](MatchThree) | Swap two gems so that three of the same kind stand in a row. You have 20 moves. | `/matchthree` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/MatchThree-v1.0) |
| [MazeMunch](MazeMunch) | Eat all dots in the maze and do not let the ghosts catch you. | `/mazemunch` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/MazeMunch-v1.0) |
| [MazeRun](MazeRun) | A new maze every round. Who finds the gold in the middle first? | `/mazerun` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/MazeRun-v1.0) |
| [MemoryGame](MemoryGame) | Find all pairs. The menu only shows two items at a time. | `/memory` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/MemoryGame-v1.0) |
| [MicroGames](MicroGames) | Small tasks, one after another: jump, sneak, look up. Do them quickly. | `/microgames` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/MicroGames-v1.0) |
| [MineRace](MineRace) | Everybody gets the same big cube of stone. Who digs out the most valuable ores? | `/minerace` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/MineRace-v1.0) |
| [Minesweeper](Minesweeper) | The classic game in a menu. Find all fields without a mine. | `/minesweeper` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Minesweeper-v1.0) |
| [MiniChess](MiniChess) | Quick chess on a board with 36 fields. Catch the king to win. | `/minichess` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/MiniChess-v1.0) |
| [MiniGolf](MiniGolf) | Hit the ball into the hole with as few strokes as possible, on a new course every time. | `/minigolf` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/MiniGolf-v1.0) |
| [MobArena](MobArena) | Fight together against waves of monsters. | `/mobarena` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/MobArena-v1.0) |
| [MurderMystery](MurderMystery) | One player is the murderer, one has a bow, and all others have to survive. | `/murder` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/MurderMystery-v1.0) |
| [MusicalChairs](MusicalChairs) | When the music stops, everybody needs a chair. But there is always one too few. | `/musicalchairs` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/MusicalChairs-v1.0) |
| [MusicBox](MusicBox) | Plays little songs with note block sounds, and you can write your own ones. | `/music` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/MusicBox-v1.0) |
| [Nim](Nim) | Two players take sticks away. Who has to take the last one loses. | `/nim` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Nim-v1.0) |
| [Nonogram](Nonogram) | The numbers tell how many fields in a row are filled. Find the hidden picture. | `/nonogram` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Nonogram-v1.0) |
| [NumberGuess](NumberGuess) | Everybody guesses a number in the chat. The server says higher or lower. | `/guessnumber` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/NumberGuess-v1.0) |
| [OneArrow](OneArrow) | Everybody has a bow and one deadly arrow. Every kill gives you a new one. | `/onearrow` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/OneArrow-v1.0) |
| [Parkour](Parkour) | Build parkours with checkpoints and best times. | `/parkour` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Parkour-v1.0) |
| [PegSolitaire](PegSolitaire) | Jump over pegs to remove them until only one is left. | `/pegsolitaire` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/PegSolitaire-v1.0) |
| [Piano](Piano) | A small piano in a menu. Everybody near you can hear what you play. | `/piano` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Piano-v1.0) |
| [PigDice](PigDice) | Roll as often as you dare, but a one takes everything. Who has 50 points first? | `/pigdice` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/PigDice-v1.0) |
| [PigRace](PigRace) | Ride a pig with a carrot on a stick to the finish line. | `/pigrace` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/PigRace-v1.0) |
| [PillarsOfFortune](PillarsOfFortune) | Everybody stands on a tall pillar and gets a random item every few seconds. | `/pillars` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/PillarsOfFortune-v1.0) |
| [Pinata](Pinata) | A colorful pinata that everybody can hit until presents fall out. | `/pinata` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Pinata-v1.0) |
| [Pong](Pong) | The classic for two players in a menu. Do not let the ball pass your paddle. | `/pong` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Pong-v1.0) |
| [PotionWars](PotionWars) | Everybody gets random potions to throw. Heal yourself and hurt the others. | `/potionwars` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/PotionWars-v1.0) |
| [Quake](Quake) | Everybody has a railgun that kills with one shot. Who has the most kills? | `/quake` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Quake-v1.0) |
| [QuizShow](QuizShow) | Stand on the field with the right answer before the wrong fields disappear. | `/quizshow` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/QuizShow-v1.0) |
| [RandomDrops](RandomDrops) | A challenge where every block drops something else. | `/randomdrops` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/RandomDrops-v1.0) |
| [RandomWeapons](RandomWeapons) | A free fight in which everybody gets a new random weapon every few seconds. | `/randomweapons` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/RandomWeapons-v1.0) |
| [ReactionTest](ReactionTest) | Click as soon as the field turns green. Your time is measured. | `/reaction` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ReactionTest-v1.0) |
| [RedLight](RedLight) | Run on green, stand still on red. Who moves goes back to the start. | `/redlight` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/RedLight-v1.0) |
| [Reversi](Reversi) | Two players turn the pieces of each other around. The most pieces win. | `/reversi` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Reversi-v1.0) |
| [RockPaperScissors](RockPaperScissors) | Play rock, paper, scissors against other players. | `/rps` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/RockPaperScissors-v1.0) |
| [Roulette](Roulette) | Put diamonds on red, black, even, odd or one number and let the ball roll. | `/roulette` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Roulette-v1.0) |
| [SameGame](SameGame) | Remove groups of the same color. Big groups give many more points. | `/samegame` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SameGame-v1.0) |
| [ServerGoals](ServerGoals) | Goals that the whole server reaches together, with a reward for everybody who helped. | `/goal` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ServerGoals-v1.0) |
| [SheepWars](SheepWars) | Shoot flying sheep at the island of the others until they have no ground left. | `/sheepwars` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SheepWars-v1.0) |
| [SimonSays](SimonSays) | Watch the colors light up and repeat them. The row gets longer and longer. | `/simonsays` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SimonSays-v1.0) |
| [SkyWars](SkyWars) | Everybody begins on an own island in the sky. Loot the chests and be the last one. | `/skywars` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SkyWars-v1.0) |
| [SlidePuzzle](SlidePuzzle) | Slide the numbers from 1 to 15 back into the right order. | `/slidepuzzle` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SlidePuzzle-v1.0) |
| [SlimeSoccer](SlimeSoccer) | Two teams, one slime. Kick it into the goal of the others. | `/soccer` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SlimeSoccer-v1.0) |
| [Snake](Snake) | The snake in a menu eats apples and gets longer. Do not bite yourself. | `/snake` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Snake-v1.0) |
| [SnakesAndLadders](SnakesAndLadders) | Race to the last field. Ladders help you, and snakes bring you back. | `/snakesandladders` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SnakesAndLadders-v1.0) |
| [SnowFight](SnowFight) | A snowball fight for the whole server. Every hit is a point. | `/snowfight` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SnowFight-v1.0) |
| [Sokoban](Sokoban) | Push all boxes onto the marked fields. Every puzzle is new and can be solved. | `/sokoban` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Sokoban-v1.0) |
| [SpaceInvaders](SpaceInvaders) | Shoot the aliens before they reach the ground. Every wave is faster. | `/spaceinvaders` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SpaceInvaders-v1.0) |
| [SpeedBuilders](SpeedBuilders) | Remember a pattern and build it again as exactly as you can. | `/speedbuilders` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SpeedBuilders-v1.0) |
| [Spleef](Spleef) | Dig the snow away under the other players. | `/spleef` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Spleef-v1.0) |
| [Splegg](Splegg) | Shoot eggs at the floor under the others until they fall down. | `/splegg` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Splegg-v1.0) |
| [Sudoku](Sudoku) | Small sudokus in a menu, always with exactly one solution. | `/sudoku` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Sudoku-v1.0) |
| [Sumo](Sumo) | Push the others off a round arena that gets smaller and smaller. | `/sumo` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Sumo-v1.0) |
| [TargetPractice](TargetPractice) | Shoot ten arrows at a target block. How many points can you get? | `/targets` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/TargetPractice-v1.0) |
| [TheBridge](TheBridge) | Two islands, one bridge. Jump into the hole of the others to score. | `/thebridge` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/TheBridge-v1.0) |
| [ThreeMorris](ThreeMorris) | Like tic-tac-toe, but with three stones that you can move. It never ends in a draw. | `/threemorris` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ThreeMorris-v1.0) |
| [TicTacToe](TicTacToe) | Play tic-tac-toe against another player in a menu. | `/tictactoe` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/TicTacToe-v1.0) |
| [TntRun](TntRun) | The floor falls away behind you. The last one on it wins. | `/tntrun` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/TntRun-v1.0) |
| [TowerOfHanoi](TowerOfHanoi) | Move the whole tower to the right. A big disc never lies on a small one. | `/towerofhanoi` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/TowerOfHanoi-v1.0) |
| [TowerRace](TowerRace) | Build a tower as fast as you can. Who reaches the height first wins. | `/towerrace` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/TowerRace-v1.0) |
| [TreasureHunt](TreasureHunt) | A buried treasure that players find with hot and cold hints. | `/treasure` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/TreasureHunt-v1.0) |
| [TugOfWar](TugOfWar) | Two teams pull a rope. Sneak as fast as you can to pull harder. | `/tugofwar` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/TugOfWar-v1.0) |
| [untitled2](untitled2) | A dungeon event with a countdown. 🚧 Work in progress, the dungeon itself is still missing. | `/dungeon` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/untitled2-v1.0.0) |
| [VideoPoker](VideoPoker) | Five cards, one exchange. A good hand pays up to 250 diamonds. | `/videopoker` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/VideoPoker-v1.0) |
| [WhackAMole](WhackAMole) | Hit the moles in the menu as fast as you can. You have 30 seconds. | `/whackamole` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/WhackAMole-v1.0) |
| [WoolGather](WoolGather) | Shear as many sheep as you can. Rare colors count more. | `/woolgather` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/WoolGather-v1.0) |
| [WordGuess](WordGuess) | Guess the word with five letters in six tries. Colors show how close you are. | `/wordguess` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/WordGuess-v1.0) |
| [Yahtzee](Yahtzee) | Five dice, three throws and thirteen rows. How many points can you get? | `/yahtzee` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Yahtzee-v1.0) |

### PvP & Combat

| Plugin | What it does | Commands | Release |
|---|---|---|---|
| [ArmorSets](ArmorSets) | A full set of one kind of armor gives a small bonus while you wear it. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ArmorSets-v1.0) |
| [Bleeding](Bleeding) | Hits with an axe can cause a wound that hurts for some seconds. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Bleeding-v1.0) |
| [Bounty](Bounty) | Put a price in diamonds on another player's head. | `/bounty` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Bounty-v1.0) |
| [CombatLog](CombatLog) | Punishes players who log out during a fight. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/CombatLog-v1.0) |
| [Combo](Combo) | Counts your hits in a row. Every further hit is a bit stronger. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Combo-v1.0) |
| [CustomKillMessages](CustomKillMessages) | Death messages that name the killer and the weapon. Hides vanished killers. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/CustomKillMessages-v1.0) |
| [DamageNumbers](DamageNumbers) | Every hit shows its damage as a number that flies up. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/DamageNumbers-v1.0) |
| [ElementArrows](ElementArrows) | Four new arrows: ice, fire storm, healing and rope. | `/elementarrow` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ElementArrows-v1.0) |
| [HeadShots](HeadShots) | Arrows that hit the head do more damage. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/HeadShots-v1.0) |
| [HealthBar](HealthBar) | Shows how much health is left when you hit somebody. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/HealthBar-v1.0) |
| [HitSounds](HitSounds) | Pick a sound that you hear whenever you hit another player. | `/hitsound` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/HitSounds-v1.0) |
| [InvisArrow](InvisArrow) | Makes arrows invisible for all players. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/InvisArrow-v1.0) |
| [KillAssist](KillAssist) | Players who helped with a kill get a reward too. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/KillAssist-v1.0) |
| [KillEffects](KillEffects) | Pick an effect that shows up where you defeat somebody. | `/killeffect` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/KillEffects-v1.0) |
| [Killmessage](Killmessage) | Colored kill messages with the weapon. Hides vanished killers. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Killmessage-v1.0) |
| [KillStreak](KillStreak) | Announces and rewards kill streaks. | `/killstreak` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/KillStreak-v1.0) |
| [Killtoken](Killtoken) | Gives players a Kill Token for killing another player. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Killtoken-v${version}) |
| [LastStand](LastStand) | The less health you have left, the harder you hit. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/LastStand-v1.0) |
| [LifeSteal](LifeSteal) | Kill players to steal their hearts. | `/withdraw` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/LifeSteal-v1.0) |
| [NewbieProtection](NewbieProtection) | New players cannot be attacked by other players at first. | `/protection` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/NewbieProtection-v1.0) |
| [OldCombat](OldCombat) | Fights like in version 1.8: no waiting between two hits and no sweeping. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/OldCombat-v1.0) |
| [Parry](Parry) | Sneak in the right moment, and the hit goes back to the attacker. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Parry-v1.0) |
| [PlayerHeads](PlayerHeads) | Killed players can drop their head as a trophy. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/PlayerHeads-v1.0) |
| [PvpRating](PvpRating) | Every player has a rating like in chess. Beating strong players counts more. | `/rating` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/PvpRating-v1.0) |
| [PvpToggle](PvpToggle) | Every player decides whether to take part in fights. | `/pvp` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/PvpToggle-v1.0) |
| [QuickSoup](QuickSoup) | Right-click a mushroom stew to heal at once, like in the old soup fights. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/QuickSoup-v1.0) |
| [RespawnShield](RespawnShield) | After a death nobody can hurt you for some seconds, so there is no spawn killing. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/RespawnShield-v1.0) |
| [Revenge](Revenge) | You are stronger against the player who killed you the last time. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Revenge-v1.0) |
| [ShieldBash](ShieldBash) | Hit somebody with your shield to push them away. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ShieldBash-v1.0) |
| [WeaponMastery](WeaponMastery) | Every kind of weapon has its own level. The more you use it, the better you get. | `/mastery` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/WeaponMastery-v1.0) |

### Abilities, Gems & Items

| Plugin | What it does | Commands | Release |
|---|---|---|---|
| [1.20.4gem](1.20.4gem) | Pick one of five gems. Each has special abilities, used with `/usegem`. | `/gems` `/gem` `/usegem` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/1.20.4gem-v1.0) |
| [Bandage](Bandage) | Heals you slowly, but only when nobody hits you. | `/bandage` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Bandage-v1.0) |
| [battlepass](battlepass) | Kill 2000 spiders to unlock flying while you carry string. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/battlepass-v1.0) |
| [BearTrap](BearTrap) | A trap for the floor that holds whoever steps into it. | `/beartrap` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/BearTrap-v1.0) |
| [BlackHole](BlackHole) | A bomb that pulls everything around it together before it collapses. | `/blackhole` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/BlackHole-v1.0) |
| [Blowpipe](Blowpipe) | Shoots quiet darts that make mobs and players slow and sleepy. | `/blowpipe` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Blowpipe-v1.0) |
| [Boomerang](Boomerang) | A craftable boomerang that hits everything on its way and comes back. | `/boomerang` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Boomerang-v1.0) |
| [BridgeEgg](BridgeEgg) | Throw an egg that builds a bridge behind it for some seconds. | `/bridgeegg` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/BridgeEgg-v1.0) |
| [BuildersWand](BuildersWand) | Extends a wall or a floor by a whole row with one click. | `/builderswand` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/BuildersWand-v1.0) |
| [ChainLightning](ChainLightning) | A sword whose hits jump over to more enemies nearby, weaker every time. | `/chainlightning` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ChainLightning-v1.0) |
| [CustomEnchants](CustomEnchants) | Four new enchantments for tools and swords. | `/cenchant` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/CustomEnchants-v1.0) |
| [DeathCompass](DeathCompass) | Players come back with a compass that shows where they died. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/DeathCompass-v1.0) |
| [Decoy](Decoy) | Place a copy of yourself that distracts monsters. | `/decoy` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Decoy-v1.0) |
| [Disenchanter](Disenchanter) | Moves the enchantments of an item onto a book. | `/disenchant` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Disenchanter-v1.0) |
| [DivingHelmet](DivingHelmet) | Breathe and work faster under water. | `/divinghelmet` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/DivingHelmet-v1.0) |
| [DoubleJump](DoubleJump) | Jump a second time in the air. | `/doublejump` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/DoubleJump-v1.0) |
| [EnderBag](EnderBag) | Opens your ender chest wherever you are. | `/enderbag` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/EnderBag-v1.0) |
| [EndlessBucket](EndlessBucket) | A water bucket that never gets empty. | `/endlessbucket` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/EndlessBucket-v1.0) |
| [EnergyDrink](EnergyDrink) | Makes you fast and strong for a while, but tired after that. | `/energydrink` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/EnergyDrink-v1.0) |
| [ExplosiveBow](ExplosiveBow) | A bow whose arrows explode. Blocks stay whole if you want. | `/explosivebow` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ExplosiveBow-v1.0) |
| [FireworkWand](FireworkWand) | Every click shoots a firework with random colors and shapes. It never runs out. | `/fireworkwand` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/FireworkWand-v1.0) |
| [FishingNet](FishingNet) | A net to throw. Mobs and players inside are stuck for some seconds. | `/fishingnet` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/FishingNet-v1.0) |
| [Flamethrower](Flamethrower) | A stream of fire for short distances. It burns coal. | `/flamethrower` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Flamethrower-v1.0) |
| [Flare](Flare) | A red signal in the sky that shows everybody where you need help. | `/flare` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Flare-v1.0) |
| [FlashBang](FlashBang) | Throw it, and everybody who looks at it sees nothing for a while. | `/flashbang` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/FlashBang-v1.0) |
| [FrostSword](FrostSword) | A sword that slows enemies down until they freeze completely. | `/frostsword` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/FrostSword-v1.0) |
| [GemPlugin](GemPlugin) | The smaller gem plugin: pick one of five gems with `/gem`. | `/gems` `/gem` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/GemPlugin-v1.0) |
| [GravityGun](GravityGun) | Picks up animals and monsters from far away and throws them. | `/gravitygun` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/GravityGun-v1.0) |
| [Hammer](Hammer) | A craftable hammer that mines 3x3 blocks at once. | `/hammer` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Hammer-v1.0) |
| [HealingTotem](HealingTotem) | A totem for the ground that heals you and your friends around it for a while. | `/healingtotem` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/HealingTotem-v1.0) |
| [HomeStone](HomeStone) | A stone that takes you to your bed. It needs some time to work. | `/homestone` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/HomeStone-v1.0) |
| [HomingArrows](HomingArrows) | A bow whose arrows turn towards the closest monster while they fly. | `/homingbow` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/HomingArrows-v1.0) |
| [Hook](Hook) | Turns the fishing rod into a grappling hook. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Hook-v1.0) |
| [IceSkates](IceSkates) | Boots that are very fast on ice and slow on the ground. | `/iceskates` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/IceSkates-v1.0) |
| [InvisibilityCloak](InvisibilityCloak) | A cloak that hides you completely, with all your armor, as long as you sneak. | `/cloak` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/InvisibilityCloak-v1.0) |
| [ItemNames](ItemNames) | Give your items a colored name and a description. | `/rename` `/lore` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ItemNames-v1.0) |
| [Jetpack](Jetpack) | A chestplate that lets you fly upwards. It burns coal. | `/jetpack` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Jetpack-v1.0) |
| [LandMine](LandMine) | A pressure plate that explodes. Only the one who placed it is safe. | `/landmine` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/LandMine-v1.0) |
| [LightOrb](LightOrb) | Throw it into dark caves, and invisible light stays there for some minutes. | `/lightorb` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/LightOrb-v1.0) |
| [LuckyBlock](LuckyBlock) | Blocks that contain luck or trouble. | `/luckyblock` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/LuckyBlock-v1.0) |
| [LunchBox](LunchBox) | Fill it with food, and it feeds you on its own when you are hungry. | `/lunchbox` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/LunchBox-v1.0) |
| [MagicCarpet](MagicCarpet) | A carpet of blocks that flies under your feet. | `/magiccarpet` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/MagicCarpet-v1.0) |
| [Magnet](Magnet) | A craftable magnet that pulls dropped items towards you. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Magnet-v1.0) |
| [MinersHelmet](MinersHelmet) | A helmet with a lamp. The light goes with you through every cave. | `/minershelmet` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/MinersHelmet-v1.0) |
| [MobCatcher](MobCatcher) | Catch mobs in a ball and let them out somewhere else. | `/mobcatcher` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/MobCatcher-v1.0) |
| [MobRadar](MobRadar) | Hold it to see how many monsters are around you and where the closest is. | `/mobradar` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/MobRadar-v1.0) |
| [NightGoggles](NightGoggles) | A helmet with which you see in the dark. | `/nightgoggles` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/NightGoggles-v1.0) |
| [PaintBrush](PaintBrush) | Changes the color of wool, concrete, glass and more with a click. | `/paintbrush` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/PaintBrush-v1.0) |
| [Pets](Pets) | A little animal that follows you everywhere. | `/pet` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Pets-v1.0) |
| [PhoenixFeather](PhoenixFeather) | A feather that saves you from death once and burns everybody around. | `/phoenixfeather` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/PhoenixFeather-v1.0) |
| [PlayerTracker](PlayerTracker) | A compass that points to the closest other player. | `/playertracker` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/PlayerTracker-v1.0) |
| [PocketTotem](PocketTotem) | A totem of undying also saves you from inside your inventory. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/PocketTotem-v1.0) |
| [PoisonDagger](PoisonDagger) | A small dagger that poisons, best from behind. | `/poisondagger` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/PoisonDagger-v1.0) |
| [PortableHole](PortableHole) | Opens a tunnel through a wall for a few seconds. Then the wall is back. | `/portablehole` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/PortableHole-v1.0) |
| [PortableWorkbench](PortableWorkbench) | Craft everywhere: a workbench that you carry with you. | `/portableworkbench` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/PortableWorkbench-v1.0) |
| [PowerGloves](PowerGloves) | Climb up walls like a spider. | `/powergloves` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/PowerGloves-v1.0) |
| [RemoteTnt](RemoteTnt) | Mark TNT blocks with a detonator and let all of them explode with one click. | `/detonator` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/RemoteTnt-v1.0) |
| [RepairScroll](RepairScroll) | A scroll that repairs the item in your other hand completely. | `/repairscroll` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/RepairScroll-v1.0) |
| [RocketLauncher](RocketLauncher) | Shoots firework rockets that hurt whoever is near. | `/rocketlauncher` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/RocketLauncher-v1.0) |
| [Ruler](Ruler) | Measure how far it is from one block to another. | `/ruler` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Ruler-v1.0) |
| [SeedBag](SeedBag) | Plants a whole field at once. It uses the seeds from your inventory. | `/seedbag` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SeedBag-v1.0) |
| [Sickle](Sickle) | Harvests ripe crops in a big square and plants them again. | `/sickle` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Sickle-v1.0) |
| [Skills](Skills) | Mining, fighting and farming get better with practice. | `/skills` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Skills-v1.0) |
| [SlimeBoots](SlimeBoots) | Boots without fall damage. You bounce up again instead. | `/slimeboots` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SlimeBoots-v1.0) |
| [SmartSpyglass](SmartSpyglass) | Look at something through a spyglass to see its name, health and distance. | `/smartspyglass` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SmartSpyglass-v1.0) |
| [SmokeBomb](SmokeBomb) | Throw it to vanish in a cloud and make enemies blind. | `/smokebomb` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SmokeBomb-v1.0) |
| [SonarPulse](SonarPulse) | A device that shows all mobs around you through the walls for some seconds. | `/sonar` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SonarPulse-v1.0) |
| [Soulbound](Soulbound) | Bind tools and armor to you, so that you keep them when you die. | `/bind` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Soulbound-v1.0) |
| [SplashMilk](SplashMilk) | A bottle of milk to throw. It takes away all effects of everybody it hits. | `/splashmilk` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SplashMilk-v1.0) |
| [StickyBomb](StickyBomb) | A bomb that sticks to walls and mobs and explodes after three seconds. | `/stickybomb` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/StickyBomb-v1.0) |
| [StormHammer](StormHammer) | A hammer that calls lightning where you look. | `/stormhammer` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/StormHammer-v1.0) |
| [SummonStaff](SummonStaff) | A staff that calls three ghost wolves. They fight for you and disappear after a while. | `/summonstaff` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SummonStaff-v1.0) |
| [SuperEnchants](SuperEnchants) | Combine two books of the same level above the usual limit in an anvil. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SuperEnchants-v1.0) |
| [SwapStick](SwapStick) | A stick that swaps your place with the one you hit. | `/swapstick` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SwapStick-v1.0) |
| [TeleportBow](TeleportBow) | A bow whose arrows take you with them. | `/teleportbow` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/TeleportBow-v1.0) |
| [ThrowingKnife](ThrowingKnife) | Light knives that you throw and pick up again. | `/throwingknife` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ThrowingKnife-v1.0) |
| [ThrowTnt](ThrowTnt) | Right-click into the air with TNT to throw it. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ThrowTnt-v1.0) |
| [TimeStone](TimeStone) | Brings you back to where you were five seconds ago, with the same health. | `/timestone` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/TimeStone-v1.0) |
| [Trails](Trails) | Particles that follow you while you walk. | `/trail` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Trails-v1.0) |
| [Turret](Turret) | A block that shoots at monsters on its own. Fill it with arrows. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Turret-v1.0) |
| [Umbrella](Umbrella) | Hold it to float down slowly. It also keeps you dry and safe from lightning. | `/umbrella` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Umbrella-v1.0) |
| [VampireSword](VampireSword) | A sword that gives you back some of the health that you take. | `/vampiresword` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/VampireSword-v1.0) |
| [Wands](Wands) | Three magic wands to craft: blink, frost and healing. | `/wands` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Wands-v1.0) |
| [WaterGun](WaterGun) | Puts out fires, pushes mobs away and hurts endermen and blazes. | `/watergun` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/WaterGun-v1.0) |
| [WeatherBottles](WeatherBottles) | Bottles that change the weather when you throw them away. | `/weatherbottle` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/WeatherBottles-v1.0) |
| [Wrench](Wrench) | Turns blocks around with a click, without breaking them. | `/wrench` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Wrench-v1.0) |

### Economy & Rewards

| Plugin | What it does | Commands | Release |
|---|---|---|---|
| [Achievements](Achievements) | Own goals next to the ones of the game, with levels, titles in a menu and diamonds. | `/achievements` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Achievements-v1.0) |
| [AdvancementRewards](AdvancementRewards) | Advancements give experience and diamonds, hard ones more than easy ones. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/AdvancementRewards-v1.0) |
| [AdventCalendar](AdventCalendar) | Open a door every day in December and find a present behind it. | `/advent` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/AdventCalendar-v1.0) |
| [AuctionHouse](AuctionHouse) | Sell items to all players in one big menu. | `/ah` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/AuctionHouse-v1.0) |
| [Bank](Bank) | Keep your diamonds safe in a bank and get interest every day. | `/bank` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Bank-v1.0) |
| [BonusBlock](BonusBlock) | Every hour another block is worth a bonus. Dig it and find diamonds. | `/bonusblock` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/BonusBlock-v1.0) |
| [BuyOrders](BuyOrders) | Tell everybody what you need and pay for it. Others deliver when they have time. | `/order` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/BuyOrders-v1.0) |
| [Cheques](Cheques) | Write diamonds on a piece of paper. Whoever holds it can cash it in. | `/cheque` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Cheques-v1.0) |
| [ChestShop](ChestShop) | Players sell items from a chest with a sign. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ChestShop-v1.0) |
| [CoinFlip](CoinFlip) | Bet items against another player. A coin decides who gets everything. | `/coinflip` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/CoinFlip-v1.0) |
| [Collections](Collections) | Collect as much as possible of every item. Every step gives diamonds. | `/collections` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Collections-v1.0) |
| [Coupons](Coupons) | Codes for your videos and events. Every player can use a code once. | `/redeem` `/coupon` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Coupons-v1.0) |
| [Crates](Crates) | Crates that players open with keys to win random prizes. | `/crate` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Crates-v1.0) |
| [DailyDeals](DailyDeals) | A small shop with new offers every day. | `/deals` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/DailyDeals-v1.0) |
| [DailyQuests](DailyQuests) | Three small quests every day. | `/quests` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/DailyQuests-v1.0) |
| [DailyReward](DailyReward) | A reward for every day a player comes back. | `/daily` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/DailyReward-v1.0) |
| [FishBook](FishBook) | An album for fish. Catch different sizes and kinds and beat the records of others. | `/fishbook` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/FishBook-v1.0) |
| [FlyTime](FlyTime) | Players buy minutes in which they can fly. | `/fly` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/FlyTime-v1.0) |
| [Giveaway](Giveaway) | Give away an item. One random player wins it. | `/giveaway` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Giveaway-v1.0) |
| [HorseBets](HorseBets) | Five horses, one race. Bet your diamonds on the horse that you like most. | `/horsebet` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/HorseBets-v1.0) |
| [JobBoard](JobBoard) | Players offer small jobs with a prize, and others do them. | `/jobboard` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/JobBoard-v1.0) |
| [Jobs](Jobs) | Work as a miner, lumberjack, farmer or hunter and get paid. | `/job` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Jobs-v1.0) |
| [KeepLevels](KeepLevels) | Pay a few diamonds so that you keep your experience when you die. | `/insurance` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/KeepLevels-v1.0) |
| [Kits](Kits) | Sets of items that players can get again and again. | `/kit` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Kits-v1.0) |
| [LevelRewards](LevelRewards) | Reaching a new experience level for the first time gives a reward. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/LevelRewards-v1.0) |
| [Loans](Loans) | Borrow diamonds from the server and pay them back with interest before the time is over. | `/loan` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Loans-v1.0) |
| [LoginStreak](LoginStreak) | The more days in a row you come back, the better the reward. | `/streak` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/LoginStreak-v1.0) |
| [Lottery](Lottery) | Buy tickets with diamonds and win the whole pot. | `/lottery` `/lotterydraw` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Lottery-v1.0) |
| [LuckyWheel](LuckyWheel) | Every player can turn a wheel once a day and always wins something. | `/wheel` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/LuckyWheel-v1.0) |
| [PiggyBank](PiggyBank) | A pig for your diamonds. You put them in one by one, but only a hammer gets them out. | `/piggybank` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/PiggyBank-v1.0) |
| [PlaytimeRewards](PlaytimeRewards) | The longer you play on a day, the better the presents get. | `/rewards` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/PlaytimeRewards-v1.0) |
| [Prestige](Prestige) | Give all your levels away for a star next to your name and a bigger life. | `/prestige` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Prestige-v1.0) |
| [Recycler](Recycler) | Turn old tools and armor back into materials. | `/recycle` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Recycler-v1.0) |
| [Referral](Referral) | New players say who invited them, and both get a present. | `/referral` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Referral-v1.0) |
| [Salary](Salary) | Active players get paid every hour. Different groups can earn different amounts. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Salary-v1.0) |
| [ScratchCards](ScratchCards) | Buy a scratch card and find three equal pictures. | `/scratchcard` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ScratchCards-v1.0) |
| [SellHand](SellHand) | Sell your loot to the server for diamonds. The team sets all prices. | `/sell` `/worth` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SellHand-v1.0) |
| [ShopKeepers](ShopKeepers) | Villagers that sell what you want, for diamonds. They never move and never die. | `/shopkeeper` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ShopKeepers-v1.0) |
| [SlotMachine](SlotMachine) | A slot machine in a menu. Three equal pictures win diamonds. | `/slotmachine` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SlotMachine-v1.0) |
| [StarterKit](StarterKit) | New players get a set of items that the team chooses in the game. | `/starterkit` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/StarterKit-v1.0) |
| [StockMarket](StockMarket) | Buy and sell shares. The prices change all the time. | `/stocks` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/StockMarket-v1.0) |
| [TimeCapsule](TimeCapsule) | Bury items for some days. Nobody can open the capsule earlier, not even you. | `/capsule` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/TimeCapsule-v1.0) |
| [TipJar](TipJar) | Put a flower pot down as your tip jar. Others click it to give you diamonds. | `/tipjar` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/TipJar-v1.0) |
| [Trade](Trade) | Two players swap items safely in one window. | `/trade` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Trade-v1.0) |
| [WantedMob](WantedMob) | Every day another monster is wanted. Killing it pays diamonds. | `/wanted` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/WantedMob-v1.0) |
| [XpBank](XpBank) | Keeps experience safe from death. | `/xpbank` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/XpBank-v1.0) |
| [XpBottles](XpBottles) | Fill your experience into bottles and get all of it back. | `/bottlexp` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/XpBottles-v1.0) |

### World & Survival

| Plugin | What it does | Commands | Release |
|---|---|---|---|
| [AcidRain](AcidRain) | Rain hurts everybody who has no roof and no helmet. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/AcidRain-v1.0) |
| [AnimalFeeder](AnimalFeeder) | A barrel named "Feeder" feeds the animals around it, so they have babies on their own. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/AnimalFeeder-v1.0) |
| [AnimalNames](AnimalNames) | Every baby animal gets a name. The parents and the birthday are remembered. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/AnimalNames-v1.0) |
| [AnvilRepair](AnvilRepair) | Repair a damaged anvil with iron blocks. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/AnvilRepair-v1.0) |
| [ArmorStands](ArmorStands) | Give armor stands arms, make them small and let them wave. | `/armorstand` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ArmorStands-v1.0) |
| [AutoCrafter](AutoCrafter) | A dispenser named "Crafter" crafts the pattern that lies inside. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/AutoCrafter-v1.0) |
| [AutoPlant](AutoPlant) | Saplings and seeds that nobody picks up plant themselves. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/AutoPlant-v1.0) |
| [AutoReplant](AutoReplant) | Ripe crops plant themselves again after the harvest. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/AutoReplant-v1.0) |
| [AutoTool](AutoTool) | Puts the best tool from your hotbar into your hand when you hit a block. | `/autotool` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/AutoTool-v1.0) |
| [AutoTorch](AutoTorch) | Places torches from your inventory where it gets too dark. | `/autotorch` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/AutoTorch-v1.0) |
| [BeeInfo](BeeInfo) | Shows how much honey and how many bees are in a hive before you take something. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/BeeInfo-v1.0) |
| [BiomeHunt](BiomeHunt) | Visit every biome of the world. Every new one gives experience, and there is a list of the best. | `/biomehunt` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/BiomeHunt-v1.0) |
| [BiomeTitles](BiomeTitles) | Shows the name of a biome when you enter it, like in a big adventure game. | `/biometitles` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/BiomeTitles-v1.0) |
| [BlockBreaker](BlockBreaker) | Dispensers with a tool inside break the block in front of them. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/BlockBreaker-v1.0) |
| [BlockInfo](BlockInfo) | Shows the name of the block or animal you look at, and how far a plant has grown. | `/blockinfo` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/BlockInfo-v1.0) |
| [BlockPlacer](BlockPlacer) | Dispensers that place blocks and plant seeds in front of them. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/BlockPlacer-v1.0) |
| [BlockText](BlockText) | Writes words with real blocks, for signs that everybody can read from far away. | `/blocktext` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/BlockText-v1.0) |
| [BloodMoon](BloodMoon) | Some nights are far more dangerous, but also more rewarding. | `/bloodmoon` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/BloodMoon-v1.0) |
| [BoatHome](BoatHome) | Boats and minecarts go back into your inventory when you get out. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/BoatHome-v1.0) |
| [BodyHeat](BodyHeat) | It gets cold in the snow and hot in the desert. Dress warmly, or find a fire. | `/bodyheat` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/BodyHeat-v1.0) |
| [BoneMealPlus](BoneMealPlus) | Bone meal also works on sugar cane, cactus, nether wart, vines and small flowers. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/BoneMealPlus-v1.0) |
| [BossFight](BossFight) | Spawns a boss that players have to beat together. | `/boss` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/BossFight-v1.0) |
| [CampfireRest](CampfireRest) | Sitting around a burning campfire heals you slowly. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/CampfireRest-v1.0) |
| [Carry](Carry) | Pick up animals and carry them on your head. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Carry-v1.0) |
| [CauldronWash](CauldronWash) | Throw concrete powder or colored wool into a cauldron with water. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/CauldronWash-v1.0) |
| [CaveIns](CaveIns) | Deep tunnels can collapse. Wooden supports keep the ceiling up. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/CaveIns-v1.0) |
| [CheapAnvil](CheapAnvil) | Anvils never say "Too expensive!" again. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/CheapAnvil-v1.0) |
| [ChickenGifts](ChickenGifts) | Sometimes a chicken lays something better than an egg. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ChickenGifts-v1.0) |
| [ChunkHopper](ChunkHopper) | A named hopper collects all items that lie in its chunk. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ChunkHopper-v1.0) |
| [ChunkLoader](ChunkLoader) | A block that keeps its surroundings running, so that farms work while you are away. | `/chunkloader` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ChunkLoader-v1.0) |
| [Compactor](Compactor) | Turns ingots, gems and more in your inventory into blocks. | `/compact` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Compactor-v1.0) |
| [ConveyorBelt](ConveyorBelt) | Belts that carry items, animals and players to where you want them. | `/conveyorbelt` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ConveyorBelt-v1.0) |
| [CookingPot](CookingPot) | Throw food into a cauldron above a fire and cook a stew for everybody. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/CookingPot-v1.0) |
| [CoordsHud](CoordsHud) | Shows your coordinates, the direction and the time above the hotbar. | `/coords` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/CoordsHud-v1.0) |
| [CreeperFireworks](CreeperFireworks) | Creepers explode as colorful fireworks and break nothing. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/CreeperFireworks-v1.0) |
| [DarkFear](DarkFear) | Whoever stands in complete darkness hears strange noises and gets hurt after a while. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/DarkFear-v1.0) |
| [DeathChest](DeathChest) | Keeps the items of dead players safe in a chest. | `/deathchest` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/DeathChest-v1.0) |
| [DogWhistle](DogWhistle) | Calls all your sitting and running dogs, cats and parrots back to you. | `/dogwhistle` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/DogWhistle-v1.0) |
| [Doorbells](Doorbells) | A button with a sign becomes a doorbell. The owner hears it everywhere. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Doorbells-v1.0) |
| [DoorCloser](DoorCloser) | Doors, gates and trapdoors close themselves after some seconds. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/DoorCloser-v1.0) |
| [DoubleDoors](DoubleDoors) | Opening one half of a double door also opens the other one. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/DoubleDoors-v1.0) |
| [DragonEggs](DragonEggs) | Every ender dragon leaves an egg, not only the first one, and all fighters share the reward. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/DragonEggs-v1.0) |
| [Dreams](Dreams) | Whoever sleeps through the night has a dream, and sometimes it comes true. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Dreams-v1.0) |
| [Earthquake](Earthquake) | The ground shakes, loose blocks fall and everybody stumbles. | `/earthquake` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Earthquake-v1.0) |
| [EggIncubator](EggIncubator) | Eggs that lie on warm hay become chicks after a while. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/EggIncubator-v1.0) |
| [Elevator](Elevator) | Jump or sneak on special blocks to change floors. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Elevator-v1.0) |
| [EliteMobs](EliteMobs) | Rare monsters with a name, special powers and better loot. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/EliteMobs-v1.0) |
| [ExplosionHeal](ExplosionHeal) | Holes from explosions repair themselves after a while, block by block. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ExplosionHeal-v1.0) |
| [ExtraRecipes](ExtraRecipes) | Craft things that have no recipe, such as saddles and name tags. | `/recipes` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ExtraRecipes-v1.0) |
| [FastLeaves](FastLeaves) | The leaves of a felled tree fall within seconds. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/FastLeaves-v1.0) |
| [FastRoads](FastRoads) | Players run faster on paths and roads. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/FastRoads-v1.0) |
| [Fireflies](Fireflies) | Little lights dance above the grass at night and make the world look nicer. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Fireflies-v1.0) |
| [FishTrap](FishTrap) | Put a barrel under water, and it catches fish on its own. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/FishTrap-v1.0) |
| [FlowerCopy](FlowerCopy) | Bone meal makes small flowers spread to the blocks around. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/FlowerCopy-v1.0) |
| [FoodPlus](FoodPlus) | Eating is more interesting: some food gives short effects. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/FoodPlus-v1.0) |
| [Forecast](Forecast) | Tells you when it will rain, when the night comes and which moon you will see. | `/forecast` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Forecast-v1.0) |
| [ForeverYoung](ForeverYoung) | Baby animals stay small when you feed them a poisonous potato. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ForeverYoung-v1.0) |
| [FullMoon](FullMoon) | Nights with a full moon are special: wolves howl, plants grow faster and undead are stronger. | `/moon` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/FullMoon-v1.0) |
| [GoodSleep](GoodSleep) | Waking up in the morning makes you strong and healthy. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/GoodSleep-v1.0) |
| [Gravestones](Gravestones) | A small gravestone with name, day and cause stands where a player has died. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Gravestones-v1.0) |
| [Greenhouse](Greenhouse) | Plants under a glass roof grow faster. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Greenhouse-v1.0) |
| [HalfSlabs](HalfSlabs) | Break only the half of a double slab that you look at. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/HalfSlabs-v1.0) |
| [HappyHour](HappyHour) | Double experience at certain times of the day. | `/happyhour` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/HappyHour-v1.0) |
| [HorseStats](HorseStats) | Shows how fast your horse is, how high it jumps and how healthy it is. | `/horsestats` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/HorseStats-v1.0) |
| [HotFurnaces](HotFurnaces) | Furnaces above lava or magma smelt much faster. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/HotFurnaces-v1.0) |
| [HotSprings](HotSprings) | Water above magma or a campfire is warm and heals everybody who sits in it. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/HotSprings-v1.0) |
| [InvisFrames](InvisFrames) | Make item frames invisible, so that only the item is left. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/InvisFrames-v1.0) |
| [ItemFilter](ItemFilter) | Decide which items you do not want to pick up. | `/filter` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ItemFilter-v1.0) |
| [Jockeys](Jockeys) | Some monsters ride on others. Skeletons sit on spiders and small zombies on almost everything. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Jockeys-v1.0) |
| [JumpPads](JumpPads) | Slime blocks with a pressure plate launch players. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/JumpPads-v1.0) |
| [LadderDrop](LadderDrop) | Lets ladders and scaffolding down to the ground with a single click. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/LadderDrop-v1.0) |
| [LavaFishing](LavaFishing) | Fish in the lava of the Nether and catch things that nobody else finds. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/LavaFishing-v1.0) |
| [LavaSponge](LavaSponge) | Dry sponges also soak up lava. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/LavaSponge-v1.0) |
| [LavaWalker](LavaWalker) | Craftable boots that let you walk over lava. | `/lavawalker` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/LavaWalker-v1.0) |
| [LeashAll](LeashAll) | Put a lead on villagers, monsters and other mobs that normally refuse. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/LeashAll-v1.0) |
| [LightCheck](LightCheck) | Flames show where monsters can spawn, so you know where a torch is missing. | `/lightcheck` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/LightCheck-v1.0) |
| [LightningGlass](LightningGlass) | Lightning turns sand into glass, cleans copper and can repair a tool. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/LightningGlass-v1.0) |
| [LongDays](LongDays) | Choose how many minutes the day and the night take. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/LongDays-v1.0) |
| [Meteor](Meteor) | Meteors full of ore fall from the sky. | `/meteor` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Meteor-v1.0) |
| [Mines](Mines) | Mines that fill themselves with new ore again and again. | `/mine` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Mines-v1.0) |
| [MirrorBuild](MirrorBuild) | Build one half of a house, and the other half grows by itself. | `/mirror` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/MirrorBuild-v1.0) |
| [MobArmor](MobArmor) | Some monsters wear armor and carry weapons. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/MobArmor-v1.0) |
| [MobBook](MobBook) | An album for all mobs that you have defeated, with a number for every kind. | `/mobbook` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/MobBook-v1.0) |
| [MobEggs](MobEggs) | Monsters and animals rarely drop their own spawn egg. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/MobEggs-v1.0) |
| [MobLevels](MobLevels) | Monsters get stronger the further away they are from the spawn. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/MobLevels-v1.0) |
| [MobStack](MobStack) | Many monsters of the same kind become one with a number. Farms need far less power. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/MobStack-v1.0) |
| [Muffler](Muffler) | Wool makes loud animals and monsters silent. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Muffler-v1.0) |
| [NoteTuner](NoteTuner) | Shows the name of every note and lets you tune note blocks in both directions. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/NoteTuner-v1.0) |
| [OneSleep](OneSleep) | One sleeping player is enough to skip the night. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/OneSleep-v1.0) |
| [OreCompass](OreCompass) | A compass that points to the nearest ore of the kind you want. | `/orecompass` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/OreCompass-v1.0) |
| [OreGenerator](OreGenerator) | Cobblestone generators also make ores. Perfect for islands in the sky. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/OreGenerator-v1.0) |
| [PaintingSwitch](PaintingSwitch) | Right-click a painting to choose another picture instead of hanging it up again and again. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/PaintingSwitch-v1.0) |
| [PathMaker](PathMaker) | Grass turns into a path where players walk again and again. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/PathMaker-v1.0) |
| [PetRevive](PetRevive) | A pet that dies leaves its collar. With it you can bring your friend back. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/PetRevive-v1.0) |
| [PhantomOff](PhantomOff) | Every player decides whether phantoms attack them at night. | `/phantoms` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/PhantomOff-v1.0) |
| [RainbowSheep](RainbowSheep) | Shearing a sheep changes its color, and rare rainbow sheep drop every color. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/RainbowSheep-v1.0) |
| [RareDrops](RareDrops) | Every monster has a rare thing that it only drops once in a long time. | `/raredrops` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/RareDrops-v1.0) |
| [RealTime](RealTime) | The time in the game is the same as the real time. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/RealTime-v1.0) |
| [Refill](Refill) | Puts new items in your hand when a stack is used up. | `/refill` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Refill-v1.0) |
| [RopeBridge](RopeBridge) | Two clicks build a bridge over a valley, a little lower in the middle like a real one. | `/ropebridge` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/RopeBridge-v1.0) |
| [RottenLeather](RottenLeather) | Smelt rotten flesh to leather and a few more useful things that a furnace should do. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/RottenLeather-v1.0) |
| [SafeBeds](SafeBeds) | Beds in the Nether and the End do not explode. They become a place to come back to. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SafeBeds-v1.0) |
| [Sandstorm](Sandstorm) | When it rains elsewhere, sand flies through the desert and blinds everybody without protection. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Sandstorm-v1.0) |
| [Scarecrow](Scarecrow) | An armor stand with a pumpkin on its head keeps monsters away from your house. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Scarecrow-v1.0) |
| [Seasons](Seasons) | Spring, summer, autumn and winter change how fast plants grow and what the weather does. | `/season` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Seasons-v1.0) |
| [Seats](Seats) | Right-click stairs to sit down. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Seats-v1.0) |
| [SecretDoors](SecretDoors) | Walls that open when somebody clicks the right block. Nobody can see where they are. | `/secretkey` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SecretDoors-v1.0) |
| [Shapes](Shapes) | Builds circles, balls, domes, pyramids and walls out of the block in your hand. | `/shape` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Shapes-v1.0) |
| [ShulkerOpen](ShulkerOpen) | Open a shulker box in your hand without placing it. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ShulkerOpen-v1.0) |
| [SignColors](SignColors) | Write colored signs with codes like &6. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SignColors-v1.0) |
| [SilkSpawners](SilkSpawners) | Move monster spawners with a Silk Touch pickaxe. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SilkSpawners-v1.0) |
| [SkyIsland](SkyIsland) | Every player gets an own small island in the sky. | `/island` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SkyIsland-v1.0) |
| [SlimeFinder](SlimeFinder) | A map of the chunks around you where slimes can spawn. | `/slimechunk` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SlimeFinder-v1.0) |
| [SneakGrow](SneakGrow) | Sneak up and down next to plants to make them grow faster. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SneakGrow-v1.0) |
| [SnowPiler](SnowPiler) | Snow gets deeper and deeper while it is snowing, and melts again in the sun. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SnowPiler-v1.0) |
| [SpongeDry](SpongeDry) | Wet sponges dry in the sun or above a campfire. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SpongeDry-v1.0) |
| [Sprinkler](Sprinkler) | A block that waters fields and lets plants in a big circle grow faster. | `/sprinkler` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Sprinkler-v1.0) |
| [StarFall](StarFall) | At clear nights shooting stars fall down. Who finds one gets a wish. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/StarFall-v1.0) |
| [StreetLights](StreetLights) | Redstone lamps on fences and walls turn on by themselves in the evening. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/StreetLights-v1.0) |
| [SupplyDrop](SupplyDrop) | Drops a chest full of loot somewhere in the world. | `/supplydrop` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SupplyDrop-v1.0) |
| [Thirst](Thirst) | Players get thirsty and have to drink. | `/thirst` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Thirst-v1.0) |
| [ToolSaver](ToolSaver) | Stops you before your best tool breaks. | `/toolsaver` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ToolSaver-v1.0) |
| [TorchArrows](TorchArrows) | Shoot arrows that place a torch where they land. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/TorchArrows-v1.0) |
| [Tornado](Tornado) | A tornado wanders over the land and throws everything into the air. Blocks stay whole. | `/tornado` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Tornado-v1.0) |
| [TraderAlert](TraderAlert) | Tells you when a wandering trader has come and where to find it. | `/trader` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/TraderAlert-v1.0) |
| [TrainStops](TrainStops) | Minecarts wait at every station for a moment, so that everybody can get in. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/TrainStops-v1.0) |
| [TreasureMaps](TreasureMaps) | Fish or find old maps and dig for the treasure that they show. | `/treasuremap` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/TreasureMaps-v1.0) |
| [VeinMiner](VeinMiner) | Mine a whole ore vein or tree at once while sneaking. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/VeinMiner-v1.0) |
| [VillagerTools](VillagerTools) | See when a villager restocks, move it with a lead and keep it from walking away. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/VillagerTools-v1.0) |
| [VoteTime](VoteTime) | Players vote for day or good weather. | `/voteday` `/votesun` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/VoteTime-v1.0) |
| [WindyDays](WindyDays) | A wind blows in a direction that changes. It carries gliders, arrows and items. | `/wind` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/WindyDays-v1.0) |
| [WirelessRedstone](WirelessRedstone) | Signs send a redstone signal to other signs, no matter how far away. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/WirelessRedstone-v1.0) |

### Teleport & Travel

| Plugin | What it does | Commands | Release |
|---|---|---|---|
| [Back](Back) | Go back to the place where you died or teleported away. | `/back` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Back-v1.0) |
| [FastRails](FastRails) | Minecarts drive faster on some blocks. Build slow and fast parts. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/FastRails-v1.0) |
| [Glider](Glider) | A craftable glider that carries falling players through the air. | `/glider` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Glider-v1.0) |
| [HighJump](HighJump) | Jump to the surface, up to the next floor or down to the floor below. | `/top` `/ascend` `/descend` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/HighJump-v1.0) |
| [Homes](Homes) | Save places as homes and teleport back to them. | `/sethome` `/home` `/delhome` `/homes` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Homes-v1.0) |
| [HorseWhistle](HorseWhistle) | Whistle, and the horse you rode last comes to you. | `/whistle` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/HorseWhistle-v1.0) |
| [JumpTo](JumpTo) | Jump to the block that you are looking at. | `/jumpto` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/JumpTo-v1.0) |
| [NetherCoords](NetherCoords) | Tells you where a portal has to stand in the other world. | `/nethercoords` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/NetherCoords-v1.0) |
| [PearlRider](PearlRider) | Ride on your ender pearls instead of teleporting. Sneak to get off. | `/pearlrider` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/PearlRider-v1.0) |
| [PlayerWarps](PlayerWarps) | Players open their own public places, such as shops and farms, for some diamonds. | `/pwarp` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/PlayerWarps-v1.0) |
| [Portals](Portals) | Build portals that lead to each other. | `/portal` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Portals-v1.0) |
| [RandomSpawn](RandomSpawn) | New players and players without a bed begin at a random place. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/RandomSpawn-v1.0) |
| [RecallScroll](RecallScroll) | A scroll that takes you home. It burns up after one use, and damage stops it. | `/recallscroll` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/RecallScroll-v1.0) |
| [RespawnChoice](RespawnChoice) | After your death you choose where to begin again: bed, spawn or a friend. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/RespawnChoice-v1.0) |
| [rtp-gui](rtp-gui) | Random teleport through a GUI. | `/rtp` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/rtp-gui-v1.0) |
| [Slingshot](Slingshot) | Sneak on a slime block to load it and let go to fly in the direction you look. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Slingshot-v1.0) |
| [Spawn](Spawn) | One place where everybody starts, with /spawn to come back. | `/spawn` `/setspawn` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Spawn-v1.0) |
| [TeleportPads](TeleportPads) | Two gold blocks with pressure plates on top take you from one to the other. | `/pad` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/TeleportPads-v1.0) |
| [Tpa](Tpa) | Ask other players if you may teleport to them. | `/tpa` `/tpahere` `/tpaccept` `/tpdeny` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Tpa-v1.0) |
| [VoidSaver](VoidSaver) | Who falls into the void lands at the spawn instead of dying. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/VoidSaver-v1.0) |
| [Warps](Warps) | Public places that everyone can teleport to. | `/warp` `/setwarp` `/delwarp` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Warps-v1.0) |
| [WarpSigns](WarpSigns) | Signs that take players to a fixed place with one click. | `/warpsign` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/WarpSigns-v1.0) |
| [Waypoints](Waypoints) | Save places and let an arrow show you the way. | `/waypoint` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Waypoints-v1.0) |
| [Zipline](Zipline) | Ropes between two fences that players slide down. | `/zipline` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Zipline-v1.0) |

### Chat & Social

| Plugin | What it does | Commands | Release |
|---|---|---|---|
| [Afk](Afk) | Shows who is away from the keyboard. | `/afk` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Afk-v1.0) |
| [Announcer](Announcer) | Shows your messages in the chat again and again. | `/announce` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Announcer-v1.0) |
| [Autographs](Autographs) | Famous players sign the items of their fans. Every autograph is real. | `/autograph` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Autographs-v1.0) |
| [AutoReply](AutoReply) | Answers questions that players ask in the chat again and again. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/AutoReply-v1.0) |
| [Badges](Badges) | Badges for special things, such as the first diamond or a killed dragon. Wear one in the chat. | `/badges` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Badges-v1.0) |
| [BarMessage](BarMessage) | Shows a message in a bar at the top of the screen. The bar gets shorter until it is gone. | `/bar` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/BarMessage-v1.0) |
| [Birthdays](Birthdays) | Players tell their birthday, and the whole server celebrates with a present. | `/birthday` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Birthdays-v1.0) |
| [blacklist](blacklist) | Blocks chat messages with blacklisted words and reports them to Discord. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/blacklist-v${version}) |
| [Calculator](Calculator) | Calculates in the chat and tells you how many stacks and chests that is. | `/calc` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Calculator-v1.0) |
| [ChatBubbles](ChatBubbles) | Messages appear above the head of the player who wrote them. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ChatBubbles-v1.0) |
| [ChatColors](ChatColors) | Every player chooses the color of their own chat messages in a menu. | `/chatcolor` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ChatColors-v1.0) |
| [ChatCooldown](ChatCooldown) | Players have to wait between two chat messages (5 seconds by default). | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ChatCooldown-v1.0) |
| [ChatGuard](ChatGuard) | Stops shouting, repeated messages and advertising in the chat. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ChatGuard-v1.0) |
| [ChatHistory](ChatHistory) | New arrivals see the last messages, so they know what everybody talks about. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ChatHistory-v1.0) |
| [ChatRooms](ChatRooms) | Own chat rooms for groups. Everything you write only goes to your room. | `/room` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ChatRooms-v1.0) |
| [Clans](Clans) | Players found clans with their own chat and no friendly fire. | `/clan` `/clanchat` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Clans-v1.0) |
| [ClearChat](ClearChat) | Clears the chat for everyone. | `/clearchat` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ClearChat-v1.0) |
| [Compliments](Compliments) | Say something nice to a player, and both of you feel better for a while. | `/compliment` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Compliments-v1.0) |
| [Counting](Counting) | Count together in the chat, always another player. One mistake and you begin again. | `/counting` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Counting-v1.0) |
| [Diary](Diary) | Write down what you did today. Only you can read your diary. | `/diary` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Diary-v1.0) |
| [Dice](Dice) | Roll one or more dice so that everybody near you sees the result. | `/dice` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Dice-v1.0) |
| [EightBall](EightBall) | Ask the magic ball a question. | `/8ball` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/EightBall-v1.0) |
| [Emoji](Emoji) | Turns short words like :heart: into real symbols. | `/emoji` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Emoji-v1.0) |
| [Emotes](Emotes) | Hug, wave, dance and more. | `/emote` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Emotes-v1.0) |
| [FirstWords](FirstWords) | Players choose their own join and quit messages. | `/joinmessage` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/FirstWords-v1.0) |
| [FortuneCookies](FortuneCookies) | Some cookies have a little message inside. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/FortuneCookies-v1.0) |
| [Friends](Friends) | A list of friends. You see when they come online. | `/friend` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Friends-v1.0) |
| [Gifts](Gifts) | Wrap an item in nice paper and write a name on it. Only that player can open it. | `/gift` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Gifts-v1.0) |
| [Horoscope](Horoscope) | What do the stars say today? Every player gets a new answer each day. | `/horoscope` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Horoscope-v1.0) |
| [Jokes](Jokes) | Players tell jokes, and the others vote for the best ones. | `/joke` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Jokes-v1.0) |
| [Karma](Karma) | Thank other players for their help. The most helpful ones stand on a list. | `/thank` `/karma` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Karma-v1.0) |
| [LocalChat](LocalChat) | Only players nearby hear what you say. Shout to reach everybody. | `/shout` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/LocalChat-v1.0) |
| [LoveMeter](LoveMeter) | How well do two players fit together? The meter always gives the same answer. | `/lovemeter` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/LoveMeter-v1.0) |
| [Mailbox](Mailbox) | Send letters and items to players, even when they are offline. | `/mail` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Mailbox-v1.0) |
| [Marry](Marry) | Two players can marry and teleport to each other. | `/marry` `/divorce` `/partner` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Marry-v1.0) |
| [Mentions](Mentions) | Write the name of a player in the chat, and they hear a sound. | `/mentions` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Mentions-v1.0) |
| [Moods](Moods) | Show the others how you feel or what you are doing with a word behind your name. | `/mood` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Moods-v1.0) |
| [MotdRotator](MotdRotator) | The server list shows another text every time. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/MotdRotator-v1.0) |
| [News](News) | Players see what is new when they come back. | `/news` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/News-v1.0) |
| [Nicknames](Nicknames) | Choose a colored name for the chat. | `/nick` `/realname` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Nicknames-v1.0) |
| [Party](Party) | Play together in a group with an own chat and without hurting each other. | `/party` `/pc` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Party-v1.0) |
| [Polls](Polls) | Ask the whole server a question and let everybody vote. | `/poll` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Polls-v1.0) |
| [PrivateMessages](PrivateMessages) | Write private messages, answer quickly and ignore players. | `/msg` `/r` `/ignore` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/PrivateMessages-v1.0) |
| [QuietChat](QuietChat) | Hide the chat while you build or record, only for yourself. | `/quietchat` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/QuietChat-v1.0) |
| [Quotes](Quotes) | Save the funniest sentences of your players and read them again later. | `/quote` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Quotes-v1.0) |
| [Ranks](Ranks) | Ranks in the chat that players earn by playing. | `/rank` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Ranks-v1.0) |
| [Riddles](Riddles) | The server asks a riddle, and the first right answer wins a prize. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Riddles-v1.0) |
| [RolePlay](RolePlay) | Commands for playing a role: describe what you do, try something or whisper. | `/act` `/describe` `/attempt` `/whisperto` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/RolePlay-v1.0) |
| [SecretChat](SecretChat) | Write in a secret code. Only players who know your code word can read it. | `/secretword` `/secret` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SecretChat-v1.0) |
| [ShowItem](ShowItem) | Write [item] in the chat to show what you hold in your hand. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ShowItem-v1.0) |
| [SoundBoard](SoundBoard) | A menu full of funny sounds that everybody around you can hear. | `/soundboard` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SoundBoard-v1.0) |
| [SpinBottle](SpinBottle) | Spin a glass bottle, and it points at a random player near you. | `/spinbottle` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SpinBottle-v1.0) |
| [Story](Story) | All players write one story together, always one sentence after the other. | `/story` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Story-v1.0) |
| [SuggestionBox](SuggestionBox) | Players hand in ideas and vote for the ideas of others. | `/suggest` `/suggestions` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SuggestionBox-v1.0) |
| [TabDesign](TabDesign) | Writes your own text above and below the player list. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/TabDesign-v1.0) |
| [TodoList](TodoList) | A list of things that have to be done on the server. Everybody can take one of them. | `/todo` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/TodoList-v1.0) |
| [TruthOrDare](TruthOrDare) | The classic party game. The server picks a player, who chooses truth or dare. | `/truthordare` `/truth` `/dare` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/TruthOrDare-v1.0) |
| [TypingRace](TypingRace) | The server writes a sentence, and everybody types it as fast as possible. | `/typingrace` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/TypingRace-v1.0) |
| [VillagerTalk](VillagerTalk) | Villagers talk to you when you walk past them, and they do not like to be hit. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/VillagerTalk-v1.0) |
| [WelcomeBonus](WelcomeBonus) | Whoever greets a new player in the chat gets a small reward. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/WelcomeBonus-v1.0) |
| [welcomePl](welcomePl) | Greets players when they join the server. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/welcomePl-v1.0) |
| [WordChain](WordChain) | Every word begins with the last letter of the one before. How long can the chain get? | `/wordchain` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/WordChain-v1.0) |
| [WouldYouRather](WouldYouRather) | Difficult questions with two answers. Which one do most players choose? | `/wouldyourather` `/choose` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/WouldYouRather-v1.0) |

### Storage & Protection

| Plugin | What it does | Commands | Release |
|---|---|---|---|
| [AntiGrief](AntiGrief) | Creepers, endermen and jumping players no longer destroy the world. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/AntiGrief-v1.0) |
| [Backpack](Backpack) | A backpack for every player that is safe after death. | `/backpack` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Backpack-v1.0) |
| [BlockLog](BlockLog) | Remembers who placed and broke blocks. Click one to see its story. | `/blocklog` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/BlockLog-v1.0) |
| [ChestLock](ChestLock) | Lock your chests, barrels and shulker boxes. | `/lock` `/unlock` `/chesttrust` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ChestLock-v1.0) |
| [ChestLog](ChestLog) | Remembers who took something out of a chest or put something in. | `/chestlog` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ChestLog-v1.0) |
| [ChestSort](ChestSort) | Sorts chests and inventories with one click. | `/sort` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ChestSort-v1.0) |
| [Claims](Claims) | Players protect their land chunk by chunk. | `/claim` `/unclaim` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Claims-v1.0) |
| [CommunityChest](CommunityChest) | One big chest for the whole server. Everybody can take and give. | `/communitychest` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/CommunityChest-v1.0) |
| [HotbarRows](HotbarRows) | Sneak and press F to bring the next row of your inventory into the hotbar. | `/hotbarrows` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/HotbarRows-v1.0) |
| [LostAndFound](LostAndFound) | Items that would disappear on the ground wait in a menu for everybody. | `/lostandfound` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/LostAndFound-v1.0) |
| [PinLock](PinLock) | Protect your account with a PIN that you type in a menu. | `/pin` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/PinLock-v1.0) |
| [QuickStack](QuickStack) | Puts your things into the chests around you that already hold the same kind. | `/quickstack` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/QuickStack-v1.0) |
| [SafeItems](SafeItems) | Dropped treasures do not burn in lava and survive explosions. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SafeItems-v1.0) |
| [SafeZones](SafeZones) | Zones without fights, monsters or building, for example around the spawn. | `/safezone` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SafeZones-v1.0) |
| [TrashCan](TrashCan) | A menu for everything you do not need anymore. | `/trash` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/TrashCan-v1.0) |
| [WitherLock](WitherLock) | Withers can only be built where you allow it, so nobody destroys the spawn with one. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/WitherLock-v1.0) |

### Staff & Server

| Plugin | What it does | Commands | Release |
|---|---|---|---|
| [AfkKick](AfkKick) | Players who do nothing for a long time make room for others. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/AfkKick-v1.0) |
| [AltLimit](AltLimit) | Limits how many accounts can join from the same internet connection. | `/alts` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/AltLimit-v1.0) |
| [AntiBot](AntiBot) | Stops attacks where many new accounts join at the same time. | `/antibot` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/AntiBot-v1.0) |
| [AntiCheat](AntiCheat) | Notices flying, speeding, too long arms and auto clickers, and tells the team. | `/anticheat` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/AntiCheat-v1.0) |
| [AutoBackup](AutoBackup) | Saves a copy of your worlds as a zip file every few hours. | `/backupnow` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/AutoBackup-v1.0) |
| [AutoRestart](AutoRestart) | Restarts the server every day and warns the players before. | `/autorestart` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/AutoRestart-v1.0) |
| [CheckPerm](CheckPerm) | Explains if a player has a permission and where it comes from. | `/checkperm` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/CheckPerm-v1.0) |
| [CommandAliases](CommandAliases) | Create your own short commands that run others. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/CommandAliases-v1.0) |
| [CommandBlocker](CommandBlocker) | Hides and blocks commands that players should not know, such as /plugins. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/CommandBlocker-v1.0) |
| [CommandCooldowns](CommandCooldowns) | Players have to wait before they can use certain commands again. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/CommandCooldowns-v1.0) |
| [CommandCosts](CommandCosts) | Commands that cost diamonds, such as the random teleport. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/CommandCosts-v1.0) |
| [CommandPlanner](CommandPlanner) | Runs commands at fixed times or again and again. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/CommandPlanner-v1.0) |
| [CommandSpy](CommandSpy) | Lets the team see which commands the players use. | `/commandspy` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/CommandSpy-v1.0) |
| [ConfirmStop](ConfirmStop) | Asks before the server stops or reloads, so nobody does it by accident. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ConfirmStop-v1.0) |
| [Countdown](Countdown) | A countdown for everybody, for example until an event starts. | `/countdown` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Countdown-v1.0) |
| [DailyReport](DailyReport) | Writes a small report about every day: players, new players, messages, deaths and more. | `/dailyreport` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/DailyReport-v1.0) |
| [DimensionLock](DimensionLock) | Keeps the Nether or the End closed until you open it. | `/dimension` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/DimensionLock-v1.0) |
| [EntityCounter](EntityCounter) | Finds out where too many animals, items or monsters are. | `/entities` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/EntityCounter-v1.0) |
| [EntityLimit](EntityLimit) | Stops farms with too many animals, monsters or armor stands in one chunk. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/EntityLimit-v1.0) |
| [ErrorWatch](ErrorWatch) | Collects the errors of all plugins, so you see at once which plugin has a problem. | `/errorwatch` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ErrorWatch-v1.0) |
| [EventCalendar](EventCalendar) | A calendar for server events. Everybody gets a reminder before they start. | `/events` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/EventCalendar-v1.0) |
| [FastModes](FastModes) | Short commands for the game mode, the speed and being invulnerable. | `/gm` `/speed` `/god` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/FastModes-v1.0) |
| [GrowingBorder](GrowingBorder) | The world border grows a little every day, so everybody discovers the world together. | `/growborder` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/GrowingBorder-v1.0) |
| [HelpOp](HelpOp) | Players can ask the team a question that nobody else sees. | `/helpop` `/answer` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/HelpOp-v1.0) |
| [Holograms](Holograms) | Floating texts in the air, for example above a shop or at the spawn. | `/hologram` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Holograms-v1.0) |
| [IllegalItems](IllegalItems) | Finds items with impossible enchantments or stacks and repairs them. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/IllegalItems-v1.0) |
| [InventoryRestore](InventoryRestore) | Saves what players carry when they die, so the team can give it back after a bug. | `/restoreinv` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/InventoryRestore-v1.0) |
| [InviteOnly](InviteOnly) | Only invited players can join, and every player can invite some friends. | `/invite` `/inviteonly` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/InviteOnly-v1.0) |
| [InvSee](InvSee) | Lets the team look into inventories and ender chests. | `/invsee` `/endersee` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/InvSee-v1.0) |
| [ItemBan](ItemBan) | Forbids items that nobody should craft or use. | `/itemban` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ItemBan-v1.0) |
| [ItemFinder](ItemFinder) | Finds out which players carry a certain item, also in their ender chest. | `/finditem` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ItemFinder-v1.0) |
| [Jail](Jail) | Puts players into a jail for some minutes. | `/jail` `/unjail` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Jail-v1.0) |
| [JoinTitles](JoinTitles) | A big title on the screen for everybody who joins, with another one for new players. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/JoinTitles-v1.0) |
| [LagCleaner](LagCleaner) | Removes items from the ground from time to time, after a warning. | `/lagcleaner` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/LagCleaner-v1.0) |
| [LagMeter](LagMeter) | Measures how fast the server runs and shows it, also as a bar that stays. | `/lag` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/LagMeter-v1.0) |
| [LoginAlert](LoginAlert) | Tells you when your account joins from a new internet connection. | `/logins` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/LoginAlert-v1.0) |
| [Maintenance](Maintenance) | Closes the server for everybody but the team. | `/maintenance` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Maintenance-v1.0) |
| [Mute](Mute) | Silences single players for some time, or the whole chat. | `/mute` `/unmute` `/mutechat` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Mute-v1.0) |
| [NameFilter](NameFilter) | Players with forbidden words in their name cannot join. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/NameFilter-v1.0) |
| [NearCommand](NearCommand) | Shows which players are near you and how far away they are. | `/near` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/NearCommand-v1.0) |
| [NextPlayer](NextPlayer) | Jump from player to player as a spectator, to look after everybody quickly. | `/nextplayer` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/NextPlayer-v1.0) |
| [OpGuard](OpGuard) | Only names on a list can be operator. Everybody else loses it at once. | `/opguard` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/OpGuard-v1.0) |
| [OreAlert](OreAlert) | Tells the staff when somebody finds suspiciously many ores. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/OreAlert-v1.0) |
| [PingKick](PingKick) | Warns players with a very slow connection and kicks them if it stays slow. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/PingKick-v1.0) |
| [PlayerInfo](PlayerInfo) | Shows the health, place, ping and more of a player. | `/playerinfo` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/PlayerInfo-v1.0) |
| [PlayerNotes](PlayerNotes) | The team can write notes about players that only the team sees. | `/note` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/PlayerNotes-v1.0) |
| [Playtime](Playtime) | Counts how long everyone plays and rewards it. | `/playtime` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Playtime-v1.0) |
| [Pregenerator](Pregenerator) | Creates the land around the spawn before the first player walks there. | `/pregen` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Pregenerator-v1.0) |
| [QuickEdit](QuickEdit) | Fill, replace and undo big areas with two corners and one command. | `/quickedit` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/QuickEdit-v1.0) |
| [QuickHelp](QuickHelp) | Heal, feed, repair and see in the dark. | `/heal` `/feed` `/repair` `/nightvision` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/QuickHelp-v1.0) |
| [RedstoneLimit](RedstoneLimit) | Finds redstone clocks that never stop, and switches them off. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/RedstoneLimit-v1.0) |
| [Seen](Seen) | Shows when a player was here the last time. | `/seen` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Seen-v1.0) |
| [ServerLinks](ServerLinks) | Shows your Discord, your website and more as links that everybody can click. | `/links` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ServerLinks-v1.0) |
| [ServerRules](ServerRules) | New players have to accept the rules before they can play. | `/rules` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ServerRules-v1.0) |
| [ShrinkingBorder](ShrinkingBorder) | Lets the world border shrink step by step, for a battle that has to end. | `/shrinkborder` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/ShrinkingBorder-v1.0) |
| [Sidebar](Sidebar) | Shows kills, deaths and playtime on the right side of the screen. | `/sidebar` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Sidebar-v1.0) |
| [SlotReserve](SlotReserve) | Keeps some slots free for the team and for friends, even when the server is full. | – | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/SlotReserve-v1.0) |
| [StaffHours](StaffHours) | Shows how long every team member was online this week and last week. | `/staffhours` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/StaffHours-v1.0) |
| [StaffList](StaffList) | Shows which team members are online, so players know whom they can ask. | `/staff` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/StaffList-v1.0) |
| [StaffMode](StaffMode) | Switches between playing and helping. Your own items wait until you are back. | `/staffmode` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/StaffMode-v1.0) |
| [StaffTools](StaffTools) | Reports, a secret staff chat and freezing for moderators. | `/report` `/reports` `/staffchat` `/freeze` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/StaffTools-v1.0) |
| [Stats](Stats) | Shows how well you play: kills, deaths, blocks and more. | `/stats` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Stats-v1.0) |
| [Sudo](Sudo) | Lets another player run a command, for example to help them or to test permissions. | `/sudo` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Sudo-v1.0) |
| [TempBan](TempBan) | Bans players for some hours or days. | `/tempban` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/TempBan-v1.0) |
| [TimeLock](TimeLock) | Keeps the day, the night or the good weather for as long as you want. | `/timelock` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/TimeLock-v1.0) |
| [Vanish](Vanish) | Become invisible for other players. | `/vanish` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Vanish-v1.0) |
| [VoteKick](VoteKick) | When no team member is there, players can vote to kick somebody who annoys them. | `/votekick` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/VoteKick-v1.0) |
| [Warns](Warns) | Warnings for players. Too many of them lead to a kick or a ban for some time. | `/warn` `/unwarn` `/warns` | [Download](https://github.com/LeonTab-3/plugin-src/releases/tag/Warns-v1.0) |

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

Every change on `main` and every pull request [builds all plugins](.github/workflows/build.yml) and runs their tests. Then real Paper servers with all plugins that fit the version start on 1.20.4, 1.21.1 and 1.21.11, and two test players try all commands. The tests also [look for everything that a newer version has taken away](.github/scripts/links.py).

On other servers, a player really [uses many of the plugins](.github/scripts/play.js), for example rides a zipline, [tries the special items](.github/scripts/items.js), [works with machines, signs and animals](.github/scripts/world.js), [starts events and games](.github/scripts/events.js), [solves puzzles](.github/scripts/puzzles.js), [meets all kinds of nature](.github/scripts/nature.js) and [uses commands and menus](.github/scripts/survival.js). Two players [send each other gifts, messages and challenges](.github/scripts/together.js), [trade and travel](.github/scripts/community.js), [talk, vote and fight](.github/scripts/talk.js), [play most of the minigames](.github/scripts/games.js) and [board games](.github/scripts/boards.js) against each other, and [afterwards everything has to be as it was](.github/scripts/matches.js).

## Bugs and ideas

Found a bug or have an idea for a plugin? [Open an issue](https://github.com/LeonTab-3/plugin-src/issues/new) with the plugin name, your server version and the error from the console.

## License

Released under the [MIT License](LICENSE).

---

<div align="center">

Made by **LeonTabasco**

<sub>Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.</sub>

</div>
