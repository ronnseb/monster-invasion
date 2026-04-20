package model.types

import main.helper
import model.{Cell, Enemy, Tower}
import scalafx.scene.image.Image

import java.io.FileInputStream
import scala.collection.mutable
import scala.collection.mutable.Buffer


trait towerType {
  val baseRange = 2.5
  val baseCooldown = 1000_000_000L
  val resizeConstant: Double
  var idleTotal: Int
  var drawAdjust: Double
  val description: String
  val values: Map[Int,Int]

  def getIdleSprite(level: Int): Image
  def attack(tower: Tower,enemy: Enemy, projectiles: Buffer[attackType],a: Long) = {}
  def buffTowers(towers: Buffer[Tower], level: Int, pos: Cell) = {}

}
object damageTower extends towerType {

  val description = 
    s"This is an Archer. The archer shoots arrows at the enemies. The archer has three levels.\n\n" 
      + "Level 1 - Cost 25\nLevel 2 - Cost: 50\nLevel 3 - Cost: 200 \n"
    
      
  var idleTotal = 4
  var drawAdjust = 0.0
  val resizeConstant = 2.0
  val values = Map(1->25, 2->50, 3-> 200)
  def getIdleSprite(level: Int) = level match {
    case 1 => new Image(FileInputStream("./sprites/towers/archer/Side_Idle1.png"))
    case 2 => new Image(FileInputStream("./sprites/towers/archer/Side_idle2.png"))
    case 3 => new Image(FileInputStream("./sprites/towers/archer/Side_idle3.png"))
  }
  

  override def attack(tower: Tower,enemy: Enemy, projectiles: Buffer[attackType],a: Long) =
    if tower.canFire(a) then
      val dx = enemy.getLoc._1 - (tower.getcenter._1)
      val dy = enemy.getLoc._2 - (tower.getcenter._2)
      val distance = Math.sqrt(dx*dx + dy*dy)
      val vx = (dx / distance) * 12.0
      val vy = (dy / distance) * 12.0
      tower.updateLastShot(a)
      projectiles += arrow(tower.getcenter._1, tower.getcenter._2, vx, vy, tower.level, tower.getBuffMult)
}

object slownessTower extends towerType {
  
  val description = 
    s"This is an Wizard. The wizard casts spells at enemies. The wizard has three levels. " +
      s"First level spells slow enemies and leveling up makes the spells cause damage.\n\n" 
      + "Level 1 - Cost 25\nLevel 2 - Cost: 50\nLevel 3 - Cost: 200 \n"
    
  
  val values = Map(1->25, 2->50, 3-> 200)
  override val resizeConstant: Double = 2.3
  var idleTotal = 8
  var drawAdjust = 12.0
  override val baseCooldown = 10000_000_000L
  override val baseRange = 3.5

  
  def getIdleSprite(level: Int) = level match {
    case 1 => new Image(FileInputStream("./sprites/towers/wizard/wizard1.png"))
    case 2 => new Image(FileInputStream("./sprites/towers/wizard/wizard2.png"))
    case 3 => new Image(FileInputStream("./sprites/towers/wizard/wizard3.png"))
  }


  override def attack(tower: Tower,enemy: Enemy, projectiles: Buffer[attackType],a: Long) =
    if tower.canFire(a) then
      val dx = enemy.getLoc._1 - (tower.getcenter._1)
      val dy = enemy.getLoc._2 - (tower.getcenter._2)
      val distance = Math.sqrt(dx*dx + dy*dy)
      val vx = (dx / distance) * 12.0
      val vy = (dy / distance) * 12.0
      tower.updateLastShot(a)
      projectiles += spell(tower.getcenter._1, tower.getcenter._2, vx, vy, tower.level, tower.getBuffMult)
}

object buffTower extends towerType {
  val description = 
    s"This is an Totem. The totem buffs surrounding towers. The totem has three levels. " +
      s"First level buffs towers in a one block radius, leveling up the totem increases the radius and the buff. " +
      s"Totems aren't stackable and if two totems are in proximity to a tower only the lower level totem will buff.\n\n"
      + "Level 1 - Cost 40\nLevel 2 - Cost: 100\nLevel 3 - Cost: 300\n"
 
  val values = Map(1->40, 2->100, 3-> 200)
  var idleTotal = 8
  val resizeConstant = 2.5
  var drawAdjust = -22.0
  override val baseRange = 2.0

  def getIdleSprite(level: Int) = level match {
    case 1 =>
      new Image(FileInputStream("./sprites/towers/totem/totem1.png"))
    case 2 =>
      idleTotal = 6
      new Image(FileInputStream("./sprites/towers/totem/totem2.png"))
    case 3 =>
      idleTotal = 6
      drawAdjust = 13.0
      new Image(FileInputStream("./sprites/towers/totem/totem3.png"))
  }

  override def buffTowers(towers: Buffer[Tower], level: Int, pos: Cell) =
    val towersToBuff = towers.filter( tower =>
      val (bx,by) = (pos.xPos,pos.yPos)
      val (tx,ty) = (tower.getLocation.xPos,tower.getLocation.yPos)

      math.abs(bx-tx) <= this.baseRange && math.abs(by-ty) <= this.baseRange
    )
    towersToBuff.foreach(_.buff(level*0.10))



}