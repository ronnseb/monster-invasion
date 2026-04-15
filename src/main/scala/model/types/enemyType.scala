package model.types

import scalafx.scene.image.Image

trait enemyType {

  val baseHealth = 100.0
  val baseSpeed = 0.5
  val hitradius = 9
  val sprite: Image
  val spriteSize: Int
  val animationTotal: Int
}
