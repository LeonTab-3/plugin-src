// Two players play the board games in the menus against each other, at random but until somebody wins.
/* global tester, friend */
const { check, hear, heard, playTogether, prepare, run, wait, waitFor } = require('./two')

const END = /wins|Nobody wins/
const LEFT = /left the (game|battle)/

/** Clicks slots with these names, or any of them, until the game is over. Random chess can take forever, so it may be stopped. */
async function playAtRandom (command, names = /^/, seconds = 60, mayStop = false) {
  await prepare(0)
  await run(tester, command + ' Friend')
  await run(friend, command + ' accept')
  await waitFor(() => tester.currentWindow && friend.currentWindow, 'The menu did not open')
  await wait(500)
  const first = look(tester.currentWindow)
  const end = Date.now() + seconds * 1000
  while (!heard.some(line => END.test(line)) && Date.now() < end) {
    for (const bot of [tester, friend]) clickSomething(bot, names)
    await wait(40)
  }
  await wait(500)
  check(tester.currentWindow && friend.currentWindow, 'The menu is closed')
  const last = look(tester.currentWindow)
  const isOver = heard.some(line => END.test(line))
  tester.closeWindow(tester.currentWindow)
  friend.closeWindow(friend.currentWindow)
  await wait(500)
  check(first !== last, 'Nothing happened')
  if (isOver) {
    check(!heard.some(line => LEFT.test(line)), 'The game was not over')
  } else {
    check(mayStop, 'Nobody won')
    await hear(LEFT)
  }
}

const look = window => window.slots.slice(0, window.inventoryStart).map(item => item?.name).join()

function clickSomething (bot, names) {
  const window = bot.currentWindow
  const slots = [...Array(window.inventoryStart).keys()].filter(slot => names.test(window.slots[slot]?.name ?? ''))
  // The server decides whose turn it is
  if (slots.length) bot.clickWindow(slots[Math.floor(Math.random() * slots.length)], 0, 0).catch(error => console.log('  ' + error.message))
}

playTogether({
  Battleship: () => playAtRandom('battleship', /light_blue/),
  Checkers: () => playAtRandom('checkers', /^/, 30, true),
  ConnectFour: () => playAtRandom('connectfour'),
  Domineering: () => playAtRandom('domineering'),
  DotsAndBoxes: () => playAtRandom('dotsandboxes'),
  Gomoku: () => playAtRandom('gomoku'),
  Isolation: () => playAtRandom('isolation'),
  Ludo: () => playAtRandom('ludo', /paper|concrete/, 150),
  Mancala: () => playAtRandom('mancala', /seeds/, 90),
  MiniChess: () => playAtRandom('minichess', /^/, 30, true),
  Nim: () => playAtRandom('nim'),
  PigDice: () => playAtRandom('pigdice', /quartz|chest/, 90),
  Pong: () => playAtRandom('pong', /nothing/, 90),
  Reversi: () => playAtRandom('reversi', /^/, 90),
  async RockPaperScissors () {
    await run(tester, 'rps Friend rock')
    await run(friend, 'rps Tester paper')
    await hear(/You: paper, Tester: rock\. You won!/)
    await hear(/You: rock, Friend: paper\. You lost\./)
  },
  SnakesAndLadders: () => playAtRandom('snakesandladders', /^/, 120),
  ThreeMorris: () => playAtRandom('threemorris')
})
