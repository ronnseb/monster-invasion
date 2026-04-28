package model.types
import main.DataLoader
import model.{Cell, Enemy, Tower}
import scala.collection.mutable
import scala.collection.mutable.Buffer

/** Class for initializing TowerType stats, data parsed from towetype.json
 *
 * @param typeName The name of the TowerType
 * @param baseRange The base range of the TowerType
 * @param baseCooldown The basecooldown of the TowerType
 * @param resizeConstant A rezize constant used when drawing the enemy
 * @param idleTotal The amount of spritesheet parts
 * @param drawAdjust A constant necessary to have the towers centered in cell
 * @param description The description of the a TowerType
 * @param values The values of the TowerType at different levels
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

/** Trait for towertypes and different TowerType methods */
trait TowerType {
  val buffToTowers = 0.0
  val projectileSpeed = 12.0

  def attack(tower: Tower,enemy: Enemy, projectiles: Buffer[AttackType],a: Long): Unit
  def buffTowers(towers: Buffer[Tower], level: Int, pos: Cell): Unit
}

object DamageTower extends TowerType {
  
  /**
   * Checks if the tower can fire and calculates the trajectory
   * Uses vector normalization to ensure consistent Arrow speed regardless of distance
   * */
  override def attack(tower: Tower,enemy: Enemy, projectiles: Buffer[AttackType], a: Long) =
    if tower.canFire(a) then

      // Calculate the vector distance between the enemies location and the towers center
      val dx = enemy.getLoc._1 - (tower.getcenter._1)
      val dy = enemy.getLoc._2 - (tower.getcenter._2)
      val distance = Math.sqrt(dx*dx + dy*dy)

      // Vector normalization and scale by the projectileSpeed
      val vx = (dx / distance) * projectileSpeed
      val vy = (dy / distance) * projectileSpeed

      // Update the towers state and spawn projectile
      tower.updateLastShot(a)
      projectiles += Arrow(tower.getcenter._1, tower.getcenter._2, vx, vy, tower.level, tower.getBuffMult)
  
  // This type doesn't buff
  override def buffTowers(towers: mutable.Buffer[Tower], level: Int, pos: Cell): Unit = {}
}


object SlownessTower extends TowerType {
  
  override def attack(tower: Tower,enemy: Enemy, projectiles: Buffer[AttackType],a: Long) =
    if tower.canFire(a) then
      val dx = enemy.getLoc._1 - (tower.getcenter._1)
      val dy = enemy.getLoc._2 - (tower.getcenter._2)
      val distance = Math.sqrt(dx*dx + dy*dy)
      
      val vx = (dx / distance) * projectileSpeed
      val vy = (dy / distance) * projectileSpeed
      
      tower.updateLastShot(a)
      // A SlownessTower shoots a Spell
      projectiles += Spell(tower.getcenter._1, tower.getcenter._2, vx, vy, tower.level, tower.getBuffMult)

  // This type doesn't buff
  override def buffTowers(towers: mutable.Buffer[Tower], level: Int, pos: Cell): Unit = {}
}

object BuffTower extends TowerType {
  
  /** The base buff applied to the towers in range */
  override val buffToTowers: Double = 0.10
  
  //This type doesn't attack
  override def attack(tower: Tower, enemy: Enemy, projectiles: mutable.Buffer[AttackType], a: Long): Unit = {}
   /** 
    *  Buffs the towers in the bufftowers range,
    *  the buff multiplier is increased with the bufftowers level
    *  */
  override def buffTowers(towers: Buffer[Tower], level: Int, pos: Cell) =
    val data = DataLoader.getTowerData("buffTower")
    val range = data.baseRange * level
    
    // Filters the towers to find those in correct square radius
    val towersToBuff = towers.filter( tower =>
      
      val (bx,by) = (pos.xPos,pos.yPos)
      val (tx,ty) = (tower.getLocation.xPos,tower.getLocation.yPos)

      math.abs(bx-tx) <= range && math.abs(by-ty) <= range
    )
    towersToBuff.foreach(_.buff(level * buffToTowers))



}