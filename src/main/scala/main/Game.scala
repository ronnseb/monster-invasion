package main
import upickle.default.read
import scala.io.Source
import model.types.{EnemyPath, EnemyTypeData, Placeable, TowerTypeData, AttackType, BuffTower, Cloud, DamageTower, SlownessTower}
import model.{Cell, Enemy, GameMap, Tower}
import scalafx.scene.image.Image
import scalafx.scene.paint.Color.*
import upickle.default.ReadWriter.join
import scala.util.Random
import java.io.FileInputStream
import scala.collection.mutable
import scala.collection.mutable.{Buffer, Queue}

/**
 * Represents the current game state that holds the information as the game is played.
 * Manages game entities, player economy and wave progression
 * */
class Game {

  val description = s"Welcome to Monster Invasion Tower Defense\n\n"+
    s"Defend against enemies from the top and left. " +
    s"Earn money every round and prepare for bosses every 5th wave. " +
    s"Don't let your health hit 0.\n\n" +
    s"To start enter your round goal and press play."

  // Grid dimensions for the map
  val rows = 14
  val columns = 24

  // Collection of all active objects in the game world
  val currentTowers = Buffer[Tower]()
  val currentEnemies = Buffer[Enemy]()
  val currentProjectiles = Buffer[AttackType]()
  val currentClouds = Buffer[Cloud]()

  // Wave management, queue of enemeies to be spawned this round
  val roundEnemies = Queue[String]()
  private var enemySpawnRate = 2000_000_000L
  private var lastSpawned = 0L
  private var balance = 100
  private var health = 100
  private var round = 0

  def getHealth = this.health
  def getBalance = this.balance
  def getSpawnrate = Math.max(1000_000_000L, this.enemySpawnRate)
  def getRound = this.round


  /** Places a tower at given cell, reduces game balance and triggers buffs*/
  def placeTower(cell: Cell, towertype: String) =
    val towerType = Helper.getType(towertype)
    val data = DataLoader.getTowerData(towertype)
    val tower = Tower(createUniqueID, towerType, data, cell)

    this.balance -= data.values("1") // Deduct level one cost
    currentTowers += tower
    towerType.buffTowers(currentTowers, 1, cell)

   /** Removes the selected tower, refunds half of the tower value, unoccupies the cell it was in */
  def removeTower(tower: Tower) =
    this.balance += tower.getData.values(tower.getLevel.toString)/2
    tower.getLocation.unOccupy()
    val idx = this.currentTowers.map(_.getID).indexOf(tower.getID)
    this.currentTowers.remove(idx)

  /** Upgrades the selected tower if the player has enough balance and refreshes buffs */
  def upgradeTower(tower: Tower) =
    if tower.getLevel < 3 && tower.getData.values((tower.getLevel+1).toString) <= this.balance then
      tower.upgrade()
      tower.getTowerType.buffTowers(currentTowers, tower.getLevel, tower.getLocation)
      this.balance -= tower.getData.values(tower.getLevel.toString)

  /** Creates a unique ID for a enemy or tower */
  def createUniqueID: Int =
    val id = Random.nextInt(100)
    val allID = currentTowers.map(_.getID) ++ currentEnemies.map(_.getID)
    if allID.contains(id) then createUniqueID
    else id

  /** Spawns an enemy at the left of the map x=-1 */
  def spawnEnemyLeft(enemytype: String, time: Long) =
    lastSpawned = time
    val data = DataLoader.getEnemyData(enemytype)
    val img = DataLoader.getTileAssets.head._2
    val spawningCell = EnemyPath(-1, Random.between(7,9), img)
    currentEnemies += Enemy(createUniqueID, data, spawningCell)

  /** Spawns an enemy at the top of the map y=-1 */
  def spawnEnemyTop(enemytype: String, time: Long) =
    lastSpawned = time
    val data = DataLoader.getEnemyData(enemytype)
    val img = DataLoader.getTileAssets.head._2
    val spawningCell = EnemyPath(Random.between(11,13), -1, img)
    currentEnemies += Enemy(createUniqueID, data, spawningCell)

  /** Deals damage to the game health corresponding to the enemys damage variable */
  def takeDamage(enemy: EnemyTypeData) = this.health -= enemy.damage

  /** Checks if an enemy can spawn*/
  def canSpawn(time: Long) =
    (time-lastSpawned) >= this.getSpawnrate

  /** Increases the enemy spawnrate each round by 5%, resets lastSpawned */
  def increaseSpawnrate() =
    this.enemySpawnRate = this.enemySpawnRate * 0.95.toLong
    lastSpawned = 0L

  /**
   * Advances the game to the next round, increases the game balance and enemy spawnrate,
   * fills the round enemy queue.
   * Every fith round the player recieves 100, otherwise they recieve 25.
   * Every round, 2.5*round amount slimes spawn.
   * Every fith round king slimes spawn, kingslime amount = round/5.
   * Every thrid round (round/3)*2 slimes spawn.
   * */
  def nextRound() =
    this.round += 1
    if round % 5 == 0 then balance += 100 else balance += 25
    this.increaseSpawnrate()
    
    val slimes = (2.5 * this.round).toInt
    val kingSlimes = if round % 5 == 0 then round/5 else 0
    val ghosts = if round % 3 == 0 then (round/3)*2 else 0
    
    for i <- 1 to slimes do
      roundEnemies.enqueue("slime")
    for i <- 1 to kingSlimes do
      roundEnemies.enqueue("kingSlime")
    for i <- 1 to ghosts do
      roundEnemies.enqueue("ghost")
}

/** Helper object with useful methods and constants */
object Helper:

  //Constants
  val cellSize = 50.0

  /** Method used to get the cell on the grid using mouse coordinates x,y. */
  def getCell(x: Double, y: Double, grid: Array[Array[Cell]]) =
      val column = (x/cellSize).toInt
      val row = (y/cellSize).toInt
      grid.flatten.filter( c => (c.xPos == column) && (c.yPos == row)).head

  /** Method used to get the towertype from a string */
  def getType(towertype: String) = towertype match {
    case "damageTower" => DamageTower
    case "slownessTower" => SlownessTower
    case "buffTower" => BuffTower
    case _ => DamageTower
  }
  /** Method used in animation timer to check if something can be triggered */
  def timer(time: Long, timer: Long, lastTime: Long) =
    (time-lastTime) >= timer


/**Object for initializing the grid,towers and enemies and parsing from the json files*/
object DataLoader {
  private var towerDataMap: Map[String, TowerTypeData] = Map()
  private var enemyDataMap: Map[String, EnemyTypeData] = Map()
  
  /** The tiles are cached to improve performance */
  private val tileAssets: mutable.Map[String, Image] = mutable.Map()
  private var grid: Array[Array[Cell]] = Array[Array[Cell]]()

  def getTowerData = this.towerDataMap
  def getEnemyData = this.enemyDataMap
  def getTileAssets = this.tileAssets
  def getGrid = this.grid

  /** Logic that reads towertype.json and fills towerDataMap */
  def initTower() =
    val source = Source.fromFile("src/data/towertype.json")
    val json = try source.mkString finally source.close()
    towerDataMap = read[List[TowerTypeData]](json).map( t => t.typeName -> t).toMap
  
  /** Logic that reads enemytype.json and fills enemyDataMap */
  def initEnemy() =
    val source = Source.fromFile("src/data/enemytype.json")
    val json = try source.mkString finally source.close()
    enemyDataMap = read[List[EnemyTypeData]](json).map( t => t.typeName -> t).toMap

  /** Logic that reads map.json and fills grid variable */
  def initMap() = {
    val source = scala.io.Source.fromFile("src/data/map.json")
    val json = try source.mkString.trim finally source.close()
    val gameMap = read[GameMap](json)
    val initGrid = gameMap.grid.zipWithIndex.map( (row,y) =>
      row.zipWithIndex.map( (char, x) => {
      
      val tile = gameMap.tiles(char.toString)
      if !tileAssets.contains(char.toString) then
        tileAssets += (char.toString -> new Image(FileInputStream(tile.path)))
      val img = tileAssets(char.toString)
      if tile.placeable then
        new Placeable(x, y, img)
      else
        new EnemyPath(x, y, img)
      }
    ).toArray
    ).toArray
    grid = initGrid
  
} /** Method to initialize all the game assets for tower, enemy and map json files */
  def initGame() =
    initTower()
    initEnemy()
    initMap()
}
