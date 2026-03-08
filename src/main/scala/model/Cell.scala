package model

import scalafx.scene.image.Image

trait Cell {

  val xPos: Int
  val yPos: Int
  
  var occupied = false
  val placeable: Boolean
  
  def getPixelPos: (Int,Int) =
    (xPos*50,yPos*50)
  
  def occupy(): Unit = occupied = true
}
