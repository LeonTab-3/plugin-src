// A player uses machines, signs, animals and more special items. Like in play.js, this needs a real server.
/* global bot */
const {
  GROUND, Vec3, clickBlock, clickEntity, exists, expect, give, giveSpecial, goTo, hit, isTrue, lookAhead,
  placeOn, play, run, shoot, version, wait
} = require('./helpers')

const isOld = version.startsWith('1.20')
const has = item => `@a[name=Tester,nbt={Inventory:[{id:"minecraft:${item}"}]}]`
const withEffect = (who, effect) => `${who.replace(']', '')},nbt={active_effects:[{id:"minecraft:${effect}"}]}]`
const stack = (item, amount) => `{id:"minecraft:${item}",${isOld ? `Count:${amount}b` : `count:${amount}`}}`

/** Waits until the server agrees. The condition is like in the command /execute. */
async function until (condition, message, seconds = 3) {
  for (let i = 0; i < seconds * 2; i++) {
    if (await isTrue(condition)) return
    await wait(500)
  }
  throw new Error(message)
}

/** A block of stone under it gives the redstone power from the side. */
async function power (x, y, z) {
  await run(`setblock ${x} ${y} ${z} redstone_block`)
  await wait(700)
}

async function useOtherHand (item, amount = 1) {
  await run(`item replace entity Tester weapon.offhand with ${item} ${amount}`)
}

/** Gives a block that already has this name, like from an anvil. */
async function giveNamed (item, name) {
  await give(item, `{display:{Name:'"${name}"'}}`, `[custom_name='"${name}"']`)
}

/** Wears the item that the command gives. */
async function wear (command, slot) {
  await giveSpecial(command)
  await run(`item replace entity Tester armor.${slot} from entity Tester container.0`)
  await run('item replace entity Tester container.0 with air')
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

const tests = {
  async AnimalFeeder () {
    await goTo(0.5, GROUND, 10.5)
    await giveNamed('barrel', 'Feeder')
    await placeOn(0, GROUND - 1, 13)
    await run(`item replace block 0 ${GROUND} 13 container.0 with wheat 10`)
    await summon('cow', 2.5, 13.5)
    await summon('cow', 4.5, 13.5)
    await until(`data block 0 ${GROUND} 13 Items[${stack('wheat', 8)}]`, 'The cows did not get the wheat', 14)
  },

  async AutoCrafter () {
    await goTo(30.5, GROUND, 10.5)
    await run(`setblock 30 ${GROUND} 13 dispenser[facing=south]{CustomName:'"Crafter"'}`)
    await run(`item replace block 30 ${GROUND} 13 container.0 with oak_log 2`)
    await power(31, GROUND, 13)
    await expect(`@e[type=item,nbt={Item:${stack('oak_planks', 4)}}]`, 'There are no planks')
    await until(`data block 30 ${GROUND} 13 Items[${stack('oak_log', 1)}]`, 'The wrong number of logs is left')
  },

  async AutoTorch () {
    await goTo(60.5, GROUND, 10.5)
    await run(`fill 57 ${GROUND} 7 63 ${GROUND + 4} 13 stone hollow`)
    await run('clear Tester')
    await run('give Tester torch 5')
    await run('autotorch')
    await until(`block 60 ${GROUND + 1} 10 torch`, 'There is no torch')
    await run('autotorch')
  },

  async BlockBreaker () {
    await goTo(90.5, GROUND, 10.5)
    await run(`setblock 90 ${GROUND} 13 dispenser[facing=south]{CustomName:'"Breaker"'}`)
    await run(`item replace block 90 ${GROUND} 13 container.0 with iron_pickaxe`)
    await run(`setblock 90 ${GROUND} 14 stone`)
    await power(91, GROUND, 13)
    await until(`block 90 ${GROUND} 14 air`, 'The stone is still there')
    await expect(`@e[type=item,nbt={Item:${stack('cobblestone', 1)}}]`, 'The stone dropped nothing')
  },

  async BlockPlacer () {
    await goTo(120.5, GROUND, 10.5)
    await run(`setblock 120 ${GROUND} 13 dispenser[facing=south]{CustomName:'"Placer"'}`)
    await run(`item replace block 120 ${GROUND} 13 container.0 with stone 3`)
    await power(121, GROUND, 13)
    await until(`block 120 ${GROUND} 14 stone`, 'The stone was not placed')
    await until(`data block 120 ${GROUND} 13 Items[${stack('stone', 2)}]`, 'The wrong number of stones is left')
  },

  async BoneMealPlus () {
    await goTo(150.5, GROUND, 10.5)
    await run(`setblock 151 ${GROUND - 1} 13 water`)
    await run(`setblock 150 ${GROUND} 13 sugar_cane`)
    await give('bone_meal')
    await clickBlock(150, GROUND, 13)
    await until(`block 150 ${GROUND + 1} 13 sugar_cane`, 'The sugar cane did not grow')
  },

  async BuildersWand () {
    await goTo(180.5, GROUND, 10.5)
    await run(`fill 179 ${GROUND} 13 181 ${GROUND} 13 stone`)
    await giveSpecial('builderswand')
    await run('give Tester stone 10')
    await clickBlock(180, GROUND, 13)
    await until(`blocks 179 ${GROUND} 13 181 ${GROUND} 13 179 ${GROUND + 1} 13 all`, 'The row is not complete')
    await until(`entity @a[name=Tester,nbt={Inventory:[${stack('stone', 7)}]}]`, 'It took the wrong number of stones')
  },

  async ChunkHopper () {
    await goTo(214.5, GROUND, 10.5)
    await giveNamed('hopper', 'Collector')
    await placeOn(214, GROUND - 1, 13)
    await run(`summon item 211.5 ${GROUND} 14.5 {Item:${stack('diamond', 3)}}`)
    await until(`data block 214 ${GROUND} 13 Items[${stack('diamond', 3)}]`, 'The hopper did not collect the diamonds', 5)
  },

  async CookingPot () {
    await goTo(240.5, GROUND, 10.5)
    await run(`setblock 240 ${GROUND} 13 campfire`)
    await run(`setblock 240 ${GROUND + 1} 13 water_cauldron[level=3]`)
    for (const food of ['apple', 'bread', 'carrot']) {
      await run(`summon item 240.5 ${GROUND + 1.8} 13.5 {Item:${stack(food, 1)},Motion:[0.0,0.0,0.0]}`)
    }
    await wait(13000)
    await give('bowl')
    await clickBlock(240, GROUND + 1, 13)
    await expect(has('rabbit_stew'), 'There is no stew')
  },

  async CreeperFireworks () {
    await goTo(270.5, GROUND, 10.5)
    await run(`setblock 270 ${GROUND} 23 dirt`)
    await run(`summon creeper 270.5 ${GROUND + 1} 23.5 {ignited:1b,Fuse:1s}`)
    for (let i = 0; i < 10 && !await exists('@e[type=firework_rocket]'); i++) {
      if (!await exists('@e[type=creeper]')) break
    }
    await wait(1000)
    if (await exists('@e[type=creeper]')) throw new Error('The creeper did not explode')
    if (!await isTrue(`block 270 ${GROUND} 23 dirt`)) throw new Error('The explosion broke blocks')
  },

  async Decoy () {
    await goTo(300.5, GROUND, 10.5)
    await giveSpecial('decoy')
    await clickBlock(300, GROUND - 1, 13)
    await expect('@e[type=armor_stand]', 'There is no decoy')
    await hit('armor_stand')
    if (await exists('@e[type=armor_stand]')) throw new Error('The decoy is still there')
    if (await exists('@e[type=item]')) throw new Error('The decoy dropped its clothes')
  },

  async DivingHelmet () {
    await goTo(330.5, GROUND, 10.5)
    await giveSpecial('divinghelmet')
    await lookAhead()
    bot.activateItem()
    await expect('@a[name=Tester,nbt={Inventory:[{Slot:103b,id:"minecraft:glass"}]}]', 'The helmet is not on the head')
    await run('clear Tester')
  },

  async DogWhistle () {
    await goTo(360.5, GROUND, 10.5)
    await run(`summon wolf 360.5 ${GROUND} 30.5 {Sitting:1b}`)
    await run('data modify entity @e[type=wolf,limit=1] Owner set from entity Tester UUID')
    await giveSpecial('dogwhistle')
    await lookAhead()
    bot.activateItem()
    await expect(`@e[type=wolf,x=360.5,y=${GROUND},z=10.5,distance=..5]`, 'The dog did not come')
  },

  async ElementArrows () {
    await goTo(390.5, GROUND, 10.5)
    await give('bow')
    await run('elementarrow ice')
    await summon('cow', 390.5, 16.5)
    await lookAhead(-0.05)
    await shoot()
    await expect(withEffect('@e[type=cow]', 'slowness'), 'The cow is not frozen')
  },

  async ExplosionHeal () {
    await goTo(420.5, GROUND, 10.5)
    await run(`summon fireball 420.5 ${GROUND + 3} 24.5 {ExplosionPower:2b,Motion:[0.0,-1.0,0.0]}`)
    await until(`block 420 ${GROUND - 1} 24 air`, 'There was no explosion', 4)
    await until(`block 420 ${GROUND - 1} 24 grass_block`, 'The hole is still there', 30)
  },

  async FlashBang () {
    await goTo(450.5, GROUND, 10.5)
    await giveSpecial('flashbang')
    await summon('cow', 450.5, 18.5, ',Rotation:[180.0f,0.0f]')
    await lookAhead(-0.1)
    bot.activateItem()
    await expect(withEffect('@e[type=cow]', 'blindness'), 'The cow still sees everything')
  },

  async FlowerCopy () {
    await goTo(480.5, GROUND, 10.5)
    await run(`setblock 480 ${GROUND} 13 poppy`)
    await give('bone_meal')
    await clickBlock(480, GROUND, 13)
    await run(`setblock 480 ${GROUND} 13 air`)
    const answer = bot.awaitMessage(/No blocks were filled|Successfully filled/)
    bot.chat(`/fill 477 ${GROUND} 10 483 ${GROUND + 1} 16 air replace poppy`)
    const text = await Promise.race([answer, wait(5000)])
    if (!/Successfully/.test(text)) throw new Error('There are no new flowers: ' + text)
    if (bot.heldItem) throw new Error('The bone meal was not used')
  },

  async Gravestones () {
    await goTo(510.5, GROUND, 10.5)
    await run('clear Tester')
    await run('kill Tester')
    await until(`block 510 ${GROUND} 10 oak_sign`, 'There is no gravestone', 5)
    await wait(1500) // The player comes back
  },

  async HeadShots () {
    await goTo(540.5, GROUND, 10.5)
    await give('bow')
    await run('give Tester arrow 5')
    await summon('husk', 540.5, 16.5)
    const heard = []
    const listen = text => heard.push(text)
    bot.on('messagestr', listen)
    await lookAhead(0.05)
    await shoot()
    await wait(1000)
    if (!heard.some(text => text.includes('Headshot!'))) throw new Error('This was no headshot')
    heard.length = 0
    await wait(1000)
    await lookAhead(-0.15)
    await shoot()
    await wait(1000)
    bot.removeListener('messagestr', listen)
    if (heard.some(text => text.includes('Headshot!'))) throw new Error('A hit on the body is no headshot')
  },

  async HotFurnaces () {
    await goTo(570.5, GROUND, 10.5)
    await run(`setblock 570 ${GROUND} 13 magma_block`)
    await run(`setblock 570 ${GROUND + 1} 13 furnace`)
    await run(`item replace block 570 ${GROUND + 1} 13 container.1 with coal`)
    await run(`item replace block 570 ${GROUND + 1} 13 container.0 with raw_iron`)
    await wait(8000) // Usually this takes ten seconds
    if (!await isTrue(`data block 570 ${GROUND + 1} 13 Items[{id:"minecraft:iron_ingot"}]`)) throw new Error('The furnace is not faster')
  },

  async HotSprings () {
    await goTo(600.5, GROUND, 10.5)
    await run(`setblock 600 ${GROUND - 2} 10 magma_block`)
    await run(`setblock 600 ${GROUND - 1} 10 water`)
    await run(`tp Tester 600.5 ${GROUND - 1} 10.5`)
    await wait(7000)
    await expect(withEffect('@a[name=Tester]', 'regeneration'), 'The bath does not help')
  },

  async IceSkates () {
    await goTo(630.5, GROUND, 10.5)
    await run(`fill 628 ${GROUND - 1} 8 632 ${GROUND - 1} 12 packed_ice`)
    await wear('iceskates', 'feet')
    await expect(withEffect('@a[name=Tester]', 'speed'), 'The player is not faster on ice')
    await run('clear Tester')
  },

  async KeepLevels () {
    await goTo(660.5, GROUND, 10.5)
    await run('clear Tester')
    await run('give Tester diamond 3')
    await run('xp set Tester 7 levels')
    await run('insurance')
    await run('kill Tester')
    await wait(2500)
    if (bot.experience.level !== 7) throw new Error('The player has level ' + bot.experience.level)
    await run('xp set Tester 0 levels')
  },

  async LeashAll () {
    await goTo(690.5, GROUND, 10.5)
    await give('lead')
    await summon('husk', 690.5, 13.5)
    bot.setControlState('sneak', true)
    await wait(300)
    await clickEntity('husk', true)
    bot.setControlState('sneak', false)
    if (bot.heldItem) throw new Error('The husk has no lead')
  },

  async LightningGlass () {
    await goTo(720.5, GROUND, 10.5)
    await run(`fill 718 ${GROUND - 1} 28 722 ${GROUND - 1} 32 sand`)
    await run(`summon lightning_bolt 720.5 ${GROUND} 30.5`)
    await until(`block 720 ${GROUND - 1} 30 glass`, 'The sand is still sand')
  },

  async MinersHelmet () {
    await goTo(750.5, GROUND, 10.5)
    await wear('minershelmet', 'head')
    await until(`block 750 ${GROUND + 1} 10 light`, 'There is no light')
    await run('clear Tester')
    await until(`block 750 ${GROUND + 1} 10 air`, 'The light stayed')
  },

  async MobStack () {
    await goTo(780.5, GROUND, 10.5)
    for (const x of [779.5, 780.5, 781.5]) await summon('husk', x, 14.5)
    await expect('@e[type=husk,name="3x husk"]', 'The husks are no stack')
    await run('kill @e[type=husk]')
    await expect('@e[type=husk,name="2x husk"]', 'The next husk did not come')
  },

  async NightGoggles () {
    await goTo(810.5, GROUND, 10.5)
    await wear('nightgoggles', 'head')
    await expect(withEffect('@a[name=Tester]', 'night_vision'), 'The goggles do not help')
    await run('clear Tester')
    await wait(1500)
    if (await exists(withEffect('@a[name=Tester]', 'night_vision'))) throw new Error('The effect stayed')
  },

  async PearlRider () {
    await goTo(840.5, GROUND, 10.5)
    await give('ender_pearl')
    await lookAhead(0.5)
    bot.activateItem()
    await wait(600)
    if (!await exists('@a[name=Tester,nbt={RootVehicle:{Entity:{id:"minecraft:ender_pearl"}}}]')) throw new Error('The player does not ride')
    await wait(3500)
    if (bot.entity.position.z < 20) throw new Error('The ride was too short: ' + bot.entity.position)
  },

  async PetRevive () {
    await goTo(870.5, GROUND, 10.5)
    for (const pet of ['wolf', 'cat']) {
      await run('clear Tester')
      await summon(pet, 872.5, 13.5)
      await run(`data modify entity @e[type=${pet},limit=1] Owner set from entity Tester UUID`)
      await run(`kill @e[type=${pet}]`)
      await expect(has('lead'), `There is no collar of the ${pet}`)
      await useOtherHand('golden_apple')
      bot.setQuickBarSlot(0)
      await wait(1500)
      await clickBlock(870, GROUND - 1, 13)
      await until(`data entity @e[type=${pet},limit=1] Owner`, `The ${pet} did not come back`)
    }
  },

  async Pets () {
    await goTo(900.5, GROUND, 10.5)
    await run('pet rabbit Hopps')
    await expect('@e[type=rabbit,name=Hopps]', 'There is no pet')
    await goTo(900.5, GROUND, 40.5)
    await expect(`@e[type=rabbit,x=900.5,y=${GROUND},z=40.5,distance=..8]`, 'The pet did not follow')
    await run('pet off')
    if (await exists('@e[type=rabbit]')) throw new Error('The pet is still there')
  },

  async Portals () {
    await goTo(930.5, GROUND, 13.5)
    await run('portal create one')
    await goTo(950.5, GROUND, 13.5)
    await run('portal create two')
    await run('portal link one two')
    await goTo(930.5, GROUND, 10.5)
    await lookAhead()
    bot.setControlState('forward', true)
    await wait(1500)
    bot.setControlState('forward', false)
    await expect(`@a[name=Tester,x=950.5,y=${GROUND},z=15.5,distance=..8]`, 'The portal does not work: ' + bot.entity.position)
  },

  async PowerGloves () {
    await goTo(980.5, GROUND, 10.5)
    await run(`fill 979 ${GROUND} 12 981 ${GROUND + 6} 12 stone`)
    await giveSpecial('powergloves')
    await run('item replace entity Tester weapon.offhand from entity Tester container.0')
    await lookAhead()
    bot.setControlState('forward', true)
    await wait(3500)
    bot.setControlState('forward', false)
    await run('clear Tester')
    if (bot.entity.position.y < GROUND + 3) throw new Error('The player did not climb: ' + bot.entity.position)
  },

  async RottenLeather () {
    await goTo(1010.5, GROUND, 10.5)
    await run(`setblock 1010 ${GROUND} 13 furnace`)
    await run(`item replace block 1010 ${GROUND} 13 container.1 with coal`)
    await run(`item replace block 1010 ${GROUND} 13 container.0 with rotten_flesh`)
    await until(`data block 1010 ${GROUND} 13 Items[{id:"minecraft:leather"}]`, 'There is no leather', 14)
  },

  async SeedBag () {
    await goTo(1040.5, GROUND, 10.5)
    await run(`fill 1038 ${GROUND - 1} 12 1042 ${GROUND - 1} 16 farmland[moisture=7]`)
    await giveSpecial('seedbag')
    await useOtherHand('wheat_seeds', 30)
    await clickBlock(1040, GROUND - 1, 14)
    await until(`block 1038 ${GROUND} 12 wheat`, 'The corner is empty')
    await until(`block 1042 ${GROUND} 16 wheat`, 'The other corner is empty')
    await until('entity @a[name=Tester,nbt={Inventory:[' + stack('wheat_seeds', 5) + ']}]', 'It took the wrong number of seeds')
  },

  async ShulkerOpen () {
    await goTo(1070.5, GROUND, 10.5)
    await give('shulker_box', `{BlockEntityTag:{Items:[{Slot:0b,id:"minecraft:stone",Count:5b}]}}`,
      '[container=[{slot:0,item:{id:"minecraft:stone",count:5}}]]')
    await lookAhead(0.5)
    bot.setControlState('sneak', true)
    await wait(300)
    bot.activateItem()
    await wait(1000)
    bot.setControlState('sneak', false)
    if (!bot.currentWindow) throw new Error('The box did not open')
    await bot.clickWindow(0, 0, 1)
    await wait(500)
    bot.closeWindow(bot.currentWindow)
    await until(`entity ${has('stone')}`, 'The stone is not in the inventory')
    await run(`setblock 1070 ${GROUND} 13 air`)
    await placeOn(1070, GROUND - 1, 13)
    if (await isTrue(`data block 1070 ${GROUND} 13 Items[0]`)) throw new Error('The stone exists twice')
  },

  async Sprinkler () {
    await goTo(1100.5, GROUND, 10.5)
    await run(`fill 1099 ${GROUND - 1} 14 1101 ${GROUND - 1} 16 farmland`)
    await run(`fill 1099 ${GROUND} 14 1101 ${GROUND} 16 wheat`)
    await giveSpecial('sprinkler')
    await placeOn(1100, GROUND - 1, 13)
    await until(`block 1100 ${GROUND - 1} 15 farmland[moisture=7]`, 'The field is dry', 13)
  },

  async Tornado () {
    await goTo(1130.5, GROUND, 10.5)
    await run(`summon cow 1132.5 ${GROUND} 12.5`)
    await run('tornado')
    let highest = GROUND
    for (let i = 0; i < 12; i++) {
      highest = Math.max(highest, bot.entity.position.y, bot.nearestEntity(entity => entity.name === 'cow')?.position.y ?? GROUND)
      await wait(300)
    }
    await run('tornado stop')
    await wait(2500)
    if (highest < GROUND + 1.5) throw new Error('Nobody flew')
  },

  async Turret () {
    await goTo(1160.5, GROUND, 10.5)
    await run(`setblock 1160 ${GROUND + 1} 13 dispenser[facing=south]{CustomName:'"Turret"'}`)
    await run(`item replace block 1160 ${GROUND + 1} 13 container.0 with arrow 10`)
    await summon('husk', 1160.5, 21.5)
    await wait(2500)
    if (await exists('@e[type=husk,nbt={Health:20.0f}]')) throw new Error('The turret did not hit')
  },

  async VillagerTools () {
    await goTo(1190.5, GROUND, 10.5)
    await summon('villager', 1190.5, 13.5)
    const heard = []
    const listen = text => heard.push(text)
    bot.on('messagestr', listen)
    await give('lily_pad')
    await clickEntity('villager', false)
    await run('clear Tester')
    bot.setControlState('sneak', true)
    await wait(300)
    await clickEntity('villager', true)
    bot.setControlState('sneak', false)
    bot.removeListener('messagestr', listen)
    if (!heard.some(text => text.includes('It stays here now.'))) throw new Error('The lily pad does nothing')
    if (!heard.some(text => text.includes('none, level 1'))) throw new Error('The villager was not described')
  },

  async VoidSaver () {
    await run('gamerule fallDamage true')
    await run('tp Tester 1220.5 -140 10.5')
    await wait(3000)
    if (bot.health < 20 || bot.entity.position.y < -70) throw new Error(`The player is at ${bot.entity.position} with ${bot.health} health`)
  },

  async WarpSigns () {
    await goTo(1250.5, GROUND, 30.5)
    await run('warpsign')
    await goTo(1250.5, GROUND, 10.5)
    await writeSign(1250, GROUND, 13, '[warp]', 'Home', '', '')
    await clickBlock(1250, GROUND, 13)
    await expect(`@a[name=Tester,x=1250.5,y=${GROUND},z=30.5,distance=..1]`, 'The sign does not work')
  },

  async WirelessRedstone () {
    await goTo(1280.5, GROUND, 10.5)
    await writeSign(1280, GROUND, 13, '[send]', 'door', '', '')
    await writeSign(1283, GROUND, 13, '[receive]', 'door', '', '')
    await power(1279, GROUND, 13)
    await until(`block 1283 ${GROUND + 1} 13 redstone_torch`, 'The signal did not arrive')
    await run(`setblock 1279 ${GROUND} 13 air`)
    await until(`block 1283 ${GROUND + 1} 13 air`, 'The signal did not end')
  }
}

play(tests)
