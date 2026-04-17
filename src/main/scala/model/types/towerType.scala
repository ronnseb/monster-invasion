package model.types

import model.{Enemy, Tower}
import scalafx.scene.image.Image

import java.io.FileInputStream
import scala.collection.mutable
import scala.collection.mutable.Buffer


trait towerType {
  
  def attack(tower: Tower,enemy: Enemy, projectiles: Buffer[attackType],a: Long): Unit
  val baseRange = 4
  val baseCooldown = 1000_000_000L
  val baseValue = 25
  val resizeConstant: Double
  val idleSprite: Image
  val idleTotal: Int
  val spriteSize: Int
  val baseDamage: Int
  
}
object damageTower extends towerType {

  override val baseDamage: Int = 10
  val resizeConstant = 2.0
  val idleSprite = new Image(FileInputStream("./sprites/towers/ArcherIdleF/Side_idle.png"))
  override val idleTotal: Int = 4
  override val spriteSize: Int = idleSprite.width.toInt/idleTotal

  def attack(tower: Tower,enemy: Enemy, projectiles: Buffer[attackType],a: Long) =
    if tower.canFire(a) then
      val dx = enemy.getLoc._1 - (tower.getcenter._1)
      val dy = enemy.getLoc._2 - (tower.getcenter._2)
      val distance = Math.sqrt(dx*dx + dy*dy)
      val vx = (dx / distance) * 12.0
      val vy = (dy / distance) * 12.0
      tower.lastShot = a
      projectiles += arrow(tower.getcenter._1, tower.getcenter._2, vx, vy)
}

object slownessTower extends towerType {

  override val baseDamage: Int = 10
  val idleSprite = new Image(FileInputStream("./sprites/towers/monk/monk2.png"))
  override val resizeConstant: Double = 2.3
  override val idleTotal = 8
  override val spriteSize: Int = idleSprite.width.toInt/idleTotal
  override val baseCooldown = 10000_000_000L
  private var cloudRadius = 2


  def attack(tower: Tower,enemy: Enemy, projectiles: Buffer[attackType],a: Long) =
    if tower.canFire(a) then
      val dx = enemy.getLoc._1 - (tower.getcenter._1)
      val dy = enemy.getLoc._2 - (tower.getcenter._2)
      val distance = Math.sqrt(dx*dx + dy*dy)
      val vx = (dx / distance) * 12.0
      val vy = (dy / distance) * 12.0
      tower.lastShot = a
      projectiles += spell(tower.getcenter._1, tower.getcenter._2, vx, vy)
}
