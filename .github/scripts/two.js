// What the tests with two players need. The players are the global variables "tester" and "friend".
/* global tester, friend */
const mineflayer = require('mineflayer')
const prismarineChat = require('prismarine-chat')
const { Vec3 } = require('vec3')
const repairSpeed = require('./speed')

const version = process.argv[2]
const GROUND = -59 // Where somebody stands in the flat world
const wait = millis => new Promise(resolve => setTimeout(resolve, millis))
const heard = [] // What the server said to both players since the current test began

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

/** Nobody always has ten hearts, because some plugins change that. */
async function staysHealthy (bot, action, message) {
  const before = bot.health
  await action()
  await wait(500)
  check(bot.health >= before, `${message}: ${before} became ${bot.health}`)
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

/** The message can be a function if it says what is there in the end. */
async function waitFor (condition, message, seconds = 5) {
  for (let i = 0; i < seconds * 20; i++) {
    if (condition()) return
    await wait(50)
  }
  throw new Error(typeof message === 'function' ? message() : message)
}

function join (username) {
  const bot = mineflayer.createBot({ host: '127.0.0.1', username, version, auth: 'offline' })
  bot.heard = [] // Only what this player heard
  bot.on('messagestr', text => {
    heard.push(text)
    bot.heard.push(text)
    console.log(`  ${username} hears: ${text}`)
  })
  // Mineflayer leaves out the name of the player and what plugins changed
  bot._client.on('playerChat', data => {
    const ChatMessage = prismarineChat(bot.registry)
    const read = text => new ChatMessage(typeof text === 'string' ? JSON.parse(text) : text).toString()
    const text = data.unsignedContent ? read(data.unsignedContent) : data.plainMessage
    const line = `<${data.senderName ? read(data.senderName) : ''}> ${text}`
    heard.push(line)
    bot.heard.push(line)
    console.log(`  ${username} hears: ${line}`)
  })
  bot.on('kicked', reason => fail(`${username} was kicked: ${JSON.stringify(reason)}`))
  bot.on('error', error => fail(`${username} lost the connection: ${error}`))
  return new Promise(resolve => bot.once('spawn', () => {
    repairSpeed(bot, version)
    resolve(bot)
  }))
}

function fail (message) {
  console.log('[ERROR]: ' + message)
  process.exit(1)
}

/** Runs all tests, which are functions with their names. Tester uses this command before that. */
async function playTogether (tests, setup = null) {
  global.tester = await join('Tester')
  global.friend = await join('Friend')
  await wait(3000)
  await run(tester, `gamerule ${version === '1.21.11' ? 'spawn_mobs' : 'doMobSpawning'} false`)
  if (setup) await run(tester, setup)
  for (const [name, test] of Object.entries(tests)) {
    console.log('TEST ' + name)
    heard.length = tester.heard.length = friend.heard.length = 0
    try {
      await test()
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

module.exports = {
  GROUND, Vec3, barOf, buildArena, check, count, hear, heard, hit, isAtStart, playTogether, prepare, run, staysHealthy, version, wait,
  waitFor, walk
}
