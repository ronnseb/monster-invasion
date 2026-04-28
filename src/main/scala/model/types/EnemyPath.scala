package model.types
import model.Cell
import scalafx.scene.image.Image

/**
 * Represents a enemypath cell, cells that aren't placable and form the enemies route.
 * */
case class EnemyPath(xPos: Int, yPos: Int, img: Image) extends Cell {

  override val isPlaceable: Boolean = false
  
}
