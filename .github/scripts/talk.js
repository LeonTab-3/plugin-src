// Two players talk, guess, vote and fight. They use the commands and the chat like everybody on a server does.
/* global tester, friend */
const {
  GROUND, Vec3, barOf, check, count, hear, hit, playTogether, prepare, run, wait, waitFor, walk
} = require('./two')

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
async function hearAlone (bot, text, seconds = 5) {
  await waitFor(() => bot.heard.some(line => text.test(line)), `${bot.username} does not hear ${text}`, seconds)
}

async function say (bot, text) {
  bot.chat(text)
  await wait(500)
}

async function opens (bot, command) {
  await run(bot, command)
  await waitFor(() => bot.currentWindow, 'The menu did not open')
  await wait(300)
  return bot.currentWindow
}

async function click (bot, slot) {
  await bot.clickWindow(slot, 0, 0)
  await wait(250)
}

/** Friend is a normal player while this runs, because operators may do everything. */
async function asGuest (action) {
  await run(tester, 'deop Friend')
  try {
    await action()
  } finally {
    await run(tester, 'op Friend')
  }
}

async function dig (bot, place) {
  await bot.dig(bot.blockAt(place), true)
  await wait(300)
}

/** Tester is so strong that one hit is enough. */
async function beStrong () {
  await nextPlace()
  await give('Tester', 'netherite_sword')
  await run(tester, 'effect give Tester strength 20 200 true')
  await wait(700)
}

async function killFriend () {
  await beStrong()
  let isDead = false
  friend.once('death', () => { isDead = true })
  await hit(tester, friend)
  await waitFor(() => isDead, 'Friend is still alive')
  await wait(1500) // Until Friend is back
}

async function killMob (type) {
  await beStrong()
  await run(tester, `tp Friend ${x}.5 ${GROUND} 12.5`)
  await run(tester, `summon ${type} ${x}.5 ${GROUND} 2.5 {NoAI:1b,Silent:1b}`)
  const isNear = entity => entity.position.distanceTo(tester.entity.position) < 4
  const find = () => tester.nearestEntity(entity => entity.name === type && isNear(entity))
  await waitFor(find, `There is no ${type}`)
  await tester.lookAt(find().position.offset(0, 0.6, 0), true)
  tester.attack(find())
  await wait(700)
}

const tests = {
  // First, because nobody can walk before that
  async ServerRules () {
    await run(tester, 'rules')
    await hear(/1\. Be nice to each other/)
    await run(tester, 'rules accept')
    await hearAlone(tester, /Thank you! Have fun/)
    await run(friend, 'rules accept')
    await hearAlone(friend, /Thank you! Have fun/)
  },

  async Achievements () {
    await nextPlace()
    await dig(tester, new Vec3(x + 1, GROUND - 1, 1))
    await dig(tester, new Vec3(x + 1, GROUND - 1, 0))
    await hear(/Tester reached mined level 1!/)
    await has(tester, 'diamond', 1)
    const window = await opens(tester, 'achievements')
    check(window.slots[10], 'The menu is empty')
    tester.closeWindow(window)
  },

  async Afk () {
    await run(tester, 'afk')
    await hear(/Tester is now away/)
    await tester.look(1.5, 0.3, true)
    await hear(/Tester is back/)
  },

  async BeeInfo () {
    await nextPlace()
    await run(tester, `setblock ${x} ${GROUND} 2 beehive[honey_level=5]`)
    await wait(500)
    tester.setControlState('sneak', true)
    await wait(300)
    try {
      await tester.activateBlock(tester.blockAt(new Vec3(x, GROUND, 2)))
      await hear(/0 bees inside {2}Full, but without a campfire/)
    } finally {
      tester.setControlState('sneak', false)
    }
  },

  async Bingo () {
    await nextPlace()
    await run(tester, 'bingo start')
    await hear(/Bingo! Collect three items/)
    const window = await opens(friend, 'bingo')
    const row = [12, 13, 14].map(slot => window.slots[slot].name)
    friend.closeWindow(window)
    for (const item of row) await give('Friend', item)
    await hear(/Bingo! Friend won!/)
    await has(friend, 'diamond', 5)
  },

  async BlockInfo () {
    await nextPlace()
    await tester.lookAt(new Vec3(x + 0.5, GROUND, 2.5), true)
    await run(tester, 'blockinfo')
    await waitFor(() => /Grass block/.test(barOf(tester)?.title), () => 'The bar says ' + barOf(tester)?.title)
    await run(tester, 'blockinfo')
  },

  async BlockStack () {
    const window = await opens(tester, 'blockstack')
    for (let i = 0; i < 60 && !tester.heard.some(line => /Everything is full/.test(line)); i++) await click(tester, 52)
    await hear(/Everything is full. You have \d+ points/)
    tester.closeWindow(window)
  },

  async Collections () {
    await nextPlace()
    await run(tester, `setblock ${x} ${GROUND - 1} 2 farmland`)
    await run(tester, `setblock ${x} ${GROUND} 2 carrots[age=7]`)
    await wait(500)
    await dig(tester, new Vec3(x, GROUND, 2))
    await hear(/Collection carrot: step 1! You get 3 diamonds/)
    await has(tester, 'diamond', 3)
  },

  async CommandAliases () {
    await run(tester, 'day')
    await hear(/Set the time to 1000/)
  },

  async CommandBlocker () {
    await asGuest(async () => {
      await run(friend, 'plugins')
      await hearAlone(friend, /This command does not exist/)
    })
  },

  async CommandCooldowns () {
    await asGuest(async () => {
      await run(friend, 'lovemeter Tester')
      await hearAlone(friend, /Friend \+ Tester: \d+%/)
      await run(friend, 'lovemeter Tester')
      await hearAlone(friend, /Wait \d+ seconds before you use this again/)
    })
  },

  async CommandCosts () {
    await nextPlace()
    await give('Friend', 'diamond 5')
    await asGuest(async () => {
      await run(friend, 'horoscope')
      await hearAlone(friend, /This costs 2 diamonds. Enter it again to pay/)
      await run(friend, 'horoscope')
      await hearAlone(friend, /Lucky item/)
    })
    await has(friend, 'diamond', 3)
  },

  async CommandSpy () {
    await run(tester, 'commandspy')
    await hear(/You see the commands of others now/)
    await run(friend, 'streak')
    await hearAlone(tester, /Friend: \/streak/)
    await run(tester, 'commandspy')
  },

  async DailyDeals () {
    await nextPlace()
    await give('Tester', 'diamond 64')
    const window = await opens(tester, 'deals')
    const offer = window.slots[11]
    await click(tester, 11)
    const price = Number((await hear(/Bought for (\d+) diamonds/))[1])
    tester.closeWindow(window)
    await has(tester, 'diamond', 64 - price)
    check(count(tester, offer.name) > 0, `Tester did not get ${offer.name}`)
  },

  async DailyQuests () {
    await nextPlace()
    await dig(tester, new Vec3(x + 1, GROUND - 1, 1))
    await run(tester, 'quests')
    await hear(/1\/2 Mine 2x grass block/)
    await dig(tester, new Vec3(x + 1, GROUND - 1, 0))
    await hear(/Quest done: Mine 2x grass block/)
    await has(tester, 'emerald', 4)
  },

  async Dice () {
    await nextPlace()
    await run(tester, 'dice 2d6')
    await hearAlone(friend, /Tester rolls 2d6: .*\d/)
  },

  async DimensionLock () {
    await nextPlace()
    await run(tester, 'dimension close nether')
    await hear(/The Nether is closed/)
    await asGuest(async () => {
      await run(tester, 'execute in minecraft:the_nether run tp Friend 0 80 0')
      await hearAlone(friend, /This dimension is still closed/)
    })
    await run(tester, 'dimension open nether')
    await hear(/The Nether is open!/)
  },

  async EightBall () {
    await run(tester, '8ball Will it rain?')
    await hearAlone(friend, /Tester asks: Will it rain\?/)
    await hearAlone(friend, /Magic ball: ./)
  },

  async Emotes () {
    await nextPlace()
    await run(friend, 'emote hug Tester')
    await hearAlone(tester, /Friend hugs Tester/)
  },

  async FirstWords () {
    await run(tester, 'joinmessage join Hello')
    await hear(/The text needs \{name\}/)
    await run(tester, 'joinmessage join {name} is in the house')
    await hear(/Everybody will see: Tester is in the house/)
  },

  async FlyTime () {
    await nextPlace()
    await give('Friend', 'diamond 3')
    await run(friend, 'fly')
    await hearAlone(friend, /You have no flying time/)
    await run(friend, 'fly buy 2')
    await hearAlone(friend, /You can now fly for 4m 0s/)
    await has(friend, 'diamond', 1)
    await run(friend, 'fly')
    await hearAlone(friend, /Jump twice to fly/)
    await run(friend, 'fly')
    await hearAlone(friend, /Flying is off/)
  },

  async Giveaway () {
    await nextPlace()
    await give('Tester', 'diamond 3')
    await run(tester, 'giveaway start')
    await hear(/Tester gives away 3x diamond/)
    await has(tester, 'diamond', 0)
    await run(friend, 'giveaway join')
    await hear(/Friend won 3x diamond/, 8)
    await has(friend, 'diamond', 3)
  },

  async HappyHour () {
    await run(tester, 'happyhour start')
    await hearAlone(friend, /Happy hour! You get 2.0x experience/)
    await run(tester, 'happyhour start')
    await hear(/It already is happy hour/)
  },

  async HelpOp () {
    await asGuest(async () => {
      await run(friend, 'helpop How do I fly')
      await hearAlone(tester, /\[Question\] Friend: How do I fly/)
      await run(tester, 'answer Friend With wings')
      await hearAlone(friend, /\[Answer\] Tester: With wings/)
    })
  },

  async InviteOnly () {
    await run(tester, 'invite Newbie')
    await hear(/Newbie can join now/)
    await run(tester, 'invite list')
    await hear(/You invited: newbie/)
  },

  async ItemBan () {
    await nextPlace()
    await give('Friend', 'dirt 2')
    await run(tester, 'itemban add dirt')
    await hear(/dirt is forbidden now/)
    await asGuest(async () => {
      await friend.activateBlock(friend.blockAt(new Vec3(x + 1, GROUND - 1, 3)), new Vec3(0, 1, 0))
      await hearAlone(friend, /dirt is forbidden on this server/)
    })
    await has(friend, 'dirt', 2)
    await run(tester, 'itemban remove dirt')
    await hear(/dirt is allowed now/)
  },

  async Jokes () {
    await run(tester, 'joke')
    await hearAlone(friend, /\[#\d+\] .*\(by Server/)
    await run(friend, 'joke like')
    await run(tester, 'joke top')
    await hear(/1x /)
  },

  async KillStreak () {
    await killFriend()
    await run(tester, 'killstreak')
    await hear(/Your streak: 1, your best: 1/)
  },

  async KillMessagePlugin () {
    await killFriend()
    await hear(/Friend has been killed by Tester using netherite sword/)
  },

  async PlayerHeads () {
    await killFriend()
    await walk(tester, x + 0.5, 3.5)
    await has(tester, 'player_head', 1)
  },

  async PvpRating () {
    await killFriend()
    await run(tester, 'rating')
    await hear(/Tester has a rating of 1\d\d\d/)
    await run(tester, 'rating top')
    await hear(/2\. Friend: 9\d\d/)
  },

  async RespawnShield () {
    await killFriend()
    await hearAlone(friend, /You are safe for 6 seconds/)
    await run(tester, `tp Friend ${x}.5 ${GROUND} 3.5`)
    await wait(300)
    const health = friend.health
    await hit(tester, friend)
    await wait(500)
    check(friend.health === health, 'The shield does not help')
    await hearAlone(friend, /Your shield is gone/, 8)
  },

  async Kits () {
    await nextPlace()
    await asGuest(async () => {
      await run(friend, 'kit starter')
      await hearAlone(friend, /You got the kit starter/)
      await has(friend, 'bread', 16)
      await run(friend, 'kit starter')
      await hearAlone(friend, /You can get this kit again in 2[34]h/)
      await run(friend, 'kit vip')
      await hearAlone(friend, /There is no kit called vip for you/)
    })
  },

  async LastStand () {
    await nextPlace()
    await run(tester, 'effect give Friend instant_health 1 10 true')
    await run(tester, 'damage Friend 15')
    await hearAlone(friend, /Last stand! You hit harder now/)
    await run(tester, 'effect give Friend instant_health 1 10 true')
  },

  async LightCheck () {
    await run(tester, 'lightcheck')
    await hear(/Monsters can spawn at the flames/)
    await wait(1500)
    await run(tester, 'lightcheck')
    await hear(/The flames are off/)
  },

  async LoginStreak () {
    await run(tester, 'streak')
    await hear(/You were here 1 days in a row. The next reward comes on day 2/)
  },

  async LuckyWheel () {
    await nextPlace()
    const window = await opens(tester, 'wheel')
    tester.closeWindow(window)
    const [, amount, name] = await hear(/You win (\d+) ([a-z ]+)!/)
    await has(tester, name.replaceAll(' ', '_'), Number(amount))
    await run(tester, 'wheel')
    await hear(/You already turned it today/)
  },

  async Mentions () {
    await run(friend, 'mentions')
    await hear(/You do not hear a sound for your name anymore/)
    await run(friend, 'mentions')
    await hear(/You hear a sound when somebody writes your name/)
    let sounds = 0
    const listen = () => sounds++
    friend.on('hardcodedSoundEffectHeard', listen)
    friend.on('soundEffectHeard', listen)
    await say(tester, 'Hello Friend, how are you?')
    await wait(500)
    friend.off('hardcodedSoundEffectHeard', listen)
    friend.off('soundEffectHeard', listen)
    check(sounds > 0, 'There was no sound')
  },

  async MobEggs () {
    await killMob('cow')
    await hear(/A spawn egg! What a luck/)
  },

  async Moods () {
    await run(tester, 'mood busy')
    await hear(/Everybody sees it in the player list/)
    const shown = () => String(friend.players.Tester.displayName)
    await waitFor(() => shown().includes('[busy]'), () => 'The list shows ' + shown())
    await run(tester, 'mood off')
  },

  async NextPlayer () {
    await nextPlace()
    await run(tester, 'nextplayer')
    await hear(/You are watching Friend/)
    await waitFor(() => tester.game.gameMode === 'spectator', 'Tester is no spectator')
    await run(tester, 'nextplayer stop')
    await hear(/You are back/)
    await waitFor(() => tester.game.gameMode === 'survival', 'Tester still is a spectator')
  },

  async NumberGuess () {
    await nextPlace()
    await run(tester, 'guessnumber')
    await hear(/I think of a number from 1 to 500/)
    let low = 1
    let high = 500
    for (;;) {
      const guess = Math.floor((low + high) / 2)
      await say(friend, String(guess))
      const answer = (await hear(new RegExp(`^${guess}: my number is (higher|lower)|Friend found it: ${guess}!`)))[1]
      if (!answer) break
      if (answer === 'higher') low = guess + 1
      else high = guess - 1
      check(low <= high, 'The hints are wrong')
    }
    await has(friend, 'diamond', 1)
  },

  async PlayerInfo () {
    await run(tester, 'playerinfo Friend')
    await hear(/Health: \d+\.0 of 20\.0/)
    await hear(/Operator: yes/)
  },

  async PlayerNotes () {
    await run(tester, 'note Friend builds nice houses')
    await hear(/The note is saved/)
    await run(tester, 'note Friend')
    await hear(/1\. .*Tester: builds nice houses/)
    await run(tester, 'note Friend delete 1')
    await hear(/The note is gone/)
  },

  async QuietChat () {
    await run(tester, 'quietchat')
    await hear(/The chat is quiet/)
    await asGuest(async () => {
      await say(friend, 'Is somebody here')
      await wait(500)
    })
    check(!tester.heard.some(line => /Is somebody here/.test(line)), 'Tester still sees the chat')
    await run(tester, 'quietchat')
    await hear(/You see the chat again/)
  },

  async Quotes () {
    await say(friend, 'My chicken can fly')
    await run(tester, 'quote save Friend')
    await hear(/Saved forever: Friend: My chicken can fly/)
    await run(friend, 'quote friend')
    await hearAlone(friend, /^Friend: My chicken can fly/)
  },

  async RareDrops () {
    await killMob('pig')
    await hear(/Tester got a rare drop: 2 emerald/)
  },

  async Referral () {
    await nextPlace()
    await run(friend, 'referral Tester')
    await hearAlone(friend, /Both of you get a present/)
    await has(friend, 'iron_ingot', 16)
    await has(tester, 'diamond', 2)
    await run(tester, 'referral Friend')
    await hearAlone(tester, /You invited this player yourself/)
  },

  async RolePlay () {
    await nextPlace()
    await run(friend, 'act dances')
    await hearAlone(tester, /\* Friend dances/)
    await run(friend, 'attempt jump over the moon')
    await hearAlone(tester, /\* Friend tries to jump over the moon: it (works|fails)/)
    await run(friend, 'whisperto be quiet')
    await hearAlone(tester, /Friend whispers: be quiet/)
  },

  async Roulette () {
    await nextPlace()
    await give('Tester', 'diamond 10')
    const window = await opens(tester, 'roulette')
    await click(tester, 7)
    await click(tester, 45)
    await click(tester, 53)
    const prize = Number((await hear(/It is \d+.* You get (\d+) diamonds/))[1])
    await click(tester, 46) // This one comes back
    tester.closeWindow(window)
    await has(tester, 'diamond', 8 + prize)
  },

  async ScratchCards () {
    await nextPlace()
    await give('Tester', 'diamond 5')
    const window = await opens(tester, 'scratchcard')
    for (const slot of [3, 4, 5, 12, 13, 14, 21, 22, 23]) await click(tester, slot)
    const prize = Number((await hear(/Nothing this time|You win (\d+) diamonds/))[1] || 0)
    tester.closeWindow(window)
    await has(tester, 'diamond', 3 + prize)
  },

  async SecretChat () {
    await run(tester, 'secretword moon')
    await run(tester, 'secret meet me at the well')
    await hearAlone(tester, /\[Secret\] Tester: meet me at the well/)
    await hearAlone(friend, /\[Secret\] Tester: /)
    check(!friend.heard.some(line => /meet me/.test(line)), 'Friend can read the secret')
    await run(friend, 'secretword moon')
    await run(tester, 'secret bring cake')
    await hearAlone(friend, /\[Secret\] Tester: bring cake/)
  },

  async Seen () {
    await run(tester, 'seen Friend')
    await hear(/Friend is online/)
    await run(tester, 'seen Nobody')
    await hear(/Nobody was never here/)
  },

  async ServerGoals () {
    await run(tester, 'goal')
    await hear(/Our goal: Kill 1 monsters/)
    await killMob('zombie')
    await hear(/We did it! Kill 1 monsters/)
    await has(tester, 'diamond', 5)
  },

  async SpinBottle () {
    await run(tester, 'spinbottle')
    await hear(/At least two others have to be near you/)
  },

  async StaffList () {
    await run(tester, 'staff')
    await hear(/team: Friend, Tester/)
  },

  async Story () {
    await nextPlace()
    await run(tester, 'story add Once there was a pig.')
    await hearAlone(friend, /Tester writes: Once there was a pig/)
    await run(tester, 'story add It was pink.')
    await hearAlone(tester, /Now somebody else has to write/)
    await run(friend, 'story add It was green.')
    await hearAlone(tester, /Friend writes: It was green/)
    await run(tester, 'story book')
    await has(tester, 'written_book', 1)
  },

  async SuggestionBox () {
    await run(friend, 'suggest Build more roads')
    const number = (await hear(/Your idea has the number (\d+)/))[1]
    await run(tester, 'suggestions vote ' + number)
    await hear(/You voted for idea/)
    await run(tester, 'suggestions')
    await hear(new RegExp(`#${number} .*1 .*Build more roads`))
    await run(tester, 'suggestions done ' + number)
    await hearAlone(friend, /Done! An idea of Friend: Build more roads/)
  },

  async TypingRace () {
    await run(tester, 'typingrace')
    const text = (await hear(/Type this: (.*)/))[1]
    await say(tester, text)
    await hearAlone(tester, /Copying is not typing/)
    await say(friend, text.replaceAll('\u200b', ''))
    await hear(/Friend wins with \d+ words per minute/)
  },

  async VoteKick () {
    await run(tester, 'votekick Friend too loud')
    await hear(/A team member is online. Ask them for help/)
  },

  async VoteTime () {
    await nextPlace()
    await run(tester, 'time set 18000')
    await run(friend, 'voteday')
    await hear(/Friend votes for day/)
    await hear(/The players have chosen day!/)
    await run(tester, 'weather rain')
    await wait(500)
    await run(friend, 'votesun')
    await hear(/The players have chosen good weather!/)
  },

  async WordChain () {
    await run(tester, 'wordchain start')
    await hear(/The first word is minecraft. The next one begins with T/)
    await say(friend, 'tiger')
    await hear(/tiger \(2\) The next one begins with R/)
    await say(tester, 'rabbit')
    await hear(/rabbit \(3\)/)
    await run(tester, 'wordchain stop')
    await hear(/It had 3 words/)
  },

  async WordGuess () {
    for (const word of ['stone', 'light', 'bread', 'ocean', 'swamp', 'honey']) {
      if (!friend.heard.some(line => /found the word of today/.test(line))) await run(friend, 'wordguess ' + word)
    }
    await hear(/Friend found the word of today|No more tries. The word was [a-z]{5}/)
  },

  async WouldYouRather () {
    await run(tester, 'wouldyourather')
    await hearAlone(friend, /Would you rather .* \(\/choose 1\)/)
    await run(tester, 'choose 1')
    await run(friend, 'choose 1')
    await hearAlone(friend, /You would rather/)
    await hear(/: 100%, .*: 0%/, 8)
  },

  async Riddles () {
    await nextPlace()
    await hear(/Riddle: What has cities but no houses\?/, 70)
    await say(friend, 'A map!')
    await hear(/Friend solved the riddle: a map/)
    await has(friend, 'diamond', 1)
  }
}

playTogether(tests)
