package model.types

import model.Cell

case class EnemyPath(xPos: Int, yPos: Int) extends Cell {

  override val placeable: Boolean = false
  
}
