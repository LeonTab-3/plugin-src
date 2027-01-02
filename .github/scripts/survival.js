// A player uses useful commands, menus and small helpers. Like in play.js, this needs a real server.
/* global bot */
const {
  GROUND, Vec3, clickBlock, exists, expect, give, giveSpecial, goTo, has, hears, hit, hurt, isOld, isTrue, lookAhead,
  play, run, shoot, stack, summon, until, useOtherHand, wait, withEffect, writeSign
} = require('./helpers')

let x = 0

/** Every test has its own place. */
async function nextPlace () {
  x += 30
  await goTo(x + 0.5, GROUND, 10.5)
}

const hasStack = (item, amount) => `entity @a[name=Tester,nbt={Inventory:[${stack(item, amount)}]}]`

/** Does something that opens a menu. */
async function opens (action) {
  await action()
  for (let i = 0; i < 10 && !bot.currentWindow; i++) await wait(200)
  if (!bot.currentWindow) throw new Error('The menu did not open')
  return bot.currentWindow
}

async function useItem () {
  bot.activateItem()
  await wait(700)
  bot.deactivateItem()
}

/** Eats or drinks what is in the hand. */
async function consume () {
  bot.activateItem()
  await wait(2700)
  bot.deactivateItem()
}

const tests = {
  async AnvilRepair () {
    await nextPlace()
    await run(`setblock ${x} ${GROUND} 13 chipped_anvil`)
    await give('iron_block')
    bot.setControlState('sneak', true)
    await wait(300)
    await clickBlock(x, GROUND, 13)
    bot.setControlState('sneak', false)
    await until(`block ${x} ${GROUND} 13 anvil`, 'The anvil is still broken')
    if (await exists(has('iron_block'))) throw new Error('The iron was not used')
  },

  async ArmorStands () {
    await nextPlace()
    await run(`summon armor_stand ${x}.5 ${GROUND} 12.5`)
    await run('armorstand arms')
    await hit('armor_stand')
    await expect('@e[type=armor_stand,nbt={ShowArms:1b}]', 'The armor stand has no arms')
  },

  async AutoTool () {
    await nextPlace()
    await run(`setblock ${x} ${GROUND} 13 stone`)
    await give('dirt')
    await run('item replace entity Tester container.3 with iron_pickaxe')
    await run('autotool')
    const digging = bot.dig(bot.blockAt(new Vec3(x, GROUND, 13)), true).catch(() => {}) // It is stopped below
    await wait(700)
    const slot = bot.quickBarSlot
    bot.stopDigging()
    await digging
    await run('autotool')
    bot.setQuickBarSlot(0)
    if (slot !== 3) throw new Error('The player holds slot ' + slot)
  },

  async BlockText () {
    await nextPlace()
    await give('stone')
    await run('blocktext HI')
    await until(`block ${x} ${GROUND + 4} 12 stone`, 'There is no letter')
    await until(`block ${x - 1} ${GROUND + 4} 12 air`, 'The letter is too wide')
    await run('blocktext undo')
    await until(`block ${x} ${GROUND + 4} 12 air`, 'The text is still there')
  },

  async CampfireRest () {
    await nextPlace()
    await run(`setblock ${x} ${GROUND} 13 campfire`)
    await hurt(6)
    const before = bot.health
    await wait(9500) // The player has to sit still for a moment first
    if (bot.health <= before) throw new Error(`The fire does not help: ${before} and ${bot.health}`)
  },

  async ChainLightning () {
    await nextPlace()
    await giveSpecial('chainlightning')
    await summon('iron_golem', `${x}.5`, 13)
    await summon('husk', `${x + 2}.5`, 14)
    await expect('@e[type=husk,nbt={Health:20.0f}]', 'The husk is not healthy')
    for (let i = 0; i < 12; i++) { // It happens with four of ten hits
      await hit('iron_golem')
      if (!await exists('@e[type=husk,nbt={Health:20.0f}]')) return
    }
    throw new Error('The lightning did not jump')
  },

  async ChestLock () {
    await nextPlace()
    await run(`setblock ${x} ${GROUND} 13 chest`)
    await run(`item replace block ${x} ${GROUND} 13 container.0 with diamond`)
    await run('clear Tester')
    await run('lock')
    await clickBlock(x, GROUND, 13)
    await run(`setblock ${x} ${GROUND - 1} 13 hopper`)
    await wait(1500)
    await until(`data block ${x} ${GROUND} 13 Items[0]`, 'The hopper emptied the locked chest')
    await run('unlock')
    await clickBlock(x, GROUND, 13)
    await until(`data block ${x} ${GROUND - 1} 13 Items[0]`, 'The hopper does not work after /unlock')
  },

  async ChestSort () {
    await nextPlace()
    await run('clear Tester')
    await run('item replace entity Tester container.12 with stone 3')
    await run('item replace entity Tester container.30 with stone 5')
    await run('sort')
    await until(hasStack('stone', 8), 'The stones are not together')
  },

  async Disenchanter () {
    await nextPlace()
    await give('iron_sword')
    await run('enchant Tester sharpness 2')
    await run('give Tester book')
    await run('xp set Tester 10 levels')
    await run('disenchant')
    await expect(has('enchanted_book'), 'There is no enchanted book')
    if (await exists(has('book'))) throw new Error('The empty book is still there')
    if (bot.experience.level !== 4) throw new Error('The player has level ' + bot.experience.level)
  },

  async Doorbells () {
    await nextPlace()
    await hears('Your doorbell is ready', () => writeSign(x, GROUND, 13, '[bell]'))
  },

  async EnderBag () {
    await nextPlace()
    await giveSpecial('enderbag')
    const menu = await opens(useItem)
    bot.closeWindow(menu)
  },

  async EnergyDrink () {
    await nextPlace()
    await giveSpecial('energydrink')
    await consume()
    await expect(withEffect('@a[name=Tester]', 'haste'), 'The drink does nothing')
    await run('effect clear Tester')
  },

  async FoodPlus () {
    await nextPlace()
    await give('honey_bottle')
    await consume()
    await expect(withEffect('@a[name=Tester]', 'speed'), 'Honey does not make fast')
    await run('effect clear Tester')
  },

  async Holograms () {
    await nextPlace()
    await run('hologram create test &6Hello')
    await expect('@e[type=armor_stand,name=Hello]', 'There is no text')
    await run('hologram delete test')
    await wait(500)
    if (await exists('@e[type=armor_stand,name=Hello]')) throw new Error('The text is still there')
  },

  async HomeStone () {
    await nextPlace()
    await giveSpecial('homestone')
    await useItem()
    await wait(5500)
    if (Math.abs(bot.entity.position.x) > 10) throw new Error('The player is still at ' + bot.entity.position)
  },

  async HotbarRows () {
    await nextPlace()
    await give('stone')
    bot.setControlState('sneak', true)
    await wait(300)
    bot._client.write('block_dig', { status: 6, location: { x: 0, y: 0, z: 0 }, face: 0, sequence: 0 })
    await wait(500)
    bot.setControlState('sneak', false)
    await expect('@a[name=Tester,nbt={Inventory:[{Slot:9b,id:"minecraft:stone"}]}]', 'The rows did not move')
  },

  async ItemFilter () {
    await nextPlace()
    await give('dirt')
    await run('filter')
    await run('clear Tester')
    await run(`summon item ${x}.5 ${GROUND} 10.5 {Item:${stack('dirt', 1)}}`)
    await wait(1500)
    if (await exists(has('dirt'))) throw new Error('The player picked the dirt up')
    await run('filter clear')
    await until(`entity ${has('dirt')}`, 'The player does not pick it up again')
  },

  async ItemNames () {
    await nextPlace()
    await give('stone')
    await run('xp set Tester 5 levels')
    await hears('Your item was changed', () => run('rename Hello'))
    if (!JSON.stringify(bot.heldItem).includes('Hello')) throw new Error('The item has no name')
  },

  async JumpTo () {
    await nextPlace()
    await run(`setblock ${x} ${GROUND + 1} 30 stone`)
    await lookAhead()
    await run('jumpto')
    await wait(700)
    const { y, z } = bot.entity.position
    if (Math.abs(y - GROUND - 2) > 0.5 || Math.abs(z - 30.5) > 0.5) {
      throw new Error('The player is at ' + bot.entity.position)
    }
  },

  async LunchBox () {
    const inBox = amount => `entity @a[name=Tester,nbt={BukkitValues:{"lunchbox:bread":${amount}}}]`
    await nextPlace()
    await giveSpecial('lunchbox')
    await run('give Tester bread 5')
    const menu = await opens(useItem)
    const bread = menu.slots.findIndex(item => item?.name === 'bread')
    await bot.clickWindow(bread, 0, 1) // With shift it jumps into the box
    bot.closeWindow(menu)
    await until(inBox(5), 'The bread is not in the box')
    await run('effect give Tester hunger 3 255')
    await wait(4000)
    if (await isTrue(inBox(5))) throw new Error('The player ate nothing')
    if (bot.food < 15) throw new Error('The player is still hungry: ' + bot.food)
  },

  async NetherCoords () {
    await hears('10, -10', () => run('nethercoords 80 -80'))
  },

  async OreCompass () {
    await nextPlace()
    await run(`setblock ${x + 3} ${GROUND + 2} 12 coal_ore`)
    await giveSpecial('orecompass')
    await hears('coal ore, 2 blocks higher', useItem)
  },

  async PinLock () {
    await nextPlace()
    await opens(() => run('pin set'))
    await hears('Your PIN is saved', async () => {
      for (const slot of [12, 13, 14, 40]) {
        await bot.clickWindow(slot, 0, 0)
        await wait(200)
      }
    })
    await hears('no PIN anymore', () => run('pin remove'))
  },

  async PortableWorkbench () {
    await nextPlace()
    await giveSpecial('portableworkbench')
    const menu = await opens(useItem)
    bot.closeWindow(menu)
  },

  async QuickHelp () {
    await nextPlace()
    await hurt(8)
    await run('heal')
    await wait(500)
    if (bot.health < 20) throw new Error('The player has only ' + bot.health)
  },

  async Recycler () {
    await nextPlace()
    await give('diamond_chestplate')
    await run('recycle')
    await until(hasStack('diamond', 4), 'The player did not get four diamonds')
  },

  async RepairScroll () {
    await nextPlace()
    await giveSpecial('repairscroll')
    await useOtherHand(isOld ? 'iron_sword{Damage:100}' : 'iron_sword[damage=100]')
    await hears('It is as good as new', useItem)
    if (await exists(has('paper'))) throw new Error('The scroll was not used')
  },

  async SellHand () {
    await nextPlace()
    await run('clear Tester')
    await run('give Tester coal 70')
    await run('sell all')
    await until(hasStack('diamond', 1), 'There is no diamond')
    await until(hasStack('coal', 6), 'The rest is not there')
  },

  async Shapes () {
    await nextPlace()
    await give('stone')
    await run('shape pyramid 3')
    await until(`block ${x} ${GROUND + 3} 10 stone`, 'The pyramid has no top')
    await run('shape undo')
    await until(`block ${x} ${GROUND + 3} 10 air`, 'The pyramid is still there')
  },

  async SignColors () {
    await nextPlace()
    await writeSign(x, GROUND, 13, '&6Hello')
    await hears('gold', () => run(`data get block ${x} ${GROUND} 13 front_text`))
  },

  async SummonStaff () {
    await nextPlace()
    await giveSpecial('summonstaff')
    await useItem()
    await expect('@e[type=wolf,name="Ghost wolf"]', 'There are no wolves')
  },

  async SupplyDrop () {
    await hears('A supply drop landed', async () => {
      await run('supplydrop')
      await wait(3000)
    })
  },

  async TargetPractice () {
    await nextPlace()
    await run(`setblock ${x} ${GROUND + 1} 23 target`)
    await give('bow')
    await run('give Tester arrow')
    await lookAhead(0.03)
    await hears('points!', async () => {
      await shoot()
      await wait(700)
    })
  },

  async Thirst () {
    await hears('Water: ||||', () => run('thirst'))
  },

  async TrashCan () {
    await nextPlace()
    await give('stone')
    const menu = await opens(() => run('trash'))
    await bot.clickWindow(menu.slots.findIndex(item => item?.name === 'stone'), 0, 1)
    await hears('The items are gone', async () => bot.closeWindow(menu))
    await run('trash undo')
    await expect(has('stone'), 'The stone did not come back')
  },

  async XpBank () {
    await run('xp set Tester 0 points')
    await run('xp set Tester 10 levels')
    await run('xpbank deposit 4')
    await wait(300)
    if (bot.experience.level !== 6) throw new Error('The player has level ' + bot.experience.level)
    await run('xpbank withdraw all')
    await wait(300)
    if (bot.experience.level !== 10) throw new Error('The player got back only level ' + bot.experience.level)
  }
}

play(tests)
