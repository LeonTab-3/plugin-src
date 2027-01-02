// A player uses machines, signs, animals and more special items. Like in play.js, this needs a real server.
/* global bot */
const {
  GROUND, Vec3, clickBlock, clickEntity, exists, expect, give, giveSpecial, goTo, hit, hurt, isTrue, lookAhead,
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
  },

  async Dreams () {
    await goTo(1310.5, GROUND, 10.5)
    await run(`setblock 1310 ${GROUND} 13 red_bed[part=head,facing=south]`)
    await run(`setblock 1310 ${GROUND} 12 red_bed[part=foot,facing=south]`)
    await run('gamerule doDaylightCycle true')
    await run('clear Tester')
    await run('time set 14000')
    await wait(1000)
    await hears('You had a', async () => {
      await clickBlock(1310, GROUND, 12)
      await wait(8000)
    })
    await run('effect clear Tester')
  },

  async InvisArrow () {
    await goTo(1670.5, GROUND, 10.5)
    await give('bow')
    await run('give Tester arrow 2')
    await lookAhead(0.3)
    await shoot()
    await expect('@e[type=arrow]', 'There is no arrow')
    await wait(500)
    if (bot.nearestEntity(entity => entity.name === 'arrow')) throw new Error('The player sees the arrow')
  },

  async MirrorBuild () {
    await goTo(1340.5, GROUND, 10.5)
    await run('mirror x')
    await give('oak_stairs', ' 2', ' 2')
    await placeOn(1342, GROUND - 1, 12)
    await until(`block 1338 ${GROUND} 12 oak_stairs`, 'There is no block on the other side')
    if (await exists(has('oak_stairs'))) throw new Error('The second block was free')
    await run('mirror off')
  },

  async NoteTuner () {
    await goTo(1370.5, GROUND, 10.5)
    await run(`setblock 1370 ${GROUND} 13 note_block[note=5]`)
    await run('clear Tester')
    await wait(300)
    bot.setControlState('sneak', true)
    await wait(300)
    await clickBlock(1370, GROUND, 13)
    bot.setControlState('sneak', false)
    await until(`block 1370 ${GROUND} 13 note_block[note=4]`, 'The note did not go down')
    await wait(300)
    await clickBlock(1370, GROUND, 13)
    await until(`block 1370 ${GROUND} 13 note_block[note=5]`, 'The note did not go up')
  },

  async PaintingSwitch () {
    await goTo(1400.5, GROUND, 10.5)
    await run(`fill 1397 ${GROUND} 13 1403 ${GROUND + 5} 13 stone`)
    await give('painting')
    await bot.activateBlock(bot.blockAt(new Vec3(1400, GROUND + 1, 13)), new Vec3(0, 0, -1))
    await expect('@e[type=painting]', 'There is no painting')
    await run('clear Tester')
    const look = async () => {
      const answer = bot.awaitMessage(/entity data/)
      bot.chat('/data get entity @e[type=painting,limit=1] variant')
      return Promise.race([answer, wait(3000)])
    }
    const before = await look()
    await clickEntity('painting', false)
    const after = await look()
    if (!before || before === after) throw new Error(`The picture is the same: ${before}`)
  },

  async QuickEdit () {
    await goTo(1430.5, GROUND, 13.5)
    await run('quickedit 1')
    await goTo(1434.5, GROUND, 16.5)
    await run('quickedit 2')
    await goTo(1430.5, GROUND, 8.5)
    await run('quickedit set oak_planks')
    await until(`blocks 1430 ${GROUND} 13 1434 ${GROUND} 14 1430 ${GROUND} 15 all`, 'The blocks are not the same')
    await until(`block 1434 ${GROUND} 16 oak_planks`, 'The corner is empty')
    await run('quickedit replace oak_planks glass')
    await until(`block 1434 ${GROUND} 16 glass`, 'The corner did not change')
    await run('quickedit undo')
    await until(`block 1434 ${GROUND} 16 oak_planks`, 'The first undo does not work')
    await run('quickedit undo')
    await until(`block 1434 ${GROUND} 16 air`, 'The second undo does not work')
  },

  async QuickSoup () {
    await goTo(1460.5, GROUND, 10.5)
    await hurt(10)
    await give('mushroom_stew')
    await lookAhead(0.5)
    bot.activateItem()
    await wait(700)
    await expect(has('bowl'), 'There is no bowl')
    if (bot.health < 16 || bot.health > 18) throw new Error('The health is wrong: ' + bot.health)
  },

  async RopeBridge () {
    await goTo(1490.5, GROUND, 10.5)
    await run(`setblock 1487 ${GROUND + 1} 12 stone`)
    await run(`setblock 1493 ${GROUND + 1} 12 stone`)
    await giveSpecial('ropebridge')
    await run('give Tester oak_slab 6')
    await clickBlock(1487, GROUND + 1, 12)
    await clickBlock(1493, GROUND + 1, 12)
    await until(`block 1488 ${GROUND + 1} 12 oak_slab`, 'The bridge does not begin')
    await until(`block 1490 ${GROUND} 12 oak_slab`, 'The middle does not hang down')
    await until(`entity @a[name=Tester,nbt={Inventory:[${stack('oak_slab', 1)}]}]`, 'The wrong number of slabs is left')
  },

  async Ruler () {
    await goTo(1520.5, GROUND, 10.5)
    await giveSpecial('ruler')
    await clickBlock(1518, GROUND - 1, 12)
    await hears('5 x 1 x 2 blocks, 10 in all', () => clickBlock(1522, GROUND - 1, 13))
  },

  async SafeItems () {
    await goTo(1550.5, GROUND, 10.5)
    await run(`setblock 1550 ${GROUND - 1} 15 lava`)
    for (const item of ['diamond', 'iron_ingot']) {
      await run(`summon item 1550.5 ${GROUND} 15.5 {PickupDelay:200,Item:${stack(item, 1)}}`)
    }
    await wait(2500)
    await expect('@e[type=item,nbt={Item:{id:"minecraft:diamond"}}]', 'The diamond burned')
    if (await exists('@e[type=item,nbt={Item:{id:"minecraft:iron_ingot"}}]')) throw new Error('The iron did not burn')
  },

  async ShopKeepers () {
    await goTo(1580.5, GROUND, 13.5)
    await run('shopkeeper create Bob')
    await goTo(1580.5, GROUND, 10.5)
    await give('bread', ' 3', ' 3')
    await run('shopkeeper add 2')
    const offer = 'Offers.Recipes[0]'
    await until(`data entity @e[type=villager,limit=1] ${offer}{sell:${stack('bread', 3)},buy:${stack('diamond', 2)}}`, 'The offer is wrong')
    await run('clear Tester')
    await clickEntity('villager', false)
    await wait(500)
    if (!bot.currentWindow) throw new Error('The shop did not open')
    bot.closeWindow(bot.currentWindow)
    await run(`summon lightning_bolt 1580.5 ${GROUND} 13.5`)
    await wait(1000)
    await expect('@e[type=villager,name=Bob]', 'The lightning changed the shopkeeper')
    await run('shopkeeper remove')
    if (await exists('@e[type=villager]')) throw new Error('The shopkeeper is still there')
  },

  async TrainStops () {
    await goTo(1610.5, GROUND, 10.5)
    await run(`setblock 1610 ${GROUND - 1} 16 gold_block`)
    await run(`fill 1610 ${GROUND} 12 1610 ${GROUND} 26 rail[shape=north_south]`)
    await run(`summon minecart 1610.5 ${GROUND} 13.5 {Motion:[0.0d,0.0d,0.4d]}`)
    await wait(2500)
    await expect(`@e[type=minecart,x=1610.5,y=${GROUND},z=16.5,distance=..1.2]`, 'The train did not stop')
    await wait(4500)
    await expect(`@e[type=minecart,x=1610.5,y=${GROUND},z=22.5,distance=..4.5]`, 'The train did not leave')
  },

  async VillagerTalk () {
    await goTo(1640.5, GROUND, 10.5)
    await summon('villager', 1640.5, 13)
    await run('clear Tester')
    await hears('Villager: ', () => hit('villager'))
  }
}

play(tests)
