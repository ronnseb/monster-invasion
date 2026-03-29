package model.types

import model.types.towerType
import scalafx.scene.image.Image

import java.io.{File, FileInputStream}


object damageTower extends towerType {

  override val baseDamage: Int = 10
  val idleSpritesFiles = new File("./sprites/archer/ArcherIdleF").listFiles()
  override val idleSprites = idleSpritesFiles.map( s => Image(FileInputStream(s))).toBuffer
  
  
}
