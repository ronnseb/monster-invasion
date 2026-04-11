package model
import model.Cell
import model.types.*
import scalafx.animation.AnimationTimer
import scalafx.scene.canvas.GraphicsContext

import scala.util.Random

class Enemy(id: Int, enemytype: enemyType, start: Cell) {


  private var currentLocation = start.getPixelPos
  private var timer = 0
  private var goingDown = false
  
  def getCellpos(loc: (Int, Int)) = ((loc._1/50),(loc._2/50))
  def getID = this.id
  def getLoc = this.currentLocation
  
  // Method for cutting the sprite sheet with a timer from animationTimer
  def animation(a: Long) =
    val sx = timer * this.enemytype.spriteSize
    val sy = 0
    if a % 50 == 0 then                                  // Every 50 ticks the a new part of the sheet is shown
      timer = (timer + 1) % this.enemytype.animationTotal
    (sx,sy)

  def move(gc: GraphicsContext, a: Long): Unit = {
    val currentState = animation(a)

    gc.drawImage(
      this.enemytype.sprite,
      currentState._1, currentState._2,                           // Sprite sheet cut
      this.enemytype.spriteSize, this.enemytype.spriteSize,
      currentLocation._1, currentLocation._2,                     // Where to draw on map
      this.enemytype.spriteSize*2, this.enemytype.spriteSize*2)   // Size of enemy (Scale is 2.0) // 20,19,18

    if this.getCellpos(currentLocation)._1 == Random.between(18,20) then goingDown = true

    if goingDown then
      currentLocation = (currentLocation._1, currentLocation._2 + this.enemytype.baseSpeed)
    else
      currentLocation = (currentLocation._1 + this.enemytype.baseSpeed, currentLocation._2) // Update location with enemyspeed
  }



}


