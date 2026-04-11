package model.types

import scalafx.scene.canvas.GraphicsContext
import scalafx.scene.image.Image

import java.io.FileInputStream

case class projectile(var x: Double, var y: Double, vy: Double, vx: Double) extends attackType {

  val img = Image(FileInputStream("./sprites/archer/ArcherIdleF/arrow.png"))
  

}
