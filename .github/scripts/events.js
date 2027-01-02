// A player starts events, chats and has the tools of the team. Like in play.js, this needs a real server.
/* global bot */
const {
  GROUND, Vec3, clickBlock, dig, exists, expect, give, giveSpecial, goTo, has, hears, isNew, lookAhead,
  placeOn, play, rule, run, stack, summon, until, wait
} = require('./helpers')

let x = 0

/** Every test has its own place. */
async function nextPlace () {
  x += 32
  await goTo(x + 0.5, GROUND, 10.5)
}

const hasStack = (item, amount) => `entity @a[name=Tester,nbt={Inventory:[${stack(item, amount)}]}]`

/** Like a hit with a very good weapon. */
async function strike (type, damage) {
  await run(`damage @e[type=${type},limit=1] ${damage} player_attack by Tester`)
  await wait(700)
}

/** Waits in the dark until a monster appears by itself. */
async function waitForMonster (selector, message) {
  await run(`gamerule ${rule('doMobSpawning')} true`)
  await run('gamemode creative Tester') // Nobody should hurt the player
  await run('time set midnight')
  try {
    await until('entity ' + selector, message, 60)
  } finally {
    await run(`gamerule ${rule('doMobSpawning')} false`)
    await run('time set day')
    await run('gamemode survival Tester')
  }
}

const tests = {
  async AdvancementRewards () {
    await nextPlace()
    await run('clear Tester')
    await hears('diamonds for this advancement', () => run('advancement grant Tester only nether/all_effects'))
    await until('entity ' + has('diamond'), 'There are no diamonds')
    await run('advancement revoke Tester everything')
  },

  async BlockLog () {
    await nextPlace()
    await give('stone')
    await placeOn(x, GROUND - 1, 13)
    await run('blocklog')
    await hears('Tester', async () => {
      bot._client.write('block_dig', { status: 0, location: new Vec3(x, GROUND, 13), face: 1, sequence: 1 })
    })
    await run('blocklog')
    await until(`block ${x} ${GROUND} 13 stone`, 'The lookup broke the block')
  },

  async BloodMoon () {
    await nextPlace()
    await run(`setblock ${x} ${GROUND} 13 red_bed[part=foot,facing=south]`)
    await run(`setblock ${x} ${GROUND} 14 red_bed[part=head,facing=south]`)
    await run('bloodmoon start')
    await hears('You cannot sleep during a blood moon.', () => clickBlock(x, GROUND, 13))
    try {
      await waitForMonster('@e[type=zombie,nbt={BukkitValues:{"bloodmoon:strong":1b}}]', 'They are not strong')
    } finally {
      await run('bloodmoon stop')
    }
  },

  async BossFight () {
    await nextPlace()
    await run('clear Tester')
    await run('effect give Tester resistance 30 4')
    await run('boss spawn')
    await expect('@e[type=wither_skeleton]', 'There is no boss')
    await strike('wither_skeleton', 200)
    await wait(1000)
    await expect('@e[type=zombie,name=Servant]', 'There are no servants')
    await hears('You dealt 100% of the damage.', () => strike('wither_skeleton', 500))
    await until('entity ' + has('diamond'), 'There is no reward')
    if (await exists('@e[type=zombie,name=Servant]')) throw new Error('The servants are still there')
  },

  async Calculator () {
    await hears('= 27', () => run('calc 3 * (4 + 5)'))
  },

  async ChatBubbles () {
    await nextPlace()
    bot.chat('Hello world')
    await wait(500)
    if (!await exists('@e[type=armor_stand,distance=..4]')) throw new Error('There is no bubble')
    await wait(5000)
    if (await exists('@e[type=armor_stand]')) throw new Error('The bubble does not disappear')
  },

  async ChatGuard () {
    await nextPlace()
    await wait(1000)
    bot.chat('This is a test')
    await wait(1500)
    await hears('You already said that.', async () => bot.chat('This is a test'))
  },

  async ChestLog () {
    await nextPlace()
    await run(`setblock ${x} ${GROUND} 12 chest[facing=north]`)
    await give('emerald', ' 7', ' 7')
    await clickBlock(x, GROUND, 12)
    const chest = bot.currentWindow
    if (!chest) throw new Error('The chest did not open')
    await bot.clickWindow(chest.inventoryStart + 27, 0, 1)
    await wait(500)
    bot.closeWindow(chest)
    await wait(300)
    await bot.lookAt(new Vec3(x + 0.5, GROUND + 0.5, 12.5), true)
    await wait(300)
    await hears('emerald', () => run('chestlog'))
  },

  async Counting () {
    await hears('The next number is 1', () => run('counting'))
    await wait(1000)
    bot.chat('1')
    await wait(1000)
    await hears('counted twice', async () => bot.chat('2'))
  },

  async DropParty () {
    await nextPlace()
    await run('dropparty start')
    await wait(13000)
    const drops = await exists('@e[type=item]')
    await run('dropparty stop')
    if (!drops && !bot.inventory.items().length) throw new Error('Nothing falls from the sky')
  },

  async Earthquake () {
    await nextPlace()
    await run('earthquake')
    await wait(5000)
    if (bot.entity.position.distanceTo(new Vec3(x + 0.5, GROUND, 10.5)) < 0.05) throw new Error('Nobody stumbled')
    await wait(6000)
  },

  async EliteMobs () {
    await nextPlace()
    await waitForMonster('@e[type=zombie,nbt={CustomNameVisible:1b}]', 'There is no special monster')
  },

  async Emoji () {
    await wait(1000)
    await hears('❤', async () => bot.chat('I :heart: this'))
  },

  async EndlessParkour () {
    await nextPlace()
    await run('endlessparkour')
    await wait(1000)
    if (bot.entity.position.y < GROUND + 20) throw new Error('The player is not high in the air')
    await hears('You made 0 jumps.', async () => {
      bot.setControlState('back', true)
      await wait(500)
      bot.setControlState('back', false)
      await wait(2000)
    })
    await expect(`@a[name=Tester,x=${x}.5,y=${GROUND},z=10.5,distance=..1]`, 'The player is not back')
    if (bot.health < 20) throw new Error('The fall hurt')
  },

  async EntityCounter () {
    await nextPlace()
    await summon('cow', `${x}.5`, 13)
    await summon('cow', `${x}.5`, 15)
    await hears('2 cow', () => run('entities cow'))
  },

  async FastModes () {
    await nextPlace()
    await run('gm c')
    await wait(300)
    const creative = bot.game.gameMode
    await run('gm s')
    await wait(300)
    if (creative !== 'creative' || bot.game.gameMode !== 'survival') throw new Error('The game mode did not change')
    await run('god on')
    await run('damage Tester 6')
    const health = bot.health
    await run('god off')
    if (health < 20) throw new Error('The player is hurt: ' + health)
  },

  async Hangman () {
    await hears('Hangman!', () => run('hangman'))
    // Either the player finds the word or the man hangs
    await hears('word', async () => {
      for (const letter of 'eaionrtslcudpmhgbfywkvxzjq') await run('hangman ' + letter)
    })
  },

  async InventoryRestore () {
    await nextPlace()
    await give('diamond', ' 9', ' 9')
    await run('kill Tester')
    await wait(3000)
    await run('kill @e[type=item]')
    await run('clear Tester')
    await run('restoreinv Tester')
    await hears('You got your lost items back.', () => run('restoreinv Tester 1'))
    await until(hasStack('diamond', 9), 'The diamonds are not back')
  },

  async Jobs () {
    await nextPlace()
    await run('job miner')
    await run(`fill ${x} ${GROUND} 12 ${x} ${GROUND + 1} 12 coal_ore`)
    await give('iron_pickaxe')
    await dig(x, GROUND, 12)
    await hears('your job, 1 done', () => run('job'))
  },

  async Loans () {
    await nextPlace()
    await run('clear Tester')
    await hears('Here are 5 diamonds', () => run('loan 5'))
    await until(hasStack('diamond', 5), 'The diamonds are missing')
    await run('give Tester diamond 20')
    await hears('diamonds back', () => run('loan pay'))
    await hears('You have no loan', () => run('loan'))
  },

  async Meteor () {
    await goTo(x + 0.5, GROUND, -200.5) // Far away from everything else
    const answer = bot.awaitMessage(/A meteor landed at x (-?\d+), y (-?\d+), z (-?\d+)/)
    await run('meteor')
    const text = await Promise.race([answer, wait(5000)])
    if (!text) throw new Error('There is no meteor')
    const [, mx, my, mz] = text.match(/x (-?\d+), y (-?\d+), z (-?\d+)/)
    await goTo(Number(mx) + 0.5, Number(my) + 4, Number(mz) + 0.5)
    const middle = bot.blockAt(new Vec3(Number(mx), Number(my), Number(mz)))
    if (!/magma|obsidian|ore/.test(middle.name)) throw new Error('The meteor is made of ' + middle.name)
  },

  async MobArmor () {
    await nextPlace()
    const armor = isNew ? 'equipment:{head:{id:"minecraft:iron_helmet"}}' : 'ArmorItems:[{id:"minecraft:iron_helmet"}]'
    await waitForMonster(`@e[type=zombie,nbt={${armor}}]`, 'No zombie wears a helmet')
  },

  async MobBook () {
    await nextPlace()
    await summon('cow', `${x}.5`, 13)
    await hears('New in your mob book: Cow', () => strike('cow', 50))
  },

  async Parkour () {
    await nextPlace()
    await run('parkour create test')
    for (const [part, z] of [['start', 12], ['check', 14], ['finish', 16]]) {
      await goTo(x + 0.5, GROUND, z + 0.5)
      await run(`parkour ${part} test`)
    }
    await goTo(x + 0.5, GROUND, 10.5)
    await lookAhead()
    await hears('Finished in', async () => {
      bot.setControlState('forward', true)
      await wait(2500)
      bot.setControlState('forward', false)
    })
  },

  async PiggyBank () {
    await nextPlace()
    await giveSpecial('piggybank')
    await run('give Tester diamond 3')
    await lookAhead()
    bot.activateItem()
    await wait(500)
    await hears('diamonds fall out', () => run('piggybank smash'))
  },

  async Pinata () {
    await nextPlace()
    await run('pinata start')
    await goTo(x + 0.5, GROUND, 8.5)
    await run('data merge entity @e[type=sheep,limit=1] {NoAI:1b}')
    const sheep = bot.nearestEntity(entity => entity.name === 'sheep')
    if (!sheep) throw new Error('There is no pinata')
    await hears('Tester broke the pinata!', async () => {
      for (let i = 0; i < 25; i++) {
        await bot.lookAt(sheep.position.offset(0, 0.7, 0), true)
        bot.attack(sheep)
        await wait(150)
      }
    })
    if (!await exists('@e[type=item]') && !bot.inventory.items().length) throw new Error('There are no presents')
  },

  async Polls () {
    await hears('Poll: Cats?', () => run('poll create Cats? / Yes / No'))
    await hears('You voted for: Yes', () => run('poll 1'))
    await hears('The poll is over!', () => run('poll end'))
  },

  async RandomDrops () {
    await nextPlace()
    await run('randomdrops on')
    for (let i = 0; i < 4; i++) {
      await run(`setblock ${x} ${GROUND} 12 dirt`)
      await wait(300)
      await dig(x, GROUND, 12)
    }
    await run('randomdrops off')
    await goTo(x + 0.5, GROUND, 12.5)
    await wait(1000)
    const names = bot.inventory.items().map(item => item.name)
    if (!names.length || names.includes('dirt')) throw new Error('These things dropped: ' + names)
  },

  async ShrinkingBorder () {
    await nextPlace()
    await run('shrinkborder 100 40 1')
    await goTo(x + 53.5, GROUND, 10.5) // A few blocks outside
    await wait(3000)
    const health = bot.health
    await run('shrinkborder stop')
    if (health === 20) throw new Error('The border does nothing')
    await hears('59999968', () => run('worldborder get'))
  },

  async SkyIsland () {
    await nextPlace()
    await hears('Your island is ready!', () => run('island'))
    await wait(1500)
    if (bot.entity.position.y < 50) throw new Error('The player is not in the sky')
    const ground = bot.blockAt(bot.entity.position.offset(0, -0.5, 0))
    if (!ground || ground.name === 'air') throw new Error('There is no island')
  },

  async StaffMode () {
    await nextPlace()
    await give('diamond', ' 4', ' 4')
    await run('staffmode')
    await wait(500)
    if (await exists(has('diamond'))) throw new Error('The items are still there')
    await run(`damage Tester 6`)
    if (bot.health < 20) throw new Error('The player is hurt')
    await run(`tp Tester ${x}.5 ${GROUND} 50.5`)
    await run('staffmode')
    await wait(500)
    await until(hasStack('diamond', 4), 'The items are not back')
    await expect(`@a[name=Tester,x=${x}.5,y=${GROUND},z=10.5,distance=..1]`, 'The player is not back')
  },

  async TimeLock () {
    await run('timelock night')
    await wait(3000)
    const time = bot.time.timeOfDay
    await wait(3000)
    const later = bot.time.timeOfDay
    await run('timelock off')
    await run('time set day')
    if (time !== later || time < 13000) throw new Error(`The time is not locked: ${time} and ${later}`)
  },

  async TreasureMaps () {
    await nextPlace()
    await giveSpecial('treasuremap')
    await lookAhead()
    await hears('The treasure lies', async () => bot.activateItem())
  },

  async Waypoints () {
    await nextPlace()
    await run('waypoint add camp')
    await goTo(x + 0.5, GROUND, 40.5)
    await run('waypoint go camp')
    await wait(1500)
    await hears('You arrived at camp.', async () => {
      await goTo(x + 0.5, GROUND, 11.5)
      await wait(1500)
    })
  }
}

play(tests)
