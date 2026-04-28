package main

import main.Main.stage
import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.canvas.{Canvas, GraphicsContext}
import scalafx.scene.layout.{Background, BackgroundFill, BorderPane, CornerRadii, GridPane, HBox, Pane, StackPane, VBox}
import scalafx.scene.paint.Color.*
import scalafx.scene.shape.Rectangle
import scalafx.geometry.Pos.{Center, CenterLeft}
import scalafx.geometry.{Insets, Pos, Rectangle2D}
import model.{Cell, Enemy, Tower}
import model.types.{EnemyPath, Placeable, damageTower, slownessTower}
import scalafx.scene.image.{Image, ImageView}
import scalafx.animation.{AnimationTimer, KeyFrame, Timeline}
import scalafx.scene.control.{Alert, Button, ButtonBar, Label, Menu, MenuBar, MenuButton, MenuItem, SeparatorMenuItem, TextArea, TextField, Tooltip}
import scalafx.scene.input.{KeyCode, KeyEvent, MouseEvent}
import javafx.scene.robot.Robot
import scalafx.Includes.eventClosureWrapperWithParam
import scalafx.scene.paint.Color
import scalafx.scene.text.{Font, Text}
import scalafx.util.Duration
import scalafx.Includes.*
import scalafx.scene.control.Alert.AlertType

import scala.collection.mutable.Buffer
import java.io.FileInputStream
import scala.collection.mutable
import scala.io.Source
import scala.language.postfixOps
import scala.reflect.ClassManifestFactory.Null
import scala.util.{Random, boundary}

object Main extends JFXApp3:
/** Variables necessary */
  var game = new Game
  val cellSize = Helper.cellSize
  val width = game.columns*cellSize
  val height = game.rows*cellSize
  var roundGoal = 0
  var hasLost = false
  var hasWon = false
/** The starting screen where the user gets info about the game and sets round goal */
  def start() =
    val screen = new StackPane
    val background = new ImageView(new Image(FileInputStream("./sprites/startPic.png"))) {
      fitWidth = width/1.5
      fitHeight = height/1.5
    }
    val topText = new Text {
      text = "Monster Invasion Tower Defense"
      font = new Font("System",35)
      fill = Color.White
      stroke = Color.Black
      strokeWidth = 0.5
    }
    val roundGoalField = new TextField {
      promptText = "Round Goal:"
      maxWidth = 75
      maxHeight = 18
      font = new Font("System", 11)
  }
    val playButton = new Button("Play") {
      prefWidth = 75
      prefHeight = 18
      font = new Font("System", 18)
      onAction = e => {
        val roundgoal = roundGoalField.text.value.toIntOption
        if roundGoalField.text.value.trim.nonEmpty && roundgoal.isDefined && roundgoal.getOrElse(12) != 0 then
          roundGoal = roundgoal.getOrElse(12)
          startGame()
      }
    }
    val aboutButton = new Button("About") {
      prefWidth = 75
      prefHeight = 18
      font = new Font("System", 18)
      onAction = e => {
        new Alert(AlertType.Information) {
          title = "About"
          headerText = None
          graphic = null
          contentText = game.description
        }.show()
      }
    }
    val exitButton = new Button("Exit") {
      prefWidth = 75
      prefHeight = 18
      font = new Font("System", 18)
      onAction = e => {
        sys.exit()
      }
    }
    val layout = new VBox {
      children = Seq(topText, playButton, aboutButton, roundGoalField, exitButton)
      alignment = Pos.TopCenter
    }
    screen.children = Seq(background, layout)
    val stage = new JFXApp3.PrimaryStage:
      title = "Monster Invasion"
      scene = new Scene {
        root = new BorderPane {
          center = screen
          resizable = false
        }
      }

/** Screen that displays the game result if the player reached the round goal*/
  def resultScreen() =
    val screen = new StackPane
    val background = new ImageView(new Image(FileInputStream("./sprites/startPic.png"))) {
      fitWidth = width/1.5
      fitHeight = height/1.5
    }
    val roundGoalField = new TextField {
      promptText = "Round Goal:"
      maxWidth = 120
      maxHeight = 18
      font = new Font("System", 11)
  }
    val playAgainButton = new Button("Play Again") {
      prefWidth = 120
      prefHeight = 18
      font = new Font("System", 18)
      onAction = e => {
        val roundgoal = roundGoalField.text.value.toIntOption
        if roundGoalField.text.value.trim.nonEmpty && roundgoal.isDefined && roundgoal.getOrElse(12) != 0 then
          roundGoal = roundgoal.getOrElse(12)
          game = new Game
          hasLost = false
          hasWon = false
          startGame()
      }
    }
    val topText = new Text {
      text =
        if hasLost then s"You lost! You survived ${game.getRound-1} rounds"
        else s"Congratulations, You Won! You survived ${game.getRound} rounds"
      font = new Font("System",35)
      fill = Color.White
      stroke = Color.Black
      strokeWidth = 0.5
    }
    val exitButton = new Button("Exit") {
      prefWidth = 120
      prefHeight = 18
      font = new Font("System", 18)
      onAction = e => {
        sys.exit()
      }
    }
    val layout = new VBox {
      children = Seq(topText, playAgainButton, roundGoalField, exitButton)
      alignment = Pos.TopCenter
    }
    screen.children = Seq(background, layout)
    val stage = new JFXApp3.PrimaryStage:
      title = "Monster Invasion"
      scene = new Scene {
        root = new BorderPane {
          center = screen
          resizable = false
        }
      }

/** Method for the game */
  def startGame(): Unit =
    DataLoader.initGame()

    val grid = DataLoader.getGrid
    var pause = false
    var towerSelected = false
    var spawningLeft = true
    var mouseX = 0.0
    var mouseY = 0.0
    val textReset = 9000_000_000L
    var lastReset = 0L
    var selectedTower: Option[Tower] = None
    var placingTower: Option[String] = None

    val canvas = new Canvas(width, height)
    val gc = canvas.graphicsContext2D
    val healthBar = new Menu(s"Health: ${game.getHealth}")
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
    def resetText() = displayText.text = ""

    val attackTower = new MenuItem("Archer - 25") {
          onAction = (e) =>
            placingTower = Some("damageTower")
    }
    val slowTower = new MenuItem("Wizard - 25") {
          onAction = (e) =>
            placingTower = Some("slownessTower")
    }
    val buffTower = new MenuItem("Totem  - 40") {
          onAction = (e) =>
            placingTower = Some("buffTower")
    }
    val removeConfirm: MenuItem = new MenuItem("Confirm") {
        onAction = (e) => {
          selectedTower match {
            case Some(tower) => {
              tower.getLocation.unOccupy()
              game.removeTower(tower)
              selectedTower = None
            }
            case None =>
              displayText.text = "Select a Tower!"
          }
        }
    }
    val upgradeConfirm = new MenuItem("Confirm") {
        onAction = (e) =>
          selectedTower match {
            case Some(tower) => {
               if tower.getData.values(tower.getLevel.toString) > game.getBalance then
                displayText.text = "You don't have enough balance!"
              else if tower.getLevel >= 3 then
                displayText.text = "This tower is at max level!"
              else
                game.upgradeTower(tower)
                selectedTower = None
            }
            case None =>
              displayText.text = "Select a Tower!"
          }
    }
    val upgradeTower = new MenuButton("Upgrade Tower") {
      prefWidth = 120
      items = List(upgradeConfirm)
    }
    val placeTower = new MenuButton("Place Tower") {
      prefWidth = 120

      items = List(attackTower, slowTower, buffTower)
    }
    val removeTower = new MenuButton("Sell Tower") {
      prefWidth = 120

      items = List(removeConfirm)
      }
    val infoButton = new Button("Info") {
      prefWidth = 120
      onAction = (e) => {
        selectedTower match {
          case Some(tower) =>
            val desc = tower.getDescription
            new Alert(AlertType.Information) {
              title = "Description"
              headerText = None
              graphic = null
              contentText = desc
            }.show()
          case None =>
            displayText.text = "Select a Tower!"
      }
    }
    }
    val roundButton = new Button("Start Game") {
      prefWidth = 120

        onAction = (e) =>
          if !game.currentEnemies.exists(_.isAlive) then
            game.currentEnemies.clear()
            game.currentProjectiles.clear()
            game.currentClouds.clear()
            game.nextRound()
            displayText.text = s"Round ${game.getRound} starting!"
          else displayText.text = "This Round isn't over yet!"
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
              onAction = e =>
                pause = !pause
                if pause then displayText.text = "Game Paused!"
                else resetText()
           }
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
      children = Seq(roundButton, placeTower, upgradeTower, removeTower, infoButton)
    }

    val structure = new Pane {
      children = List(canvas, displayText)
      onMouseMoved = (e) => {
         mouseX = e.getX
         mouseY = e.getY
      }
      onMouseClicked = (e) => {
        if placingTower.isDefined then
          val towertype = placingTower.getOrElse("damageTower")
          val cell = Helper.getCell(mouseX,mouseY,grid)
          if cell.isPlaceable && !cell.isOccupied
            && DataLoader.getTowerData(towertype).values("1") <= game.getBalance then
            game.placeTower(cell, towertype)
            balanceBar.text = s"Balance: ${game.getBalance}"
            val tower = game.currentTowers.last
            cell.occupy()
            displayText.text = s"Placed Tower!"
            placingTower = None
            selectedTower = Some(tower)
          else if cell.isOccupied then
            displayText.text = "This cell is occupied!"
            placingTower = None
          else if DataLoader.getTowerData(towertype).values("1") > game.getBalance then
            displayText.text = "You don't have enough balance!"
            placingTower = None
          else
            displayText.text = "This is not a placable cell!"
            placingTower = None
        else
          if Helper.getCell(mouseX,mouseY,grid).isOccupied then
            val cell = Helper.getCell(mouseX,mouseY,grid)
            selectedTower = game.currentTowers.find(_.getLocation == cell)
          else
            selectedTower = None
    }
    }

    val stage = new JFXApp3.PrimaryStage:
      title = "Monster Invasion"
      scene = new Scene {
        root = new BorderPane {
          top = menuBar
          center = structure
          left = leftMenu
          resizable = false
        }
      }


    def drawGrid() =
//      for x <- 0 until (game.columns) do // x value
//        for y <- 0 until (game.rows) do // y value
//          val cell: Cell = game.grid(x)(y)
          grid.flatten.foreach( cell =>
            val (xPixel,yPixel) = cell.getPixelPos
            val img = cell match {
              case p: Placeable => p.img
              case e: EnemyPath => e.img
            }

            gc.drawImage(img, xPixel, yPixel, cellSize ,cellSize))
          canvas.snapshot(null,null)
    end drawGrid

    val staticBackground = drawGrid()
    var tick: AnimationTimer = null

    tick = AnimationTimer { a =>
      healthBar.text = s"Health: ${game.getHealth}"
      roundBar.text = s"Round: ${game.getRound}"
      balanceBar.text = s"Balance: ${game.getBalance}"

      if hasLost || hasWon then
        tick.stop()
        resultScreen()
      if game.getRound == roundGoal && game.currentEnemies.forall(!_.isAlive) && game.roundEnemies.isEmpty then
        hasWon = true
      if game.getHealth <= 0 then
        hasLost = true

      if !pause && (!hasLost || !hasWon) then
        gc.clearRect(0, 0, width, height)
        gc.drawImage(staticBackground, 0, 0)
        game.currentTowers.foreach { tower =>
          if tower.towerRadar(game.currentEnemies).nonEmpty then
            val attacking = tower.towerRadar(game.currentEnemies).head
            tower.getTowerType.attack(tower, attacking, game.currentProjectiles, a)
          tower.updateIdle(gc)
        }
        game.currentEnemies.filter(_.isAlive).foreach { enemy =>
          val (ex, ey) = enemy.getLoc
          val slowness = game.currentClouds
            .filter(c => c.isInside(enemy))
            .sortBy(c => c.getSlowness)
            .map(_.getSlowness).headOption.getOrElse(1.0)
          enemy.move(slowness)
          enemy.drawTower(gc)
          
          if enemy.getCellpos(enemy.getLoc)._2.toInt > game.rows then
            game.takeDamage(enemy.getType)
            val idx = game.currentEnemies.map(e => e.getID).indexOf(enemy.getID)
            game.currentEnemies.remove(idx)
        }
        game.currentProjectiles.foreach { projectile =>
          val hits = game.currentEnemies.filter(e =>
            val (ex, ey) = e.getLoc
            ex >= projectile.x - e.getType.hitRadius &&
              ex <= projectile.x + e.getType.hitRadius &&
              ey >= projectile.y - e.getType.hitRadius &&
              ey <= projectile.y + e.getType.hitRadius && e.isAlive)
          if hits.nonEmpty then
            hits.foreach(e =>
              projectile.createCloud(projectile.x, projectile.y, game.currentClouds, a)
              e.takeDamage(projectile))
            // Teleport out of map
            projectile.x = 650000.0
            projectile.y = 650000.0
          else
            projectile.update(gc)
        }
        game.currentClouds.foreach(c => {
          val enemiesToDamage = game.currentEnemies.filter( e => c.isInside(e))
          enemiesToDamage.foreach(_.takeCloudDamage(c))
          c.drawCloud(gc)
        })

        if game.canSpawn(a) && game.roundEnemies.nonEmpty then
          roundButton.text = s"Next Round"
          val spawnedEnemy = game.roundEnemies.dequeue()
          spawningLeft = !spawningLeft
          if spawningLeft then
            game.spawnEnemyLeft(spawnedEnemy, a)
          else
            game.spawnEnemyTop(spawnedEnemy, a)
        if Helper.timer(a, textReset, lastReset) then
          resetText()
          lastReset = a

        if selectedTower.isDefined then selectedTower match {
          case Some(tower) =>
            tower.drawRadius(gc)
          case _ =>
        }
      else
        game.currentTowers.foreach { tower =>
          tower.drawTower(gc)

        }
    }
    tick.start()


  end startGame

end Main
