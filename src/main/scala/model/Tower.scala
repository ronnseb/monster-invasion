package model
import model.Cell
import model.types.{attackType, towerType}
import scalafx.animation.AnimationTimer
import scalafx.scene.SnapshotParameters
import scalafx.scene.canvas.GraphicsContext
import scalafx.scene.paint.Color
import scalafx.scene.shape.Circle

import scala.collection.mutable.Buffer

class Tower(id: Int, towertype: towerType, coord: Cell)
{
  
  var towerLevel = 1
  var currentDamage = towertype.baseDamage
  var currentRange = towertype.baseRange
  var attackSpeed = 1
  val enemiesInReach = Buffer[Enemy]()
  val attackCooldown = 1000_000_000L
  var lastShot = 0L
  private var idleTimer = 0

  def getLocation = this.coord
  def getID = this.id
  def getTowerType = this.towertype
  def getIdleSprite = this.towertype.idleSprite
  def getcenter = (coord.getPixelPos._1+25.0,coord.getPixelPos._2+25.0)
  def getRange = this.currentRange

  def canFire(time: Long) =
    (time-lastShot) >= attackCooldown
 

  def drawRadius(tower: Tower, gc: GraphicsContext) =
    val centerX = tower.getcenter._1
    val centerY = tower.getcenter._2
    val range = new Circle {
      radius = tower.getRange*50.0

      fill = Color.rgb(0,0,0,0.1)
    }
    val params = new SnapshotParameters()
    params.fill = Color.Transparent
    val rangeImg = range.snapshot(params,null)
    gc.drawImage(rangeImg,centerX-rangeImg.width.toInt/2,centerY-rangeImg.height.toInt/2)

  def updateIdle(tower: Tower, gc: GraphicsContext, a: Long) =
        val resize = this.towertype.spriteSize*2
        val offset = (resize-this.towertype.spriteSize)/2
        val sx = idleTimer * this.towertype.spriteSize
        val sy = 0                                    // Doesn't move vertically
        gc.drawImage(
        tower.getIdleSprite,sx,sy,
        tower.getTowerType.spriteSize,tower.getTowerType.spriteSize,
        tower.getLocation.getPixelPos._1-offset,
        tower.getLocation.getPixelPos._2-offset,
          resize,resize )
        if a % 500 == 0 then
          idleTimer = (idleTimer + 1) % tower.getTowerType.idleTotal
}
