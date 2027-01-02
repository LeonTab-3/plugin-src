// What the tests in play.js and items.js need. They use the player as the global variable "bot".
const mineflayer = require('mineflayer')
const { Vec3 } = require('vec3')

const version = process.argv[2]
const GROUND = -59 // Where somebody stands in the flat world
const wait = millis => new Promise(resolve => setTimeout(resolve, millis))

async function run (command) {
  bot.chat('/' + command)
  await wait(300)
}

/** Asks the server, for example: block 1 2 3 stone */
async function isTrue (condition) {
  const answer = bot.awaitMessage(/Test (passed|failed)/i)
  bot.chat(`/execute if ${condition}`)
  const text = await Promise.race([answer, wait(5000)])
  if (text === undefined) throw new Error('The server did not answer: ' + condition)
  return /passed/i.test(text)
}

/** Whether the server finds an entity like this. */
async function exists (selector) {
  return isTrue('entity ' + selector)
}

async function expect (selector, message) {
  for (let i = 0; i < 10; i++) {
    if (await exists(selector)) return
    await wait(300)
  }
  throw new Error(message)
}

async function goTo (x, y, z) {
  await run(`tp Tester ${x} ${y} ${z} 0 0`)
  await wait(700) // The blocks have to arrive
}

/** Gives an item and holds it. The old and the new versions write its data differently. */
async function give (item, oldData = '', newData = '') {
  await run('clear Tester')
  await run(`give Tester ${item}${version.startsWith('1.20') ? oldData : newData}`)
  bot.setQuickBarSlot(0)
  await wait(300)
  if (!bot.heldItem) throw new Error('The item did not arrive')
}

/** Gives an item that the plugin recognizes by this mark. */
async function giveMarked (item, mark, value = '1b') {
  const values = `PublicBukkitValues:{"${mark}":${value}}`
  await give(item, `{${values}}`, `[custom_data={${values}}]`)
}

async function dig (x, y, z) {
  // Mineflayer can't read the enchantments of 1.21 and fails to compute the dig time
  bot.heldItem?.componentMap?.delete('enchantments')
  await bot.dig(bot.blockAt(new Vec3(x, y, z)), true, new Vec3(0, 0, -1))
  await wait(500)
}

/** Places the item in the hand on top of this block. */
async function placeOn (x, y, z) {
  await bot.placeBlock(bot.blockAt(new Vec3(x, y, z)), new Vec3(0, 1, 0))
  await wait(500)
}

async function clickBlock (x, y, z) {
  await bot.activateBlock(bot.blockAt(new Vec3(x, y, z)), new Vec3(0, 1, 0))
  await wait(500)
}

async function clickEntity (name, sneaking) {
  const target = bot.nearestEntity(entity => entity.name === name)
  if (!target) throw new Error('There is no ' + name)
  await bot.lookAt(target.position.offset(0, 0.7, 0), true)
  // The function of mineflayer always says that the player is not sneaking
  bot._client.write('use_entity', { target: target.id, mouse: 0, hand: 0, sneaking })
  await wait(500)
}

/** Gives an item with the command of its plugin and holds it. */
async function giveSpecial (command) {
  await run('clear Tester')
  await run(command)
  bot.setQuickBarSlot(0)
  await wait(300)
  if (!bot.heldItem) throw new Error('The command did not give the item')
}

/** Looks to the south, where the tests build everything. A negative number looks down. */
async function lookAhead (up = 0) {
  await bot.look(Math.PI, up, true)
  await wait(300)
}

/** Takes this much health, and nothing heals the player until the next test. */
async function hurt (damage) {
  await run('gamerule naturalRegeneration false')
  await run('effect give Tester instant_health 1 10')
  await wait(700)
  await run(`damage Tester ${damage}`)
  await wait(500)
  if (bot.health > 20 - damage) throw new Error('The player is not hurt: ' + bot.health)
}

async function hit (name) {
  const target = bot.nearestEntity(entity => entity.name === name)
  if (!target) throw new Error('There is no ' + name)
  await bot.lookAt(target.position.offset(0, 0.7, 0), true)
  await wait(700) // The full strength of the weapon
  bot.attack(target)
  await wait(500)
}

/** Shoots with the bow in the hand. */
async function shoot () {
  bot.activateItem()
  await wait(1300)
  bot.deactivateItem()
}

async function play (tests) {
  const bot = global.bot = mineflayer.createBot({ host: '127.0.0.1', username: 'Tester', version, auth: 'offline' })
  bot.on('messagestr', text => console.log('  ' + text))
  bot.on('kicked', reason => fail('The player was kicked: ' + JSON.stringify(reason)))
  bot.on('error', error => fail('The player lost the connection: ' + error))
  await new Promise(resolve => bot.once('spawn', resolve))
  await wait(3000)
  await run('gamerule doMobLoot false')
  await run('gamerule doMobSpawning false')
  for (const [name, test] of Object.entries(tests)) {
    console.log('TEST ' + name)
    try {
      await test()
      console.log('PASSED ' + name)
    } catch (error) {
      console.log(`[ERROR]: ${name}: ${error.message}`)
    }
    bot.clearControlStates()
    await run('kill @e[type=!player]')
    await run('gamerule naturalRegeneration true')
  }
  bot.quit()
  console.log('FINISHED')
  await wait(1000)
  process.exit(0)
}

function fail (message) {
  console.log('[ERROR]: ' + message)
  process.exit(1)
}

module.exports = {
  GROUND, Vec3, clickBlock, clickEntity, dig, exists, expect, give, giveMarked,
  giveSpecial, goTo, hit, hurt, isTrue, lookAhead, placeOn, play, run, shoot, version, wait
}
