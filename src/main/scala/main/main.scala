package main

import main.Main.stage
import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.canvas.{Canvas, GraphicsContext}
import scalafx.scene.layout.{Background, BackgroundFill, BorderPane, CornerRadii, GridPane, HBox, Pane, VBox}
import scalafx.scene.paint.Color.*
import scalafx.scene.shape.Rectangle
import scalafx.geometry.Pos.{Center, CenterLeft}
import scalafx.geometry.{Insets, Pos, Rectangle2D}
import model.{Cell, Enemy, Tower}
import model.types.{EnemyPath, Placable, damageTower, slime}
import scalafx.scene.image.{Image, ImageView}
import scalafx.animation.{AnimationTimer, KeyFrame, Timeline}
import scalafx.scene.control.{Button, ButtonBar, Label, Menu, MenuBar, MenuButton, MenuItem, SeparatorMenuItem, TextArea}
import scalafx.scene.input.{KeyCode, KeyEvent, MouseEvent}
import javafx.scene.robot.Robot
import scalafx.Includes.eventClosureWrapperWithParam
import scalafx.scene.paint.Color
import scalafx.scene.text.Font
import scalafx.util.Duration
import scalafx.Includes.*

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

    val cellSize = game.cellSize
    val width = game.columns*cellSize
    val height = game.rows*cellSize
    var pause = false
    var towerToggle = false
    var towerSelected = false
    var spawningLeft = true
    var mouseX = 0.0
    var mouseY = 0.0
    val textReset = 9000_000_000L
    var lastReset = 0L
    var selectedTower = Tower(123, damageTower, Placable(0,0))

    val canvas = new Canvas(width, height)
    val gc = canvas.graphicsContext2D
    val healthBar = new Menu(s"Round: ${game.getHealth}")
    val roundBar = new Menu(s"Round: ${game.getRound}")
    val balanceBar = new Menu(s"Balance: ${game.getBalance}")
    val displayText = new Label("") {
      layoutX = 0
      layoutY = 650
      font = Font.font(32)
      textFill = Color.White
      style =
      """
        -fx-border-color: transparent transparent transparent red;
        -fx-border-width: 0 0 0 5px;
        -fx-padding: 0 0 0 10px;
      """
    }
    val roundButton = new Button("Start Game") {
        onAction = (e) =>
          if !game.currentEnemies.exists(_.isAlive) then
            game.currentEnemies.clear()
            game.nextRound()
            displayText.text = s"Round ${game.getRound} starting!"
          else displayText.text = "This Round isn't over yet!"}
    val attackTower = new MenuItem("Damage Tower") {
          onAction = (e) =>
            displayText.text = s"${""}"
            towerToggle = true
    }
    val placeTower = new MenuButton("Place Tower") {
      items = List(attackTower)
    }
    val removeTower = new Button("Remove Tower") {
        onAction = (e) =>
          if towerSelected then
            game.removeTower(selectedTower)
            towerSelected = false
      }




    
    val menuBar = new MenuBar {
      style =
      """
      -fx-background-color: #BB8044;
      -fx-border-color: #000000;
      -fx-border-width: 2;
      -fx-border-style: solid;
      """
      menus = List(
        new Menu("Game") {
          items = List(
            new MenuItem("Exit") {
            onAction = e => sys.exit() },
            new MenuItem("Pause") {
              onAction = e => pause = !pause
              if pause then this.text = "Unpause" else this.text = "Pause" }
          )},
        roundBar,
        healthBar,
        balanceBar,
      )
    }



    val leftMenu = new VBox {
      spacing = 2
      style =
      """
      -fx-background-color: #BB8044;
      -fx-border-color: #000000;
      -fx-border-width: 2;
      -fx-border-style: solid;
      """
      children = Seq(roundButton,placeTower,removeTower)
    }



    def resetText() = displayText.text = ""

    def getCell(x: Double, y: Double) =
      val column = (x/cellSize).toInt
      val row = (y/cellSize).toInt
      grid.flatten.filter( c => (c.xPos == column) && (c.yPos == row)).head




    val structure = new Pane {
      children = List(canvas, displayText)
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
            balanceBar.text = s"Balance: ${game.getBalance}"
            val tower = game.currentTowers.last
            cell.occupied = true
            displayText.text = s"Placed Tower!"
            towerToggle = false
          else if cell.occupied then
            displayText.text = "This cell is occupied!"
          else
            displayText.text = "This is not a placable cell!"
        if getCell(mouseX,mouseY).occupied then
          val cell = getCell(mouseX,mouseY)
          selectedTower = game.currentTowers.filter(_.getLocation == cell).head
          towerSelected = true
        if towerSelected && !getCell(mouseX,mouseY).occupied then
          towerSelected = false
    }
    }


    val stage = new JFXApp3.PrimaryStage:
      title = "Monster Invasion"
      scene = new Scene {
        root = new BorderPane {
          top = menuBar
          center = structure
          left = leftMenu
        }
      }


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
    val staticBackground = drawGrid()

    val tick = AnimationTimer { a =>
      if !pause then
        gc.clearRect(0,0,width,height)
        gc.drawImage(staticBackground,0,0)
        game.currentTowers.foreach { tower =>
          if game.towerRadar(tower, game.currentEnemies).nonEmpty then
            val attacking = game.towerRadar(tower, game.currentEnemies).last
            game.fire(tower, tower.getcenter._1,tower.getcenter._2,attacking.getLoc._1,attacking.getLoc._2, a)
          tower.updateIdle(tower,gc, a)

        }
        game.currentEnemies.filter(_.isAlive).foreach{ enemy =>
          enemy.move(gc,a)
          if enemy.getCellpos(enemy.getLoc)._2.toInt == 15 then
            game.takeDamage()
            healthBar.text = s"Health: ${game.getHealth}"
            val idx = game.currentEnemies.map(e => e.getID).indexOf(enemy.getID)
            game.currentEnemies.remove(idx)
        }
        game.currentProjectiles.foreach{ projectile =>
          val hits = game.currentEnemies.filter(e =>
            val (ex, ey) = e.getLoc
            ex >= projectile.x - e.getType.hitradius &&
            ex <= projectile.x + e.getType.hitradius &&
            ey >= projectile.y - e.getType.hitradius &&
            ey <= projectile.y + e.getType.hitradius && e.isAlive)
          if hits.nonEmpty then
            hits.foreach( e => e.takeDamage(projectile))
            // Teleport out of map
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
        if game.canSpawn(a) && game.roundEnemies.nonEmpty then
          roundButton.text = s"Next Round"
          roundBar.text = s"Round: ${game.getRound}"
          val spawnedEnemy = game.roundEnemies.dequeue()
              spawningLeft = !spawningLeft
              if spawningLeft then
                game.spawnEnemyLeft(spawnedEnemy,a)
              else
                game.spawnEnemytop(spawnedEnemy,a)
        if helper.timer(a, textReset, lastReset) then
          resetText()
          lastReset = a

        if towerSelected then
          selectedTower.drawRadius(selectedTower,gc)

      else
        game.currentTowers.foreach { tower =>
          tower.updateIdle(tower,gc,a)

        }
      }
    tick.start()







  end start

end Main
