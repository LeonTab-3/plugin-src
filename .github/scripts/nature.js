// A player meets animals and monsters and uses plugins that change the world. The settings are in server-test.py.
/* global bot */
const {
  GROUND, Vec3, clickBlock, clickEntity, dig, exists, expect, give, giveSpecial, goTo, has, hears, hit,
  isOld, isTrue, lookAhead, placeOn, play, run, stack, summon, until, wait, withEffect
} = require('./helpers')

let x = 0

/** Every test has its own place. */
async function nextPlace () {
  x += 32
  await goTo(x + 0.5, GROUND, 10.5)
}

/** The number in the answer of the server, for example the health of a cow. */
async function read (selector, path) {
  const answer = bot.awaitMessage(/has the following entity data: /)
  bot.chat(`/data get entity ${selector} ${path}`)
  const text = await Promise.race([answer, wait(5000)])
  if (text === undefined) throw new Error('There is no answer for ' + path)
  return parseFloat(text.split('data: ')[1])
}

/** Does something and waits for a text above the hotbar. */
async function sees (text, action, seconds = 3) {
  const seen = []
  const listen = message => seen.push(message.toString())
  bot.on('actionBar', listen)
  try {
    await action()
    for (let i = 0; i < seconds * 5; i++) {
      if (seen.some(message => message.includes(text))) return
      await wait(200)
    }
  } finally {
    bot.removeListener('actionBar', listen)
  }
  throw new Error(`Above the hotbar was only "${[...new Set(seen)].join('", "')}"`)
}

/** Opens a block or a menu of a plugin. */
async function opens (action) {
  await action()
  for (let i = 0; i < 10 && !bot.currentWindow; i++) await wait(200)
  if (!bot.currentWindow) throw new Error('The menu did not open')
  return bot.currentWindow
}

/** Puts both things from the first two places of the hotbar into an anvil and takes the result. */
async function useAnvil () {
  await run(`setblock ${x} ${GROUND} 13 anvil`)
  const anvil = await opens(() => clickBlock(x, GROUND, 13))
  for (const slot of [30, 31]) {
    await bot.clickWindow(slot, 0, 1)
    await wait(300)
  }
  await wait(500) // The plugins change the price one moment later
  await bot.clickWindow(2, 0, 1)
  await wait(500)
  bot.closeWindow(anvil)
}

/** Whether the player has this item with exactly this data. */
async function holds (item, oldData, newData) {
  const answer = bot.awaitMessage(/(Found|No items were found)/)
  bot.chat(`/clear Tester ${item}${isOld ? oldData : newData} 0`)
  const text = await Promise.race([answer, wait(5000)])
  return text !== undefined && text.startsWith('Found')
}

const owner = async type => run(`data modify entity @e[type=${type},limit=1] Owner set from entity Tester UUID`)

const tests = {
  async AntiGrief () {
    await nextPlace()
    await run(`fill ${x - 2} ${GROUND} 24 ${x + 2} ${GROUND} 24 glass`)
    await run(`summon creeper ${x}.5 ${GROUND} 22.5 {NoAI:1b,ignited:1b,Fuse:10}`)
    await wait(2000)
    if (await exists('@e[type=creeper]')) throw new Error('The creeper did not explode')
    await until(`block ${x} ${GROUND} 24 glass`, 'The creeper broke the glass')
    await until(`block ${x} ${GROUND - 1} 22 grass_block`, 'There is a hole in the ground')
  },

  async Back () {
    await nextPlace()
    await goTo(x + 0.5, GROUND, 60.5)
    await run('back')
    await wait(4000)
    await expect(`@a[name=Tester,x=${x}.5,y=${GROUND},z=10.5,distance=..1]`, 'The player is not back')
    await run('kill Tester')
    await wait(3000)
    await run('back')
    await wait(4000)
    await expect(`@a[name=Tester,x=${x}.5,y=${GROUND},z=10.5,distance=..1]`, 'The player is not where they died')
  },

  async Backpack () {
    await nextPlace()
    await give('diamond', ' 5', ' 5')
    const pack = await opens(() => run('backpack'))
    await bot.clickWindow(pack.inventoryStart + 27, 0, 1)
    await wait(300)
    bot.closeWindow(pack)
    await wait(500)
    await run('kill Tester')
    await wait(3000)
    const again = await opens(() => run('backpack'))
    await wait(300)
    const item = again.slots[0]
    bot.closeWindow(again)
    if (item?.name !== 'diamond' || item.count !== 5) throw new Error('The diamonds are not in the backpack')
  },

  async Bleeding () {
    await nextPlace()
    await summon('iron_golem', `${x}.5`, 13)
    await give('wooden_axe')
    await hit('iron_golem')
    await wait(700)
    const before = await read('@e[type=iron_golem,limit=1]', 'Health')
    await wait(3000)
    const after = await read('@e[type=iron_golem,limit=1]', 'Health')
    if (before === 100 || after >= before) throw new Error(`There is no wound: ${before} and ${after}`)
  },

  async BoatHome () {
    await nextPlace()
    await give('oak_boat')
    await bot.look(Math.PI, -0.9, true)
    await wait(300)
    bot.activateItem()
    await wait(700)
    const boat = bot.nearestEntity(entity => /boat/.test(entity.name))
    if (!boat) throw new Error('There is no boat')
    await run('clear Tester')
    await run('ride Tester mount @e[type=!player,limit=1]')
    await run('ride Tester dismount')
    await until('entity ' + has('oak_boat'), 'The boat did not come back')
    if (await exists('@e[type=!player,type=!item]')) throw new Error('The boat is still there too')
  },

  async BodyHeat () {
    await nextPlace()
    await run(`fillbiome ${x - 8} ${GROUND - 4} 2 ${x + 8} ${GROUND + 8} 18 snowy_plains`)
    await wait(9000)
    await hears('Your heat: -', () => run('bodyheat'))
  },

  async CaveIns () {
    await nextPlace()
    await run(`fill ${x - 1} ${GROUND} 12 ${x + 1} ${GROUND + 3} 14 stone`)
    await run(`fill ${x} ${GROUND + 1} 12 ${x} ${GROUND + 1} 13 air`)
    await give('iron_pickaxe')
    await dig(x, GROUND, 12)
    await until(`block ${x} ${GROUND + 2} 12 air`, 'The ceiling is still there', 5)
  },

  async CheapAnvil () {
    await nextPlace()
    await run('xp set Tester 39 levels')
    await run('clear Tester')
    await run('give Tester iron_sword' + (isOld ? '{RepairCost:100}' : '[repair_cost=100]'))
    await run('give Tester enchanted_book' + (isOld
      ? '{StoredEnchantments:[{id:"minecraft:unbreaking",lvl:1s}]}'
      : '[stored_enchantments={"minecraft:unbreaking":1}]'))
    await useAnvil()
    await until('entity ' + has('iron_sword'), 'The anvil did not give the sword')
    if (await exists(has('enchanted_book'))) throw new Error('The book was not used')
  },

  async ChunkLoader () {
    const place = new Vec3(3200, GROUND, 13)
    const loaded = `loaded ${place.x} ${place.y} ${place.z}`
    await goTo(3200.5, GROUND, 10.5)
    await giveSpecial('chunkloader')
    await placeOn(3200, GROUND - 1, 13)
    await goTo(4200.5, GROUND, 10.5)
    await wait(15000) // The server keeps empty chunks for a moment
    if (!await isTrue(loaded)) throw new Error('The chunk does not run')
    await goTo(3200.5, GROUND, 10.5)
    await give('diamond_pickaxe')
    await dig(3200, GROUND, 13)
    await goTo(4200.5, GROUND, 10.5)
    for (let i = 0; i < 20 && await isTrue(loaded); i++) await wait(1000)
    if (await isTrue(loaded)) throw new Error('The chunk still runs')
  },

  async CustomEnchants () {
    await nextPlace()
    await run(`setblock ${x} ${GROUND} 12 iron_ore`)
    await run('xp set Tester 40 levels')
    await give('iron_pickaxe')
    await run('cenchant smelting')
    await run('cenchant telekinesis')
    if (bot.experience.level !== 5) throw new Error('The price is wrong: ' + bot.experience.level)
    await dig(x, GROUND, 12)
    await until('entity ' + has('iron_ingot'), 'There is no ingot in the inventory')
  },

  async DamageNumbers () {
    await nextPlace()
    await summon('iron_golem', `${x}.5`, 13)
    await hit('iron_golem')
    if (!await exists('@e[type=armor_stand]')) throw new Error('There is no number')
    await wait(1500)
    if (await exists('@e[type=armor_stand]')) throw new Error('The number stays')
  },

  async EggIncubator () {
    await nextPlace()
    await run(`setblock ${x} ${GROUND} 14 campfire`)
    await run(`setblock ${x} ${GROUND + 1} 14 hay_block`)
    await run(`summon item ${x}.5 ${GROUND + 2.1} 14.5 {Item:${stack('egg', 2)},Motion:[0.0,0.0,0.0]}`)
    await until('entity @e[type=chicken]', 'No chick came out', 13)
  },

  async EntityLimit () {
    x += 32
    await goTo(x + 2.5, GROUND, 6.5)
    for (const number of [1, 2, 3, 4]) {
      await run(`summon cow ${x + number * 2} ${GROUND} 12 {NoAI:1b,Tags:["cow${number}"]}`)
    }
    await expect('@e[tag=cow3]', 'There are not even three cows')
    if (await exists('@e[tag=cow4]')) throw new Error('There are too many cows')
  },

  async ExtraRecipes () {
    await nextPlace()
    await run(`setblock ${x} ${GROUND} 13 crafting_table`)
    await give('string', ' 9', ' 9')
    const table = await opens(() => clickBlock(x, GROUND, 13))
    await bot.clickWindow(37, 0, 0)
    for (let slot = 1; slot <= 9; slot++) {
      await bot.clickWindow(slot, 1, 0)
      await wait(100)
    }
    await wait(500)
    await bot.clickWindow(0, 0, 1)
    await wait(500)
    bot.closeWindow(table)
    await until('entity ' + has('cobweb'), 'There is no cobweb')
  },

  async FastRails () {
    await nextPlace()
    await run(`fill ${x + 2} ${GROUND - 1} 12 ${x + 2} ${GROUND - 1} 60 diamond_block`)
    await run(`fill ${x + 1} ${GROUND - 1} 12 ${x + 1} ${GROUND - 1} 60 redstone_block`)
    for (const side of [x, x + 2]) {
      await run(`fill ${side} ${GROUND} 12 ${side} ${GROUND} 60 powered_rail[shape=north_south,powered=true]`)
    }
    await run(`summon minecart ${x + 2.5} ${GROUND} 13.5 {Tags:["fast"],Motion:[0.0d,0.0d,0.4d]}`)
    await run(`summon minecart ${x}.5 ${GROUND} 13.5 {Tags:["usual"],Motion:[0.0d,0.0d,0.4d]}`)
    await wait(1000)
    const usual = await read('@e[tag=usual,limit=1]', 'Pos[2]')
    const fast = await read('@e[tag=fast,limit=1]', 'Pos[2]')
    if (fast < usual + 4) throw new Error(`The cart is not faster: ${fast} and ${usual}`)
  },

  async FishTrap () {
    await nextPlace()
    await run(`fill ${x - 1} ${GROUND} 13 ${x + 1} ${GROUND + 1} 15 water`)
    const name = isOld ? '\'"Fish trap"\'' : '"Fish trap"'
    await run(`setblock ${x} ${GROUND} 14 barrel{CustomName:${name},Items:[{Slot:0b,${stack('bread', 3).slice(1)}]}`)
    await until(`data block ${x} ${GROUND} 14 Items[${stack('bread', 2)}]`, 'It caught nothing', 65)
    await run(`fill ${x - 6} ${GROUND} 8 ${x + 6} ${GROUND + 1} 20 air replace water`)
  },

  async GoodSleep () {
    await nextPlace()
    await run(`setblock ${x} ${GROUND} 13 red_bed[part=foot,facing=south]`)
    await run(`setblock ${x} ${GROUND} 14 red_bed[part=head,facing=south]`)
    await run('time set 14000')
    await clickBlock(x, GROUND, 13)
    await wait(7000)
    await expect(withEffect('@a[name=Tester]', 'speed'), 'The player did not sleep well')
    await run('effect clear Tester')
  },

  async HealthBar () {
    await nextPlace()
    await summon('cow', `${x}.5`, 13)
    await give('wooden_sword')
    await sees('6/10', () => hit('cow'))
  },

  async Homes () {
    await nextPlace()
    await run('sethome cave')
    await goTo(x + 0.5, GROUND, 60.5)
    await run('home cave')
    await wait(4000)
    await expect(`@a[name=Tester,x=${x}.5,y=${GROUND},z=10.5,distance=..1]`, 'The player is not at home')
  },

  async HorseWhistle () {
    await nextPlace()
    await summon('horse', `${x}.5`, 13, ',Tame:1b')
    await owner('horse')
    await run('ride Tester mount @e[type=horse,limit=1]')
    await run('ride Tester dismount')
    await goTo(x + 0.5, GROUND, 400.5)
    await wait(3000)
    await run('whistle')
    await expect(`@e[type=horse,x=${x}.5,y=${GROUND},z=400.5,distance=..4]`, 'The horse did not come')
  },

  async LavaFishing () {
    await nextPlace()
    await run(`fill ${x - 2} ${GROUND - 2} 13 ${x + 2} ${GROUND - 1} 18 lava`)
    await give('fishing_rod')
    await bot.look(Math.PI, -0.5, true)
    await wait(300)
    try {
      await hears('Something bites!', async () => {
        bot.activateItem()
        await wait(2500)
      })
      await hears('You caught', async () => bot.activateItem())
    } finally {
      await run(`fill ${x - 2} ${GROUND - 2} 13 ${x + 2} ${GROUND - 1} 18 stone`)
    }
  },

  async LostAndFound () {
    await nextPlace()
    await run(`summon item ${x}.5 ${GROUND} 16.5 {Item:${stack('emerald', 3)},Age:5980s,PickupDelay:32767s}`)
    await wait(2500)
    const box = await opens(() => run('lostandfound'))
    await bot.clickWindow(0, 0, 0)
    await wait(500)
    bot.closeWindow(box)
    await until('entity ' + has('emerald'), 'The emeralds are not in the box')
  },

  async MobLevels () {
    await goTo(3000.5, GROUND, 10.5)
    await summon('husk', 3000.5, 13.5)
    await expect('@e[type=husk,name="Lv. 13 Husk"]', 'The husk has no level')
  },

  async MobRadar () {
    await nextPlace()
    await summon('husk', `${x}.5`, 18)
    await giveSpecial('mobradar')
    await sees('closest: husk', () => wait(1200))
  },

  async Muffler () {
    await nextPlace()
    await run(`summon cow ${x}.5 ${GROUND} 13 {NoAI:1b}`)
    await give('red_wool')
    bot.setControlState('sneak', true)
    await wait(300)
    await clickEntity('cow', true)
    await expect('@e[type=cow,nbt={Silent:1b}]', 'The cow is not silent')
    if (bot.heldItem) throw new Error('The wool was not used')
  },

  async OreGenerator () {
    await nextPlace()
    await run(`fill ${x - 12} ${GROUND - 1} 12 ${x + 12} ${GROUND - 1} 12 water`)
    await run(`fill ${x - 12} ${GROUND - 1} 13 ${x + 12} ${GROUND - 1} 13 lava[level=2]`)
    await wait(1500)
    const names = new Set()
    for (let i = x - 12; i <= x + 12; i++) names.add(bot.blockAt(new Vec3(i, GROUND - 1, 13)).name)
    if (names.size < 2 || !names.has('cobblestone')) throw new Error('There was only ' + [...names].join(', '))
  },

  async PathMaker () {
    await nextPlace()
    for (let i = 0; i < 14; i++) {
      bot.entity.position.z = i % 2 ? 10.5 : 11.5
      await wait(150)
    }
    await until(`block ${x} ${GROUND - 1} 11 dirt_path`, 'There is no path')
  },

  async RainbowSheep () {
    await nextPlace()
    await run(`summon sheep ${x}.5 ${GROUND} 13 {NoAI:1b,Color:0b}`)
    await give('shears')
    for (let i = 0; i < 5; i++) { // White is one of the colors too
      await clickEntity('sheep', false)
      if (!await exists('@e[type=sheep,nbt={Color:0b}]')) return
      await run('data merge entity @e[type=sheep,limit=1] {Sheared:0b}')
    }
    throw new Error('The sheep is still white')
  },

  async RedstoneLimit () {
    await nextPlace()
    await hears('A fast redstone clock was stopped', async () => {
      await run(`setblock ${x} ${GROUND} 14 observer[facing=south]`)
      await run(`setblock ${x} ${GROUND} 15 observer[facing=north]`)
      await wait(9000)
    })
    await run(`fill ${x} ${GROUND} 14 ${x} ${GROUND} 15 air`)
  },

  async SafeBeds () {
    const inNether = command => run(`execute in the_nether run ${command}`)
    await inNether('forceload add 800 0')
    await wait(3000)
    await inNether('fill 796 90 4 804 96 15 air')
    await inNether('fill 796 89 4 804 89 15 obsidian')
    await inNether('setblock 800 90 12 red_bed[part=foot,facing=south]')
    await inNether('setblock 800 90 13 red_bed[part=head,facing=south]')
    await inNether('tp Tester 800.5 90 10.5 0 0')
    await wait(3000)
    await clickBlock(800, 90, 12)
    await wait(1000)
    if (!/nether/.test(bot.game.dimension)) throw new Error('The bed exploded')
    await run('kill Tester')
    await wait(4000)
    const isBack = /nether/.test(bot.game.dimension)
    await run(`execute in overworld run tp Tester 0.5 ${GROUND} 10.5`)
    await wait(2000)
    if (!isBack) throw new Error('The player is not back at the bed')
  },

  async SmartSpyglass () {
    await nextPlace()
    await summon('cow', `${x}.5`, 30)
    await give('spyglass')
    await bot.lookAt(new Vec3(x + 0.5, GROUND + 0.9, 30), true)
    await wait(300)
    await sees('cow ❤ 10', async () => bot.activateItem())
    bot.deactivateItem()
  },

  async SonarPulse () {
    await nextPlace()
    await summon('cow', `${x}.5`, 20)
    await giveSpecial('sonar')
    await lookAhead()
    await hears('1x cow', async () => bot.activateItem())
    await expect(withEffect('@e[type=cow]', 'glowing'), 'The cow does not glow')
  },

  async SuperEnchants () {
    await nextPlace()
    const book = level => [`{StoredEnchantments:[{id:"minecraft:sharpness",lvl:${level}s}]}`,
      `[stored_enchantments={"minecraft:sharpness":${level}}]`]
    await run('xp set Tester 39 levels')
    await run('clear Tester')
    for (let i = 0; i < 2; i++) await run('give Tester enchanted_book' + book(5)[isOld ? 0 : 1])
    await useAnvil()
    if (!await holds('enchanted_book', ...book(6))) throw new Error('There is no book with Sharpness 6')
    if (bot.experience.level !== 19) throw new Error('The price is wrong: ' + bot.experience.level)
  },

  async WeatherBottles () {
    await nextPlace()
    await giveSpecial('weatherbottle rain')
    await lookAhead()
    bot.activateItem()
    await wait(1000)
    const rains = bot.isRaining
    await giveSpecial('weatherbottle sun')
    bot.activateItem()
    await wait(1000)
    if (!rains) throw new Error('It does not rain')
    if (bot.isRaining) throw new Error('It still rains')
  },

  async WitherLock () {
    x += 32
    await run(`fill ${x - 3} 60 8 ${x + 3} 60 16 stone`)
    await goTo(x + 0.5, 61, 10.5)
    await run(`setblock ${x} 61 13 soul_sand`)
    await run(`fill ${x - 1} 62 13 ${x + 1} 62 13 soul_sand`)
    await run(`setblock ${x - 1} 63 13 wither_skeleton_skull`)
    await run(`setblock ${x + 1} 63 13 wither_skeleton_skull`)
    await give('wither_skeleton_skull')
    await hears('Build the wither in the Nether', () => placeOn(x, 62, 13))
    if (await exists('@e[type=wither]')) throw new Error('There is a wither')
  }
}

play(tests)
