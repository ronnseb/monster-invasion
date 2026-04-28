import main.Game
import main.Helper
import main.DataLoader
import model.Tower
import model.types.{Placeable, BuffTower, DamageTower}
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import scalafx.scene.canvas.GraphicsContext
import scalafx.scene.input.DataFormat.Image

/** Unit test for the files and methods of the game  */
class UnitTest extends AnyFlatSpec with Matchers{


  "initMap" should "initialize a 14x24 grid with correct properties" in {
  DataLoader.initMap()
  val grid = DataLoader.getGrid

  grid.length shouldBe 14      // Rows
  grid.head.length shouldBe 24 // Columns

  val enemypath = grid(7)(18)  //  Cell at x=7 and y=18 is a road/enemypath tile
  enemypath.isPlaceable shouldBe false

  val placable = grid(0)(0)    //  Cell at x=0 and y=0 is a grass/placable tile
  placable.isPlaceable shouldBe true
  }

  "initTower" should "initialize all the towertype stats" in {
  DataLoader.initTower()

  val data = DataLoader.getTowerData
  data.isEmpty shouldBe false

  val damageTowerData = data("damageTower")
  damageTowerData.baseRange shouldBe 2.5

  val buffTowerData = data("buffTower")
  buffTowerData.baseRange shouldBe 2.0
  }

  "initEnemy" should "initialize all the enemyType stats" in {
    DataLoader.initEnemy()

    val data = DataLoader.getEnemyData
    data.isEmpty shouldBe false

    val ghostData = data("ghost")
    ghostData.baseHealth shouldBe 20.0

    val kingSlimeData = data("kingSlime")
    kingSlimeData.baseHealth shouldBe 200.0
  }

  "tower.upgrade" should "Update stats and sprite according to the upgrade constants" in {
  DataLoader.initTower()
  DataLoader.initMap()
  val data = DataLoader.getTowerData("damageTower")
  val tower = Tower(123, DamageTower, data, Placeable(0,0, DataLoader.getTileAssets.head._2),1)

  /** Without upgrading*/
  tower.getRange shouldBe data.baseRange

  /** Upgrading tower to level 2*/
  tower.upgrade()
  tower.getRange shouldBe data.baseRange + (2 * data.rangeConstant)

  /** Upgrading tower level 3 should now follow the logic in the upgrade method*/
  val levelTwoRange = tower.getRange
  tower.upgrade()
  tower.getRange shouldBe levelTwoRange + (3 * data.rangeConstant)

  }

  "placeTower" should "place a tower at the given position with correct stats, add it to currentTowers and decrease balance" in {
  val game = new Game
  DataLoader.initGame()
  game.currentTowers.isEmpty shouldBe true
  val prePlaceBalance = game.getBalance

  /** We set this a damagetower at pos (0.0) which is an A on the map grid */
  val img = DataLoader.getTileAssets("A")

  game.placeTower(Placeable(0,0, img),"damageTower") //
  game.currentTowers.isEmpty shouldBe false

  val damagetower = game.currentTowers.head
  damagetower.getLocation shouldBe Placeable(0,0,img)

  damagetower.getTowerType shouldBe DamageTower

  game.getBalance < prePlaceBalance shouldBe true
  }


  "buff" should "buff a towers stats and attack if a buffTower is in proximity to another tower" in {
  val game = new Game
  DataLoader.initGame()

  val Tileimg = DataLoader.getTileAssets("A")
  game.placeTower(Placeable(0,0, Tileimg),"damageTower")
  game.spawnEnemyLeft("slime", 0L)
  val damagetower = game.currentTowers.head
  val enemyOnMap = game.currentEnemies.head

  /** Fires projectile at enemy */
  damagetower.getTowerType.attack(damagetower, enemyOnMap, game.currentProjectiles, damagetower.getCooldown)
  val oldProjectile = game.currentProjectiles.head
  val oldRange = damagetower.getRange

  oldProjectile.currentDamage shouldBe oldProjectile.currentDamage
  oldRange shouldBe damagetower.getData.baseRange

  /** Placing a bufftower next to the damagetower, the bufftower is the last on in the currentTowers buffer */
  game.placeTower(Placeable(1,0, Tileimg),"buffTower")
  val buffTower = game.currentTowers.last

  /**Another projectile*/
  damagetower.getTowerType.attack(damagetower, enemyOnMap, game.currentProjectiles, damagetower.getCooldown)

  val buffedProjectile = game.currentProjectiles.last
  val buffedRange = damagetower.getRange
  val buffApplied = buffTower.getTowerType.buffToTowers

  /** The buffs should be applied */
  buffedProjectile.currentDamage shouldBe oldProjectile.currentDamage + buffedProjectile.baseDamage * buffApplied
  damagetower.getBuffMult shouldBe buffApplied
  buffedRange shouldBe oldRange + oldRange* buffApplied
  }

  "enemy.move" should "should move in the correct direction and make it to the goal (y <= gameRows) " in {
  DataLoader.initGame()
  val game = new Game
  val oldHealth = game.getHealth

  val rows = DataLoader.getGrid.length

  /** Creating two enemies */
  game.spawnEnemyLeft("slime", 0L)
  game.spawnEnemyTop("slime", 0L)

  val leftEnemy = game.currentEnemies.head
  val leftEnemyPreMove = leftEnemy.getLoc

  val topEnemy = game.currentEnemies.last
  val topEnemyPreMove = topEnemy.getLoc

  /** When left enemy has moved once its x value should be higher but the y should remain unchanged */
  leftEnemy.move(1.0)
  leftEnemy.getLoc._1 > leftEnemyPreMove._1 shouldBe true
  leftEnemy.getLoc._2 == leftEnemyPreMove._2 shouldBe true

  /** When top enemy has moved once its x value should remain the same but the y should increase */
  topEnemy.move(1.0)
  topEnemy.getLoc._1 == topEnemyPreMove._1 shouldBe true
  topEnemy.getLoc._2 == topEnemyPreMove._2 shouldBe false


  while leftEnemy.getCellpos(leftEnemy.getLoc)._2 <= rows do
    leftEnemy.move(1.0)

  while topEnemy.getCellpos(topEnemy.getLoc)._2 <= rows do
    topEnemy.move(1.0)

  /** Should correctly make it to the goal */
  leftEnemy.getCellpos(leftEnemy.getLoc)._2 >= rows shouldBe true
  topEnemy.getCellpos(topEnemy.getLoc)._2 >= rows shouldBe true
  }




}
