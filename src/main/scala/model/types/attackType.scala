package model.types

import scalafx.scene.canvas.GraphicsContext
import scalafx.scene.image.Image

trait attackType {
  
  val img: Image
  def update(): Unit
  def getAngle: Double
  val baseDamage = 20.0

}
