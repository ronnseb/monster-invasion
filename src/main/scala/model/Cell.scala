package model
import main.Helper.cellSize

/**
 * Represents a single tile in the game grid.
 * */
trait Cell {

  // Grid based coordiantes
  val xPos: Int
  val yPos: Int

  // If a tower can be placed on this tile
  val isPlaceable: Boolean

  // Tracks if a cell is occupied
  private var occupied = false

  /** 
   * Translates the grid based coordinates to pixel based ones
   * by multipling it by the cell size (50.0)
   * */
  def getPixelPos: (Double,Double) =
    (xPos*cellSize,yPos*cellSize)
  
  def occupy(): Unit = occupied = true
  def unOccupy() = occupied = false
  def isOccupied = occupied
}
