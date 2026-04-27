package main


import main.Helper.cellSize
import upickle.default.{Reader, read}

import scala.io.Source
import model.types.{EnemyPath, EnemyTypeData, Placeable, TowerTypeData, arrow, attackType, buffTower, cloud, damageTower, slownessTower}
import model.{Cell, Enemy, GameMap, Tower}
import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.image.{Image, WritableImage}
import scalafx.scene.layout.Pane
import scalafx.scene.paint.Color.*
import scalafx.scene.shape.Rectangle
import upickle.default.ReadWriter.join

import java.math
import scala.util.Random
import java.io.FileInputStream
import scala.collection.mutable
import scala.collection.mutable.{Buffer, Queue}

/** Game class that holds the information as the game is played */

class Game {

  val description = s"Welcome to Monster Invasion Tower Defense\n\n"+
    s"Defend against enemies from the top and left. " +
    s"Earn money every round and prepare for bosses every 5th wave. " +
    s"Don't let your health hit 0.\n\n" +
    s"To start enter your round goal and press play."
  val rows = 14
  val columns = 24
  val currentTowers = Buffer[Tower]()
  val currentEnemies = Buffer[Enemy]()
  val currentProjectiles = Buffer[attackType]()
  val currentClouds = Buffer[cloud]()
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



  def placeTower(cell: Cell, towertype: String) =
    val towerType = Helper.getType(towertype)
    val data = DataLoader.getTowerData(towertype)
    val tower = Tower(createUniqueID, towerType, data, cell)
    this.balance -= data.values("1")
    currentTowers += tower
    towerType.buffTowers(currentTowers, 1, cell)
//    currentTowers.foreach(t =>
//      println(s"${t.getData.typeName} ${t.getRange}"))
    
  def removeTower(tower: Tower) =
    this.balance += tower.getData.values("1")/2
    tower.getLocation.unOccupy()
    val idx = this.currentTowers.map(_.getID).indexOf(tower.getID)
    this.currentTowers.remove(idx)

  def upgradeTower(tower: Tower) =
    if tower.getLevel < 3 && tower.getData.values((tower.getLevel+1).toString) <= this.balance then
      tower.upgrade()
      tower.getTowerType.buffTowers(currentTowers, tower.getLevel, tower.getLocation)
      this.balance -= tower.getData.values(tower.getLevel.toString)

  def createUniqueID: Int =
    val id = Random.nextInt(100)
    val allID = currentTowers.map(_.getID) ++ currentEnemies.map(_.getID)
    if allID.contains(id) then createUniqueID
    else id

  def spawnEnemyLeft(enemytype: String, time: Long) =
    lastSpawned = time
    val data = DataLoader.getEnemyData(enemytype)
    val img = DataLoader.getTileAssets.head._2
    val spawningCell = EnemyPath(-1, Random.between(7,9), img)
    currentEnemies += Enemy(createUniqueID, data, spawningCell)

  def spawnEnemyTop(enemytype: String, time: Long) =
    lastSpawned = time
    val data = DataLoader.getEnemyData(enemytype)
    val img = DataLoader.getTileAssets.head._2
    val spawningCell = EnemyPath(Random.between(11,13), -1, img)
    currentEnemies += Enemy(createUniqueID, data, spawningCell)

  def takeDamage(enemy: EnemyTypeData) = this.health -= enemy.damage

  def canSpawn(time: Long) =
    (time-lastSpawned) >= this.getSpawnrate

  def increaseSpawnrate() =
    this.enemySpawnRate = this.enemySpawnRate * 0.95.toLong
    lastSpawned = 0L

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

  def getCell(x: Double, y: Double, grid: Array[Array[Cell]]) =
      val column = (x/cellSize).toInt
      val row = (y/cellSize).toInt
      grid.flatten.filter( c => (c.xPos == column) && (c.yPos == row)).head

  def getType(towertype: String) = towertype match {
    case "damageTower" => damageTower
    case "slownessTower" => slownessTower
    case "buffTower" => buffTower
  }
  def timer(time: Long, timer: Long, lastTime: Long) =
    (time-lastTime) >= timer


/**Object for initializing the grid,towers and enemies and reading data from the json files*/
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

  def initTower() =
    val source = Source.fromFile("src/data/towertype.json")
    val json = try source.mkString finally source.close()
    towerDataMap = read[List[TowerTypeData]](json).map( t => t.typeName -> t).toMap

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
}
  def initGame() =
    initTower()
    initEnemy()
    initMap()
}
