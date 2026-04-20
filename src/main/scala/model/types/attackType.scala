package model.types

import main.helper.cellSize
import model.Enemy
import scalafx.scene.SnapshotParameters
import scalafx.scene.canvas.GraphicsContext
import scalafx.scene.image.{Image, WritableImage}
import scalafx.scene.paint.Color
import scalafx.scene.shape.Circle

import scala.collection.mutable.Buffer
import java.io.FileInputStream

sealed trait attackType {
  
  var x: Double
  var y: Double
  def vx: Double
  def vy: Double
  val img: Image
  val baseDamage = 15.0
  val currentDamage = baseDamage
  val pX: Int
  val pY: Int
  def createCloud(x: Double, y: Double, clouds: Buffer[cloud], a: Long): Unit = {}
  def getDamage = this.currentDamage
  def getAngle = math.toDegrees(math.atan2(vy,vx))+90 // Offset by 90 degrees due to arrow pointing upwards
  def update(gc: GraphicsContext) =
      gc.save()
      x += vx
      y += vy
      gc.translate(this.x,this.y)
      gc.rotate(this.getAngle)
      gc.drawImage(this.img,0,0,this.pX,this.pY)
      gc.restore()

}
case class arrow(var x: Double, var y: Double, vx: Double, vy: Double, level: Int, buff: Double) extends attackType {

  val img = Image(FileInputStream("./sprites/towers/archer/arrow.png"))
  val pX = img.width.toInt * 2
  val pY = img.height.toInt * 2
  override val currentDamage = this.baseDamage + this.baseDamage* level * 0.25 + this.baseDamage*buff 


}

case class spell(var x: Double, var y: Double, vx: Double, vy: Double, level: Int, buff: Double) extends attackType {

  val img = Image(FileInputStream("./sprites/towers/wizard/greenSpell.png"))
  val pX = img.width.toInt/12
  val pY = img.height.toInt/12
  override val baseDamage: Double = 0.0 + (level-1)*10
  override val currentDamage  = this.baseDamage + this.baseDamage* level * 0.25

  override def createCloud(x: Double, y: Double, clouds: Buffer[cloud], a: Long) =
    clouds += cloud(x,y,a)

}

case class cloud(x: Double,y: Double, time: Long) {
    val cloudRadius = 2
    val slowness = 0.6
    val activeTime = 10_000_000_000L
    val range = new Circle {
      radius = cloudRadius*cellSize

      fill = Color.rgb(0,255,0,0.1)
    }
    val params = new SnapshotParameters()
    params.fill = Color.Transparent
    val img = range.snapshot(params,null)
    val r = cloudRadius * cellSize

    def isActive = (System.nanoTime() - time) < activeTime

    def getSlowness = this.slowness

    def drawCloud(gc: GraphicsContext) =
      if isActive then gc.drawImage(img, x-r, y-r)

    def isInside(enemy: Enemy) =
      val dx = enemy.getLoc._1-x
      val dy = enemy.getLoc._2-y
      (dx * dx) + (dy * dy) <= (r * r)



}