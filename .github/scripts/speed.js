// Mineflayer reads the speed of 1.21.9 and newer in the old unit, so a push would do nothing.
module.exports = (bot, version) => {
  if (version !== '1.21.11') return
  bot._client.on('entity_velocity', packet => {
    const { x, y, z } = packet.velocity
    bot.entities[packet.entityId]?.velocity.set(x, y, z)
  })
}
