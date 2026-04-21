package model.types

import model.Cell
import scalafx.scene.image.Image

case class Placeable(xPos: Int, yPos: Int, img: Image) extends Cell {

  override val isPlaceable: Boolean = true
  
}