package model.types

import scalafx.scene.image.Image

import java.io.FileInputStream

trait enemyType {

  val baseHealth = 100.0
  val baseSpeed = 0.5
  val hitradius = 9
  val sprite: Image
  val spriteSize: Int
  val animationTotal: Int
}

object ghost extends enemyType {
  val sprite = new Image(FileInputStream("./sprites/enemies/ghost.png"))
  override val animationTotal: Int = 8
  val spriteSize = sprite.width.toInt/animationTotal
  override val baseHealth: Double = 20.0
  override val baseSpeed: Double = 2.0
}

object kingSlime extends enemyType {
  val sprite = new Image(FileInputStream("./sprites/enemies/king_slime.png"))
  val animationTotal = 4
  val spriteSize = sprite.width.toInt/animationTotal
  override val baseHealth: Double = 200.0
  override val baseSpeed: Double = 0.25

}

object slime extends enemyType {
  val sprite = new Image(FileInputStream("./sprites/enemies/slime.png"))
  val animationTotal = 4
  val spriteSize = sprite.width.toInt/animationTotal
}

