package model
import model.Cell
import model.types.{attackType, towerType}

class Tower(id: Int, towertype: towerType, attacktype: attackType, coord: Cell)
{
  
  var towerLevel = 1
  var currentDamage = towertype.baseDamage
  var currentRange = towertype.baseRange
  var attackSpeed = 1
  

  def getLocation = this.coord
  def getID = this.id
  def getTowerType = this.towertype
  def getIdleSprite = this.towertype.idleSprite
}
