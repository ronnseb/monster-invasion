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
import model.types.{EnemyPath, Placable, damageTower, slime, slownessTower}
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
import scala.language.postfixOps
import scala.reflect.ClassManifestFactory.Null
import scala.util.{Random, boundary}

object Main extends JFXApp3:

  var game = new Game
  val cellSize = game.cellSize
  val width = game.columns*cellSize
  val height = game.rows*cellSize
  var roundGoal = 0
  var hasLost = false
  var hasWon = false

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
        if hasLost then s"You lost! You survived ${game.getRound} rounds"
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


  def startGame(): Unit =

    val grid = game.grid
    game.fillGrid(grid)

    var pause = false
    var towerToggle = false
    var towerSelected = false
    var placingTower = 'A'
    var spawningLeft = true
    var mouseX = 0.0
    var mouseY = 0.0
    val textReset = 9000_000_000L
    var lastReset = 0L
    var selectedTower = Tower(123, damageTower, Placable(0,0))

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
            placingTower = 'A'
            towerToggle = true
    }
    val slowTower = new MenuItem("Wizard - 25") {
          onAction = (e) =>
            placingTower = 'W'
            towerToggle = true
    }
    val buffTower = new MenuItem("Totem  - 40") {
          onAction = (e) =>
            placingTower = 'T'
            towerToggle = true
    }
    val removeConfirm: MenuItem = new MenuItem("Confirm") {
        onAction = (e) => {
          if towerSelected then
            selectedTower.getLocation.occupied = false
            game.removeTower(selectedTower)
            balanceBar.text = s"Balance: ${game.getBalance}"
            towerSelected = false
    }}
    val upgradeConfirm = new MenuItem("Confirm") {
        onAction = (e) =>
          if towerSelected then
            if selectedTower.getTowerType.values(selectedTower.getLevel) > game.getBalance then
              displayText.text = "You don't have enough balance!"
            else if towerSelected && selectedTower.getLevel >= 3 then
              displayText.text = "This tower is at max level!"
            else
              game.upgradeTower(selectedTower)
              balanceBar.text = s"Balance: ${game.getBalance}"
              towerSelected = false
          else
            displayText.text = "Select a Tower!"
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
        if towerSelected then
         val desc = selectedTower.getDescription
          new Alert(AlertType.Information) {
            title = "Description"
            headerText = None
            graphic = null
            contentText = desc
          }.show()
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
            roundBar.text = s"Round: ${game.getRound}"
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
      children = Seq(roundButton, placeTower, upgradeTower, removeTower, infoButton)
    }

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
          val cell = helper.getCell(mouseX,mouseY,grid)
          if cell.placeable
            && !cell.occupied
            && selectedTower.getTowerType.values(selectedTower.getLevel) <= game.getBalance then
            game.placeTower(cell, placingTower)
            balanceBar.text = s"Balance: ${game.getBalance}"
            val tower = game.currentTowers.last
            cell.occupied = true
            displayText.text = s"Placed Tower!"
            towerToggle = false
          else if cell.occupied then
            displayText.text = "This cell is occupied!"
          else if selectedTower.getTowerType.values(selectedTower.getLevel) > game.getBalance then
            displayText.text = "You don't have enough balance!"
            towerToggle = false
          else
            displayText.text = "This is not a placable cell!"
        if helper.getCell(mouseX,mouseY,grid).occupied then
          val cell = helper.getCell(mouseX,mouseY,grid)
          selectedTower = game.currentTowers.filter(_.getLocation == cell).head
          towerSelected = true
        if towerSelected && !helper.getCell(mouseX,mouseY,grid).occupied then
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
          resizable = false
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
    var tick: AnimationTimer = null

    tick = AnimationTimer { a =>
      healthBar.text = s"Health: ${game.getHealth}"
      roundBar.text = s"Round: ${game.getRound}"
      balanceBar.text = s"Balance: ${game.getBalance}"
      if hasLost || hasWon then
        tick.stop()
        resultScreen()
      if game.getRound == roundGoal && game.currentEnemies.forall(!_.isAlive) then
        hasWon = true
      if game.getHealth <= 0 then
        hasLost = true
      if !pause && (!hasLost || !hasWon) then
        gc.clearRect(0, 0, width, height)
        gc.drawImage(staticBackground, 0, 0)
        game.currentTowers.foreach { tower =>
          if tower.towerRadar(tower, game.currentEnemies).nonEmpty then
            val attacking = tower.towerRadar(tower, game.currentEnemies).last
            tower.getTowerType.attack(tower, attacking, game.currentProjectiles, a)
          tower.updateIdle(gc, a)

        }
        game.currentEnemies.filter(_.isAlive).foreach { enemy =>
          val (ex, ey) = enemy.getLoc
          val slowness = game.currentClouds
            .filter(c => c.isInside(enemy))
            .sortBy(c => c.getSlowness)
            .map(_.getSlowness).headOption.getOrElse(1.0)
          enemy.move(gc, a, slowness)
          if enemy.getCellpos(enemy.getLoc)._2.toInt > game.rows then
            game.takeDamage()
            healthBar.text = s"Health: ${game.getHealth}"
            val idx = game.currentEnemies.map(e => e.getID).indexOf(enemy.getID)
            game.currentEnemies.remove(idx)
        }
        game.currentProjectiles.foreach { projectile =>
          val hits = game.currentEnemies.filter(e =>
            val (ex, ey) = e.getLoc
            ex >= projectile.x - e.getType.hitradius &&
              ex <= projectile.x + e.getType.hitradius &&
              ey >= projectile.y - e.getType.hitradius &&
              ey <= projectile.y + e.getType.hitradius && e.isAlive)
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
        game.currentClouds.foreach(c => c.drawCloud(gc))

        if game.canSpawn(a) && game.roundEnemies.nonEmpty then
          roundButton.text = s"Next Round"
          roundBar.text = s"Round: ${game.getRound}"
          val spawnedEnemy = game.roundEnemies.dequeue()
          spawningLeft = !spawningLeft
          if spawningLeft then
            game.spawnEnemyLeft(spawnedEnemy, a)
          else
            game.spawnEnemytop(spawnedEnemy, a)
        if helper.timer(a, textReset, lastReset) then
          resetText()
          lastReset = a
        if towerSelected then
          selectedTower.drawRadius(gc)
      else
        game.currentTowers.foreach { tower =>
          tower.drawTower(gc)

        }
    }
    tick.start()


  end startGame

end Main
