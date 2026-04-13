package model
import model.Cell
import model.types.{attackType, towerType}
import scalafx.animation.AnimationTimer
import scalafx.scene.canvas.GraphicsContext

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

  def getLocation = this.coord
  def getID = this.id
  def getTowerType = this.towertype
  def getIdleSprite = this.towertype.idleSprite
  def getcenter = (coord.getPixelPos._1+25.0,coord.getPixelPos._2+25.0)

  def canFire(time: Long) =
    (time-lastShot) >= attackCooldown
  
  private var idleTimer = 0
  def updateIdle(tower: Tower, gc: GraphicsContext, a: Long) =
        val sx = idleTimer * this.towertype.spriteSize 
        val sy = 0                                    // Doesn't move vertically
        val resize = this.towertype.spriteSize*2
        val offset = (resize-this.towertype.spriteSize)/2
        gc.drawImage(
        tower.getIdleSprite,sx,sy,
        tower.getTowerType.spriteSize,tower.getTowerType.spriteSize,
        tower.getLocation.getPixelPos._1-offset,
        tower.getLocation.getPixelPos._2-offset,
          resize,resize )
        if a % 500 == 0 then
          idleTimer = (idleTimer + 1) % tower.getTowerType.idleTotal
}
