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
  

  def getLocation = this.coord
  def getID = this.id
  def getTowerType = this.towertype
  def getIdleSprite = this.towertype.idleSprite
  
  private var idleTimer = 0
  def updateIdle(tower: Tower, gc: GraphicsContext, a: Long) =
        val sx = idleTimer * this.towertype.spriteSize 
        val sy = 0                                    // Doesn't move vertically

        gc.drawImage(
        tower.getIdleSprite,sx,sy,
        tower.getTowerType.spriteSize,tower.getTowerType.spriteSize,
        tower.getLocation.getPixelPos._1,
        tower.getLocation.getPixelPos._2,
        this.towertype.spriteSize*2,this.towertype.spriteSize*2 )
        if a % 50 == 0 then
          idleTimer = (idleTimer + 1) % tower.getTowerType.idleTotal
}
