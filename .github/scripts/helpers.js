// What the tests in play.js and items.js need. They use the player as the global variable "bot".
const mineflayer = require('mineflayer')
const { Vec3 } = require('vec3')
const repairSpeed = require('./speed')

const version = process.argv[2]
const GROUND = -59 // Where somebody stands in the flat world
const wait = millis => new Promise(resolve => setTimeout(resolve, millis))

// 1.21.11 gave all rules new names
const RULES = {
  doMobSpawning: 'spawn_mobs',
  doMobLoot: 'mob_drops',
  naturalRegeneration: 'natural_health_regeneration',
  fallDamage: 'fall_damage',
  doDaylightCycle: 'advance_time'
}
const rule = name => version === '1.21.11' ? RULES[name] : name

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
  await run(`gamerule ${rule('naturalRegeneration')} false`)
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

const isOld = version.startsWith('1.20')
const isNew = !isOld && version.startsWith('1.21.') && Number(version.split('.')[2]) >= 5 // 1.21.5 changed how names are written
const text = name => isNew ? `"${name}"` : `'"${name}"'`
const has = item => `@a[name=Tester,nbt={Inventory:[{id:"minecraft:${item}"}]}]`
const withEffect = (who, effect) => `${who.replace(']', '')},nbt={active_effects:[{id:"minecraft:${effect}"}]}]`
const stack = (item, amount) => `{id:"minecraft:${item}",${isOld ? `Count:${amount}b` : `count:${amount}`}}`

// Since 1.21.5 the armor and the other hand are no part of the inventory any more
const SLOTS = { head: '103b', offhand: '-106b' }
const wears = (slot, item) => isNew
  ? `@a[name=Tester,nbt={equipment:{${slot}:${item}}}]`
  : `@a[name=Tester,nbt={Inventory:[${item.replace('{', `{Slot:${SLOTS[slot]},`)}]}]`

/** Waits until the server agrees. The condition is like in the command /execute. */
async function until (condition, message, seconds = 3) {
  for (let i = 0; i < seconds * 2; i++) {
    if (await isTrue(condition)) return
    await wait(500)
  }
  throw new Error(message)
}

async function useOtherHand (item, amount = 1) {
  await run(`item replace entity Tester weapon.offhand with ${item} ${amount}`)
}

/** Gives a block that already has this name, like from an anvil. */
async function giveNamed (item, name) {
  await give(item, `{display:{Name:${text(name)}}}`, `[custom_name=${text(name)}]`)
}

async function writeSign (x, y, z, ...lines) {
  await give('oak_sign')
  await placeOn(x, y - 1, z)
  bot.updateSign(bot.blockAt(new Vec3(x, y, z)), lines.join('\n'))
  await wait(700)
}

/** A cow or something else that does not move. */
async function summon (type, x, z, data = '') {
  await run(`summon ${type} ${x} ${GROUND} ${z} {NoAI:1b,Silent:1b${data}}`)
  await expect(`@e[type=${type}]`, 'There is no ' + type)
}

/** Does something and waits for a message with this text. */
async function hears (text, action) {
  const heard = []
  const listen = message => heard.push(message)
  bot.on('messagestr', listen)
  try {
    await action()
    await wait(700)
  } finally {
    bot.removeListener('messagestr', listen)
  }
  if (!heard.some(message => message.includes(text))) throw new Error('This message is missing: ' + text)
}

async function play (tests) {
  const bot = global.bot = mineflayer.createBot({ host: '127.0.0.1', username: 'Tester', version, auth: 'offline' })
  bot.on('messagestr', text => console.log('  ' + text))
  bot.on('kicked', reason => fail('The player was kicked: ' + JSON.stringify(reason)))
  bot.on('error', error => fail('The player lost the connection: ' + error))
  await new Promise(resolve => bot.once('spawn', resolve))
  repairSpeed(bot, version)
  await wait(3000)
  await run(`gamerule ${rule('doMobLoot')} false`)
  await run(`gamerule ${rule('doMobSpawning')} false`)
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
    await run(`gamerule ${rule('naturalRegeneration')} true`)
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
  GROUND, Vec3, clickBlock, clickEntity, dig, exists, expect, give, giveMarked, giveNamed, giveSpecial, goTo, has,
  hears, hit, hurt, isOld, isTrue, lookAhead, placeOn, play, rule, run, shoot, stack, summon, text, until,
  useOtherHand, version, wait, wears, withEffect, writeSign
}
