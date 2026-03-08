package main

import main.Main.stage
import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.canvas.{Canvas, GraphicsContext}
import scalafx.scene.layout.{Pane, VBox}
import scalafx.scene.paint.Color.*
import scalafx.scene.shape.Rectangle
import scalafx.geometry.Pos.{Center, CenterLeft}
import scalafx.geometry.{Insets, Pos}
import model.Cell
import model.types.{EnemyPath, Placable}
import scalafx.scene.image.Image
import scalafx.animation.AnimationTimer
import scalafx.scene.control.{Button, ButtonBar}

import java.io.FileInputStream

object Main extends JFXApp3:

  def start() =

    val canvas = new Canvas(1200, 900)
    val gc = canvas.graphicsContext2D
    gc.setFill(White)
    val chooseTowerButton = new Button("Choose Tower") {
      alignment = Pos.Center

    }
    val topButton = new ButtonBar("Ben")

    val structure = new Pane

    structure.children += canvas

    structure.children += topButton

    val stage = new JFXApp3.PrimaryStage:
      title = "UniqueProjectName"
      scene = new Scene:
        content = structure


    val grid = game().grid
    game().fillGrid(grid)



    def drawGrid(gc: GraphicsContext,grid: Array[Array[Cell]]) =
      val path = Image(FileInputStream("./sprites/tile_0025.png"))
      val placable = Image(FileInputStream("./sprites/tile_0000.png"))

      for (x <- grid.indices; y <- grid(x).indices)
        val cell = grid(x)(y)
        val img = cell match {
          case _: Placable => placable
          case _: EnemyPath => path
          case _ => placable
        }
        gc.drawImage(img, cell.getPixelPos._1, cell.getPixelPos._2,50 ,50)

    drawGrid(gc,grid)






  end start

end Main

