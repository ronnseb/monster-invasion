package model.types

case class EnemyTypeData(
  typeName: String,
  baseHealth: Double,
  baseSpeed: Double,
  hitRadius: Int,
  spritePath: String,
  animationTotal: Int,
  damage: Int
) derives upickle.default.ReadWriter

