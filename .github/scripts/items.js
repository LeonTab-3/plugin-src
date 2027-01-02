// A player uses the special items and some smaller plugins. Like in play.js, this needs real physics and real mobs.
/* global bot */
const {
  GROUND, Vec3, clickBlock, clickEntity, dig, exists, expect, give, giveSpecial, goTo, hit, hurt, isTrue, lookAhead,
  placeOn, play, run, shoot, version, wait
} = require('./helpers')

const FULL_COW = '@e[type=cow,distance=..30,nbt={Health:10.0f}]'
const has = item => `@a[name=Tester,nbt={Inventory:[{id:"minecraft:${item}"}]}]`
const withEffect = (who, effect) => `${who.replace(']', '')},nbt={active_effects:[{id:"minecraft:${effect}"}]}]`

/** A cow in front of the player. It only moves on its own when that matters. */
async function summonCow (x, z, canMove = false) {
  await run(`summon cow ${x} ${GROUND} ${z} {${canMove ? '' : 'NoAI:1b,'}Silent:1b}`)
  await expect(FULL_COW, 'There is no healthy cow')
}

async function expectHurtCow (message) {
  for (let i = 0; i < 10; i++) {
    if (!await exists(FULL_COW)) return
    await wait(300)
  }
  throw new Error(message)
}

/** Puts the item from the hand into the other hand. */
async function useOtherHand () {
  await run('item replace entity Tester weapon.offhand from entity Tester container.0')
  await run('item replace entity Tester container.0 with air')
}

const tests = {
  async ConveyorBelt () {
    await goTo(3600.5, GROUND, 10.5)
    await giveSpecial('conveyorbelt')
    await run('give Tester dirt') // Another kind, so the belts stay in the hand
    for (const z of [12, 13, 14]) {
      if (z > 12) await run('conveyorbelt')
      await placeOn(3600, GROUND - 1, z)
    }
    await run(`summon item 3600.5 ${GROUND + 1.2} 12.5 {Item:{id:"minecraft:stone",Count:1b,count:1},Motion:[0.0,0.0,0.0]}`)
    await wait(4000)
    await expect(`@e[type=item,x=3600.5,y=${GROUND},z=15.5,distance=..1]`, 'The belt does not carry the item to its end')
  },

  async Flare () {
    await goTo(3630.5, GROUND, 10.5)
    await giveSpecial('flare')
    await lookAhead()
    bot.activateItem()
    await expect('@e[type=firework_rocket]', 'There is no flare')
    if (bot.heldItem) throw new Error('The flare was not used up')
  },

  async QuickStack () {
    await goTo(3660.5, GROUND, 10.5)
    await run('clear Tester')
    await run(`setblock 3660 ${GROUND} 13 chest`)
    await run(`item replace block 3660 ${GROUND} 13 container.4 with stone 10`)
    await run('item replace entity Tester inventory.3 with stone 20')
    await run('item replace entity Tester inventory.4 with dirt 20')
    await run('quickstack')
    const answer = version.startsWith('1.20') ? 'Count:30b' : 'count:30'
    if (!await isTrue(`data block 3660 ${GROUND} 13 Items[{Slot:4b,${answer}}]`)) throw new Error('The stone is not in the chest')
    if (!await exists(has('dirt'))) throw new Error('The dirt is gone')
  },

  async SecretDoors () {
    await goTo(3690.5, GROUND, 10.5)
    await run(`fill 3688 ${GROUND} 13 3692 ${GROUND + 2} 13 stone`)
    await giveSpecial('secretkey')
    for (const y of [GROUND, GROUND + 1]) {
      await bot.activateBlock(bot.blockAt(new Vec3(3690, y, 13)), new Vec3(0, 0, -1))
      await wait(500)
    }
    await run('clear Tester')
    await bot.activateBlock(bot.blockAt(new Vec3(3690, GROUND + 1, 13)), new Vec3(0, 0, -1))
    await wait(700)
    if (!await isTrue(`blocks 3690 ${GROUND} 13 3690 ${GROUND + 1} 13 3690 ${GROUND + 5} 13 all`)) throw new Error('The door is closed')
    await wait(3500)
    if (!await isTrue(`block 3690 ${GROUND} 13 stone`)) throw new Error('The door is still open')
  },

  async StreetLights () {
    await goTo(3720.5, GROUND, 10.5)
    await run(`setblock 3720 ${GROUND} 13 oak_fence`)
    await give('redstone_lamp')
    await run('time set 15000')
    await placeOn(3720, GROUND, 13)
    await wait(1000)
    if (!await isTrue(`block 3720 ${GROUND + 1} 13 redstone_lamp[lit=true]`)) throw new Error('The lamp is off')
    await run(`setblock 3721 ${GROUND + 1} 13 stone`)
    await wait(1000)
    if (!await isTrue(`block 3720 ${GROUND + 1} 13 redstone_lamp[lit=true]`)) throw new Error('The lamp went off')
    await run('time set 1000')
    await wait(6000)
    if (!await isTrue(`block 3720 ${GROUND + 1} 13 redstone_lamp[lit=false]`)) throw new Error('The lamp is on during the day')
  },

  async Bandage () {
    await goTo(2000.5, GROUND, 10.5)
    await giveSpecial('bandage')
    await hurt(10)
    bot.activateItem()
    await wait(4000)
    if (bot.health < 12) throw new Error('The bandage does not heal: ' + bot.health)
    if (bot.heldItem) throw new Error('The bandage was not used up')
  },

  async BearTrap () {
    await goTo(2030.5, GROUND, 10.5)
    await giveSpecial('beartrap')
    await placeOn(2030, GROUND - 1, 13)
    if (!await isTrue(`block 2030 ${GROUND} 13 heavy_weighted_pressure_plate`)) throw new Error('The trap was not placed')
    await run(`summon cow 2030.5 ${GROUND + 1} 13.5`)
    await expect(withEffect('@e[type=cow]', 'slowness'), 'The cow is not in the trap')
    if (!await isTrue(`block 2030 ${GROUND} 13 air`)) throw new Error('The trap is still there')
  },

  async BlackHole () {
    await goTo(2060.5, GROUND, 10.5)
    await giveSpecial('blackhole')
    await summonCow(2060.5, 19.5, true)
    await lookAhead(-0.35)
    bot.activateItem()
    await wait(6500)
    await expectHurtCow('The black hole did not get the cow')
    await hurt(0)
  },

  async Blowpipe () {
    await goTo(2090.5, GROUND, 10.5)
    await giveSpecial('blowpipe')
    await run('give Tester cactus')
    await summonCow(2090.5, 16.5)
    await lookAhead()
    bot.activateItem()
    await expect(withEffect('@e[type=cow]', 'weakness'), 'The dart did not hit')
    if (await exists(has('cactus'))) throw new Error('The cactus was not used')
  },

  async EndlessBucket () {
    await goTo(2120.5, GROUND, 10.5)
    await giveSpecial('endlessbucket')
    await lookAhead(-0.6)
    bot.activateItem()
    await wait(700)
    if (!await isTrue(`block 2120 ${GROUND} 12 water[level=0]`)) throw new Error('There is no water')
    await run(`setblock 2120 ${GROUND} 12 cauldron`)
    await clickBlock(2120, GROUND, 12)
    if (!await isTrue(`block 2120 ${GROUND} 12 water_cauldron[level=3]`)) throw new Error('The cauldron is empty')
    if (bot.heldItem?.name !== 'water_bucket') throw new Error('The bucket is empty')
  },

  async ExplosiveBow () {
    await goTo(2150.5, GROUND, 10.5)
    await run(`fill 2149 ${GROUND} 20 2153 ${GROUND + 3} 20 stone`)
    await giveSpecial('explosivebow')
    await run('give Tester arrow 5')
    await summonCow(2152.3, 19)
    await lookAhead(0.05)
    await shoot()
    await expectHurtCow('The arrow did not explode')
    if (!await isTrue(`block 2150 ${GROUND + 1} 20 stone`)) throw new Error('The explosion broke the wall')
  },

  async FireworkWand () {
    await goTo(2180.5, GROUND, 10.5)
    await giveSpecial('fireworkwand')
    await lookAhead()
    bot.activateItem()
    await expect('@e[type=firework_rocket]', 'There is no firework')
  },

  async FishingNet () {
    await goTo(2210.5, GROUND, 10.5)
    await giveSpecial('fishingnet')
    await summonCow(2210.5, 16.5)
    await lookAhead()
    bot.activateItem()
    await expect(withEffect('@e[type=cow]', 'slowness'), 'The cow is not in the net')
  },

  async Flamethrower () {
    await goTo(2240.5, GROUND, 10.5)
    await giveSpecial('flamethrower')
    await run('give Tester coal')
    await summonCow(2240.5, 14.5)
    await lookAhead()
    bot.activateItem()
    await expectHurtCow('The fire did not reach the cow')
    if (await exists(has('coal'))) throw new Error('The coal was not used')
  },

  async FrostSword () {
    await goTo(2270.5, GROUND, 10.5)
    await giveSpecial('frostsword')
    await summonCow(2270.5, 13)
    await hit('cow')
    await expect(withEffect('@e[type=cow]', 'slowness'), 'The cow is not cold')
  },

  async GravityGun () {
    await goTo(2300.5, GROUND, 10.5)
    await giveSpecial('gravitygun')
    await summonCow(2300.5, 16.5, true)
    await bot.lookAt(new Vec3(2300.5, GROUND + 0.9, 16.5), true)
    await wait(300)
    bot.activateItem()
    await expect('@e[type=cow,nbt={NoGravity:1b}]', 'The gun did not take the cow')
    await lookAhead(0.4)
    await wait(2000)
    await expect(`@e[type=cow,x=2290,y=${GROUND + 2},z=5,dx=20,dy=10,dz=20]`, 'The cow does not fly')
    bot.swingArm()
    await wait(500)
    if (await exists('@e[type=cow,nbt={NoGravity:1b}]')) throw new Error('The cow was not thrown')
  },

  async HealingTotem () {
    await goTo(2330.5, GROUND, 10.5)
    await giveSpecial('healingtotem')
    await hurt(10)
    await lookAhead()
    bot.activateItem()
    await wait(4000)
    if (bot.health < 12) throw new Error('The totem does not heal: ' + bot.health)
    await expect('@e[type=armor_stand,distance=..3]', 'The totem does not stand')
    if (bot.heldItem) throw new Error('The totem was not used up')
  },

  async HighJump () {
    await run(`fill 2359 ${GROUND + 5} 9 2361 ${GROUND + 5} 11 stone`)
    await run(`fill 2359 ${GROUND + 15} 9 2361 ${GROUND + 15} 11 stone`)
    await goTo(2360.5, GROUND, 10.5)
    for (const [command, height] of [['ascend', 6], ['top', 16], ['descend', 6], ['descend', 0]]) {
      await run(command)
      await expect(`@a[name=Tester,x=2360.5,y=${GROUND + height},z=10.5,distance=..0.5]`, `/${command} did not work: ${bot.entity.position}`)
    }
  },

  async HomingArrows () {
    await goTo(2390.5, GROUND, 10.5)
    await giveSpecial('homingbow')
    await run('give Tester arrow 5')
    await run(`summon husk 2394.5 ${GROUND} 22.5 {NoAI:1b,Silent:1b}`)
    const healthy = '@e[type=husk,nbt={Health:20.0f}]'
    await expect(healthy, 'There is no husk')
    await lookAhead(0.05)
    await shoot()
    await wait(2000)
    if (await exists(healthy)) throw new Error('The arrow did not find the husk')
  },

  async Jetpack () {
    await goTo(2420.5, GROUND, 10.5)
    await giveSpecial('jetpack')
    await run('item replace entity Tester armor.chest from entity Tester container.0')
    await run('item replace entity Tester container.0 with coal 5')
    await run(`tp Tester 2420.5 ${GROUND + 12} 10.5 0 0`)
    bot.setControlState('sneak', true)
    await wait(2500)
    const height = bot.entity.position.y - GROUND
    bot.clearControlStates()
    await run('effect give Tester slow_falling 10')
    await wait(500)
    if (height < 5) throw new Error('The jetpack does not fly: ' + height)
    if (!await exists('@a[name=Tester,nbt={Inventory:[{id:"minecraft:coal"}]}]')) throw new Error('The jetpack needs too much coal')
  },

  async LadderDrop () {
    await goTo(2450.5, GROUND, 10.5)
    await run(`fill 2450 ${GROUND} 13 2450 ${GROUND + 4} 13 stone`)
    await run(`setblock 2450 ${GROUND + 3} 12 ladder[facing=north]`)
    await give('ladder 10')
    bot.setControlState('sneak', true)
    await wait(300)
    await clickBlock(2450, GROUND + 3, 12)
    for (const y of [0, 1, 2]) {
      if (!await isTrue(`block 2450 ${GROUND + y} 12 ladder[facing=north]`)) throw new Error('The ladder is too short')
    }
    if (bot.heldItem?.count !== 7) throw new Error('Wrong number of ladders left: ' + bot.heldItem?.count)
  },

  async LandMine () {
    await goTo(2480.5, GROUND, 10.5)
    await giveSpecial('landmine')
    await placeOn(2480, GROUND - 1, 13)
    await goTo(2480.5, GROUND, 0.5)
    await run(`summon cow 2480.5 ${GROUND + 1} 13.5`)
    await wait(1500)
    if (await exists(FULL_COW)) throw new Error('The mine did not explode')
    if (!await isTrue(`block 2480 ${GROUND} 13 air`)) throw new Error('The mine is still there')
    if (!await isTrue(`block 2480 ${GROUND - 1} 13 grass_block`)) throw new Error('The explosion broke the ground')
  },

  async LightOrb () {
    await goTo(2510.5, GROUND, 10.5)
    await giveSpecial('lightorb')
    await lookAhead(-0.5)
    bot.activateItem()
    await wait(1500)
    const lights = bot.findBlocks({ matching: block => block.name === 'light', maxDistance: 16, count: 5 })
    if (lights.length !== 1) throw new Error(`There are ${lights.length} lights`)
  },

  async MagicCarpet () {
    await run(`tp Tester 2538.5 ${GROUND} 10.5 0 0`)
    await run(`setblock 2540 ${GROUND + 3} 10 stone`)
    await goTo(2540.5, GROUND + 4, 10.5)
    await giveSpecial('magiccarpet')
    await lookAhead()
    bot.activateItem()
    await wait(500)
    bot.setControlState('forward', true)
    await wait(2500)
    bot.clearControlStates()
    await wait(300)
    const { y, z } = bot.entity.position
    if (z < 14 || Math.abs(y - GROUND - 4) > 0.1) throw new Error('The carpet does not fly: ' + bot.entity.position)
    bot.activateItem()
    await wait(1500)
    if (bot.entity.position.y > GROUND + 0.1) throw new Error('The carpet is still there')
  },

  async PhoenixFeather () {
    await goTo(2570.5, GROUND, 10.5)
    await giveSpecial('phoenixfeather')
    await useOtherHand()
    await run('damage Tester 100')
    await wait(1000)
    if (bot.health <= 0 || bot.entity.position.x < 2500) throw new Error('The player was not saved')
    if (await exists(has('feather'))) throw new Error('The feather is still there')
  },

  async PoisonDagger () {
    await goTo(2600.5, GROUND, 10.5)
    await giveSpecial('poisondagger')
    // It looks at the player, because a hit from behind would kill it
    await run(`summon cow 2600.5 ${GROUND} 13 {NoAI:1b,Silent:1b,Rotation:[180f,0f]}`)
    await wait(500)
    await hit('cow')
    await expect(withEffect('@e[type=cow]', 'poison'), 'The cow is not poisoned')
  },

  async PortableHole () {
    await goTo(2630.5, GROUND, 10.5)
    await run(`fill 2628 ${GROUND} 12 2632 ${GROUND + 3} 14 stone`)
    await wait(500)
    await giveSpecial('portablehole')
    await bot.activateBlock(bot.blockAt(new Vec3(2630, GROUND + 1, 12)), new Vec3(0, 0, -1))
    await wait(700)
    for (const z of [12, 13, 14]) {
      for (const y of [GROUND, GROUND + 1]) {
        if (!await isTrue(`block 2630 ${y} ${z} air`)) throw new Error('There is no hole')
      }
    }
    await run(`setblock 2630 ${GROUND + 1} 13 water`)
    await wait(6000)
    for (const y of [GROUND, GROUND + 1]) {
      if (!await isTrue(`block 2630 ${y} 13 stone`)) throw new Error('The wall did not come back')
    }
  },

  async RemoteTnt () {
    await goTo(2660.5, GROUND, 10.5)
    await run(`setblock 2660 ${GROUND} 13 tnt`)
    await giveSpecial('detonator')
    await clickBlock(2660, GROUND, 13)
    await goTo(2660.5, GROUND, -9.5)
    await bot.look(0, 0.5, true) // Into the sky
    await wait(300)
    bot.activateItem()
    await wait(300)
    if (!await isTrue(`block 2660 ${GROUND} 13 air`)) throw new Error('The TNT did not go off')
    await wait(1500)
    if (await isTrue(`block 2660 ${GROUND - 1} 13 grass_block`)) throw new Error('The TNT did not explode')
  },

  async RocketLauncher () {
    await goTo(2690.5, GROUND, 10.5)
    await giveSpecial('rocketlauncher')
    await run('give Tester firework_rocket')
    await summonCow(2690.5, 18.5)
    await bot.lookAt(new Vec3(2690.5, GROUND + 0.9, 18.5), true)
    await wait(300)
    bot.activateItem()
    await expectHurtCow('The rocket did not hit')
    if (await exists(has('firework_rocket'))) throw new Error('The rocket was not used')
  },

  async ShieldBash () {
    await goTo(2720.5, GROUND, 10.5)
    await give('shield')
    await summonCow(2720.5, 12.5, true)
    await hit('cow')
    await expectHurtCow('The shield did not hurt')
    await expect('@e[type=cow,x=2720.5,y=-59,z=12.5,distance=1.5..]', 'The cow was not pushed away')
  },

  async Sickle () {
    await goTo(2750.5, GROUND, 8.5)
    await run(`fill 2748 ${GROUND - 1} 10 2752 ${GROUND - 1} 14 farmland[moisture=7]`)
    await run(`fill 2747 ${GROUND} 10 2752 ${GROUND} 14 wheat[age=7]`)
    await run(`setblock 2750 ${GROUND} 10 wheat[age=3]`)
    await giveSpecial('sickle')
    await wait(500)
    await dig(2750, GROUND, 11)
    for (const [x, z] of [[2750, 11], [2748, 10], [2752, 13]]) {
      if (!await isTrue(`block ${x} ${GROUND} ${z} wheat[age=0]`)) throw new Error('The wheat was not harvested and planted again')
    }
    if (!await isTrue(`block 2750 ${GROUND} 10 wheat[age=3]`)) throw new Error('Young wheat was harvested')
    if (!await isTrue(`block 2750 ${GROUND} 14 wheat[age=7]`)) throw new Error('The square is too big')
  },

  async Slingshot () {
    await run(`tp Tester 2778.5 ${GROUND} 10.5 0 0`)
    await run('clear Tester')
    await run(`setblock 2780 ${GROUND} 10 piston[facing=up]`)
    await run(`setblock 2780 ${GROUND + 1} 10 slime_block`)
    await goTo(2780.5, GROUND + 2, 10.5)
    await hurt(0) // Healthy again
    await lookAhead(0.3)
    bot.setControlState('sneak', true)
    await wait(3000)
    bot.setControlState('sneak', false)
    await wait(3000)
    await expect(`@a[name=Tester,x=2780.5,y=${GROUND},z=10.5,distance=8..]`, 'The player did not fly: ' + bot.entity.position)
    if (bot.health < 20) throw new Error('The landing hurt: ' + bot.health)
  },

  async SmokeBomb () {
    await goTo(2840.5, GROUND, 10.5)
    await giveSpecial('smokebomb')
    await summonCow(2840.5, 13.5)
    await lookAhead(-1)
    bot.activateItem()
    await expect(withEffect('@a[name=Tester]', 'invisibility'), 'The player is still visible')
    await expect(withEffect('@e[type=cow]', 'blindness'), 'The cow still sees')
    await run('effect clear Tester')
  },

  async SneakGrow () {
    await goTo(2870.5, GROUND, 10.5)
    await run(`fill 2868 ${GROUND - 1} 12 2872 ${GROUND - 1} 13 farmland[moisture=7]`)
    await run(`fill 2868 ${GROUND} 12 2872 ${GROUND} 13 wheat[age=0]`)
    for (let i = 0; i < 12; i++) {
      bot.setControlState('sneak', true)
      await wait(250)
      bot.setControlState('sneak', false)
      await wait(250)
    }
    const old = bot.findBlocks({ matching: bot.registry.blocksByName.wheat.id, maxDistance: 8, count: 20 })
      .filter(place => bot.blockAt(place).getProperties().age > 0)
    if (old.length < 3) throw new Error('The wheat does not grow')
  },

  async SplashMilk () {
    await goTo(2900.5, GROUND, 10.5)
    await giveSpecial('splashmilk')
    await run('effect give Tester speed 100')
    await expect(withEffect('@a[name=Tester]', 'speed'), 'The player has no effect')
    await lookAhead(-1)
    bot.activateItem()
    await wait(1500)
    if (await exists(withEffect('@a[name=Tester]', 'speed'))) throw new Error('The effect is still there')
  },

  async SpongeDry () {
    await goTo(2930.5, GROUND, 10.5)
    await run(`setblock 2930 ${GROUND - 1} 12 magma_block`)
    await give('wet_sponge')
    await placeOn(2930, GROUND - 1, 12)
    if (!await isTrue(`block 2930 ${GROUND} 12 wet_sponge`)) throw new Error('The sponge was not placed')
    await wait(12000)
    if (!await isTrue(`block 2930 ${GROUND} 12 sponge`)) throw new Error('The sponge is still wet')
  },

  async StickyBomb () {
    await goTo(2960.5, GROUND, 10.5)
    await giveSpecial('stickybomb')
    await summonCow(2960.5, 19.5)
    await bot.lookAt(new Vec3(2960.5, GROUND + 1.2, 19.5), true)
    await wait(300)
    bot.activateItem()
    await wait(2000)
    if (!await exists(FULL_COW)) throw new Error('The bomb exploded too early')
    await wait(1500)
    await expectHurtCow('The bomb did not explode')
  },

  async StormHammer () {
    await goTo(2990.5, GROUND, 10.5)
    await giveSpecial('stormhammer')
    await summonCow(2990.5, 18.5)
    await bot.lookAt(new Vec3(2990.5, GROUND, 17.5), true)
    await wait(300)
    bot.activateItem()
    await expectHurtCow('The lightning did not hit')
    await run(`fill 2985 ${GROUND} 10 2996 ${GROUND + 1} 25 air`)
  },

  async SwapStick () {
    await goTo(3020.5, GROUND, 10.5)
    await giveSpecial('swapstick')
    await summonCow(3020.5, 13)
    await hit('cow')
    await expect(`@a[name=Tester,x=3020.5,y=${GROUND},z=13,distance=..0.6]`, 'The player is not at the other place')
    await expect(`@e[type=cow,x=3020.5,y=${GROUND},z=10.5,distance=..0.6]`, 'The cow is not at the other place')
  },

  async TeleportBow () {
    await goTo(3050.5, GROUND, 10.5)
    await run(`fill 3048 ${GROUND} 30 3052 ${GROUND + 5} 30 stone`)
    await giveSpecial('teleportbow')
    await run('give Tester arrow 5')
    await lookAhead(0.05)
    await shoot()
    await expect('@a[name=Tester,x=3050.5,y=-58,z=29.5,distance=..3]', 'The player did not follow the arrow: ' + bot.entity.position)
  },

  async TeleportPads () {
    for (const x of [3080, 3100]) {
      await run(`setblock ${x} ${GROUND - 1} 10 gold_block`)
      await run(`setblock ${x} ${GROUND} 10 light_weighted_pressure_plate`)
      await goTo(x + 0.5, GROUND, 10.5)
      await run('pad')
    }
    await goTo(3090.5, GROUND, 10.5)
    await wait(3000)
    await run(`tp Tester 3080.5 ${GROUND} 10.5`)
    await expect(`@a[name=Tester,x=3100.5,y=${GROUND},z=10.5,distance=..2]`, 'The pad did not work: ' + bot.entity.position)
  },

  async ThrowingKnife () {
    await goTo(3130.5, GROUND, 10.5)
    await giveSpecial('throwingknife')
    await summonCow(3130.5, 18.5)
    await bot.lookAt(new Vec3(3130.5, GROUND + 1, 18.5), true)
    await wait(300)
    bot.activateItem()
    await expectHurtCow('The knife did not hit')
    await expect('@e[type=item,nbt={Item:{id:"minecraft:iron_nugget"}}]', 'The knife is gone')
  },

  async TimeStone () {
    await goTo(3160.5, GROUND, 10.5)
    await giveSpecial('timestone')
    await wait(5500)
    await goTo(3160.5, GROUND, 30.5)
    await lookAhead()
    bot.activateItem()
    await expect(`@a[name=Tester,x=3160.5,y=${GROUND},z=10.5,distance=..1]`, 'The player did not go back: ' + bot.entity.position)
  },

  async Umbrella () {
    await goTo(3190.5, GROUND, 10.5)
    await giveSpecial('umbrella')
    await wait(500)
    await run('effect give Tester instant_health 1 10')
    await run(`tp Tester 3190.5 ${GROUND + 15} 10.5 0 0`)
    await wait(8000)
    await expect('@a[name=Tester,nbt={OnGround:1b,Health:20.0f}]', `The player did not land safely: ${bot.entity.position}, health ${bot.health}`)
  },

  async VampireSword () {
    await goTo(3220.5, GROUND, 10.5)
    await giveSpecial('vampiresword')
    await summonCow(3220.5, 13)
    await hurt(10)
    const before = bot.health
    await hit('cow')
    if (bot.health <= before) throw new Error('The sword does not heal: ' + bot.health)
  },

  async WaterGun () {
    await goTo(3250.5, GROUND, 10.5)
    await run(`setblock 3250 ${GROUND} 15 netherrack`)
    await run(`setblock 3250 ${GROUND + 1} 15 fire`)
    await giveSpecial('watergun')
    await lookAhead()
    bot.activateItem()
    await wait(500)
    if (!await isTrue(`block 3250 ${GROUND + 1} 15 air`)) throw new Error('The fire still burns')
  },

  async Wrench () {
    await goTo(3280.5, GROUND, 10.5)
    await run(`setblock 3280 ${GROUND} 12 oak_stairs[facing=north,half=bottom]`)
    await giveSpecial('wrench')
    await clickBlock(3280, GROUND, 12)
    if (await isTrue(`block 3280 ${GROUND} 12 oak_stairs[facing=north]`)) throw new Error('The stairs did not turn')
    bot.setControlState('sneak', true)
    await wait(300)
    await clickBlock(3280, GROUND, 12)
    if (!await isTrue(`block 3280 ${GROUND} 12 oak_stairs[half=top]`)) throw new Error('The stairs are not upside down')
  },

  async PaintBrush () {
    await goTo(3310.5, GROUND, 10.5)
    await run(`setblock 3310 ${GROUND} 12 red_glazed_terracotta[facing=east]`)
    await giveSpecial('paintbrush')
    await run('item replace entity Tester weapon.offhand with blue_dye')
    await clickBlock(3310, GROUND, 12)
    if (!await isTrue(`block 3310 ${GROUND} 12 blue_glazed_terracotta[facing=east]`)) throw new Error('The block was not painted')
  },

  async DoorCloser () {
    await goTo(3340.5, GROUND, 10.5)
    await run('clear Tester')
    await run(`setblock 3340 ${GROUND} 12 oak_door[facing=south,half=lower]`)
    await run(`setblock 3340 ${GROUND + 1} 12 oak_door[facing=south,half=upper]`)
    await wait(300)
    await clickBlock(3340, GROUND, 12)
    if (!await isTrue(`block 3340 ${GROUND} 12 oak_door[open=true]`)) throw new Error('The door did not open')
    await wait(5500)
    for (const y of [GROUND, GROUND + 1]) {
      if (!await isTrue(`block 3340 ${y} 12 oak_door[open=false]`)) throw new Error('The door is still open')
    }
  },

  async CauldronWash () {
    await run(`tp Tester 3368.5 ${GROUND} 10.5 0 0`)
    await run(`setblock 3370 ${GROUND} 10 water_cauldron[level=3]`)
    await give('red_wool 5')
    await run(`tp Tester 3370.5 ${GROUND + 0.3} 10.5 0 90`) // Looks into the cauldron
    await wait(700)
    await bot.tossStack(bot.heldItem)
    await wait(1500)
    if (!await isTrue(`block 3370 ${GROUND} 10 water_cauldron[level=2]`)) {
      await run('data get entity @e[type=item,limit=1] Pos')
      throw new Error('The water was not used')
    }
    await wait(2000) // The player picks it up again
    await expect(has('white_wool'), 'The wool is not white')
  },

  async SlimeBoots () {
    await goTo(3400.5, GROUND, 10.5)
    await giveSpecial('slimeboots')
    await run('item replace entity Tester armor.feet from entity Tester container.0')
    await run('effect give Tester instant_health 1 10')
    await run(`tp Tester 3400.5 ${GROUND + 12} 10.5 0 0`)
    await wait(700)
    let hasLanded = false
    let height = 0
    for (let i = 0; i < 60; i++) {
      const up = bot.entity.position.y - GROUND
      hasLanded = hasLanded || up < 0.5
      if (hasLanded) height = Math.max(height, up)
      await wait(50)
    }
    if (bot.health < 20) throw new Error('The landing hurt: ' + bot.health)
    if (height < 3) throw new Error('The player did not bounce: ' + height)
  },

  async AutoPlant () {
    await goTo(3430.5, GROUND, 4.5)
    await run(`summon item 3430.5 ${GROUND} 15.5 {Item:{id:"minecraft:oak_sapling",Count:1b,count:1}}`)
    await wait(21500)
    if (!await isTrue(`block 3430 ${GROUND} 15 oak_sapling`)) throw new Error('The sapling was not planted')
  },

  async RecallScroll () {
    await goTo(3460.5, GROUND, 10.5)
    await giveSpecial('recallscroll')
    await lookAhead()
    bot.activateItem()
    await wait(300)
    await useOtherHand()
    await wait(6000)
    if (bot.entity.position.x > 3000) throw new Error('The player is not at home: ' + bot.entity.position)
    if (await exists(has('paper'))) throw new Error('The scroll is still there')
  },

  // Dies, so it comes last
  async DeathCompass () {
    await goTo(3490.5, GROUND, 10.5)
    await run('clear Tester')
    await run('kill Tester')
    await wait(3000)
    await expect(has('compass'), 'There is no compass')
    await run('clear Tester compass 0')
    await run('item replace entity Tester weapon.offhand from entity Tester container.0')
    await run('item replace entity Tester container.0 with air')
    await expect(has('compass'), 'The compass is not in the other hand')
    await goTo(3490.5, GROUND, 11.5)
    await wait(2500)
    if (await exists(has('compass'))) throw new Error('The compass is still there')
  }
}

play(tests)
