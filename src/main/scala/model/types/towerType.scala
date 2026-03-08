package model.types

import scalafx.scene.image.Image

import java.io.FileInputStream


trait towerType {

  val baseDamage: Int
  val baseRange = 10
  val sprite: Image

}

