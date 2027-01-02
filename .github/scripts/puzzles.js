// A player solves the puzzles in the menus. Like in play.js, this needs a real server.
/* global bot */
const { GROUND, goTo, lookAhead, play, run, wait } = require('./helpers')

const WAYS = [[1, 0], [-1, 0], [0, 1], [0, -1]]

const look = slot => bot.currentWindow?.slots[slot]?.name
const amount = slot => bot.currentWindow?.slots[slot]?.count ?? 0
const describe = slot => JSON.stringify(bot.currentWindow?.slots[slot]?.customName ?? '').replaceAll('\\', '')
const range = length => [...Array(length).keys()]
const neighbors = (slot, width, height) => WAYS.map(([x, y]) => [slot % width + x, Math.floor(slot / width) + y])
  .filter(([x, y]) => x >= 0 && x < width && y >= 0 && y < height).map(([x, y]) => y * width + x)

async function click (slot, button = 0, mode = 0) {
  await bot.clickWindow(slot, button, mode)
  await wait(120) // The server draws the menu again
}

/** Opens the menu and repeats the step until this message arrives. Returns the message. */
async function solve (command, pattern, step, seconds = 60) {
  let answer
  const listen = message => { if (pattern.test(message)) answer = message }
  bot.on('messagestr', listen)
  try {
    await run(command)
    for (let i = 0; i < 15 && !bot.currentWindow; i++) await wait(200)
    if (!bot.currentWindow) throw new Error('The menu did not open')
    await wait(300)
    const end = Date.now() + seconds * 1000
    while (!answer) {
      if (Date.now() > end) throw new Error('This message is missing: ' + pattern)
      await step()
      await wait(20)
    }
    return answer
  } finally {
    bot.removeListener('messagestr', listen)
    if (bot.currentWindow) bot.closeWindow(bot.currentWindow)
    await wait(300)
  }
}

/** Finds the shortest way from the start to a state where isGoal is true. Returns the steps, or null. */
function search (start, isGoal, next, key = JSON.stringify) {
  const before = new Map([[key(start), null]])
  const open = [start]
  for (let i = 0; i < open.length; i++) {
    const state = open[i]
    if (isGoal(state)) {
      const steps = []
      for (let entry = before.get(key(state)); entry; entry = before.get(key(entry.state))) steps.unshift(entry.step)
      return steps
    }
    for (const [step, other] of next(state)) {
      if (!before.has(key(other))) {
        before.set(key(other), { state, step })
        open.push(other)
      }
    }
  }
  return null
}

function groupOf (colors, start, width) {
  const group = new Set([start])
  for (const slot of group) {
    for (const other of neighbors(slot, width, colors.length / width)) {
      if (colors[other] === colors[start]) group.add(other)
    }
  }
  return group
}

const tests = {
  async BinaryPuzzle () {
    await solve('binarypuzzle', /Solved! Every line is right/, async () => {
      const slot = field => Math.floor(field / 6) * 9 + field % 6 + 1
      const names = { blue_concrete: 1, orange_concrete: 2 }
      const fixed = range(36).map(field => names[look(slot(field))] ?? 0)
      const fields = [...fixed]
      const isFine = line => !/111|222/.test(line.join('')) && [1, 2].every(c => line.filter(x => x === c).length <= 3)
      const fits = field => isFine(range(6).map(i => fields[field - field % 6 + i])) &&
        isFine(range(6).map(i => fields[field % 6 + i * 6]))
      const fill = field => {
        if (field === 36) return true
        if (fixed[field]) return fits(field) && fill(field + 1)
        for (const color of [1, 2]) {
          fields[field] = color
          if (fits(field) && fill(field + 1)) return true
        }
        fields[field] = 0
        return false
      }
      if (!fill(0)) throw new Error('This has no solution: ' + fixed)
      for (const field of range(36)) {
        for (let i = 0; !fixed[field] && i < fields[field]; i++) await click(slot(field))
      }
      await wait(300)
    })
  },

  async Blackjack () {
    await solve('blackjack', /(You win|You lose|Nobody wins) with \d+ to \d+/, async () => {
      await click(30)
      if (look(32) === 'red_wool') await click(32)
    })
  },

  async Breakout () {
    const end = Date.now() + 8000
    const text = await solve('breakout', /You broke \d+ bricks/, async () => {
      const ball = range(54).find(slot => look(slot) === 'snowball')
      if (ball === undefined || Date.now() > end) return
      if (look(45 + ball % 9) !== 'light_gray_concrete') await click(45 + ball % 9)
    })
    if (/broke 0 /.test(text)) throw new Error('No brick broke')
  },

  async CardGolf () {
    await solve('cardgolf', /You took/, async () => {
      for (const column of range(7)) {
        const last = range(5).findLast(row => look(row * 9 + column + 1))
        if (last === undefined) continue
        const distance = Math.abs(amount(last * 9 + column + 1) - amount(49))
        if (distance === 1 || distance === 12) return click(last * 9 + column + 1)
      }
      await click(46)
    })
  },

  async ColorSort () {
    await solve('colorsort', /Sorted with \d+ moves/, async () => {
      const glasses = range(9).map(glass => range(4).map(row => look(row * 9 + glass)).filter(Boolean))
      const isDone = glass => !glass.length || glass.length === 4 && new Set(glass).size === 1
      const seen = new Set()
      const find = state => {
        if (state.every(isDone)) return []
        const key = state.map(glass => glass.join()).sort().join('|')
        if (seen.has(key)) return null
        seen.add(key)
        for (const from of range(9)) {
          const color = state[from][0]
          if (!color || isDone(state[from])) continue
          for (const to of range(9)) {
            const fits = state[to].length ? state[to][0] === color : new Set(state[from]).size > 1
            if (from === to || state[to].length === 4 || !fits) continue
            const next = state.map(glass => [...glass])
            while (next[from][0] === color && next[to].length < 4) next[to].unshift(next[from].shift())
            const rest = find(next)
            if (rest) return [[from, to], ...rest]
          }
        }
        return null
      }
      const moves = find(glasses)
      if (!moves) throw new Error('This has no solution: ' + glasses.join('|'))
      for (const [from, to] of moves) {
        await click(from)
        await click(to)
      }
      await wait(300)
    })
  },

  async CookieClicker () {
    await run('cookieclicker')
    await wait(1000)
    if (!bot.currentWindow) throw new Error('The menu did not open')
    for (let i = 0; i < 15; i++) await click(13)
    await click(20)
    await wait(300)
    if (!describe(20).includes('Spoon: 1')) throw new Error('There is no spoon: ' + describe(20))
    // The game also reports two fast clicks as a double click
    await click(13)
    await click(13)
    await click(13, 0, 6)
    await wait(300)
    const text = describe(13)
    bot.closeWindow(bot.currentWindow)
    if (!text.includes('"4 cookies')) throw new Error('This should be 4 cookies: ' + text)
  },

  async FlappyBat () {
    await solve('flappybat', /You passed \d+ walls/, () => wait(200))
  },

  async FloodIt () {
    await solve('floodit', /Everything has one color after/, async () => {
      const colors = range(54).map(look)
      const own = groupOf(colors, 0, 9)
      const sizeWith = color => groupOf(colors.map((c, i) => own.has(i) ? color : c), 0, 9).size
      const best = [...new Set(colors)].filter(c => c !== colors[0]).sort((a, b) => sizeWith(b) - sizeWith(a))[0]
      if (best) await click(colors.indexOf(best))
    })
  },

  async Frogger () {
    await solve('frogger', /You crossed the road \d+ times/, async () => {
      const frog = range(54).find(slot => look(slot) === 'slime_ball')
      if (frog >= 9) await click(frog - 9)
    })
  },

  async Game2048 () {
    await solve('2048', /No more moves\. You have \d+ points/, async () => {
      for (const arrow of [16, 24, 16, 26, 34]) await click(arrow)
    }, 150)
  },

  async GameOfLife () {
    await run('gameoflife')
    await wait(1000)
    for (const slot of [21, 22, 23]) await click(slot)
    const alive = look(22)
    await click(45)
    await wait(300)
    const now = [13, 22, 31, 21, 23].map(slot => look(slot) === alive)
    bot.closeWindow(bot.currentWindow)
    if (now.join() !== 'true,true,true,false,false') throw new Error('The cells are wrong: ' + now)
  },

  async GoldDigger () {
    await run('give Tester diamond 64')
    await solve('golddigger', /You take \d+ diamonds out of the mine/, async () => {
      if (look(8) === 'lime_concrete') await click(8)
      await click(range(45).find(slot => look(slot) === 'stone'))
      if (look(8) === 'chest') await click(8)
    })
  },

  async HigherLower () {
    await solve('higherlower', /You were right \d+ times/, () => click(amount(13) > 25 ? 11 : 15))
  },

  async IceSlide () {
    await solve('iceslide', /You got there with \d+ moves/, async () => {
      const start = range(54).find(slot => look(slot) === 'player_head')
      const goal = range(54).find(slot => look(slot) === 'emerald')
      const steps = search(start, field => field === goal, field => WAYS.map(([right, down]) => {
        let now = field
        while (true) {
          const x = now % 9 + right
          const y = Math.floor(now / 9) + down
          if (x < 0 || x > 8 || y < 0 || y > 5 || look(y * 9 + x) === 'stone') break
          now = y * 9 + x
        }
        return [now, now]
      }))
      if (!steps) throw new Error('There is no way to the emerald')
      for (const field of steps) await click(field)
      await wait(300)
    })
  },

  async KnightsTour () {
    const jumps = field => [[1, 2], [2, 1], [-1, 2], [-2, 1], [1, -2], [2, -1], [-1, -2], [-2, -1]]
      .map(([x, y]) => [field % 6 + x, Math.floor(field / 6) + y])
      .filter(([x, y]) => x >= 0 && x < 6 && y >= 0 && y < 6).map(([x, y]) => y * 6 + x)
    const visited = new Set([0])
    const free = field => jumps(field).filter(other => !visited.has(other))
    const go = field => {
      if (visited.size === 36) return true
      for (const next of free(field).sort((a, b) => free(a).length - free(b).length)) {
        visited.add(next)
        if (go(next)) return true
        visited.delete(next)
      }
      return false
    }
    go(0)
    await solve('knightstour', /You visited all fields/, async () => {
      for (const field of visited) await click(Math.floor(field / 6) * 9 + field % 6 + 1)
      await wait(300)
    })
  },

  async LightsOut () {
    await solve('lightsout', /It is dark! You needed/, async () => {
      const slot = lamp => Math.floor(lamp / 5) * 9 + lamp % 5 + 2
      const lamps = range(25).map(lamp => look(slot(lamp)) === 'glowstone')
      for (const first of range(32)) {
        const now = [...lamps]
        const pressed = []
        const press = lamp => {
          pressed.push(lamp)
          for (const other of [lamp, ...neighbors(lamp, 5, 5)]) now[other] = !now[other]
        }
        for (const x of range(5)) if (first >> x & 1) press(x)
        for (const lamp of range(20)) if (now[lamp]) press(lamp + 5)
        if (now.includes(true)) continue
        for (const lamp of pressed) await click(slot(lamp))
        return wait(300)
      }
      throw new Error('This has no solution: ' + lamps)
    })
  },

  async Mastermind () {
    const colors = ['red_wool', 'blue_wool', 'lime_wool', 'yellow_wool', 'orange_wool', 'purple_wool']
    const compare = (secret, guess) => {
      const right = range(4).filter(i => secret[i] === guess[i]).length
      const both = range(6).reduce((sum, color) => sum +
        Math.min(secret.filter(c => c === color).length, guess.filter(c => c === color).length), 0)
      return `${right} right, ${both - right} at`
    }
    let codes = range(1296).map(i => [i % 6, Math.floor(i / 6) % 6, Math.floor(i / 36) % 6, Math.floor(i / 216)])
    await solve('mastermind', /You cracked the code with/, async () => {
      const guess = codes.find(code => new Set(code).size > 2) ?? codes[0]
      const answer = bot.awaitMessage(/Try \d+: /)
      for (const color of guess) await click(range(9).map(i => 45 + i).find(slot => look(slot) === colors[color]))
      const text = await Promise.race([answer, wait(3000)])
      if (!text) throw new Error('There is no answer')
      codes = codes.filter(code => text.includes(compare(code, guess)))
      await wait(200)
      if (!codes.length) throw new Error('The answers do not fit together')
    })
  },

  async MatchThree () {
    await solve('matchthree', /No moves left\. You have \d+ points/, async () => {
      const gems = range(54).map(look)
      const hasRow = () => gems.some((gem, i) => i % 9 < 7 && gem === gems[i + 1] && gem === gems[i + 2] ||
        i < 36 && gem === gems[i + 9] && gem === gems[i + 18])
      for (const one of range(54)) {
        for (const two of neighbors(one, 9, 6)) {
          [gems[one], gems[two]] = [gems[two], gems[one]]
          const isGood = hasRow();
          [gems[one], gems[two]] = [gems[two], gems[one]]
          if (isGood) {
            await click(one)
            return click(two)
          }
        }
      }
    })
  },

  async MazeMunch () {
    await solve('mazemunch', /You ate \d+ dots/, () => click(Math.floor(Math.random() * 54)))
  },

  async MemoryGame () {
    const cards = {}
    const show = async slot => {
      await click(slot)
      cards[slot] = look(slot)
    }
    const found = new Set()
    await solve('memory', /You found all pairs with/, async () => {
      const open = range(36).filter(slot => !found.has(slot))
      const known = open.filter(slot => cards[slot])
      let first = known.find(slot => known.some(other => other !== slot && cards[other] === cards[slot]))
      if (first === undefined) first = open.find(slot => !cards[slot])
      if (first === undefined) return
      await show(first)
      const second = open.find(slot => slot !== first && cards[slot] === cards[first]) ??
        open.find(slot => slot !== first && !cards[slot])
      await show(second)
      if (cards[first] === cards[second]) {
        found.add(first).add(second)
      } else {
        await wait(1100)
      }
    }, 90)
  },

  async Minesweeper () {
    await solve('minesweeper', /That was a mine|You found all mines/, async () => {
      const closed = range(54).filter(slot => look(slot) === 'gray_stained_glass_pane')
      await click(closed[Math.floor(closed.length / 2)])
    })
  },

  async Nonogram () {
    await solve('nonogram', /You found the picture/, async () => {
      const wanted = slot => describe(slot).match(/"(\d( \d)*)"/)[1]
      const rows = range(5).map(i => wanted((i + 1) * 9 + 2))
      const columns = range(5).map(i => wanted(i + 3))
      const numbers = line => line.map(field => field ? 'x' : ' ').join('').split(' ').filter(Boolean)
        .map(group => group.length).join(' ')
      const lines = range(32).map(number => range(5).map(i => number >> i & 1))
      const find = picture => {
        if (picture.length === 5) return columns.every((c, x) => numbers(picture.map(row => row[x])) === c) && picture
        for (const line of lines.filter(line => numbers(line) === rows[picture.length])) {
          const result = find([...picture, line])
          if (result) return result
        }
        return false
      }
      const picture = find([])
      if (!picture) throw new Error(`This has no solution: ${rows} and ${columns}`)
      for (const field of range(25)) {
        const y = Math.floor(field / 5)
        if (picture[y][field % 5]) await click((y + 1) * 9 + field % 5 + 3)
      }
      await wait(300)
    })
  },

  async PegSolitaire () {
    await solve('pegsolitaire', /Perfect! Only one peg is left/, async () => {
      const holes = range(45).filter(look)
      const seen = new Set()
      const find = pegs => {
        if (pegs.length === 1) return []
        if (seen.has(pegs.join())) return null
        seen.add(pegs.join())
        for (const from of pegs) {
          for (const way of [4, -4, 20, 16, -16, -20]) { // Over the peg in the middle
            const to = from + way
            const over = from + way / 2
            const isJump = Math.abs(to % 9 - from % 9) === (Math.abs(way) === 4 ? 4 : 2) // Not around the edge
            if (!isJump || !holes.includes(to) || pegs.includes(to) || !pegs.includes(over)) continue
            const rest = find([...pegs.filter(peg => peg !== from && peg !== over), to].sort((a, b) => a - b))
            if (rest) return [from, to, ...rest]
          }
        }
        return null
      }
      for (const slot of find(holes.filter(slot => look(slot) === 'orange_concrete'))) await click(slot)
      await wait(300)
    })
  },

  async ReactionTest () {
    await solve('reaction', /Your time: \d+ milliseconds/, async () => {
      if (look(13) === 'lime_concrete') await click(13)
    })
  },

  async SameGame () {
    await solve('samegame', /You have \d+ points/, async () => {
      const colors = range(54).map(look)
      const slot = range(54).find(slot => colors[slot] && groupOf(colors, slot, 9).size > 1)
      if (slot !== undefined) await click(slot)
    })
  },

  async SimonSays () {
    const slots = [10, 12, 14, 16]
    let round = 0
    await solve('simonsays', /You repeated 3 colors/, async () => {
      round++
      const row = []
      let last
      const end = Date.now() + 15000
      while (row.length < round && Date.now() < end) {
        const now = slots.find(slot => look(slot)?.endsWith('_wool'))
        if (now !== undefined && last === undefined) row.push(now)
        last = now
        await wait(20)
      }
      await wait(900)
      // The fourth time the player makes a mistake
      for (const slot of row) await click(round < 4 ? slot : slots.find(other => other !== slot))
      await wait(300)
    })
  },

  async SlidePuzzle () {
    await solve('slidepuzzle', /Solved with \d+ moves/, async () => {
      const slot = place => Math.floor(place / 4) * 9 + place % 4 + 2
      const tiles = range(16).map(place => amount(slot(place)))
      const done = new Set()
      // Some tiles only fit together with their neighbor
      for (const group of [[1], [2], [3, 4], [5], [6], [7, 8], [9, 13], [10, 14], [11, 12, 15]]) {
        const start = [tiles.indexOf(0), ...group.map(tile => tiles.indexOf(tile))]
        const steps = search(start, state => group.every((tile, i) => state[i + 1] === tile - 1), state =>
          neighbors(state[0], 4, 4).filter(place => !done.has(place))
            .map(place => [place, [place, ...state.slice(1).map(tile => tile === place ? state[0] : tile)]]))
        if (!steps) throw new Error('This has no solution: ' + tiles)
        for (const place of steps) {
          tiles[tiles.indexOf(0)] = tiles[place]
          tiles[place] = 0
          await click(slot(place))
        }
        for (const tile of group) done.add(tile - 1)
      }
      await wait(300)
    }, 90)
  },

  async SlotMachine () {
    await run('give Tester diamond 64')
    await solve('slotmachine', /You win \d+ diamonds|Nothing this time/, () => click(22))
  },

  async Snake () {
    await solve('snake', /Your snake was \d+ long/, () => wait(200))
  },

  async Sokoban () {
    await solve('sokoban', /Solved with \d+ steps/, async () => {
      const all = name => range(54).filter(slot => look(slot) === name)
      const player = all('player_head')[0]
      const boxes = [...all('chest'), ...all('emerald_block')].sort((a, b) => a - b)
      const goals = [...all('lime_stained_glass_pane'), ...all('emerald_block')]
      if (goals.length < boxes.length) goals.push(player) // The player stands on it
      const isWall = range(54).map(slot => look(slot) === 'bricks')
      const steps = search([player, ...boxes], state => state.slice(1).every(box => goals.includes(box)), state =>
        [1, -1, 9, -9].flatMap(way => {
          const next = state[0] + way
          const others = state.slice(1)
          if (isWall[next]) return []
          if (!others.includes(next)) return [[next, [next, ...others]]]
          if (isWall[next + way] || others.includes(next + way)) return []
          return [[next, [next, ...others.map(box => box === next ? next + way : box).sort((a, b) => a - b)]]]
        }), state => state.join())
      if (!steps) throw new Error('This has no solution')
      for (const field of steps) await click(field)
      await wait(300)
    }, 90)
  },

  async SpaceInvaders () {
    await run('spaceinvaders')
    await wait(1000)
    const count = () => range(45).filter(slot => look(slot) === 'creeper_head').length
    const before = count()
    for (const column of [2, 3, 4, 5]) {
      await click(45 + column)
      await wait(400)
    }
    const after = count()
    bot.closeWindow(bot.currentWindow)
    if (before !== 12 || after > 9) throw new Error(`There are ${after} of ${before} aliens left`)
  },

  async Sudoku () {
    await solve('sudoku', /Solved in \d+ seconds/, async () => {
      const slot = field => Math.floor(field / 6) * 9 + field % 6 + 1
      const fixed = range(36).map(field => look(slot(field)) === 'stone' ? amount(slot(field)) : 0)
      const fields = [...fixed]
      const box = field => Math.floor(field % 6 / 3) + Math.floor(field / 12) * 2
      const fits = (field, number) => fields.every((n, other) => n !== number || other === field ||
        other % 6 !== field % 6 && Math.floor(other / 6) !== Math.floor(field / 6) && box(other) !== box(field))
      const fill = field => {
        if (field === 36) return true
        if (fixed[field]) return fill(field + 1)
        for (let number = 1; number <= 6; number++) {
          fields[field] = number
          if (fits(field, number) && fill(field + 1)) return true
        }
        fields[field] = 0
        return false
      }
      if (!fill(0)) throw new Error('This has no solution: ' + fixed)
      for (const field of range(36).filter(field => !fixed[field])) {
        // A right-click goes back, so a 6 needs only one
        const button = fields[field] <= 3 ? 0 : 1
        for (let i = 0; i < (button ? 7 - fields[field] : fields[field]); i++) await click(slot(field), button)
      }
      await wait(300)
    })
  },

  async TowerOfHanoi () {
    await solve('towerofhanoi', /Done with 31 moves/, async () => {
      const move = async (discs, from, to) => {
        if (!discs) return
        const between = 3 - from - to
        await move(discs - 1, from, between)
        await click(46 + from * 3)
        await click(46 + to * 3)
        await move(discs - 1, between, to)
      }
      await move(5, 0, 2)
      await wait(300)
    })
  },

  async VideoPoker () {
    await run('give Tester diamond 64')
    await solve('videopoker', /Nothing this time|You have .* and get \d+ diamonds/, async () => {
      await click(11)
      await click(22)
    })
  },

  async WhackAMole () {
    const text = await solve('whackamole', /You hit -?\d+ moles/, async () => {
      const mole = range(27).find(slot => look(slot) === 'brown_wool')
      if (mole !== undefined) await click(mole)
    })
    if (/hit -?[0-4] moles/.test(text)) throw new Error('The player hit almost nothing: ' + text)
  },

  async Yahtzee () {
    await solve('yahtzee', /Your sheet is full: \d+ points/, async () => {
      for (const row of range(13)) await click(18 + row)
      await wait(300)
    })
  }
}

/** All menus need the same quiet place. */
async function begin () {
  await goTo(0.5, GROUND, 0.5)
  await lookAhead()
}

play(Object.fromEntries(Object.entries(tests).map(([name, test]) => [name, async () => {
  await begin()
  await test()
}])))
