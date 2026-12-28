// Two players join the test server. The first one runs every command it reads from the input, one per line.
const readline = require('readline')
const mineflayer = require('mineflayer')

const version = process.argv[2]

function join (username) {
  const bot = mineflayer.createBot({ host: '127.0.0.1', username, version, auth: 'offline' })
  bot.on('kicked', reason => fail(`${username} was kicked: ${JSON.stringify(reason)}`))
  bot.on('error', error => fail(`${username} lost the connection: ${error}`))
  // Some commands kill the player
  bot.on('death', () => console.log(`${username} died`))
  return new Promise(resolve => bot.once('spawn', () => resolve(bot)))
}

function fail (message) {
  console.log(message)
  process.exit(1)
}

const wait = millis => new Promise(resolve => setTimeout(resolve, millis))

async function main () {
  const tester = await join('Tester')
  const friend = await join('Friend')
  console.log('READY')
  for await (const command of readline.createInterface({ input: process.stdin })) {
    tester.chat(command)
    await wait(150)
    // Clicks into the menus of the plugins
    if (tester.currentWindow) {
      await Promise.race([tester.clickWindow(10, 0, 0).catch(() => {}), wait(500)])
      if (tester.currentWindow) tester.closeWindow(tester.currentWindow)
    }
  }
  await wait(2000)
  tester.quit()
  friend.quit()
  console.log('FINISHED')
  await wait(1000)
  process.exit(0)
}

main()
