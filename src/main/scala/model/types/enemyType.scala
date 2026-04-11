package model.types

import scalafx.scene.image.Image

trait enemyType {

  val baseHealth = 10.0
  val baseSpeed = 5
  val sprite: Image
  val spriteSize: Int
  val animationTotal: Int
}
