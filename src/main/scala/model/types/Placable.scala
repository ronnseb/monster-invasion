package model.types

import model.Cell
import scalafx.scene.image.Image

case class Placable(xPos: Int, yPos: Int) extends Cell {

  override val placeable: Boolean = true
  
}