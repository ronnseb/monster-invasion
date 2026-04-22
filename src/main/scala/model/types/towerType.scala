package model.types

import main.{DataLoader, Helper}
import model.{Cell, Enemy, Tower}
import scalafx.scene.image.Image

import java.io.FileInputStream
import scala.collection.mutable
import scala.collection.mutable.Buffer

//scala docs
//files
//comments
//Try catch file reading unit testing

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


trait towerType {
  def attack(tower: Tower,enemy: Enemy, projectiles: Buffer[attackType],a: Long) = {}
  def buffTowers(towers: Buffer[Tower], level: Int, pos: Cell) = {}
}

object damageTower extends towerType {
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
  override def buffTowers(towers: Buffer[Tower], level: Int, pos: Cell) =
    val data = DataLoader.getTowerData("buffTower")
    val range = data.baseRange 
    val towersToBuff = towers.filter( tower =>
      val (bx,by) = (pos.xPos,pos.yPos)
      val (tx,ty) = (tower.getLocation.xPos,tower.getLocation.yPos)

      math.abs(bx-tx) <= range && math.abs(by-ty) <= range
    )
    towersToBuff.foreach(_.buff(level*0.10))



}