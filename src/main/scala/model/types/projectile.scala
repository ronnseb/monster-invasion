package model.types

import scalafx.scene.canvas.GraphicsContext
import scalafx.scene.image.Image

import java.io.FileInputStream

case class projectile(var x: Double, var y: Double, vx: Double, vy: Double) extends attackType {

  val img = Image(FileInputStream("./sprites/archer/ArcherIdleF/arrow.png"))
  private var currentDamage = this.baseDamage
  def update() =
    x += vx
    y += vy
  def getAngle =
    math.toDegrees(math.atan2(vy,vx))+90 // Offset by 90 degrees due to arrow pointing upwards
  def getDamage = this.currentDamage


}
