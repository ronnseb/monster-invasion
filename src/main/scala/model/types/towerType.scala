package model.types

import scalafx.scene.image.Image

import java.io.FileInputStream
import scala.collection.mutable
import scala.collection.mutable.Buffer


trait towerType {

  val baseDamage: Int
  val baseRange = 10
  val idleSprites: Buffer[Image]
  
  def idleRotaion() =
      val l = idleSprites.length
      for i <- 0 until l do
        if i == l-1 then idleSprites(i) = idleSprites(0)
        else idleSprites(i) = idleSprites(i+1)

}

