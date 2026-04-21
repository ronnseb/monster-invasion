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
  val imgX: Int
  val imgY: Int
  def createCloud(x: Double, y: Double, clouds: Buffer[cloud], a: Long): Unit = {}
  def getDamage = this.currentDamage
  def getAngle = math.toDegrees(math.atan2(vy,vx))+90 // Offset by 90 degrees due to arrow pointing upwards
  def update(gc: GraphicsContext) =
      gc.save()
      x += vx
      y += vy
      gc.translate(this.x,this.y)
      gc.rotate(this.getAngle)
      gc.drawImage(this.img,0,0,this.imgX,this.imgY)
      gc.restore()

}
case class arrow(var x: Double, var y: Double, vx: Double, vy: Double, level: Int, buff: Double) extends attackType {

  val img = Image(FileInputStream("./sprites/towers/archer/arrow.png"))
  val imgX = img.width.toInt * 2
  val imgY = img.height.toInt * 2
  override val currentDamage = this.baseDamage + this.baseDamage* level * 0.25 + this.baseDamage*buff


}

case class spell(var x: Double, var y: Double, vx: Double, vy: Double, level: Int, buff: Double) extends attackType {

  val img = level match {
    case 1 => Image(FileInputStream("./sprites/towers/wizard/greenSpell.png"))
    case 2 => Image(FileInputStream("./sprites/towers/wizard/purpleSpell.png"))
    case 3 => Image(FileInputStream("./sprites/towers/wizard/redSpell.png"))
  }
  val imgX = img.width.toInt/12
  val imgY = img.height.toInt/12
  override val baseDamage: Double = math.max(0.0,(level-2)*15.0)
  override val currentDamage  = this.baseDamage

  override def createCloud(x: Double, y: Double, clouds: Buffer[cloud], a: Long) =
    clouds += cloud(x,y,a,level)

}

case class cloud(x: Double,y: Double, time: Long, level: Int) {
    val damage = (level-1)*0.1
    val cloudRadius = 2 + 2*(1-level)*0.2
    val slowness = 0.6
    val activeTime = 10_000_000_000L + 10_000_000_000L*(1-level)*0.2
    val range = new Circle {
      radius = cloudRadius*cellSize

      fill = level match {
        case 1 => Color.rgb(0,255,0,0.1)
        case 2 => Color.rgb(128,0,128,0.1)
        case 3 => Color.rgb(255,165,0,0.1)
      }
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