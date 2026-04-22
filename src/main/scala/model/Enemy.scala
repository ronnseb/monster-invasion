package model
import main.Helper.cellSize
import model.Cell
import model.types.*
import scalafx.animation.AnimationTimer
import scalafx.scene.canvas.GraphicsContext
import scalafx.scene.image.Image
import scalafx.scene.paint.Color

import java.io.FileInputStream
import scala.util.Random

class Enemy(id: Int, enemytype: EnemyTypeData, start: Cell) {


  val sprite = Image(FileInputStream(enemytype.spritePath))
  val spriteSize = sprite.width.toInt/enemytype.animationTotal
  private var currentLocation = start.getPixelPos
  private var timer = 0
  private var currentHealth = this.enemytype.baseHealth
  private var goingDown = false
  
  def getCellpos(loc: (Double, Double)) = ((loc._1/cellSize),(loc._2/cellSize))
  def getID = this.id
  def getLoc = this.currentLocation
  def getCenter = (getLoc._1+cellSize/2, getLoc._2+cellSize/2)
  
  // Method for cutting the sprite sheet with a timer from animationTimer
  def animation() =
    val sx = timer * this.spriteSize
    val sy = 0
    if System.nanoTime() % 600 == 0 then                                  // Every 50 ticks the a new part of the sheet is shown
      timer = (timer + 1) % this.enemytype.animationTotal
    (sx,sy)

  val resize = this.spriteSize*2
  val offset = (2*this.spriteSize)/2

  def move(gc: GraphicsContext, a: Long, slowed: Double): Unit = {
    drawHealthBar(gc)
    val currentState = animation()
    gc.drawImage(
      this.sprite,
      currentState._1, currentState._2,                           // Sprite sheet cut
      this.spriteSize, this.spriteSize,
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
  
  def takeCloudDamage(c: cloud) =
    this.currentHealth = this.currentHealth - c.damage


  def drawHealthBar(gc: GraphicsContext) =
    val barWidth = this.spriteSize*2
    val barHeight = 5.0
    val spacing = 8.0

    val health = if currentHealth <= 0 then 0.0 else (this.currentHealth/this.enemytype.baseHealth)

    gc.fill = Color.Red
    gc.fillRect(currentLocation._1-offset,currentLocation._2-offset-spacing,barWidth * health, barHeight)



}


