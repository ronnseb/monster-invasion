package model.types

/** Class for enemy stats and properties, Used by uPickle to parse JSON map files.
 * @param typeName the name of the enemyType
 * @param baseHealth the base health of the enemy
 * @param baseSpeed the base speed of the enemy
 * @param hitRadius the hitradius of the enemy
 * @param spritePath the path of the enemy sprite sheet
 * @param animationTotal the amount of spritesheet parts
 * @param damage the amount of damage that the enemy deals when making it through the map
 * */

case class EnemyTypeData(
  typeName: String,
  baseHealth: Double,
  baseSpeed: Double,
  hitRadius: Int,
  spritePath: String,
  animationTotal: Int,
  damage: Int
) derives upickle.default.ReadWriter

