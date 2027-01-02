// Two players play all games with a Match.java for some seconds. They run, hit and click around without a plan.
// Afterwards everything has to be as it was before: the players, the blocks and the mobs.
const mineflayer = require('mineflayer')
const { Vec3 } = require('vec3')
const repairSpeed = require('./speed')

const version = process.argv[2]
const GROUND = -59 // Where somebody stands in the flat world
const PLAY_SECONDS = 10
const RADIUS = 32 // How far around the start the blocks are checked
const wait = millis => new Promise(resolve => setTimeout(resolve, millis))
// Every game has a command with the same words
const games = ['assassins', 'balloons', 'basketball', 'bedrush', 'boatrace', 'cakerace', 'chickenhunt', 'coinrush',
  'dodgeball', 'domination', 'dropper', 'freezetag', 'guessthebuild', 'juggernaut', 'lavarising', 'lightcycles', 'mazerun', 'microgames',
  'minerace', 'minigolf', 'pigrace', 'pillars', 'potionwars', 'quake', 'quizshow', 'randomweapons', 'sheepwars',
  'skywars', 'soccer', 'speedbuilders', 'splegg', 'thebridge', 'towerrace', 'tugofwar', 'woolgather']
let heard = [] // What the server said since the current game began
let tester, friend

function check (condition, message) {
  if (!condition) throw new Error(message)
}

async function run (bot, command) {
  bot.chat('/' + command)
  await wait(300)
}

/** Enters a command and returns the answer that fits. */
async function ask (command, answer) {
  const text = tester.awaitMessage(answer)
  tester.chat('/' + command)
  const result = await Promise.race([text, wait(8000)])
  check(result !== undefined, 'No answer to /' + command)
  return result
}

function isWon () {
  return heard.some(line => / won /.test(line))
}

/** One player runs around, looks at the other one and uses whatever is in the hand. */
async function act (bot, other) {
  const end = Date.now() + PLAY_SECONDS * 1000
  // After the game they could really hurt each other and dig in the real ground
  while (Date.now() < end && !isWon()) {
    const target = bot.nearestEntity(entity => entity.username === other.username)
    if (target && Math.random() < 0.7) {
      await bot.lookAt(target.position.offset(0, 1.2, 0), true)
    } else {
      await bot.look(Math.random() * 6.28, Math.random() - 0.7, true)
    }
    bot.setControlState('forward', Math.random() < 0.6)
    bot.setControlState('jump', Math.random() < 0.3)
    bot.setControlState('sneak', Math.random() < 0.15)
    bot.setQuickBarSlot(Math.floor(Math.random() * 4))
    if (target && target.position.distanceTo(bot.entity.position) < 3.5) bot.attack(target)
    await wait(150)
    if (isWon()) break
    bot.activateItem()
    const block = bot.blockAtCursor(4)
    if (block && Math.random() < 0.5) bot.activateBlock(block).catch(() => {})
    if (block && Math.random() < 0.3) bot.dig(block, true).catch(() => {})
    await wait(250)
    bot.deactivateItem()
  }
  bot.stopDigging()
  bot.clearControlStates()
}

async function play (command, x) {
  await run(tester, 'clear @a')
  await run(tester, `tp Tester ${x}.5 ${GROUND} 0.5 0 0`)
  await run(tester, `tp Friend ${x}.5 ${GROUND} 3.5 180 0`)
  // New chunks bring animals, and not all of them at once
  for (let quiet = 0, tries = 0; quiet < 3 && tries < 30; tries++) {
    const animals = await ask('kill @e[type=!player]', /No entity was found|Killed/)
    quiet = /No entity/.test(animals) ? quiet + 1 : 0
    await wait(700)
  }
  await run(friend, command)
  await run(tester, command)
  await run(tester, command + ' start')
  await wait(1000)
  check(!heard.some(line => /At least|No round/.test(line)), 'The game did not start')
  await Promise.all([act(tester, friend), act(friend, tester)])
  const isOver = isWon()
  await run(tester, command + ' stop')
  check(isOver || heard.some(line => /The round was stopped/.test(line)), 'The game did not run')
  await wait(2500)

  for (const [bot, z] of [[tester, 0.5], [friend, 3.5]]) {
    const where = bot.entity.position
    check(where.distanceTo(new Vec3(x + 0.5, GROUND, z)) < 2.5, `${bot.username} is not back: ${where}`)
    const wrong = bot.inventory.slots.filter(item => item && !(isOver && item.name === 'diamond'))
    check(wrong.length === 0, `${bot.username} still has ${wrong.map(item => item.name)}`)
    check(bot.game.gameMode === 'survival', `${bot.username} is in the mode ${bot.game.gameMode}`)
    check(bot.health === 20, `${bot.username} is hurt: ${bot.health}`)
  }
  // Gravel also falls down in the real Nether
  const left = await ask(`kill @e[type=!player,x=${x}.5,y=${GROUND},z=0.5,distance=..200]`, /No entity was found|Killed/)
  check(/No entity/.test(left), 'Left over: ' + left)
  // Filling only says that nothing changed when all the blocks were right
  const area = (from, to) => `fill ${x - RADIUS} ${from} ${-RADIUS} ${x + RADIUS} ${to} ${RADIUS}`
  const ground = await ask(area(GROUND - 1, GROUND - 1) + ' grass_block', /No blocks were filled|Successfully filled/)
  check(/No blocks/.test(ground), 'The ground is not the same: ' + ground)
  let changed = ''
  for (let y = GROUND; y < GROUND + 112; y += 7) {
    const air = await ask(area(y, y + 6) + ' air', /No blocks were filled|Successfully filled/)
    if (!/No blocks/.test(air)) changed += ` ${air} (${y - GROUND} above the ground)`
  }
  check(changed === '', 'Blocks were left over:' + changed)
}

function join (username) {
  const bot = mineflayer.createBot({ host: '127.0.0.1', username, version, auth: 'offline' })
  bot.on('messagestr', text => {
    heard.push(text)
    if (!/^(No blocks were filled|No entity was found)/.test(text)) console.log(`  ${username} hears: ${text}`)
  })
  bot.on('kicked', reason => fail(`${username} was kicked: ${JSON.stringify(reason)}`))
  bot.on('error', error => fail(`${username} lost the connection: ${error}`))
  return new Promise(resolve => bot.once('spawn', () => {
    repairSpeed(bot, version)
    resolve(bot)
  }))
}

function fail (message) {
  console.log('[ERROR]: ' + message)
  process.exit(1)
}

async function main () {
  tester = await join('Tester')
  friend = await join('Friend')
  await wait(3000)
  await run(tester, `gamerule ${version === '1.21.11' ? 'spawn_mobs' : 'doMobSpawning'} false`)
  for (const [number, command] of games.entries()) {
    console.log('TEST ' + command)
    heard = []
    try {
      await play(command, number * 200)
      console.log('PASSED ' + command)
    } catch (error) {
      console.log(`[ERROR]: ${command}: ${error.message}`)
      await run(tester, command + ' stop')
    }
  }
  tester.quit()
  friend.quit()
  console.log('FINISHED')
  await wait(1000)
  process.exit(0)
}

main()
