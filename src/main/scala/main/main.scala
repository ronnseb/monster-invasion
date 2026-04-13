package main

import main.Main.stage
import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.canvas.{Canvas, GraphicsContext}
import scalafx.scene.layout.{GridPane, HBox, Pane, VBox}
import scalafx.scene.paint.Color.*
import scalafx.scene.shape.Rectangle
import scalafx.geometry.Pos.{Center, CenterLeft}
import scalafx.geometry.{Insets, Pos, Rectangle2D}
import model.{Cell, Enemy}
import model.types.{EnemyPath, Placable, slime}
import scalafx.scene.image.{Image, ImageView}
import scalafx.animation.{AnimationTimer, KeyFrame, Timeline}
import scalafx.scene.control.{Button, ButtonBar, Label, MenuButton, MenuItem, TextArea}
import scalafx.scene.input.MouseEvent
import javafx.scene.robot.Robot
import scalafx.scene.paint.Color
import scalafx.scene.text.Font
import scalafx.util.Duration

import scala.collection.mutable.Buffer
import java.io.FileInputStream
import scala.collection.mutable
import scala.language.postfixOps
import scala.util.Random

object Main extends JFXApp3:

  val game = new Game

  def start() =

    val grid = game.grid
    game.fillGrid(grid)

    game.spawnEnemyLeft(slime)



    val cellSize = game.cellSize
    val width = game.columns*cellSize
    val height = game.rows*cellSize
    var towerToggle = false

    val canvas = new Canvas(width, height)
    val gc = canvas.graphicsContext2D
    gc.setFill(Black)
    val chooseTowerButton = new Button("Choose Tower") {
      alignment = Pos.Center

    }

    val displayText = new Label("") {
      layoutX = 0
      layoutY = 650
      font = Font.font(32)
      textFill = Color.White
      style = """
        -fx-border-color: transparent transparent transparent red;
        -fx-border-width: 0 0 0 5px;
        -fx-padding: 0 0 0 10px;
      """
    }
    var mouseX = 0.0
    var mouseY = 0.0

    val topMenu = new HBox {
      spacing = 5
      children = Seq(
      new MenuButton("Place Tower") {
      items = List(
        new MenuItem("Damage Tower") {
          onAction = (e) =>
            displayText.text = s"${""}"
            towerToggle = true
        }
      )
    },
      new Button("Exit") {
        onAction = (e) =>
          sys.exit()
      },
      new Label(s"Balance: ${game.balance}")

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
          displayText.text = s"$mouseX , $mouseY"
          val cell = getCell(mouseX,mouseY)
          if cell.placeable && !cell.occupied then
            game.placeAttackTower(cell)
            val tower = game.currentTowers.last
            cell.occupied = true
            displayText.text = s"Placed Tower!"
            towerToggle = false
          else if cell.occupied then
            displayText.text = "This cell is occupied!"
          else
            displayText.text = "This is not a placable cell!"
    }
    }

    structure.children += canvas
    structure.children += topMenu
    structure.children += displayText

    val stage = new JFXApp3.PrimaryStage:
      title = "Tower Defense"
      scene = new Scene:
        content = structure
        resizable = false


    def drawGrid() =
      for x <- 0 until (game.columns) do // x value
        for y <- 0 until (game.rows) do // y value
          val cell: Cell = game.grid(x)(y)
          val (xPixel,yPixel) = cell.getPixelPos

          val path = helper.findTile(game.map1(x)(y))
          val img = helper.tileCache(path)

          gc.drawImage(img, xPixel, yPixel, cellSize ,cellSize)
      canvas.snapshot(null,null)
    end drawGrid

    var idleTimer = 0
    val staticBackground = drawGrid()

    val tick = AnimationTimer { a =>

      gc.clearRect(0,0,width,height)
      gc.drawImage(staticBackground,0,0)
      gc.fill = Color.Black
      game.currentTowers.foreach { tower =>

        if game.towerRadar(tower, game.currentEnemies).nonEmpty then
          val attacking = game.towerRadar(tower, game.currentEnemies).last
          game.fire(tower, tower.getcenter._1,tower.getcenter._2,attacking.getLoc._1,attacking.getLoc._2, a)
        tower.updateIdle(tower,gc, a)

      }
      game.currentEnemies.filter(_.isAlive).foreach{ enemy =>
        enemy.move(gc,a)
      }
      game.currentProjectiles.foreach{ projectile =>
        val hits = game.currentEnemies.filter(e =>
          val (ex, ey) = e.getLoc
          ex >= projectile.x - 8 && ex <= projectile.x + 8 && ey >= projectile.y - 8 && ey <= projectile.y + 8 && e.isAlive)
        if hits.nonEmpty then

          hits.foreach( e => e.takeDamage(projectile))
          projectile.x = 6500
          projectile.y = 6500
        else
          gc.save()
          projectile.update()
          gc.translate(projectile.x,projectile.y)
          gc.rotate(projectile.getAngle)
          gc.drawImage(projectile.img,0,0,3*2,14*2)
          gc.restore()

    }
    }
    tick.start()






  end start

end Main
