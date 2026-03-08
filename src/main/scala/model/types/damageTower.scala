package model.types

import model.types.towerType
import scalafx.scene.image.Image

import java.io.FileInputStream


object damageTower extends towerType {

  override val baseDamage: Int = 10
  override val sprite: Image = Image(FileInputStream("./sprites/redcircle.png"))
}
