package model

import scalafx.scene.image.Image

trait Cell {

  val xPos: Int
  val yPos: Int
  
  var occupied = false
  val placeable: Boolean
  
  def getPixelPos: (Double,Double) =
    (xPos*50.0,yPos*50.0)
  
  def occupy(): Unit = occupied = true
}
