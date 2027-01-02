// Two players use what a community needs: money, orders, warps, chat rooms, ranks and more.
/* global tester, friend */
const { GROUND, Vec3, check, count, hear, playTogether, prepare, run, wait, waitFor } = require('./two')

let x = 0

/** Every test has its own place. */
async function nextPlace () {
  x += 32
  await prepare(x)
  tester.setQuickBarSlot(0)
  friend.setQuickBarSlot(0)
}

const give = (name, items) => run(tester, `give ${name} ${items}`)
const has = (bot, name, amount) => waitFor(() => count(bot, name) === amount,
  () => `${bot.username} has ${count(bot, name)} instead of ${amount} ${name}`)

/** Waits until this player hears it, because the other one may hear it as well. */
async function hearAlone (bot, text) {
  await waitFor(() => bot.heard.some(line => text.test(line)), `${bot.username} does not hear ${text}`)
}

async function clickBlock (bot, place) {
  await bot.activateBlock(bot.blockAt(place), new Vec3(0, 1, 0))
  await wait(700)
}

async function opens (bot, command) {
  await run(bot, command)
  await waitFor(() => bot.currentWindow, 'The menu did not open')
  await wait(300)
  return bot.currentWindow
}

const tests = {
  async Bank () {
    await nextPlace()
    await give('Tester', 'diamond 10')
    await run(tester, 'bank deposit 7')
    await hear(/Done. You have 7 diamonds in the bank/)
    await has(tester, 'diamond', 3)
    await run(tester, 'bank withdraw all')
    await hear(/Done. You have 0 diamonds in the bank/)
    await has(tester, 'diamond', 10)
    await run(tester, 'bank withdraw 1')
    await hear(/You only have 0 diamonds in the bank/)
  },

  async BuyOrders () {
    await nextPlace()
    await give('Tester', 'diamond 10')
    await give('Friend', 'dirt 20')
    await run(tester, 'order create dirt 16 5')
    const number = (await hear(/Your order has the number (\d+)/))[1]
    await has(tester, 'diamond', 5)
    await run(friend, 'order deliver ' + number)
    await hear(/Delivered! You got 5 diamonds/)
    await has(friend, 'diamond', 5)
    await has(friend, 'dirt', 4)
    await run(tester, 'order collect')
    await has(tester, 'dirt', 16)
  },

  async ChatColors () {
    await nextPlace()
    const menu = await opens(tester, 'chatcolor')
    await tester.clickWindow(menu.slots.findIndex(item => item?.name === 'lime_wool'), 0, 0)
    await hear(/You write in this color now/)
    await waitFor(() => !tester.currentWindow, 'The menu is still open')
  },

  async ChatRooms () {
    await nextPlace()
    await run(tester, 'room join den 1234')
    await run(friend, 'room join den')
    await hear(/This password is wrong/)
    tester.chat('Only for the room')
    await wait(1000)
    check(!friend.heard.some(line => line.includes('Only for the room')), 'Friend heard the secret')
    await run(friend, 'room join den 1234')
    await hearAlone(tester, /\[den\] Friend joined/)
    friend.chat('I am here')
    await hearAlone(tester, /\[den\] Friend: I am here/)
    await run(tester, 'room leave')
    await run(friend, 'room leave')
  },

  async Claims () {
    await nextPlace()
    const block = new Vec3(x + 2, GROUND, 2)
    await run(tester, `setblock ${x + 2} ${GROUND} 2 dirt`)
    await run(tester, 'claim')
    await hear(/This chunk is yours now/)
    await wait(500)
    await friend.dig(friend.blockAt(block), true).catch(() => {})
    await hearAlone(friend, /This land is protected/)
    await wait(500)
    check(friend.blockAt(block).name === 'dirt', 'Friend broke a protected block')
    await run(tester, 'claim trust Friend')
    await friend.dig(friend.blockAt(block), true)
    await waitFor(() => tester.blockAt(block).name === 'air', 'Friend still cannot build')
    await run(tester, 'unclaim')
    await hear(/This chunk is free again/)
  },

  async CommunityChest () {
    await nextPlace()
    await give('Tester', 'emerald 9')
    const menu = await opens(tester, 'communitychest')
    await tester.clickWindow(menu.slots.findIndex(item => item?.name === 'emerald'), 0, 1)
    await opens(friend, 'communitychest')
    await waitFor(() => friend.currentWindow.slots.some(item => item?.name === 'emerald'), 'Friend sees nothing')
    tester.closeWindow(tester.currentWindow)
    friend.closeWindow(friend.currentWindow)
  },

  async Countdown () {
    await run(tester, 'countdown 3s The show')
    await hear(/The show: The time is up!/, 8)
    await run(tester, 'countdown 10m Later')
    await waitFor(() => friend.bossBars.length, 'Friend sees no bar')
    await run(tester, 'countdown stop')
    await hear(/The countdown was stopped/)
  },

  async Coupons () {
    await nextPlace()
    await give('Tester', 'emerald 3')
    await run(tester, 'coupon create summer 1')
    await hear(/Players get it with \/redeem summer/)
    await run(friend, 'redeem summer')
    await has(friend, 'emerald', 3)
    await run(tester, 'redeem summer')
    await hearAlone(tester, /This code does not work/)
  },

  async Crates () {
    await nextPlace()
    const chest = new Vec3(x + 2, GROUND, 2)
    await run(tester, `setblock ${x + 2} ${GROUND} 2 chest`)
    await run(tester, 'crate set common')
    await clickBlock(tester, chest)
    await hear(/This is a common crate now/)
    await clickBlock(friend, chest)
    await hearAlone(friend, /You need a key for this common crate/)
    await run(tester, 'crate key Friend common')
    await wait(300)
    await clickBlock(friend, chest)
    await hear(/Friend won .* from a common crate/)
    await has(friend, 'tripwire_hook', 0)
    check(!friend.currentWindow, 'The crate opened like a chest')
  },

  async DailyReward () {
    await nextPlace()
    const menu = await opens(friend, 'daily')
    await friend.clickWindow(10, 0, 0)
    await wait(500)
    friend.closeWindow(menu)
    await has(friend, 'iron_ingot', 8)
  },

  async Diary () {
    await run(tester, 'diary Today I found a village')
    await hear(/It is in your diary/)
    await run(tester, 'diary')
    await hear(/Today I found a village/)
    await run(tester, 'diary delete')
    await run(tester, 'diary')
    await hear(/Your diary is empty|Write/)
  },

  async ItemFinder () {
    await nextPlace()
    await give('Friend', 'emerald 5')
    await run(tester, 'finditem emerald')
    await hear(/Friend: 5/)
  },

  async JobBoard () {
    await nextPlace()
    await give('Tester', 'diamond 5')
    await run(tester, 'jobboard offer 4 Build a bridge')
    await hear(/Tester offers a job for 4/)
    await run(friend, 'jobboard')
    const number = (await hear(/#(\d+) Tester:/))[1]
    await run(friend, 'jobboard take ' + number)
    await run(tester, 'jobboard pay ' + number)
    await hear(/You paid the worker/)
    await has(friend, 'diamond', 4)
    await has(tester, 'diamond', 1)
  },

  async LevelRewards () {
    await nextPlace()
    await run(tester, 'xp set Tester 0 levels')
    await run(tester, 'xp add Tester 5 levels')
    await hear(/Level 5! You get/)
    check(tester.inventory.items().length > 0, 'There is no reward')
  },

  async Lottery () {
    await nextPlace()
    await give('Tester', 'diamond 2')
    await give('Friend', 'diamond 2')
    await run(tester, 'lottery buy 2')
    await run(friend, 'lottery buy 2')
    await run(tester, 'lotterydraw')
    const winner = (await hear(/(Tester|Friend) won the lottery/))[1]
    await has(winner === 'Tester' ? tester : friend, 'diamond', 4)
  },

  async Mailbox () {
    await nextPlace()
    await run(tester, 'mail send Friend Hello from me')
    await give('Tester', 'emerald 2')
    await run(tester, 'mail item Friend')
    await has(tester, 'emerald', 0)
    await run(friend, 'mail')
    await hearAlone(friend, /Tester: Hello from me/)
    await has(friend, 'emerald', 2)
  },

  async News () {
    await run(tester, 'news add The server has &aa new world')
    await hearAlone(friend, /News: The server has a new world/)
  },

  async PlayerWarps () {
    await nextPlace()
    await give('Tester', 'diamond 64')
    await run(tester, 'pwarp create market')
    await hear(/Tester opened market/)
    await run(tester, `tp Friend ${x}.5 ${GROUND} 30.5`)
    await wait(500)
    await run(friend, 'pwarp market')
    await hearAlone(friend, /Welcome to market/)
    await waitFor(() => friend.entity.position.z < 3, 'Friend did not arrive')
    await run(tester, 'pwarp delete market')
    await hear(/market is closed/)
  },

  async Prestige () {
    await run(tester, 'xp set Tester 50 levels')
    await run(tester, 'prestige confirm')
    await hear(/Tester has 1/)
    await waitFor(() => tester.experience.level === 0, 'The levels are still there')
    await run(tester, 'effect give Tester instant_health 1 5')
    await waitFor(() => tester.health === 22, 'The heart is missing')
  },

  async Ranks () {
    await run(tester, 'rank set Friend veteran')
    await hear(/Friend now has the rank/)
    friend.chat('Hello')
    await hear(/Veteran.*Friend.*Hello/)
    await run(tester, 'rank reset Friend')
  },

  async Spawn () {
    await nextPlace()
    await run(tester, 'setspawn')
    await run(tester, `tp Friend ${x}.5 ${GROUND} 30.5`)
    await wait(500)
    await run(friend, 'spawn')
    await hearAlone(friend, /Do not move for/)
    await waitFor(() => friend.entity.position.z < 3, 'Friend did not arrive', 8)
  },

  async StockMarket () {
    await nextPlace()
    await give('Tester', 'diamond 64')
    await run(tester, 'stocks buy CreeperCorp 2')
    await hear(/Bought 2 shares of CreeperCorp/)
    await run(tester, 'stocks sell CreeperCorp 3')
    await hear(/You only have 2 shares/)
    await run(tester, 'stocks sell CreeperCorp 2')
    await hear(/Sold 2 shares of CreeperCorp/)
    check(count(tester, 'diamond') <= 64, 'Selling at once should not give a profit')
  },

  async TimeCapsule () {
    await nextPlace()
    await give('Tester', 'emerald 4')
    await run(tester, 'capsule 7d')
    await hear(/Buried for/)
    await has(tester, 'emerald', 0)
    await run(tester, 'capsule open')
    await hear(/No capsule is ready/)
  },

  async TodoList () {
    await run(tester, 'todo add Build a bridge')
    await run(friend, 'todo take 1')
    await hearAlone(friend, /This is yours now: Build a bridge/)
    await run(tester, 'todo')
    await hearAlone(tester, /1\. .*Build a bridge.*Friend/)
    await run(friend, 'todo done 1')
    await hearAlone(tester, /Friend finished: Build a bridge/)
  },

  async Warps () {
    await nextPlace()
    await run(tester, 'setwarp home')
    await run(tester, `tp Friend ${x}.5 ${GROUND} 30.5`)
    await wait(500)
    await run(friend, 'warp home')
    await hearAlone(friend, /Do not move for/)
    await hear(/Welcome to home!/, 8)
    check(friend.entity.position.z < 3, 'Friend did not arrive')
    await run(tester, 'delwarp home')
    await hear(/Warp home deleted/)
  }
}

playTogether(tests)
