package model

import main.helper.cellSize
import scalafx.scene.image.Image

trait Cell {

  val xPos: Int
  val yPos: Int
  
  var occupied = false
  val placeable: Boolean
  
  def getPixelPos: (Double,Double) =
    (xPos*cellSize,yPos*cellSize)
  
  def getCenter = (getPixelPos._1+(cellSize/2.0),getPixelPos._2+(cellSize/2.0))
  
  def occupy(): Unit = occupied = true
}
