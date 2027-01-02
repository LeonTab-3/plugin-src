// Two players use the plugins that need somebody else: shops, presents, chats, protection and more.
/* global tester, friend */
const {
  GROUND, Vec3, check, count, hear, heard, hit, playTogether, prepare, run, staysHealthy, wait, waitFor
} = require('./two')

let x = 0

/** Every test has its own place. Friend stands so near that both can hit each other. */
async function nextPlace () {
  x += 30
  await prepare(x)
  await run(tester, `tp Friend ${x}.5 ${GROUND} 2.8 180 0`)
  tester.setQuickBarSlot(0)
  friend.setQuickBarSlot(0)
  await wait(300)
}

/** Puts what Tester holds into the hand of Friend. */
async function handOver () {
  await run(tester, 'item replace entity Friend container.0 from entity Tester container.0')
  await run(tester, 'clear Tester')
  await wait(300)
  check(friend.heldItem, 'Friend holds nothing')
}

async function useItem (bot) {
  bot.activateItem()
  await wait(500)
  bot.deactivateItem()
}

async function clickBlock (bot, place, side = new Vec3(0, 1, 0)) {
  await bot.activateBlock(bot.blockAt(place), side)
  await wait(700)
}

/** Kills somebody as if the other player did it. */
async function kill (victim, killer) {
  await run(tester, `damage ${victim} 1000 minecraft:player_attack by ${killer}`)
  await wait(1500) // The player comes back
}

const sees = (bot, name) => Object.values(bot.entities).some(entity => entity.username === name)

const tests = {
  async Autographs () {
    await nextPlace()
    await run(tester, 'give Tester stick')
    await run(tester, 'autograph Friend')
    await run(friend, 'autograph accept')
    await hear(/Friend signed your item/)
  },

  async Bounty () {
    await nextPlace()
    await run(tester, 'give Tester diamond 3')
    await run(tester, 'bounty Friend 2')
    await hear(/Tester put 2x diamond on the head of Friend/)
    await kill('Friend', 'Tester')
    await hear(/Tester killed Friend and earned 2x diamond/)
    check(count(tester, 'diamond') === 3, 'Tester has ' + count(tester, 'diamond') + ' diamonds')
  },

  async ChestLock () {
    await nextPlace()
    const chest = new Vec3(x + 2, GROUND, 2)
    await run(tester, `setblock ${x + 2} ${GROUND} 2 chest`)
    await run(tester, 'lock')
    await clickBlock(tester, chest)
    await hear(/Locked. Only you can open it/)
    await clickBlock(friend, chest)
    await hear(/This is locked/)
    check(!friend.currentWindow, 'Friend opened the locked chest')
    await run(tester, 'chesttrust Friend')
    await clickBlock(tester, chest)
    await clickBlock(friend, chest)
    check(friend.currentWindow, 'Friend cannot open the chest')
    friend.closeWindow(friend.currentWindow)
  },

  async ChestShop () {
    await nextPlace()
    await run(tester, 'give Tester chest')
    await tester.placeBlock(tester.blockAt(new Vec3(x + 2, GROUND - 1, 2)), new Vec3(0, 1, 0))
    await wait(500)
    await run(tester, 'clear Tester')
    await run(tester, 'give Tester oak_sign')
    tester.setControlState('sneak', true) // Without it the chest would open
    await wait(300)
    await tester.placeBlock(tester.blockAt(new Vec3(x + 2, GROUND, 2)), new Vec3(0, 0, -1))
    tester.setControlState('sneak', false)
    await wait(500)
    const sign = new Vec3(x + 2, GROUND, 1)
    tester.updateSign(tester.blockAt(sign), '[Shop]\n16 DIRT\n1 DIAMOND')
    await hear(/Your shop is open/)
    await run(tester, `item replace block ${x + 2} ${GROUND} 2 container.0 with dirt 20`)
    await run(tester, 'give Friend diamond 2')
    await clickBlock(friend, sign, new Vec3(0, 0, -1))
    check(count(friend, 'dirt') === 16, 'Friend got ' + count(friend, 'dirt') + ' blocks of dirt')
    check(count(friend, 'diamond') === 1, 'Friend has ' + count(friend, 'diamond') + ' diamonds')
  },

  async Cheques () {
    await nextPlace()
    await run(tester, 'give Tester diamond 5')
    await run(tester, 'cheque 5')
    await hear(/Here is your cheque/)
    await handOver()
    await useItem(friend)
    await hear(/You got 5 diamonds/)
    check(count(friend, 'diamond') === 5 && count(friend, 'paper') === 0, 'Friend does not have exactly 5 diamonds')
  },

  async CoinFlip () {
    await nextPlace()
    await run(tester, 'give @a diamond 4')
    await run(tester, 'coinflip 4')
    await run(friend, 'coinflip accept Tester')
    const winner = (await hear(/(Tester|Friend) wins 8x diamond/))[1]
    await wait(300)
    check(count(winner === 'Tester' ? tester : friend, 'diamond') === 8, 'The winner does not have 8 diamonds')
  },

  async Clans () {
    await nextPlace()
    await run(tester, 'clan create Wolves')
    await run(tester, 'clan invite Friend')
    await run(friend, 'clan join Wolves')
    await hear(/\[Wolves\] Friend joined the clan/)
    try {
      await staysHealthy(friend, () => hit(tester, friend), 'The clan does not protect its members')
      friend.chat('We are many')
      await hear(/\[Wolves\].*We are many/)
    } finally {
      await run(tester, 'clan disband')
    }
  },

  async Doorbells () {
    await nextPlace()
    await run(tester, 'give Tester oak_sign')
    await tester.placeBlock(tester.blockAt(new Vec3(x + 2, GROUND - 1, 2)), new Vec3(0, 1, 0))
    tester.updateSign(tester.blockAt(new Vec3(x + 2, GROUND, 2)), '[bell]')
    await hear(/Your doorbell is ready/)
    await run(tester, `setblock ${x + 2} ${GROUND} 3 stone_button[face=floor]`)
    await wait(300)
    await clickBlock(friend, new Vec3(x + 2, GROUND, 3))
    await hear(/Friend rings at your door/)
  },

  async Friends () {
    await nextPlace()
    await run(tester, 'friend add Friend')
    await run(friend, 'friend add Tester')
    await hear(/You and Friend are friends now/)
  },

  async Gifts () {
    await nextPlace()
    await run(tester, 'give Tester golden_apple 3')
    await run(tester, 'gift Friend Happy birthday')
    await useItem(tester)
    await hear(/This present is not for you/)
    await handOver()
    await useItem(friend)
    await hear(/You open the present/)
    check(count(friend, 'golden_apple') === 3, 'The apples are not there')
  },

  async InvisibilityCloak () {
    await nextPlace()
    await run(tester, 'cloak Friend')
    await run(tester, 'item replace entity Friend armor.chest from entity Friend container.0')
    check(sees(tester, 'Friend'), 'Tester does not see Friend')
    friend.setControlState('sneak', true)
    await waitFor(() => !sees(tester, 'Friend'), 'Tester still sees Friend')
    friend.setControlState('sneak', false)
    await waitFor(() => sees(tester, 'Friend'), 'Friend did not come back')
  },

  async InvSee () {
    await nextPlace()
    await run(tester, 'give Friend dirt 7')
    await run(tester, 'invsee Friend')
    await waitFor(() => tester.currentWindow, 'The inventory did not open')
    check(tester.currentWindow.slots.some(item => item?.name === 'dirt' && item.count === 7), 'The dirt is missing')
    tester.closeWindow(tester.currentWindow)
  },

  async Jail () {
    await nextPlace()
    await run(tester, `tp Tester ${x + 20}.5 ${GROUND} 0.5`)
    await run(tester, 'jail set')
    await run(tester, 'jail Friend 10m')
    await wait(500)
    check(friend.entity.position.x > x + 15, 'Friend is not in jail: ' + friend.entity.position)
    await run(friend, 'list')
    await hear(/Not in the jail/)
    await run(tester, 'unjail Friend')
    await hear(/You are free again/)
    await wait(500)
    check(friend.entity.position.x < x + 5, 'Friend did not come back: ' + friend.entity.position)
  },

  async Karma () {
    await run(tester, 'thank Friend')
    await hear(/Tester thanks Friend/)
  },

  async LifeSteal () {
    await nextPlace()
    await kill('Friend', 'Tester')
    const hearts = Number((await hear(/You stole a heart from Friend. You now have (\d+)/))[1])
    await kill('Tester', 'Friend')
    await hear(/You stole a heart from Tester. You now have \d+/)
    const full = hearts * 2 - 2
    await waitFor(() => tester.health === full, () => `Tester has ${tester.health} instead of ${full}`)
  },

  async LocalChat () {
    await nextPlace()
    friend.chat('I am near')
    await hear(/I am near/)
    await run(tester, `tp Friend ${x}.5 ${GROUND} 300.5`)
    friend.chat('I am far away')
    await hear(/Nobody is near enough/)
    await wait(500)
    check(!tester.heard.some(line => /I am far away/.test(line)), 'Tester heard it')
    await run(friend, 'shout Hello')
    await hear(/Friend shouts: Hello/)
  },

  async Marry () {
    await nextPlace()
    await run(tester, 'marry Friend')
    await run(friend, 'marry Tester')
    await hear(/are married now/)
    try {
      await staysHealthy(friend, () => hit(tester, friend), 'Partners hurt each other')
    } finally {
      await run(tester, 'divorce')
    }
    await hear(/Tester ended your marriage/)
  },

  async Mute () {
    await nextPlace()
    await run(tester, 'mute Friend 10m')
    friend.chat('Can you hear me')
    await hear(/You are muted for/)
    await wait(300)
    check(!heard.some(line => /Can you hear me/.test(line)), 'Tester heard it')
    await run(tester, 'unmute Friend')
    friend.chat('I am back')
    await hear(/I am back/)
  },

  async Nicknames () {
    await nextPlace()
    await run(tester, 'nick Boss')
    tester.chat('Who am I')
    await hear(/\*Boss.*Who am I/)
    await run(tester, 'nick off')
  },

  async Parry () {
    await nextPlace()
    await run(tester, 'give Tester iron_sword')
    await wait(300)
    tester.setControlState('sneak', true)
    await wait(80)
    const health = friend.health
    try {
      await staysHealthy(tester, () => hit(friend, tester), 'Tester was hurt')
      await hear(/Parried!/)
    } finally {
      tester.setControlState('sneak', false)
    }
    check(friend.health < health, 'The hit did not go back')
  },

  async Party () {
    await nextPlace()
    await run(tester, 'party invite Friend')
    await run(friend, 'party join Tester')
    await hear(/\[Party\] Friend joined/)
    try {
      await staysHealthy(tester, () => hit(friend, tester), 'The party does not protect')
    } finally {
      await run(friend, 'party leave')
      await run(tester, 'party leave')
    }
  },

  async PrivateMessages () {
    await run(tester, 'msg Friend Secret')
    await hear(/From Tester: Secret/)
    await run(friend, 'r Answer')
    await hear(/From Friend: Answer/)
  },

  async PvpToggle () {
    await nextPlace()
    await run(friend, 'pvp')
    try {
      await staysHealthy(friend, () => hit(tester, friend), 'Friend was hurt')
      await hear(/Friend does not want to fight/)
    } finally {
      await run(friend, 'pvp')
    }
    await wait(700)
    const health = friend.health
    await hit(tester, friend)
    await waitFor(() => friend.health < health, 'The fight does not work')
  },

  async Revenge () {
    await nextPlace()
    await kill('Friend', 'Tester')
    await hear(/Take revenge! You are stronger against Tester/)
    await kill('Tester', 'Friend')
    await hear(/Friend took revenge on Tester/)
  },

  async SafeZones () {
    await nextPlace()
    await run(tester, 'safezone create test 10')
    try {
      await staysHealthy(friend, () => hit(tester, friend), 'The zone does not protect')
      await run(tester, 'give Friend dirt')
      await run(tester, 'deop Friend') // Operators can build everywhere
      await friend.placeBlock(friend.blockAt(new Vec3(x + 2, GROUND - 1, 2)), new Vec3(0, 1, 0)).catch(() => {})
      await hear(/You cannot build here/)
    } finally {
      await run(tester, 'op Friend')
      await run(tester, 'safezone delete test')
    }
  },

  async ShowItem () {
    await nextPlace()
    await run(tester, 'give Tester diamond_sword')
    tester.chat('Look at my [item]')
    await hear(/Look at my \[Diamond Sword\]/)
  },

  async TipJar () {
    await nextPlace()
    const pot = new Vec3(x + 1, GROUND, 2)
    await run(tester, `setblock ${x + 1} ${GROUND} 2 flower_pot`)
    await wait(300)
    await tester.lookAt(pot.offset(0.5, 0.2, 0.5), true)
    await wait(300)
    await run(tester, 'tipjar')
    await hear(/This is your tip jar now/)
    await run(tester, 'give Friend diamond 2')
    await clickBlock(friend, pot)
    await hear(/Friend put a diamond into your tip jar/)
    await run(tester, 'tipjar collect')
    await wait(300)
    check(count(tester, 'diamond') === 1 && count(friend, 'diamond') === 1, 'The diamond did not arrive')
  },

  async Vanish () {
    await nextPlace()
    check(sees(friend, 'Tester'), 'Friend does not see Tester')
    await run(tester, 'vanish')
    await waitFor(() => !sees(friend, 'Tester'), 'Friend still sees Tester')
    await run(tester, 'vanish')
    await waitFor(() => sees(friend, 'Tester'), 'Tester did not come back')
  },

  async Warns () {
    await run(tester, 'warn Friend Too loud')
    await hear(/You were warned: Too loud/)
    await run(tester, 'unwarn Friend')
  }
}

// Somebody of the team could still talk, build and see everybody
playTogether(tests, 'deop Friend')
