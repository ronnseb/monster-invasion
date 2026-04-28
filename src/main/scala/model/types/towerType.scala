package model.types

import main.{DataLoader, Helper}
import model.{Cell, Enemy, Tower}
import scalafx.scene.image.Image

import java.io.FileInputStream
import scala.collection.mutable
import scala.collection.mutable.Buffer

/** Class for initializing towertype stats, data supplied from towetype.json
 *
 * @param typeName The name of the towertype
 * @param baseRange The base range of the towertype
 * @param baseCooldown The basecooldown of the towertype
 * @param resizeConstant A rezize constant used when drawing the enemy
 * @param idleTotal The amount of spritesheet parts
 * @param drawAdjust A constant necessary to have the towers centered in cell
 * @param description The description of the a towertype
 * @param values The values of the towertype at different levels
 * @param rangeConstant The range multiplier applied to the towers range according to the level
 * @param buffMultiplier The multiplier applied to the tower stats if the tower is buffed
 * @param lastShot Initliazes lastshot variable used in tower class
 * @param idleTimer Initliazes idleTimer variable used in tower class
 * @param sprites The sprite sheets of the different levels
 * */

case class TowerTypeData(
  typeName: String,
  baseRange: Double,
  baseCooldown: Long,
  resizeConstant: Double,
  idleTotal: Int,
  drawAdjust: Double,
  description: String,
  values: Map[String, Int],
  rangeConstant: Double,
  cooldownConstant: Double,
  buffMultiplier: Double,
  lastShot: Long,
  idleTimer: Int,
  sprites: Map[String, String]
) derives upickle.default.ReadWriter

/** Trait for towertypes and different towertype methods */
trait towerType {
  val buffToTowers = 0.0
  def attack(tower: Tower,enemy: Enemy, projectiles: Buffer[attackType],a: Long) = {}
  def buffTowers(towers: Buffer[Tower], level: Int, pos: Cell) = {}
}
/** damageTower object */
object damageTower extends towerType {
  /** Logic to check if a tower can fire, then add a projectile to the buffer */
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

/** slownessTower object */
object slownessTower extends towerType {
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

/** buffTower object */
object buffTower extends towerType {
  /** The base buff applied to the towers in range */
  override val buffToTowers: Double = 0.10
   /** Buffs the towers  in the bufftowers range, the buff multiplier is increased with the bufftowers level */
  override def buffTowers(towers: Buffer[Tower], level: Int, pos: Cell) =
    val data = DataLoader.getTowerData("buffTower")
    val range = data.baseRange 
    val towersToBuff = towers.filter( tower =>
      val (bx,by) = (pos.xPos,pos.yPos)
      val (tx,ty) = (tower.getLocation.xPos,tower.getLocation.yPos)

      math.abs(bx-tx) <= range && math.abs(by-ty) <= range
    )
    towersToBuff.foreach(_.buff(level*buffToTowers))



}