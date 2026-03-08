
import java.io.FileInputStream
import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.layout.Pane
import scalafx.scene.shape.Rectangle
import scalafx.scene.paint.Color.*

class game {
  
  val grid = Array(
    Cell(0,0,true),Cell(1,0,false),Cell(2,0,true),
    Cell(0,1,true),Cell(1,1,false),Cell(2,1,true),
    Cell(0,2,true),Cell(1,2,false),Cell(2,2,true))
}
  var balance = 100
  var round = 1
