// Mineflayer reads the speed of 1.21.9 and newer in the old unit, so a push would do nothing.
module.exports = (bot, version) => {
  if (version !== '1.21.11') return
  bot._client.on('entity_velocity', packet => {
    const { x, y, z } = packet.velocity
    // The list can have another object for the player after a death
    const entity = packet.entityId === bot.entity.id ? bot.entity : bot.entities[packet.entityId]
    entity?.velocity.set(x, y, z)
  })
}
