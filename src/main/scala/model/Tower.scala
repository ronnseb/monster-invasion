package model
import main.Helper.cellSize
import model.types.{TowerTypeData, TowerType}
import scalafx.scene.SnapshotParameters
import scalafx.scene.canvas.GraphicsContext
import scalafx.scene.image.Image
import scalafx.scene.paint.Color
import scalafx.scene.shape.{Circle, Rectangle}
import java.io.FileInputStream
import scala.collection.mutable.Buffer

/**
 * Represents a tower instance handles movement AI and animation
 * Manages its own range, cooldown, upgrades
 *
 * @param id a unique id out of all the current towers placed
 * @param towertype the towertype that hold the unique methods
 * @param stats the stats for the towertype
 * @param coord the cell that the tower occupies
 * @param level the current level of the tower
 * */
class Tower(id: Int, towertype: TowerType, stats: TowerTypeData, coord: Cell, var level: Int = 1) {

  // Instance specific stats that change via upgrades/buffs
  private var currentRange = this.stats.baseRange
  private var attackCooldown = this.stats.baseCooldown
  private var currentSprite = Image(FileInputStream(this.stats.sprites(this.level.toString)))
  private var lastShot = this.stats.lastShot
  private var idleTimer = this.stats.idleTimer
  private var buffMultiplier = 0.0

  // Calculates the width of a single fram in the sprite sheet
  private var spriteSize = currentSprite.width.toInt/this.stats.idleTotal.toDouble
  val description = this.stats.description
  val enemiesInReach = Buffer[Enemy]()

  def getLocation = this.coord
  def getID = this.id
  def getTowerType = this.towertype
  def getIdleSprite = this.currentSprite
  def getcenter = (coord.getPixelPos._1+cellSize/2,coord.getPixelPos._2+cellSize/2)
  def getRange = this.currentRange
  def getCooldown = math.max(120_000_000L, this.attackCooldown)
  def updateLastShot(a: Long) = this.lastShot = a
  def getDescription = this.description
  def getSpriteSize = this.spriteSize
  def getLevel = this.level
  def getBuffMult = this.buffMultiplier
  def getData = this.stats

  /** Checks if this tower can fire by seeing if enough time has elapsed */
  def canFire(time: Long) =
    (time-lastShot) >= getCooldown

  /** Applies buffs to stats from buff towers */
  def buff(mult: Double) =
    this.lastShot = 0L // Reset shot timer to allow to shoot immediatly
    this.buffMultiplier = mult
    this.currentRange = this.currentRange + stats.baseRange * this.buffMultiplier
    this.attackCooldown = (this.attackCooldown - (this.stats.baseCooldown * this.buffMultiplier)).toLong

  /**
   * Increases tower level (Max 3)
   * Updates sprites and stats
   *  */
  def upgrade() =
    if this.level < 3 then
      this.level += 1
      this.lastShot = 0L
      this.currentSprite = Image(FileInputStream(this.stats.sprites(this.level.toString)))
      this.spriteSize = this.currentSprite.width.toInt/this.stats.idleTotal.toDouble

      // Updates stats to preset multipliers
      this.currentRange += (this.level * this.stats.rangeConstant)
      this.attackCooldown -= (level * this.stats.rangeConstant).toLong
      println(currentRange)

  /** Visualize the towers radius with a square radius or circular */
  def drawRadius(gc: GraphicsContext) =
    val squareradius = if this.stats.typeName == "buffTower" then true else false
    val centerX = this.getcenter._1
    val centerY = this.getcenter._2

    // Creates a temporary shape and snapshot it for graphicscontext
    if squareradius then
      val buffTowerRange = this.stats.baseRange
      val range = new Rectangle {
        width = buffTowerRange*cellSize+getRange*cellSize/2.0
        height = buffTowerRange*cellSize+getRange*cellSize/2.0
        fill = Color.rgb(0,0,0,0.1)
      }
      val params = new SnapshotParameters()
      params.fill = Color.Transparent
      val rangeImg = range.snapshot(params,null)
      gc.drawImage(
        rangeImg,centerX-rangeImg.width.toInt/2,
        centerY-rangeImg.height.toInt/2)

    else
      val range = new Circle {
        radius = getRange*cellSize
        fill = Color.rgb(0,0,0,0.1)
      }
      val params = new SnapshotParameters()
      params.fill = Color.Transparent
      val rangeImg = range.snapshot(params,null)
      gc.drawImage(rangeImg,centerX-rangeImg.width.toInt/2,centerY-rangeImg.height.toInt/2)

  /** Cycles through the spritesheet based on system clock */
  def updateIdle(gc: GraphicsContext) =
    val frameSize = this.getSpriteSize
    val adjust = this.stats.drawAdjust
    val resize = this.stats.resizeConstant
    val offset = (frameSize * resize)/2.0
    val sx = idleTimer * frameSize

    gc.drawImage(
    this.currentSprite
    ,sx, 0, // Source frame sx,sy
      frameSize,frameSize,
    this.getcenter._1-offset,
    this.getcenter._2-offset + adjust,
      frameSize * resize,frameSize * resize )

    // Animation, modulates with nanotime
    if System.nanoTime() % 500 == 0 then
      idleTimer = (idleTimer + 1) % this.stats.idleTotal
  end updateIdle

  /**
   * When game is paused only the current sprite is drawn
   * */
  def drawTower(gc: GraphicsContext) =
    val frameSize = this.getSpriteSize
    val adjust = this.stats.drawAdjust
    val resize = this.stats.resizeConstant
    val offset = (frameSize * resize)/2.0

    gc.drawImage(
      this.currentSprite,
      frameSize, 0,
      frameSize, frameSize,
      this.getcenter._1-offset,
      this.getcenter._2-offset + adjust,
        frameSize * resize,frameSize * resize )

  /**
   * Scans enemy buffer to find enemies within the tower radius
   * Uses squared distance to avoid square root calls.
   * */
  def towerRadar(enemies: Buffer[Enemy]) =
    val rangeSquared = math.pow(this.getRange*cellSize,2.0)
    val (tx, ty) = (this.getLocation.getPixelPos._1, this.getLocation.getPixelPos._2)

    val inReach = enemies.filter( e =>
        val (ex,ey) = e.getLoc
        val dx = ex - tx
        val dy = ey - ty
        val distance = math.pow(dx, 2.0) + math.pow(dy, 2.0)
        distance <= rangeSquared && e.isAlive
    )
    inReach
  end towerRadar
}
