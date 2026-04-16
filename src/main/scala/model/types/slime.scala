package model.types

import scalafx.scene.image.Image

import java.io.FileInputStream

object slime extends enemyType {
  val sprite = new Image(FileInputStream("./sprites/enemies/slime.png"))
  val animationTotal = 4
  val spriteSize = sprite.width.toInt/animationTotal
}
