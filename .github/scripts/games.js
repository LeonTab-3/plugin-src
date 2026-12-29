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
  await run(tester, 'gamerule doMobSpawning false')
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
