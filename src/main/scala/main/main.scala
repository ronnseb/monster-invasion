package main
import main.Main.*
import model.types.{EnemyPath, Placeable}
import model.{Cell, Tower}
import scalafx.animation.AnimationTimer
import scalafx.application.JFXApp3
import scalafx.geometry.Pos
import scalafx.scene.Scene
import scalafx.scene.canvas.Canvas
import scalafx.scene.control.Alert.AlertType
import scalafx.scene.control.*
import scalafx.scene.image.{Image, ImageView}
import scalafx.scene.layout.{BorderPane, Pane, StackPane, VBox}
import scalafx.scene.paint.Color
import scalafx.scene.text.{Font, Text}
import java.io.FileInputStream
import scala.language.postfixOps

object Main extends JFXApp3:

  // Initilizes a new game and win conditions
  var game = new Game
  val cellSize = Helper.cellSize
  val width = game.columns*cellSize
  val height = game.rows*cellSize
  var roundGoal = 0
  var hasLost = false
  var hasWon = false

/** Startscreen is showed when main is run */
  def start() =
    StartScreen.start()

  /**
   * Initliazes the main gameplay loop
   * Prepares UI
   * Defines interaction logic
   * Starts animation timer (Game loop)
   * */
  def startGame(): Unit =

    // Initlializes game state and resources
    DataLoader.initGame()
    var selectedTower: Option[Tower] = None
    var placingTower: Option[String] = None
    val grid = DataLoader.getGrid
    var pause = false
    var towerSelected = false
    var spawningLeft = true
    var mouseX = 0.0
    var mouseY = 0.0
    val textReset = 10_000_000_000L
    var lastReset = 0L

    // UI components definition
    val canvas = new Canvas(width, height)
    val gc = canvas.graphicsContext2D

    // Status bars for game tracking
    val healthBar = new Menu(s"Health: ${game.getHealth}")
    val roundBar = new Menu(s"Round: ${game.getRound}")
    val balanceBar = new Menu(s"Balance: ${game.getBalance}")

    // Feedback system for the player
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

    // Tower management menus and UI components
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

        // At the start of a new round it clears the game buffers just in case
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

    // Input handling on the canvas
    val structure = new Pane {
      children = List(canvas, displayText)
      onMouseMoved = (e) => {
         mouseX = e.getX
         mouseY = e.getY
      }
      onMouseClicked = (e) => {
        if placingTower.isDefined then
          // Checks cell type and if its occupied, supplies the user with info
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
          // Highlight tower when clicked and shows range
          if Helper.getCell(mouseX,mouseY,grid).isOccupied then
            val cell = Helper.getCell(mouseX,mouseY,grid)
            selectedTower = game.currentTowers.find(_.getLocation == cell)
          else
            selectedTower = None
    }
    }

    // Stage all where all the UI layers are placed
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

    def updatestats() =
      healthBar.text = s"Health: ${game.getHealth}"
      roundBar.text = s"Round: ${game.getRound}"
      balanceBar.text = s"Balance: ${game.getBalance}"

    /** Pre renders the background/grid to a snapshot */
    def drawGrid() =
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

    // The game loop
    tick = AnimationTimer { a =>

      // Refreshes stats
      updatestats()

      // Check win loss conditons
      if hasLost || hasWon then
        tick.stop()
        ResultScreen.start()
      if game.getRound == roundGoal && game.currentEnemies.forall(!_.isAlive) && game.roundEnemies.isEmpty then
        hasWon = true
      if game.getHealth <= 0 then
        hasLost = true

      if !pause && (!hasLost || !hasWon) then

        // Clear and draw the background
        gc.clearRect(0, 0, width, height)
        gc.drawImage(staticBackground, 0, 0)

        // Tower behavior
        game.currentTowers.foreach { tower =>

          // Targeting logic, fires at last enemy in reach
          if tower.towerRadar(game.currentEnemies).nonEmpty then
            val attacking = tower.towerRadar(game.currentEnemies).last
            tower.getTowerType.attack(tower, attacking, game.currentProjectiles, a)
          // Updates the animation
          tower.updateIdle(gc)
        }

        // Enemy behavior
        game.currentEnemies.filter(_.isAlive).foreach { enemy =>
          val (ex, ey) = enemy.getLoc

          // Check if tower is in a cloud and should be slowed and moves
          val slowness = game.currentClouds
            .filter(c => c.isInside(enemy))
            .sortBy(c => c.getSlowness)
            .map(_.getSlowness).headOption.getOrElse(1.0)
          enemy.move(slowness)
          enemy.drawEnemy(gc)

          // Check if enemy is outside of the game map, update game health and removes it from currentEnemies
          if enemy.getCellpos(enemy.getLoc)._2 > game.rows then
            game.takeDamage(enemy.getType)
            val idx = game.currentEnemies.map(e => e.getID).indexOf(enemy.getID)
            game.currentEnemies.remove(idx)
        }

        // Projectile updating
        game.currentProjectiles.foreach { projectile =>

          // Collision with enemy check
          val hits = game.currentEnemies.filter(e =>
            val (ex, ey) = e.getLoc
            ex >= projectile.x - e.getType.hitRadius &&
              ex <= projectile.x + e.getType.hitRadius &&
              ey >= projectile.y - e.getType.hitRadius &&
              ey <= projectile.y + e.getType.hitRadius && e.isAlive)
          if hits.nonEmpty then
            // Deals damage to the enemies and adds clouds if the attack creates them
            hits.foreach(e =>
              projectile.createCloud(projectile.x, projectile.y, game.currentClouds, a)
              e.takeDamage(projectile))

            // Teleport out of map when hit occurs
            projectile.x = 650000.0
            projectile.y = 650000.0
          else
            projectile.update(gc)
        }

        // Clouds updating and dealing damage to enemies inside of it
        game.currentClouds.foreach(c => {
          val enemiesToDamage = game.currentEnemies.filter( e => c.isInside(e))
          enemiesToDamage.foreach(_.takeCloudDamage(c))
          c.drawCloud(gc)
        })

        // Spawns enemies if enough time has elapsed
        if game.canSpawn(a) && game.roundEnemies.nonEmpty then
          roundButton.text = s"Next Round"
          val spawnedEnemy = game.roundEnemies.dequeue()
          spawningLeft = !spawningLeft
          if spawningLeft then
            game.spawnEnemyLeft(spawnedEnemy, a)
          else
            game.spawnEnemyTop(spawnedEnemy, a)

        // Resets display text every 10s
        if Helper.timer(a, textReset, lastReset) then
          resetText()
          lastReset = a

        // Draws selectedtower radius
        if selectedTower.isDefined then selectedTower match {
          case Some(tower) =>
            tower.drawRadius(gc)
          case _ =>
        }

      // If game is paused it just draws the towers without animation
      // This allows the player to place towers and upgrade them while game is paused
      else
        game.currentTowers.foreach { tower =>
          tower.drawTower(gc)
        }
    }
    tick.start()
  end startGame

end Main

/**
 * Start screen shows at start where the player choose roundlimit
 * Contains infobutton, exit, playbutton
 * */
object StartScreen {
  def start() =
    val screen = new StackPane
    val background = new ImageView(new Image(FileInputStream("./src/data/startPic.png"))) {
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
}

/**
 * Screen when game has ended/if the player lost or won
 * */
object ResultScreen {
  def start() =
    val screen = new StackPane
    val background = new ImageView(new Image(FileInputStream("./src/data/startPic.png"))) {
      fitWidth = width/1.5
      fitHeight = height/1.5
    }
    val roundGoalField = new TextField {
      promptText = "Round Goal:"
      maxWidth = 120
      maxHeight = 18
      font = new Font("System", 11)
  }
    // Button to play again, creates a new game and resets win/loss conditions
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
}
