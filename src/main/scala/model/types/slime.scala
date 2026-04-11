package model.types

import scalafx.scene.image.Image

import java.io.FileInputStream

object slime extends enemyType {
  val sprite = new Image(FileInputStream("./sprites/enemies/slime/slime.png"))
  val spriteSize = 56/4
  val animationTotal = 4
}
