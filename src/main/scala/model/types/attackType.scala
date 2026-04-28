package model.types
import main.Helper.cellSize
import model.Enemy
import scalafx.scene.SnapshotParameters
import scalafx.scene.canvas.GraphicsContext
import scalafx.scene.image.Image
import scalafx.scene.paint.Color
import scalafx.scene.shape.Circle
import java.io.FileInputStream
import scala.collection.mutable.Buffer

/**
 * Base trait for all projectiles (Arrows, spells).
 * Handles movement physics and canvas rendering
 * */
trait attackType {
  var x: Double
  var y: Double
  def vx: Double
  def vy: Double
  val img: Image
  val baseDamage = 15.0
  val currentDamage: Double

  // Dimensions used for rendering the sprite on the canvas
  val imgX: Int
  val imgY: Int

  /** Creates a cloud on enemy collision, adds to cloud to game cloudbuffer */
  def createCloud(x: Double, y: Double, clouds: Buffer[cloud], a: Long): Unit = {}

  def getDamage = this.currentDamage

  /** Calculates the rotatio, we offset by 90 degrees due to arrow pointing upwards */
  def getAngle = math.toDegrees(math.atan2(vy,vx))+90

  /** Updates the postion of a projectile, and renders it on the canvas */
  def update(gc: GraphicsContext) =
      gc.save()
      x += vx
      y += vy
      gc.translate(this.x,this.y)
      gc.rotate(this.getAngle)
      gc.drawImage(this.img,0,0,this.imgX,this.imgY)
      gc.restore()

}
/**
 * Represents an arrow projectile
 * */
case class arrow(var x: Double, var y: Double, vx: Double, vy: Double, level: Int, buff: Double) extends attackType {

  val img = Image(FileInputStream("./sprites/towers/archer/arrow.png"))
  private val damageIncreaseConstant = 0.25

  // Raw sprite is scaled up to a factor of 2
  val imgX = img.width.toInt * 2
  val imgY = img.height.toInt * 2

  // The damage of the arrow is determined by the basedamag, level and buff using damageIncreaseConstant
  override val currentDamage = this.baseDamage + this.baseDamage * level * damageIncreaseConstant + this.baseDamage * buff
}

/**
 * Represents a spell projectile
 * */
case class spell(var x: Double, var y: Double, vx: Double, vy: Double, level: Int, buff: Double) extends attackType {

  // Selects sprite based on level of the spell
  val img = level match {
    case 1 => Image(FileInputStream("./sprites/towers/wizard/greenSpell.png"))
    case 2 => Image(FileInputStream("./sprites/towers/wizard/purpleSpell.png"))
    case _ => Image(FileInputStream("./sprites/towers/wizard/redSpell.png"))
  }
  // Raw sprite is scaled down to a factor of 12
  val imgX = img.width.toInt/12
  val imgY = img.height.toInt/12

  // The damage of the spell collision only starts at level 3
  override val baseDamage: Double = math.max(0.0,(level-2)*15.0 * buff)
  override val currentDamage  = this.baseDamage

  // A spell creates a cloud on collision
  override def createCloud(x: Double, y: Double, clouds: Buffer[cloud], a: Long) =
    clouds += cloud(x,y,a,level)

}

/**
 * Represents a cloud, created when a spell collides with an enemy.
 * Causes damage and slowness to enemies
 * @param time the time of the cloud created
 * */
case class cloud(x: Double,y: Double, time: Long, level: Int) {

    // Damage scaling lv 1: 0.0, lv 2 0.1, lv 3 0.3
    val damage = (level - 1) * 0.1

    // Radius is increased every upgrade by a factor of 1.2
    val cloudRadius = 2 + (1 - level) * 0.2

    // When a enemy enters a cloud their speed is reduced by 40%
    val slowness = 0.6 

    // Base spell is active on the map for 10s , increasing by 2s every level
    val activeTime = 10_000_000_000L + (10_000_000_000L* (1-level) * 0.2)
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

    /**
     * Collision check using Euclidean distance formula squared
     * */
    def isInside(enemy: Enemy) =
      val dx = enemy.getLoc._1-x
      val dy = enemy.getLoc._2-y
      (dx * dx) + (dy * dy) <= (r * r)



}