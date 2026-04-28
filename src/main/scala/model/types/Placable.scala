package model.types
import model.Cell
import scalafx.scene.image.Image

/** 
 * Represents a placeable cell for towers on the map 
 * */
case class Placeable(xPos: Int, yPos: Int, img: Image) extends Cell {

  override val isPlaceable: Boolean = true
  
}