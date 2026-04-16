package model.types

import scalafx.scene.image.Image

import java.io.FileInputStream

object kingSlime extends enemyType {
  val sprite = new Image(FileInputStream("./sprites/enemies/king_slime.png"))
  val animationTotal = 4
  val spriteSize = sprite.width.toInt/animationTotal
  override val baseHealth: Double = 200.0
  override val baseSpeed: Double = 0.25

}
