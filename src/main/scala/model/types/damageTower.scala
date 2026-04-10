package model.types

import model.types.towerType
import scalafx.scene.image.Image

import java.io.{File, FileInputStream}


object damageTower extends towerType {

  override val baseDamage: Int = 10
  val idleSprite = new Image(FileInputStream("./sprites/archer/ArcherIdleF/Side_idle.png"))
  
  
}
