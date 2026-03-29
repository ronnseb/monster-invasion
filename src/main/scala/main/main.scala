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
import scalafx.scene.control.{Button, ButtonBar, Label, MenuButton, MenuItem, TextArea}
import scalafx.scene.input.MouseEvent
import javafx.scene.robot.Robot
import scalafx.scene.paint.Color
import scalafx.scene.text.Font

import java.io.FileInputStream

object Main extends JFXApp3:

  val game = new Game

  def start() =

    val grid = game.grid
    game.fillGrid(grid)
    val width = 1200
    val height = 800
    val cellSize = 50
    var timer = 0


    val canvas = new Canvas(width, height)
    val gc = canvas.graphicsContext2D
    gc.setFill(White)
    val chooseTowerButton = new Button("Choose Tower") {
      alignment = Pos.Center

    }
    var towerToggle = false
    val displayText = new TextArea("Ben") {
      layoutX = 540
      layoutY = 750
      font = Font.font(32)
    }
    var mouseX = 0.0
    var mouseY = 0.0



    val topButton = new MenuButton("Place Tower") {
      alignment = Pos.Center

      items = List(
        new MenuItem("Damage Tower") {
          onAction = (e) =>
            displayText.text = s"${""}"
            towerToggle = true


        }
      )
    }


    def resetText() = displayText.text = ""

    def getCell(x: Double, y: Double) =
      val column = (x/cellSize).toInt
      val row = (y/cellSize).toInt
      grid.flatten.filter( c => (c.xPos == column) && (c.yPos == row)).head




    val structure = new Pane {
      onMouseMoved = (e) => {
        mouseX = e.getX
        mouseY = e.getY
      }
      onMouseClicked = (e) => {
        if towerToggle then
          resetText()
          game.placeAttackTower(getCell(mouseX,mouseY))
          displayText.text = s"${game.currentTowers.head.getLocation.xPos}"
          towerToggle = false




    }
    }
    structure.children += canvas
    structure.children += topButton
    structure.children += displayText

    val stage = new JFXApp3.PrimaryStage:
      title = "Tower Defense"
      scene = new Scene:
        content = structure
        resizable = false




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



    val tick = AnimationTimer { a =>
      gc.clearRect(0,0,width,height)
      drawGrid(gc,grid)
      game.currentTowers.foreach { tower =>
        gc.fill = Color.White
        gc.fillOval(tower.getLocation.xPos*cellSize,tower.getLocation.yPos*cellSize, 50,50)


    }
    }

    tick.start()






  end start

end Main

