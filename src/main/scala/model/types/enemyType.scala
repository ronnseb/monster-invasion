package model.types

import scalafx.scene.image.Image
import main.{DataLoader, helper}
import java.io.FileInputStream

case class EnemyTypeData(
  typeName: String,
  baseHealth: Double,
  baseSpeed: Double,
  hitRadius: Int,
  spritePath: String,
  animationTotal: Int
) derives upickle.default.ReadWriter

