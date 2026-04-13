package model.types

import scalafx.scene.image.Image

import java.io.FileInputStream
import scala.collection.mutable
import scala.collection.mutable.Buffer


trait towerType {

  val baseDamage: Int
  val baseRange = 5
  val baseCooldown = 25
  val idleSprite: Image
  val idleTotal = 4
  val spriteSize = 48
  

}

