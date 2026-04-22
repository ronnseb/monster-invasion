package model

import main.Helper.cellSize

trait Cell {

  val xPos: Int
  val yPos: Int
  val isPlaceable: Boolean

  private var occupied = false
  
  def getPixelPos: (Double,Double) =
    (xPos*cellSize,yPos*cellSize)
  
  def occupy(): Unit = occupied = true
  def unOccupy() = occupied = false
  def isOccupied = occupied
}
