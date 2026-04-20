package model
import main.helper.cellSize
import model.Cell
import model.types.{arrow, attackType, buffTower, slownessTower, spell, towerType}
import scalafx.animation.AnimationTimer
import scalafx.scene.SnapshotParameters
import scalafx.scene.canvas.GraphicsContext
import scalafx.scene.paint.Color
import scalafx.scene.shape.{Circle, Rectangle}

import scala.collection.mutable.Buffer

class Tower(id: Int, towertype: towerType, coord: Cell, var level: Int = 1)
{
  private var currentRange = this.towertype.baseRange
  private var attackCooldown = this.towertype.baseCooldown
  private var lastShot = 0L
  private var idleTimer = 0
  private var description = this.towertype.description
  private var selected = false
  private var currentSprite = this.towertype.getIdleSprite(level)
  private var buffMultiplier = 0.0
  private var spriteSize = currentSprite.width.toInt/this.towertype.idleTotal.toDouble
  val enemiesInReach = Buffer[Enemy]()

  def getLocation = this.coord
  def getID = this.id
  def getTowerType = this.towertype
  def getIdleSprite = this.currentSprite
  def getcenter = (coord.getPixelPos._1+cellSize/2,coord.getPixelPos._2+cellSize/2)
  def getRange = this.currentRange
  def getCooldown = math.max(100_000_000L, this.attackCooldown)
  def updateLastShot(a: Long) = this.lastShot = a
  def getDescription = this.description
  def getSpriteSize = this.spriteSize
  def getLevel = this.level
  def getBuffMult = this.buffMultiplier

  def canFire(time: Long) =
    (time-lastShot) >= getCooldown

  def buff(mult: Double) =
    this.lastShot = 0L
    this.buffMultiplier = mult
    this.currentRange = this.currentRange + towertype.baseRange * this.buffMultiplier
    this.attackCooldown = (this.attackCooldown - (this.towertype.baseCooldown * this.buffMultiplier)).toLong


  def upgrade() =
    if this.level < 3 then
      this.level += 1
      this.lastShot = 0L
      this.currentSprite = this.towertype.getIdleSprite(level)
      this.spriteSize = this.currentSprite.width.toInt/this.towertype.idleTotal.toDouble
      this.currentRange = this.currentRange + towertype.baseRange * (level * 0.25)
      this.attackCooldown = (this.attackCooldown - (this.towertype.baseCooldown * level * 0.12)).toLong

  def drawRadius(gc: GraphicsContext) =
    val squareradius = if this.towertype == buffTower then true else false
    val centerX = this.getcenter._1
    val centerY = this.getcenter._2
    if squareradius then
      val range = new Rectangle {
        width = getRange*cellSize+getRange*cellSize/2
        height = getRange*cellSize+getRange*cellSize/2
        fill = Color.rgb(0,0,0,0.1)
      }
      val params = new SnapshotParameters()
      params.fill = Color.Transparent
      val rangeImg = range.snapshot(params,null)
      gc.drawImage(rangeImg,centerX-rangeImg.width.toInt/2,centerY-rangeImg.height.toInt/2)
    else
      val range = new Circle {
        radius = getRange*cellSize

        fill = Color.rgb(0,0,0,0.1)
      }
      val params = new SnapshotParameters()
      params.fill = Color.Transparent
      val rangeImg = range.snapshot(params,null)
      gc.drawImage(rangeImg,centerX-rangeImg.width.toInt/2,centerY-rangeImg.height.toInt/2)


  def updateIdle(gc: GraphicsContext, a: Long) =
    val frameSize = this.getSpriteSize
    val adjust = this.towertype.drawAdjust
    val resize = this.towertype.resizeConstant
    val offset = (frameSize * resize)/2.0
    val sx = idleTimer * frameSize
    // Doesn't move vertically
    val sy = 0
    gc.drawImage(
    this.currentSprite
    ,sx,sy,
      frameSize,frameSize,
    this.getcenter._1-offset,
    this.getcenter._2-offset + adjust,
      frameSize * resize,frameSize * resize )
    if a % 500 == 0 then
      idleTimer = (idleTimer + 1) % this.towertype.idleTotal
  end updateIdle

  def drawTower(gc: GraphicsContext) =
    val frameSize = this.getSpriteSize
    val adjust = this.towertype.drawAdjust
    val resize = this.towertype.resizeConstant
    val offset = (frameSize * resize)/2.0

    gc.drawImage(
      this.currentSprite,
      frameSize, 0,
      frameSize, frameSize,
      this.getcenter._1-offset,
      this.getcenter._2-offset + adjust,
        frameSize * resize,frameSize * resize )

  def towerRadar(tower: Tower, enemies: Buffer[Enemy]) =
    val rangeSquared = math.pow(tower.getRange*cellSize,2.0)
    val (tx, ty) = (tower.getLocation.getPixelPos._1, tower.getLocation.getPixelPos._2)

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
