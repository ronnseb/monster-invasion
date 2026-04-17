package model
import model.Cell
import model.types.*
import scalafx.animation.AnimationTimer
import scalafx.scene.canvas.GraphicsContext
import scalafx.scene.paint.Color

import scala.util.Random

class Enemy(id: Int, enemytype: enemyType, start: Cell) {


  private var currentLocation = start.getPixelPos
  private var timer = 0
  private var currentHealth = this.enemytype.baseHealth
  private var goingDown = false
  
  def getCellpos(loc: (Double, Double)) = ((loc._1/50.0),(loc._2/50.0))
  def getID = this.id
  def getLoc = this.currentLocation
  
  // Method for cutting the sprite sheet with a timer from animationTimer
  def animation(a: Long) =
    val sx = timer * this.enemytype.spriteSize
    val sy = 0
    if a % 600 == 0 then                                  // Every 50 ticks the a new part of the sheet is shown
      timer = (timer + 1) % this.enemytype.animationTotal
    (sx,sy)

  val resize = this.enemytype.spriteSize*2
  val offset = (2*this.enemytype.spriteSize)/2

  def move(gc: GraphicsContext, a: Long, slowed: Double): Unit = {
    drawHealthBar(gc)
    val currentState = animation(a)
    gc.drawImage(
      this.enemytype.sprite,
      currentState._1, currentState._2,                           // Sprite sheet cut
      this.enemytype.spriteSize, this.enemytype.spriteSize,
      currentLocation._1-offset, currentLocation._2-offset,               // Where to draw on map
      resize, resize)                                   // Size of enemy (Scale is 2.0) // 20,19,18

    if this.getCellpos(currentLocation)._1.toInt == Random.between(18,20) || 
    this.getCellpos(currentLocation)._2.toInt == -1 then goingDown = true
    
    if this.getCellpos(currentLocation)._2.toInt == Random.between(7,9) 
      && this.getCellpos(currentLocation)._1.toInt < 16 then goingDown = false

    if goingDown then
      currentLocation = (currentLocation._1, currentLocation._2 + this.enemytype.baseSpeed*slowed)
    else
      currentLocation = (currentLocation._1 + this.enemytype.baseSpeed * slowed, currentLocation._2) // Update location with enemyspeed

  }
  def getHealth = this.currentHealth
  def isAlive = this.getHealth > 0
  def getType = this.enemytype

  def takeDamage(p: attackType) =
    this.currentHealth = this.currentHealth - p.getDamage


  def drawHealthBar(gc: GraphicsContext) =
    val barWidth = this.enemytype.spriteSize*2
    val barHeight = 5.0
    val spacing = 8.0

    val health = if currentHealth <= 0 then 0.0 else (this.currentHealth/this.enemytype.baseHealth)

    gc.fill = Color.Red
    gc.fillRect(currentLocation._1-offset,currentLocation._2-offset-spacing,barWidth * health, barHeight)



}


