// A player tries the plugins that the unit tests cannot cover, because those need real physics and real mobs.
const mineflayer = require('mineflayer')
const { Vec3 } = require('vec3')

const version = process.argv[2]
const GROUND = -59 // Where somebody stands in the flat world
const wait = millis => new Promise(resolve => setTimeout(resolve, millis))
let bot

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

const tests = {
  async Zipline () {
    await goTo(8, GROUND, 10)
    await run('setblock 9 -50 10 stone')
    await run('setblock 10 -49 10 oak_fence')
    await run(`setblock 30 ${GROUND} 10 oak_fence`)
    await giveMarked('warped_fungus_on_a_stick', 'zipline:zipline')
    await goTo(32.5, GROUND, 10.5)
    await clickBlock(30, GROUND, 10)
    await goTo(9.5, -49, 10.5)
    await clickBlock(10, -49, 10)
    if (bot.heldItem) throw new Error('The zipline was not built')
    await clickBlock(10, -49, 10)
    await expect('@e[type=armor_stand]', 'The ride did not start')
    await wait(4000)
    await expect('@a[name=Tester,x=30.5,y=-57.5,z=10.5,distance=..4]', 'The player did not arrive: ' + bot.entity.position)
    if (await exists('@e[type=armor_stand]')) throw new Error('The seat is still there')
  },

  async MobCatcher () {
    await goTo(60.5, GROUND, 10.5)
    await run(`summon cow 60.5 ${GROUND} 12.5 {NoAI:1b,CustomName:'"Berta"'}`)
    await giveMarked('firework_star', 'mobcatcher:ball')
    await clickEntity('cow', false)
    if (await exists('@e[type=cow,distance=..10]')) throw new Error('The cow was not caught')
    if (!JSON.stringify(bot.heldItem).includes('mobcatcher:data')) throw new Error('The cow is not in the ball')
    await clickBlock(62, GROUND - 1, 10)
    await expect(`@e[type=cow,name=Berta,x=62.5,y=${GROUND},z=10.5,distance=..1]`, 'The cow did not come out')
    if (JSON.stringify(bot.heldItem).includes('mobcatcher:data')) throw new Error('The ball is still full')
  },

  async Boomerang () {
    await goTo(90.5, GROUND, 10.5)
    await run(`summon cow 90.5 ${GROUND} 15.5 {NoAI:1b}`)
    await expect('@e[type=cow,distance=..10,nbt={Health:10.0f}]', 'There is no healthy cow')
    await giveMarked('warped_fungus_on_a_stick', 'boomerang:boomerang')
    await bot.look(Math.PI, -0.1, true) // To the south
    await wait(300)
    bot.activateItem()
    await wait(3500)
    if (await exists('@e[type=cow,distance=..10,nbt={Health:10.0f}]')) throw new Error('The boomerang did not hit the cow')
    // Villages are part of a flat world, and their chickens lay eggs
    if (await exists('@e[type=item,nbt={Item:{id:"minecraft:warped_fungus_on_a_stick"}}]')) throw new Error('The boomerang did not come back')
    if (!bot.heldItem) throw new Error('The boomerang is gone')
  },

  async Carry () {
    await goTo(120.5, GROUND, 10.5)
    await run('clear Tester')
    await run(`summon cow 120.5 ${GROUND} 12.5 {NoAI:1b}`)
    bot.setControlState('sneak', true)
    await wait(300)
    await clickEntity('cow', true)
    const carried = '@e[type=cow] on vehicle if entity @s[name=Tester]'
    const answer = bot.awaitMessage(/Test (passed|failed)/i)
    bot.chat(`/execute as ${carried}`)
    const text = await Promise.race([answer, wait(3000)])
    bot.setControlState('sneak', false)
    if (!/passed/i.test(text)) throw new Error('The player does not carry the cow')
  },

  async Elevator () {
    await run(`tp Tester 178.5 ${GROUND} 10.5 0 0`)
    await run(`setblock 180 ${GROUND - 1} 10 lapis_block`)
    await run(`setblock 180 ${GROUND + 9} 10 lapis_block`)
    await goTo(180.5, GROUND, 10.5)
    bot.setControlState('jump', true)
    await wait(200)
    bot.setControlState('jump', false)
    await expect(`@a[name=Tester,x=180.5,y=${GROUND + 10},z=10.5,distance=..1.5]`, 'The elevator did not go up')
    await wait(2000) // The player has to stand on the block again
    bot.setControlState('sneak', true)
    await expect(`@a[name=Tester,x=180.5,y=${GROUND},z=10.5,distance=..1.5]`, `The elevator did not go down: ${bot.entity.position}`)
  },

  async JumpPads () {
    await run(`tp Tester 208.5 ${GROUND} 10.5 0 0`)
    await run(`setblock 210 ${GROUND - 1} 10 slime_block`)
    await run(`setblock 210 ${GROUND} 10 stone_pressure_plate`)
    await goTo(210.5, GROUND, 10.5)
    await wait(3000)
    await expect(`@a[name=Tester,x=210.5,y=${GROUND},z=10.5,distance=5..40]`, 'The player did not fly')
  },

  async Seats () {
    await goTo(150.5, GROUND, 10.5)
    await run('clear Tester')
    await run(`setblock 150 ${GROUND} 12 oak_stairs`)
    await clickBlock(150, GROUND, 12)
    await expect('@e[type=armor_stand]', 'The player does not sit')
  },

  async DoubleDoors () {
    await run(`tp Tester 240.5 ${GROUND} 10.5 0 0`)
    await run('clear Tester')
    for (const [x, hinge] of [[240, 'left'], [239, 'right']]) {
      await run(`setblock ${x} ${GROUND} 12 oak_door[facing=south,half=lower,hinge=${hinge}]`)
      await run(`setblock ${x} ${GROUND + 1} 12 oak_door[facing=south,half=upper,hinge=${hinge}]`)
    }
    for (const open of [true, false]) {
      await clickBlock(240, GROUND, 12)
      if (!await isTrue(`block 240 ${GROUND} 12 oak_door[open=${open}]`)) throw new Error('The clicked door did not move')
      for (const y of [GROUND, GROUND + 1]) {
        if (!await isTrue(`block 239 ${y} 12 oak_door[open=${open}]`)) throw new Error('The other door did not move')
      }
    }
  },

  async Hammer () {
    await run(`tp Tester 270.5 ${GROUND} 10.5 0 0`)
    await run(`fill 268 ${GROUND} 12 272 ${GROUND + 3} 13 stone`)
    await giveMarked('iron_pickaxe', 'hammer:hammer')
    await wait(700)
    await dig(270, GROUND + 1, 12)
    for (const [x, y] of [[269, 0], [270, 0], [271, 0], [269, 1], [270, 1], [271, 1], [269, 2], [270, 2], [271, 2]]) {
      if (!await isTrue(`block ${x} ${GROUND + y} 12 air`)) throw new Error(`The block at ${x}, ${GROUND + y} is still there`)
    }
    if (!await isTrue(`block 268 ${GROUND + 1} 12 stone`)) throw new Error('The hole is too wide')
    if (!await isTrue(`block 270 ${GROUND + 1} 13 stone`)) throw new Error('The hole is too deep')
  },

  async FastRoads () {
    const fast = '@a[name=Tester,nbt={active_effects:[{id:"minecraft:speed"}]}]'
    await goTo(300.5, GROUND, 10.5)
    if (await exists(fast)) throw new Error('The player is fast on grass')
    await run(`fill 299 ${GROUND - 1} 9 301 ${GROUND - 1} 11 dirt_path`)
    await expect(fast, 'The player is not fast on the road')
  },

  async Glider () {
    await giveMarked('warped_fungus_on_a_stick', 'glider:glider')
    await run(`tp Tester 330.5 ${GROUND + 20} 10.5 0 0`)
    await wait(9000)
    await expect(`@a[name=Tester,x=330.5,y=${GROUND},z=10.5,distance=15..,nbt={OnGround:1b,Health:20.0f}]`,
      `The player did not land safely: ${bot.entity.position}, health ${bot.health}`)
  },

  async VeinMiner () {
    await run(`tp Tester 430.5 ${GROUND} 10.5 0 0`)
    await run(`fill 429 ${GROUND} 12 431 ${GROUND + 1} 12 coal_ore`)
    await give('iron_pickaxe')
    await wait(700)
    bot.setControlState('sneak', true)
    await wait(300)
    await dig(430, GROUND, 12)
    for (const x of [429, 430, 431]) {
      for (const y of [GROUND, GROUND + 1]) {
        if (!await isTrue(`block ${x} ${y} 12 air`)) throw new Error('A part of the vein is still there')
      }
    }
  },

  async SilkSpawners () {
    const pigs = 'spawner{SpawnData:{entity:{id:"minecraft:pig"}}}'
    await run(`tp Tester 460.5 ${GROUND} 10.5 0 0`)
    // The delay keeps it from working already, because a pig could stand in the way of the next block
    await run(`setblock 460 ${GROUND} 12 ${pigs.replace('{', '{Delay:30000s,')}`)
    await give('iron_pickaxe', '{Enchantments:[{id:"minecraft:silk_touch",lvl:1s}]}', '[enchantments={levels:{"minecraft:silk_touch":1}}]')
    await wait(700)
    await dig(460, GROUND, 12)
    await goTo(460.5, GROUND, 12.5) // Picks up the spawner
    await wait(1000)
    const spawner = bot.inventory.items().find(item => item.name === 'spawner')
    if (!spawner) throw new Error('The spawner did not drop')
    await goTo(460.5, GROUND, 10.5)
    await bot.equip(spawner, 'hand')
    await placeOn(460, GROUND - 1, 13)
    if (!await isTrue(`block 460 ${GROUND} 13 ${pigs}`)) throw new Error('The spawner forgot its mob')
    await run(`setblock 460 ${GROUND} 13 air`)
  },

  async AutoReplant () {
    await run(`tp Tester 490.5 ${GROUND} 10.5 0 0`)
    await run(`setblock 490 ${GROUND - 1} 12 farmland[moisture=7]`)
    await run(`setblock 490 ${GROUND} 12 wheat[age=7]`)
    await give('wheat_seeds')
    await wait(700)
    await dig(490, GROUND, 12)
    if (!await isTrue(`block 490 ${GROUND} 12 wheat[age=0]`)) throw new Error('The wheat was not planted again')
  },

  async Magnet () {
    await goTo(520.5, GROUND, 10.5)
    await giveMarked('lodestone', 'magnet:magnet')
    await run(`summon item 520.5 ${GROUND} 15.5 {Item:{id:"minecraft:diamond",Count:1b,count:1}}`)
    await wait(2000)
    await expect('@a[name=Tester,nbt={Inventory:[{id:"minecraft:diamond"}]}]', 'The diamond did not come')
  },

  async DoubleJump () {
    await goTo(550.5, GROUND, 10.5)
    await bot.look(Math.PI, 0, true) // To the south
    await wait(500)
    bot.setControlState('jump', true)
    await wait(250)
    bot.setControlState('jump', false)
    bot._client.write('abilities', { flags: 2 }) // What the game sends for the second jump
    await wait(2500)
    await expect(`@a[name=Tester,x=550.5,y=${GROUND},z=10.5,distance=3..,nbt={OnGround:1b}]`,
      `The player did not jump forward: ${bot.entity.position}`)
  },

  async Hook () {
    await goTo(580.5, GROUND, 10.5)
    await give('fishing_rod')
    await bot.look(Math.PI, 0, true)
    await wait(300)
    bot.activateItem()
    await wait(3000)
    bot.activateItem()
    await wait(2000)
    await expect(`@a[name=Tester,x=580.5,y=${GROUND},z=10.5,distance=2..]`, 'The hook did not pull the player')
  },

  async Wands () {
    await goTo(610.5, GROUND, 10.5)
    await giveMarked('blaze_rod', 'wands:wand', '"BLINK"')
    await bot.look(Math.PI, 0, true)
    await wait(300)
    bot.activateItem()
    await expect(`@a[name=Tester,x=610.5,y=${GROUND},z=18.5,distance=..1]`, 'The wand did not move the player')
  },

  async LuckyBlock () {
    await goTo(640.5, GROUND, 10.5)
    await giveMarked('beehive', 'luckyblock:lucky')
    await placeOn(640, GROUND - 1, 12)
    if (!await isTrue(`block 640 ${GROUND} 12 beehive{PublicBukkitValues:{"luckyblock:lucky":1b}}`)) {
      throw new Error('The placed block is not lucky')
    }
  },

  async HalfSlabs () {
    await goTo(680.5, GROUND, 10.5)
    await run(`setblock 680 ${GROUND} 12 stone_slab[type=double]`)
    await give('iron_pickaxe')
    await wait(700)
    await bot.lookAt(new Vec3(680.5, GROUND + 0.8, 12), true)
    await bot.dig(bot.blockAt(new Vec3(680, GROUND, 12)), 'ignore')
    await wait(500)
    if (!await isTrue(`block 680 ${GROUND} 12 stone_slab[type=bottom]`)) throw new Error('The lower half is not there')
    if (!await exists('@e[type=item,distance=..5,nbt={Item:{id:"minecraft:stone_slab"}}]')) throw new Error('The upper half did not drop')
  },

  async FastLeaves () {
    await goTo(710.5, GROUND, 10.5)
    await run(`setblock 710 ${GROUND} 12 oak_log`)
    await run(`setblock 710 ${GROUND + 1} 12 oak_leaves[distance=1]`)
    await run(`setblock 710 ${GROUND + 2} 12 oak_leaves[distance=2]`)
    await run(`setblock 711 ${GROUND + 1} 12 oak_leaves[distance=2,persistent=true]`)
    await give('iron_axe')
    await wait(700)
    await dig(710, GROUND, 12)
    await wait(4000)
    if (!await isTrue(`block 710 ${GROUND + 1} 12 air`)) throw new Error('The first leaves did not fall')
    if (!await isTrue(`block 710 ${GROUND + 2} 12 air`)) throw new Error('The second leaves did not fall')
    if (!await isTrue(`block 711 ${GROUND + 1} 12 oak_leaves`)) throw new Error('The leaves of a player fell')
  },

  async LavaSponge () {
    await goTo(740.5, GROUND, 10.5)
    await give('sponge')
    await run(`setblock 740 ${GROUND - 1} 11 air`)
    await run(`fill 740 ${GROUND - 1} 12 741 ${GROUND - 1} 13 lava`)
    await placeOn(740, GROUND - 2, 11)
    if (!await isTrue(`block 740 ${GROUND - 1} 11 wet_sponge`)) throw new Error('The sponge is not full')
    for (const x of [740, 741]) {
      for (const z of [12, 13]) {
        if (!await isTrue(`block ${x} ${GROUND - 1} ${z} air`)) throw new Error('There is still lava')
      }
    }
  },

  async ForeverYoung () {
    await goTo(770.5, GROUND, 10.5)
    await run(`summon cow 770.5 ${GROUND} 12.5 {NoAI:1b,Age:-24000}`)
    await give('poisonous_potato')
    await clickEntity('cow', false)
    if (!await exists('@e[type=cow,distance=..5,nbt={AgeLocked:1b}]')) throw new Error('The calf still grows up')
    if (bot.heldItem) throw new Error('The potato is still there')
  },

  async Refill () {
    await goTo(800.5, GROUND, 10.5)
    await give('dirt')
    await run('item replace entity Tester container.20 with dirt 5')
    await placeOn(800, GROUND - 1, 12)
    if (bot.heldItem?.name !== 'dirt' || bot.heldItem.count !== 5) throw new Error('The hand was not refilled')
  },

  async ToolSaver () {
    await goTo(830.5, GROUND, 10.5)
    await run(`setblock 830 ${GROUND} 12 stone`)
    await give('iron_pickaxe', '{Damage:248,Enchantments:[{id:"minecraft:unbreaking",lvl:1s}]}', '[damage=248,enchantments={levels:{"minecraft:unbreaking":1}}]')
    await wait(700)
    await dig(830, GROUND, 12)
    if (!await isTrue(`block 830 ${GROUND} 12 stone`)) throw new Error('The worn pickaxe still works')
    await run('toolsaver')
    await wait(500)
    await dig(830, GROUND, 12)
    if (!await isTrue(`block 830 ${GROUND} 12 air`)) throw new Error('The protection cannot be turned off')
  },

  async InvisFrames () {
    await goTo(860.5, GROUND, 10.5)
    await run(`setblock 860 ${GROUND + 1} 13 stone`)
    await run(`summon item_frame 860 ${GROUND + 1} 12 {Facing:2b,Item:{id:"minecraft:diamond",Count:1b,count:1}}`)
    await give('shears')
    bot.setControlState('sneak', true)
    await wait(300)
    await clickEntity('item_frame', true)
    await expect('@e[type=item_frame,distance=..5,nbt={Invisible:1b}]', 'The frame is still visible')
  },

  async Compactor () {
    await run('clear Tester')
    await run('give Tester iron_ingot 20')
    await run('compact')
    await wait(500)
    const count = name => bot.inventory.items().filter(item => item.name === name).reduce((sum, item) => sum + item.count, 0)
    if (count('iron_block') !== 2 || count('iron_ingot') !== 2) throw new Error('The ingots did not become blocks')
  },

  async BridgeEgg () {
    await run(`tp Tester 890.5 ${GROUND + 11} 10.5 0 0`)
    await run(`setblock 890 ${GROUND + 9} 10 stone`)
    await goTo(890.5, GROUND + 10, 10.5)
    await giveMarked('egg', 'bridgeegg:egg')
    await bot.look(Math.PI, 0, true) // To the south
    await wait(300)
    bot.activateItem()
    await wait(1500)
    if (!await isTrue(`block 890 ${GROUND + 9} 14 white_wool`)) throw new Error('There is no bridge')
    await wait(11000)
    if (!await isTrue(`block 890 ${GROUND + 9} 14 air`)) throw new Error('The bridge is still there')
  },

  async TorchArrows () {
    await goTo(920.5, GROUND, 10.5)
    await run(`fill 919 ${GROUND} 16 921 ${GROUND + 3} 16 stone`)
    await give('bow')
    await run('item replace entity Tester weapon.offhand with torch')
    await run('item replace entity Tester container.20 with arrow 5')
    await bot.look(Math.PI, 0, true)
    await wait(300)
    bot.activateItem()
    await wait(1300)
    bot.deactivateItem()
    await wait(1000)
    if (!await isTrue(`block 920 ${GROUND + 1} 15 wall_torch[facing=north]`)) throw new Error('There is no torch')
    if (await exists('@a[name=Tester,nbt={Inventory:[{id:"minecraft:torch"}]}]')) throw new Error('The torch was not used')
  },

  async ThrowTnt () {
    await goTo(950.5, GROUND, 10.5)
    await run(`fill 945 ${GROUND - 1} 10 955 ${GROUND - 1} 25 glass`)
    await run(`fill 945 ${GROUND + 20} 10 955 ${GROUND + 20} 25 glass`)
    await run('effect give Tester resistance 10 4')
    await give('tnt')
    await bot.look(Math.PI, 0.2, true)
    await wait(300)
    bot.activateItem()
    await wait(700)
    if (!await exists('@e[type=tnt,distance=1..20]')) throw new Error('The TNT does not fly')
    if (bot.heldItem) throw new Error('The TNT is still in the hand')
    await wait(4500)
    if (await exists('@e[type=tnt,distance=..30]')) throw new Error('The TNT did not explode')
    if (!await isTrue(`blocks 945 ${GROUND - 1} 10 955 ${GROUND - 1} 25 945 ${GROUND + 20} 10 all`)) throw new Error('Blocks are broken')
  },

  async LavaWalker () {
    await goTo(1060.5, GROUND, 10.5)
    await run('clear Tester')
    const boots = 'PublicBukkitValues:{"lavawalker:boots":1b}'
    await run('item replace entity Tester armor.feet with diamond_boots'
      + (version.startsWith('1.20') ? `{${boots}}` : `[custom_data={${boots}}]`))
    await run(`fill 1058 ${GROUND - 1} 12 1062 ${GROUND - 1} 23 lava`)
    await bot.look(Math.PI, 0, true) // To the south
    bot.setControlState('forward', true)
    await wait(1900)
    bot.clearControlStates()
    await wait(300)
    if (bot.entity.position.z < 14 || bot.entity.position.y < GROUND - 0.1) throw new Error('The player sank: ' + bot.entity.position)
    if (bot.health < 20) throw new Error('The lava hurt: ' + bot.health)
    if (!await isTrue(`block 1060 ${GROUND - 1} ${Math.floor(bot.entity.position.z)} basalt`)) throw new Error('The lava is not solid')
    await goTo(1070.5, GROUND, 10.5)
    await wait(4000)
    if (!await isTrue(`block 1060 ${GROUND - 1} 14 lava`)) throw new Error('The lava did not come back')
  },

  async EggHunt () {
    await goTo(1200.5, GROUND, 10.5)
    await run('clear Tester')
    await run('egghunt start 3')
    await wait(1000)
    for (let left = 3; left > 0; left--) {
      await goTo(1200.5, GROUND, 10.5) // Only from the middle all eggs are close enough to see
      const eggs = bot.findBlocks({ matching: block => block.name === 'turtle_egg', maxDistance: 80, count: 10 })
      if (eggs.length !== left) throw new Error(`There are ${eggs.length} eggs, not ${left}`)
      await goTo(eggs[0].x + 1.5, GROUND, eggs[0].z + 0.5)
      await clickBlock(eggs[0].x, eggs[0].y, eggs[0].z)
    }
    await wait(500)
    if (bot.heldItem?.name !== 'diamond' || bot.heldItem.count !== 3) throw new Error('The winner has no reward')
  },

  async Mines () {
    await goTo(1300.5, GROUND, 10.5)
    await run('mine create ores 2 2')
    await wait(500)
    if (await isTrue(`block 1300 ${GROUND - 1} 10 grass_block`)) throw new Error('The mine is not filled')
    await run(`fill 1300 ${GROUND - 2} 10 1300 ${GROUND - 1} 10 air`)
    await goTo(1300.5, GROUND - 2, 10.5)
    await run('mine reset ores')
    await wait(700)
    if (Math.abs(bot.entity.position.y - GROUND) > 0.1) throw new Error('The player is stuck: ' + bot.entity.position)
    if (await isTrue(`block 1300 ${GROUND - 1} 10 air`)) throw new Error('The mine was not filled again')
  },

  async HorseStats () {
    await goTo(1400.5, GROUND, 10.5)
    await run(`summon horse 1400.5 ${GROUND} 12.5 {Tame:1b}`)
    await run('ride Tester mount @e[type=horse,limit=1]')
    const answer = bot.awaitMessage(/Speed: \d+\.\d blocks per second/)
    bot.chat('/horsestats')
    const text = await Promise.race([answer, wait(5000)])
    await run('ride Tester dismount')
    if (text === undefined) throw new Error('The values of the horse are missing')
  },

  async XpBottles () {
    await goTo(980.5, GROUND, 10.5)
    await run('experience set Tester 0 points')
    await run('experience set Tester 10 levels')
    await give('glass_bottle')
    await run('bottlexp 5')
    await wait(500)
    if (bot.heldItem?.name !== 'experience_bottle') throw new Error('The bottle is not full')
    await expect('@a[name=Tester,level=5]', 'The levels are still there')
    await bot.look(Math.PI, -1.5, true) // Down
    await wait(300)
    bot.activateItem()
    await wait(4000)
    // The server adds up fractions of a level, so a tiny bit may be missing
    const { level, progress } = bot.experience
    if (level + progress < 9.99 || level + progress > 10.01) throw new Error(`The levels did not come back: ${level} + ${progress}`)
  },

  // Both together, because Soulbound has to keep its items away from the chest
  async Soulbound () {
    await goTo(1010.5, GROUND, 10.5)
    await giveMarked('diamond_sword', 'soulbound:bound')
    await run('item replace entity Tester container.20 with dirt 5')
    await run('kill Tester')
    await wait(3000)
    if (!await exists('@a[name=Tester,nbt={Inventory:[{id:"minecraft:diamond_sword"}]}]')) throw new Error('The bound sword is gone')
    if (await exists('@a[name=Tester,nbt={Inventory:[{id:"minecraft:dirt"}]}]')) throw new Error('The player kept everything')
  },

  async DeathChest () {
    await goTo(1010.5, GROUND, 8.5)
    const chest = new Vec3(1010, GROUND, 10)
    if (bot.blockAt(chest).name !== 'ender_chest') throw new Error('There is no chest')
    const window = await bot.openBlock(bot.blockAt(chest))
    const items = window.containerItems()
    if (items.length !== 1 || items[0].name !== 'dirt' || items[0].count !== 5) throw new Error('The chest has the wrong items')
    await bot.clickWindow(items[0].slot, 0, 1)
    await wait(300)
    bot.closeWindow(window)
    await wait(500)
    if (!await isTrue(`block 1010 ${GROUND} 10 air`)) throw new Error('The empty chest is still there')
    if (!await exists('@a[name=Tester,nbt={Inventory:[{id:"minecraft:dirt"}]}]')) throw new Error('The dirt is gone')
  },

  // Hurts the player, so it comes last
  async PocketTotem () {
    await goTo(400.5, GROUND, 10.5)
    await run('clear Tester')
    await run('item replace entity Tester container.20 with totem_of_undying')
    await run('damage Tester 100')
    await expect('@a[name=Tester,nbt={active_effects:[{id:"minecraft:regeneration"}]}]', 'The player was not saved')
    if (await exists('@a[name=Tester,nbt={Inventory:[{id:"minecraft:totem_of_undying"}]}]')) throw new Error('The totem is still there')
  }
}

async function main () {
  bot = mineflayer.createBot({ host: '127.0.0.1', username: 'Tester', version, auth: 'offline' })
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

main()
