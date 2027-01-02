// Two players play the minigames against each other, because one player alone cannot start them.
const mineflayer = require('mineflayer')
const { Vec3 } = require('vec3')

const version = process.argv[2]
const GROUND = -59 // Where somebody stands in the flat world
const wait = millis => new Promise(resolve => setTimeout(resolve, millis))
let tester, friend
let heard = [] // What the server said to both players since the current game began

async function run (bot, command) {
  bot.chat('/' + command)
  await wait(400)
}

function count (bot, name) {
  return bot.inventory.items().filter(item => item.name === name).reduce((sum, item) => sum + item.count, 0)
}

/** Waits until the server says this to one of the players. Returns the match. */
async function hear (text, seconds = 5) {
  for (let i = 0; i < seconds * 10; i++) {
    for (const line of heard) {
      const match = line.match(text)
      if (match) return match
    }
    await wait(100)
  }
  throw new Error('Nobody heard ' + text)
}

function check (condition, message) {
  if (!condition) throw new Error(message)
}

/** Both players stand on the ground, a few blocks away from each other, with nothing in their inventories. */
async function prepare (x) {
  await run(tester, 'gamemode survival @a')
  await run(tester, `tp Tester ${x}.5 ${GROUND} 0.5 0 0`)
  await run(tester, `tp Friend ${x}.5 ${GROUND} 3.5 180 0`)
  await run(tester, 'clear @a')
  await wait(1000)
}

function isAtStart (bot, x, z) {
  return bot.entity.position.distanceTo(new Vec3(x + 0.5, GROUND, z)) < 2
}

/** The arenas are in the air, so the player has to fly to build one. */
async function buildArena (command, x, y) {
  await run(tester, 'gamemode creative Tester')
  tester.creative.startFlying()
  await run(tester, `tp Tester ${x}.5 ${y} 0.5`)
  await wait(700)
  await run(tester, command + ' arena')
  tester.creative.stopFlying()
  await hear(/The arena is ready/)
}

async function hit (attacker, victim) {
  await attacker.lookAt(victim.entity.position.offset(0, 1.2, 0), true)
  const target = attacker.nearestEntity(entity => entity.username === victim.username)
  check(target, attacker.username + ' does not see ' + victim.username)
  attacker.attack(target)
}

/** Walks over flat ground until the player is at this place or hears this text. */
async function walk (bot, x, z, seconds = 8, until = null) {
  const target = new Vec3(x, bot.entity.position.y, z)
  for (let i = 0; i < seconds * 20; i++) {
    target.y = bot.entity.position.y
    const distance = bot.entity.position.distanceTo(target)
    if (distance < 0.25 || until && heard.some(line => until.test(line))) break
    await bot.lookAt(target.offset(0, 1.6, 0), true)
    bot.setControlState('sneak', distance < 1.5) // Slowly, to stop at the right place
    bot.setControlState('forward', true)
    await wait(50)
  }
  bot.clearControlStates()
}

function barOf (bot) {
  return bot.bossBars[0]
}

async function waitFor (condition, message, seconds = 5) {
  for (let i = 0; i < seconds * 20; i++) {
    if (condition()) return
    await wait(50)
  }
  throw new Error(message)
}

const games = {
  async Spleef () {
    await buildArena('spleef', 0, 100)
    await prepare(0)
    await run(friend, 'spleef')
    await run(tester, 'spleef')
    await run(tester, 'spleef start')
    await wait(1500)
    check(Math.abs(friend.entity.position.y - 100) < 0.1, 'Friend is not in the arena: ' + friend.entity.position)
    const snow = friend.blockAt(friend.entity.position.offset(0, -1, 0))
    check(snow.name === 'snow_block', 'Friend stands on ' + snow.name)
    friend.dig(snow, true).catch(() => {}) // The plugin takes the block away before the player is done
    await hear(/Friend fell and is out/)
    await hear(/Tester won Spleef/)
    await wait(1000)
    check(count(tester, 'diamond') === 5, 'The winner has no reward')
    check(count(friend, 'diamond') === 0, 'The loser has a reward')
    check(isAtStart(tester, 0, 0.5) && isAtStart(friend, 0, 3.5), 'The players are not back')
  },

  async TntRun () {
    await buildArena('tntrun', 100, 100)
    await prepare(100)
    await run(friend, 'tntrun')
    await run(tester, 'tntrun')
    await run(tester, 'tntrun start')
    // Nobody runs, so both fall through all floors
    const winner = (await hear(/(Tester|Friend) won TNT Run/, 30))[1]
    await wait(1000)
    check(count(winner === 'Tester' ? tester : friend, 'diamond') === 5, 'The winner has no reward')
    check(isAtStart(tester, 100, 0.5) && isAtStart(friend, 100, 3.5), 'The players are not back')
  },

  async Duel () {
    await prepare(200)
    await run(tester, 'give Tester diamond_sword')
    await run(tester, 'give Friend dirt 7')
    await run(friend, 'duel Tester')
    await hear(/Friend challenges you/)
    await run(tester, 'duel accept Friend')
    await hit(tester, friend) // Too early, so it does nothing
    await wait(500)
    check(friend.health === 20, 'The fight began too early')
    await hear(/Fight!/, 10)
    for (let i = 0; i < 15 && !heard.some(line => /won the duel/.test(line)); i++) {
      await run(tester, `tp Friend 200.5 ${GROUND} 2.5`) // Hits push them away
      await hit(tester, friend)
      await wait(700)
    }
    await hear(/Tester won the duel against Friend/)
    await wait(500)
    check(friend.health === 20, 'The loser is not healthy again: ' + friend.health)
    check(count(friend, 'dirt') === 7, 'The loser lost items')
  },

  async HotPotato () {
    await prepare(300)
    await run(friend, 'hotpotato')
    await run(tester, 'hotpotato')
    await run(tester, 'hotpotato start')
    const first = (await hear(/(Tester|Friend) has the hot potato!/))[1]
    const [holder, other] = first === 'Tester' ? [tester, friend] : [friend, tester]
    heard = []
    await hit(holder, other)
    await hear(new RegExp(other.username + ' has the hot potato!'))
    check(other.health === 20, 'The hit hurt')
    await hear(new RegExp(`The potato exploded! ${other.username} is out`), 35)
    await hear(new RegExp(holder.username + ' won Hot Potato'))
    await wait(500)
    check(count(holder, 'diamond') === 5, 'The winner has no reward')
  },

  async SnowFight () {
    await prepare(400)
    await run(tester, 'snowfight start')
    check(count(tester, 'snowball') === 16 && count(friend, 'snowball') === 16, 'The snowballs are missing')
    await tester.equip(tester.inventory.items().find(item => item.name === 'snowball'), 'hand')
    await tester.lookAt(friend.entity.position.offset(0, 1.2, 0), true)
    await wait(300)
    tester.activateItem()
    await hear(/You hit Friend! Points: 1/)
    await wait(500)
    check(count(tester, 'snowball') === 17, 'There are no snowballs for the hit')
    await run(tester, 'snowfight stop')
    await hear(/The snowball fight was stopped/)
  },

  async OneArrow () {
    await prepare(500)
    await run(tester, `tp Tester 520.5 ${GROUND} 0.5`)
    await run(tester, 'onearrow addspawn')
    await run(tester, `tp Tester 500.5 ${GROUND} 0.5`)
    await wait(500)
    await run(friend, 'onearrow')
    await run(tester, 'onearrow')
    await run(tester, 'onearrow start')
    await hear(/Every arrow kills/)
    await run(tester, `tp Tester 520.5 ${GROUND} 0.5`)
    await run(tester, `tp Friend 520.5 ${GROUND} 6.5`)
    await wait(1000)
    check(tester.heldItem?.name === 'bow' && count(tester, 'arrow') === 1, 'The weapons are missing')
    await tester.lookAt(friend.entity.position.offset(0, 1.3, 0), true)
    await wait(300)
    tester.activateItem()
    await wait(1300)
    tester.deactivateItem()
    await hear(/Tester has 1 of 10 kills/)
    await wait(2000)
    check(count(tester, 'arrow') === 1, 'There is no new arrow for the kill')
    check(count(friend, 'bow') === 1 && count(friend, 'arrow') === 1, 'Friend has no weapons after the respawn')
    await run(tester, 'onearrow stop')
    await wait(1000)
    check(tester.inventory.items().length === 0 && friend.inventory.items().length === 0, 'The weapons are still there')
    check(isAtStart(tester, 500, 0.5) && isAtStart(friend, 500, 3.5), 'The players are not back')
  },

  async GunGame () {
    await prepare(600)
    await run(tester, `tp Tester 620.5 ${GROUND} 0.5`)
    await run(tester, 'gungame addspawn')
    await run(tester, `tp Tester 600.5 ${GROUND} 0.5`)
    await wait(500)
    await run(friend, 'gungame')
    await run(tester, 'gungame')
    await run(tester, 'gungame start')
    await hear(/Every kill gives you the next weapon/)
    await wait(500)
    check(tester.heldItem?.name === 'netherite_sword', 'The first weapon is ' + tester.heldItem?.name)
    for (let i = 0; i < 12 && tester.heldItem?.name === 'netherite_sword'; i++) {
      await run(tester, `tp Tester 620.5 ${GROUND} 0.5`)
      await run(tester, `tp Friend 620.5 ${GROUND} 2.5`)
      await hit(tester, friend)
      await wait(700)
    }
    check(tester.heldItem?.name === 'diamond_sword', 'The weapon after the kill is ' + tester.heldItem?.name)
    await wait(1500)
    check(friend.heldItem?.name === 'netherite_sword', 'Friend has no weapon after the respawn')
    check(friend.entity.position.distanceTo(new Vec3(620.5, GROUND, 0.5)) < 4, 'Friend is not back in the game')
    await run(tester, 'gungame stop')
    await wait(1000)
    check(tester.inventory.items().length === 0 && friend.inventory.items().length === 0, 'The weapons are still there')
    check(isAtStart(tester, 600, 0.5) && isAtStart(friend, 600, 3.5), 'The players are not back')
  },

  async KingOfTheHill () {
    await prepare(700)
    await run(tester, 'koth sethill')
    await run(tester, 'koth start')
    await hear(/King of the Hill has started/)
    await waitFor(() => /contested/.test(barOf(friend)?.title), 'Two players on the hill are no fight')
    await run(tester, `tp Friend 720.5 ${GROUND} 0.5`)
    const begin = Date.now()
    await waitFor(() => /Tester holds the hill/.test(barOf(friend)?.title), 'Tester does not hold the hill')
    await hear(/Tester is the King of the Hill/, 75)
    check(Date.now() - begin > 55000, 'Tester won too early')
    await wait(500)
    check(count(tester, 'diamond') === 8 && count(tester, 'golden_apple') === 4, 'The winner has no reward')
    check(!barOf(friend), 'The bar is still there')
  },

  async CaptureTheFlag () {
    await prepare(800)
    for (const [team, x] of [['red', 820], ['blue', 828]]) {
      await run(tester, `tp Tester ${x}.5 ${GROUND} 0.5`)
      await wait(300)
      await run(tester, 'ctf setflag ' + team)
    }
    await run(tester, `tp Tester 800.5 ${GROUND} 0.5`)
    await wait(500)
    await run(friend, 'ctf')
    await run(tester, 'ctf')
    await run(tester, 'ctf start')
    await wait(1000)
    // The teams are random
    const isRed = tester.entity.position.x < 824
    const [own, other] = isRed ? [820.5, 828.5] : [828.5, 820.5]
    check(Math.abs(tester.entity.position.x - own) < 1, 'Tester is not at a flag: ' + tester.entity.position)
    await run(tester, `tp Friend 824.5 ${GROUND} 8.5`)
    for (let i = 1; i <= 3; i++) {
      heard = []
      await walk(tester, other, 0.5)
      await hear(/Tester took the flag/)
      await wait(200)
      check(tester.blockAt(new Vec3(other, GROUND, 0.5)).name === 'air', 'The flag is still there')
      // After the last point the game is over, so Tester must not walk on
      await walk(tester, own, 0.5, 8, /scored for team/)
      await hear(isRed ? new RegExp(`Red ${i} : 0 Blue`) : new RegExp(`Red 0 : ${i} Blue`))
    }
    await hear(/Team .*(Red|Blue).* won Capture the Flag/)
    await wait(1000)
    check(count(tester, 'diamond') === 3 && count(friend, 'diamond') === 0, 'The wrong player has the reward')
    check(isAtStart(tester, 800, 0.5) && isAtStart(friend, 800, 3.5), 'The players are not back')
  },

  async RedLight () {
    await prepare(900)
    await run(tester, 'redlight setstart')
    await run(tester, `tp Tester 900.5 ${GROUND} 25.5`)
    await wait(300)
    await run(tester, 'redlight setfinish')
    await run(friend, 'redlight')
    await run(tester, 'redlight')
    await run(tester, 'redlight start')
    await wait(500)
    check(isAtStart(tester, 900, 0.5) && isAtStart(friend, 900, 0.5), 'The players are not at the start')
    const color = () => barOf(friend)?.color
    // Friend runs too early
    await walk(friend, 904.5, 0.5, 1.8)
    await waitFor(() => color() === 'red', 'The light never gets red', 8)
    await wait(1200)
    friend.setControlState('forward', true)
    await hear(/You moved! Back to the start/)
    friend.clearControlStates()
    await wait(500)
    check(isAtStart(friend, 900, 0.5), 'Friend is not back at the start')
    heard = []
    // Tester does it right
    for (let i = 0; i < 1200 && !heard.some(line => /won Red Light/.test(line)); i++) {
      await tester.lookAt(new Vec3(900.5, GROUND + 1.6, 26), true)
      tester.setControlState('forward', color() === 'green')
      await wait(50)
    }
    tester.clearControlStates()
    await hear(/Tester won Red Light, Green Light/)
    check(!heard.some(line => /You moved/.test(line)), 'Tester stopped too late')
    await wait(500)
    check(count(tester, 'diamond') === 3, 'The winner has no reward')
  },

  async BlockParty () {
    await buildArena('blockparty', 1000, 100)
    await prepare(1000)
    await run(friend, 'blockparty')
    await run(tester, 'blockparty')
    await run(tester, 'blockparty start')
    const isOver = () => heard.some(line => /won Block Party/.test(line))
    // Friend never runs, but can be lucky for some rounds
    for (let round = 1; round <= 12 && !isOver(); round++) {
      const color = (await hear(new RegExp(`Round ${round}: ([A-Z ]+)`), 8))[1].trim().toLowerCase().replace(' ', '_')
      await wait(300)
      const block = tester.findBlock({ matching: block => block.name === color + '_wool', maxDistance: 20 })
      check(block, 'There is no block for ' + color)
      await walk(tester, block.position.x + 0.5, block.position.z + 0.5, 4)
      for (let i = 0; i < 90 && !isOver() && !heard.some(line => line.includes(`Round ${round + 1}:`)); i++) await wait(100)
    }
    await hear(/Friend fell and is out/)
    await hear(/Tester won Block Party/)
    await wait(1000)
    check(count(tester, 'diamond') === 5, 'The winner has no reward')
    check(isAtStart(tester, 1000, 0.5) && isAtStart(friend, 1000, 3.5), 'The players are not back')
  },

  async HideAndSeek () {
    await prepare(1100)
    await run(friend, 'hideandseek')
    await run(tester, 'hideandseek')
    await run(tester, 'hideandseek start')
    const [seeker, hider] = (await hear(/(Tester|Friend) is the seeker/))[1] === 'Tester' ? [tester, friend] : [friend, tester]
    const before = seeker.entity.position.clone()
    await walk(seeker, 1105.5, before.z, 2)
    await wait(500)
    check(seeker.entity.position.distanceTo(before) < 0.5, 'The seeker can walk while the others hide')
    await hit(seeker, hider)
    await hear(/The search begins!/, 35)
    check(!heard.some(line => /was found/.test(line)), 'Somebody was found too early')
    await run(tester, `tp ${seeker.username} 1100.5 ${GROUND} 0.5`)
    await run(tester, `tp ${hider.username} 1100.5 ${GROUND} 2.5`)
    await hit(seeker, hider)
    await hear(new RegExp(hider.username + ' was found!'))
    await hear(new RegExp(seeker.username + ' won Hide and Seek'))
    await wait(500)
    check(hider.health === 20, 'The hit hurt')
    check(count(seeker, 'diamond') === 3, 'The winner has no reward')
  },

  async MobArena () {
    await prepare(1200)
    await run(tester, 'mobarena set')
    await run(friend, 'mobarena')
    await run(tester, 'mobarena')
    await run(tester, 'mobarena start')
    const monsters = () => Object.values(tester.entities).filter(entity => /^(zombie|skeleton|spider)$/.test(entity.name)).length
    for (const wave of [1, 2]) {
      await hear(new RegExp(`Wave ${wave} of 10!`), 10)
      await waitFor(() => monsters() >= wave + 4, `There are ${monsters()} monsters in wave ${wave}`)
      await run(tester, 'kill @e[type=!player]')
      await hear(new RegExp(`Wave ${wave} is over`))
      await wait(300)
      check(count(tester, 'emerald') === wave && count(friend, 'emerald') === wave, 'The reward for the wave is missing')
    }
    await hear(/Wave 3 of 10!/, 10)
    await run(tester, 'mobarena stop')
    await wait(1000)
    check(monsters() === 0, 'The monsters are still there')
    check(isAtStart(tester, 1200, 0.5) && isAtStart(friend, 1200, 3.5), 'The players are not back')
  },

  async LaserTag () {
    await prepare(1600)
    await run(friend, 'lasertag')
    await run(tester, 'lasertag')
    await run(tester, 'lasertag start')
    await wait(500)
    for (const bot of [tester, friend]) {
      bot.setQuickBarSlot(0)
      check(bot.heldItem?.name === 'blaze_rod', bot.username + ' has no laser')
    }
    await run(tester, `tp Friend 1600.5 ${GROUND} 20.5`)
    await wait(500)
    await tester.lookAt(friend.entity.position.offset(0, 5, 0), true) // Above the head
    await wait(200)
    tester.activateItem()
    await wait(1000)
    check(!heard.some(line => /You hit/.test(line)), 'The laser hits everything')
    await tester.lookAt(friend.entity.position.offset(0, 1.2, 0), true)
    await wait(200)
    tester.activateItem()
    await hear(/You hit Friend! Points: 1/)
    check(friend.health === 20, 'The laser hurt')
    await friend.lookAt(tester.entity.position.offset(0, 1.2, 0), true)
    friend.activateItem()
    await hear(/You were hit and cannot shoot yet/)
    await run(friend, 'lasertag stop')
    await wait(500)
    check(tester.inventory.items().length === 0 && friend.inventory.items().length === 0, 'The lasers are still there')
  },

  async Sumo () {
    await buildArena('sumo', 1700, 100)
    await prepare(1700)
    await run(friend, 'sumo')
    await run(tester, 'sumo')
    await run(tester, 'sumo start')
    await wait(1000)
    check(Math.abs(friend.entity.position.y - 100) < 0.1, 'Friend is not in the arena: ' + friend.entity.position)
    const isOver = () => heard.some(line => /is out/.test(line))
    for (let i = 0; i < 400 && !isOver(); i++) {
      const target = tester.nearestEntity(entity => entity.username === 'Friend')
      if (target) {
        const distance = target.position.distanceTo(tester.entity.position)
        await tester.lookAt(target.position.offset(0, 1.2, 0), true)
        tester.setControlState('forward', distance > 2)
        if (distance < 3 && i % 12 === 0) tester.attack(target)
      }
      check(friend.health === 20, 'The hit hurt')
      await wait(50)
    }
    tester.clearControlStates()
    await hear(/Friend fell and is out/)
    await hear(/Tester won Sumo/)
    await wait(1000)
    check(count(tester, 'diamond') === 5, 'The winner has no reward')
    check(isAtStart(tester, 1700, 0.5) && isAtStart(friend, 1700, 3.5), 'The players are not back')
  },

  async AnvilRain () {
    await buildArena('anvilrain', 1800, 100)
    await prepare(1800)
    await run(friend, 'anvilrain')
    await run(tester, 'anvilrain')
    await run(tester, 'anvilrain start')
    // Nobody runs
    const loser = (await hear(/(Tester|Friend) was hit by an anvil and is out/, 30))[1]
    const winner = loser === 'Tester' ? friend : tester
    await hear(new RegExp(winner.username + ' won Anvil Rain'))
    await wait(1000)
    check(tester.health === 20 && friend.health === 20, 'The anvil hurt')
    check(count(winner, 'diamond') === 5, 'The winner has no reward')
    check(isAtStart(tester, 1800, 0.5) && isAtStart(friend, 1800, 3.5), 'The players are not back')
    const left = tester.findBlock({ matching: block => block.name === 'anvil', maxDistance: 60 })
    check(!left, 'There is still an anvil')
  },

  async TicTacToe () {
    await prepare(1300)
    await run(friend, 'tictactoe Tester')
    await hear(/Friend wants to play/)
    await run(tester, 'tictactoe accept')
    await waitFor(() => tester.currentWindow && friend.currentWindow, 'The board did not open')
    const nameAt = slot => tester.currentWindow.slots[slot]?.name
    await tester.clickWindow(3, 0, 0) // It is not their turn
    await wait(500)
    check(nameAt(3) === 'white_stained_glass_pane', 'Tester played before Friend')
    for (const [bot, slot] of [[friend, 3], [tester, 12], [friend, 4], [tester, 13], [friend, 5]]) {
      await bot.clickWindow(slot, 0, 0)
      await wait(400)
      check(nameAt(slot) === (bot === friend ? 'red_concrete' : 'blue_concrete'), `Field ${slot} is ${nameAt(slot)}`)
    }
    await hear(/Friend won!/)
    await waitFor(() => !tester.currentWindow && !friend.currentWindow, 'The board did not close')
    await wait(500)
    check(tester.inventory.items().length === 0 && friend.inventory.items().length === 0, 'Somebody took a part of the board')
  },

  async Trade () {
    await prepare(1400)
    await run(tester, 'item replace entity Tester hotbar.0 with diamond 3')
    await run(tester, 'item replace entity Friend hotbar.0 with emerald 5')
    await run(friend, 'trade Tester')
    await hear(/Friend wants to trade/)
    await run(tester, 'trade Friend')
    await waitFor(() => tester.currentWindow && friend.currentWindow, 'The trade did not open')
    const hotbar = 81
    // Friend asked, so the left side belongs to them
    for (const [bot, slot] of [[friend, 0], [tester, 5]]) {
      await bot.clickWindow(hotbar, 0, 0)
      await wait(300)
      await bot.clickWindow(slot, 0, 0)
      await wait(300)
    }
    check(tester.currentWindow.slots[0]?.name === 'emerald', 'Tester does not see the emeralds')
    await tester.clickWindow(0, 0, 0) // These still belong to Friend
    await wait(300)
    check(tester.currentWindow.slots[0]?.name === 'emerald', 'Tester took the emeralds without a trade')
    await friend.clickWindow(45, 0, 0)
    await hear(/The items just changed/)
    await wait(2200)
    await friend.clickWindow(45, 0, 0)
    await tester.clickWindow(53, 0, 0)
    await hear(/The trade is done/)
    await wait(1000)
    check(count(tester, 'emerald') === 5 && count(tester, 'diamond') === 0, 'Tester has the wrong items')
    check(count(friend, 'diamond') === 3 && count(friend, 'emerald') === 0, 'Friend has the wrong items')
  },

  async Tpa () {
    await prepare(1500)
    await run(tester, `tp Friend 1530.5 ${GROUND} 0.5`)
    await wait(1500)
    await run(friend, 'tpa Tester')
    await hear(/Friend wants to teleport to you/)
    await run(tester, 'tpaccept')
    await hear(/Do not move for 3 seconds/)
    await walk(friend, 1532.5, 0.5, 1)
    await hear(/You moved, so you stay here/)
    await wait(3500)
    check(friend.entity.position.x > 1525, 'Friend was teleported after moving')
    heard = []
    await run(friend, 'tpa Tester')
    await run(tester, 'tpaccept')
    await hear(/Do not move for 3 seconds/)
    await wait(4000)
    check(isAtStart(friend, 1500, 0.5), 'Friend was not teleported: ' + friend.entity.position)
  }
}

function join (username) {
  const bot = mineflayer.createBot({ host: '127.0.0.1', username, version, auth: 'offline' })
  bot.on('messagestr', text => {
    heard.push(text)
    console.log(`  ${username} hears: ${text}`)
  })
  bot.on('kicked', reason => fail(`${username} was kicked: ${JSON.stringify(reason)}`))
  bot.on('error', error => fail(`${username} lost the connection: ${error}`))
  return new Promise(resolve => bot.once('spawn', () => resolve(bot)))
}

function fail (message) {
  console.log('[ERROR]: ' + message)
  process.exit(1)
}

async function main () {
  tester = await join('Tester')
  friend = await join('Friend')
  await wait(3000)
  await run(tester, `gamerule ${version === '1.21.11' ? 'spawn_mobs' : 'doMobSpawning'} false`)
  for (const [name, play] of Object.entries(games)) {
    console.log('TEST ' + name)
    heard = []
    try {
      await play()
      console.log('PASSED ' + name)
    } catch (error) {
      console.log(`[ERROR]: ${name}: ${error.message}`)
    }
  }
  tester.quit()
  friend.quit()
  console.log('FINISHED')
  await wait(1000)
  process.exit(0)
}

main()
