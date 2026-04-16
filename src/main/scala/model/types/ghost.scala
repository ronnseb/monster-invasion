package model.types

import scalafx.scene.image.Image

import java.io.FileInputStream

object ghost extends enemyType {
  val sprite = new Image(FileInputStream("./sprites/enemies/ghost.png"))
  override val animationTotal: Int = 8
  val spriteSize = sprite.width.toInt/animationTotal
  override val baseHealth: Double = 20.0
  override val baseSpeed: Double = 2.0
}
