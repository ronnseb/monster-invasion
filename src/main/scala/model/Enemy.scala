package model
import main.Helper.cellSize
import model.types.*
import scalafx.scene.canvas.GraphicsContext
import scalafx.scene.image.Image
import scalafx.scene.paint.Color
import java.io.FileInputStream
import scala.util.Random

/**
 * Represent an enemy instance.
 * Handles movement AI, animation and health bar drawing
 *
 * @param id the unique id of the enemy
 * @param enemytype the enemytype of the enemy that holds the inital stats
 * @param start the starting point of the enemy
 * */
class Enemy(id: Int, enemytype: EnemyTypeData, start: Cell) {

  // Loads sprite sheet and calculates width of a single animation
  val sprite = Image(FileInputStream(enemytype.spritePath))
  val spriteSize = sprite.width.toInt/enemytype.animationTotal

  private var currentLocation = start.getPixelPos
  private var timer = 0
  private var currentHealth = this.enemytype.baseHealth
  private var goingDown = false // Simple state managing for pathfinding

  /** Transfers pixel coordinates back to grid coordinates  */
  def getCellpos(loc: (Double, Double)) =
    ((loc._1/cellSize).toInt,(loc._2/cellSize).toInt)

  def getID = this.id
  def getLoc = this.currentLocation

  /** Calculates the center of the enemy for projectile targeting */
  def getCenter = (getLoc._1+cellSize/2, getLoc._2+cellSize/2)
  def getData = this.enemytype
  
  /**
   * Logic for cycling through the sprite sheet
   * sx = the x coordinate of the current frame
   * */
  def animation() =
    val sx = timer * this.spriteSize
    val sy = 0
    // Every 600 ticks the a new part of the sheet is shown
    if System.nanoTime() % 600 == 0 then
      timer = (timer + 1) % this.enemytype.animationTotal
    (sx,sy)

  // Rendering constants for scaling enemy type
  private val resize = this.spriteSize*2
  private val offset = (2*this.spriteSize)/2

  /** Renders the enemy and its healthbar to the graphicscontext */
  def drawEnemy(gc: GraphicsContext) =
    drawHealthBar(gc)
    val currentState = animation()
    gc.drawImage(
      this.sprite,
      currentState._1, currentState._2,                           // Coordinates on spritesheet
      this.spriteSize, this.spriteSize,                           // Sprite dimensions
      currentLocation._1-offset, currentLocation._2-offset,       // Destination coordinates
      resize, resize)                                             // Destination dimensions
  end drawEnemy

  /**
   * Updates the position of the enemy on current speed and modifiers
   * @param slowed the slowness of a tower makes the speed decrease
   * */
  def move(slowed: Double): Unit = {
    val (gridX,gridY) = this.getCellpos(currentLocation)

    // Trigger path turns based on some randomized values on the path,
    // making the enemies move like a horde instead of a straight line
    if gridX == Random.between(18,20) || gridY <= -1 then goingDown = true
    if gridY == Random.between(7,9) && gridX < 16 then goingDown = false

    if goingDown then
      currentLocation = (currentLocation._1, currentLocation._2 + this.enemytype.baseSpeed * slowed)
    else
      currentLocation = (currentLocation._1 + this.enemytype.baseSpeed * slowed, currentLocation._2)
  }
  def getHealth = this.currentHealth
  def isAlive = this.getHealth > 0.0
  def getType = this.enemytype

  def takeDamage(p: AttackType) =
    this.currentHealth -= p.getDamage
  
  def takeCloudDamage(c: Cloud) =
    this.currentHealth -= c.damage

  /** Draws a health bar above the enemy */
  def drawHealthBar(gc: GraphicsContext) =
    val barWidth = this.spriteSize*2
    val barHeight = 5.0
    val spacing = 8.0

    val health = if currentHealth <= 0 then 0.0 else (this.currentHealth/this.enemytype.baseHealth)

    gc.fill = Color.Red
    gc.fillRect(currentLocation._1-offset,currentLocation._2-offset-spacing,barWidth * health, barHeight)



}


