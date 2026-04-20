package main


import model.types.{EnemyPath, Placable, arrow, attackType, buffTower, cloud, damageTower, enemyType, ghost, kingSlime, slime, slownessTower}
import model.{Cell, Enemy, Tower}
import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.image.{Image, WritableImage}
import scalafx.scene.layout.Pane
import scalafx.scene.paint.Color.*
import scalafx.scene.shape.Rectangle

import java.math
import scala.util.Random
import java.io.FileInputStream
import scala.collection.mutable
import scala.collection.mutable.{Buffer, Queue}

class Game {

  val description = s"Welcome to Monster Invasion Tower Defense\n\n"+
    s"Defend against enemies from the top and left. " +
    s"Earn money every round and prepare for bosses every 5th wave. " +
    s"Don't let your health hit 0.\n\n" +
    s"To start enter your round goal and press play."
  val rows = 14
  val columns = 24
  val grid = Array.ofDim[Cell](columns,rows)
  private var balance = 100
  private var health = 100
  private var round = 0
  val cellSize = 50
  val currentTowers = Buffer[Tower]()
  val currentEnemies = Buffer[Enemy]()
  val currentProjectiles = Buffer[attackType]()
  val currentClouds = Buffer[cloud]()
  val roundEnemies = Queue[enemyType]()
  private var enemySpawnRate = 2000_000_000L
  private var lastSpawned = 0L


  def getHealth = this.health
  def getBalance = this.balance
  def getSpawnrate = this.enemySpawnRate
  def getRound = this.round

  def placeTower(cell: Cell, c: Char) =
    val towerType = helper.getType(c)
    val tower = Tower(createUniqueID, towerType, cell)
    this.balance -= towerType.values(1)
    currentTowers += tower
    towerType.buffTowers(currentTowers, 1, cell)
    
  def removeTower(tower: Tower) =
    this.balance += tower.getTowerType.values(1)/2
    val idx = this.currentTowers.map(_.getID).indexOf(tower.getID)
    this.currentTowers.remove(idx)

  def upgradeTower(tower: Tower) =
    if tower.getLevel < 3 && tower.getTowerType.values(tower.getLevel+1) <= this.balance then
      tower.upgrade()
      tower.getTowerType.buffTowers(currentTowers, tower.getLevel, tower.getLocation)
      this.balance -= tower.getTowerType.values(tower.getLevel)

  def createUniqueID: Int =
    val id = Random.nextInt(100)
    val allID = currentTowers.map(_.getID) ++ currentEnemies.map(_.getID)
    if allID.contains(id) then createUniqueID
    else id

  def spawnEnemyLeft(enemytype: enemyType, time: Long) =
    lastSpawned = time
    val spawningCell = EnemyPath(-1, Random.between(7,9))
    currentEnemies += Enemy(createUniqueID, enemytype, spawningCell)

  def spawnEnemytop(enemytype: enemyType, time: Long) =
    lastSpawned = time
    val spawningCell = EnemyPath(Random.between(11,13), -1)
    currentEnemies += Enemy(createUniqueID, enemytype, spawningCell)

  def takeDamage() = this.health -= 5

  def canSpawn(time: Long) =
    (time-lastSpawned) >= enemySpawnRate

  def increaseSpawnrate() = this.enemySpawnRate = this.enemySpawnRate * 0.9.toLong

  def nextRound() =
    this.round += 1
    if round % 5 == 0 then balance += 100 else balance += 25
    //this.increaseSpawnrate()
    val slimes = (2.5 * this.round).toInt
    val kingSlimes = if round % 5 == 0 then round/5 else 0
    val ghosts = if round % 3 == 0 then (round/3)*2 else 0
    for i <- 1 to slimes do
      roundEnemies.enqueue(slime)
    for i <- 1 to kingSlimes do
      roundEnemies.enqueue(kingSlime)
    for i <- 1 to ghosts do
      roundEnemies.enqueue(ghost)



  //Map one values we transfer to tiles
  val placebleTiles   = Array('A','D','T','J','E','C','T','G','F')
  val topToMiddleRoad = Array('A','A','A','A','A','A','A','A','A','A','C','B','B','D','A','A','A','A','A','A','A','A','A','A') // In map one we use this six times
  val middleRoadTop   = Array('E','E','E','E','E','E','E','E','E','E','F','B','B','G','E','E','E','E','E','E','T','A','A','A') // Used once
  val middleRoad      = Array('B','B','B','B','B','B','B','B','B','B','B','B','B','B','B','B','B','B','B','B','D','A','A','A') // Used twice
  val middleRoadBottom= Array('J','J','J','J','J','J','J','J','J','J','J','J','J','J','J','J','J','H','B','B','D','A','A','A') // Used once
  val bottomToBottom  = Array('A','A','A','A','A','A','A','A','A','A','A','A','A','A','A','A','A','C','B','B','D','A','A','A') // Used four times
  val map1 = Array(
    topToMiddleRoad,
    topToMiddleRoad,
    topToMiddleRoad,
    topToMiddleRoad,
    topToMiddleRoad,
    topToMiddleRoad,
    middleRoadTop,
    middleRoad,
    middleRoad,
    middleRoadBottom,
    bottomToBottom,
    bottomToBottom,
    bottomToBottom,
    bottomToBottom).transpose


  def fillGrid(grid: Array[Array[Cell]] ) =
    for x <- grid.indices do
      for y <- grid(x).indices do
          if placebleTiles.contains(map1(x)(y)) then
            grid(x)(y) = Placable(x,y)
          else 
            grid(x)(y) = EnemyPath(x,y)
}
object helper:

  //Constants
  val cellSize = 50.0

  def getType(c: Char) = c match {
    case 'A' => damageTower
    case 'W' => slownessTower
    case 'T' => buffTower
  }

  def timer(time: Long, timer: Long, lastTime: Long) =
    (time-lastTime) >= timer

  def getCell(x: Double, y: Double, grid: Array[Array[Cell]]) =
      val column = (x/cellSize).toInt
      val row = (y/cellSize).toInt
      grid.flatten.filter( c => (c.xPos == column) && (c.yPos == row)).head

  def findTile(id: Char) = id match {
    case 'A' => "./sprites/map1/grassTile.png"
    case 'C' => "./sprites/map1/leftRoad.png"
    case 'B' => "./sprites/map1/roadTile.png"
    case 'D' => "./sprites/map1/rightRoad.png"
    case 'E' => "./sprites/map1/topRoad.png"
    case 'F' => "./sprites/map1/turnToLeftTop.png"
    case 'G' => "./sprites/map1/turnToRightTop.png"
    case 'J' => "./sprites/map1/bottomRoad.png"
    case 'H' => "./sprites/map1/turnBottom.png"
    case 'T' => "./sprites/map1/leftDot.png"
          }
  val tileadresses = Array('A','C','B','D','E','F','G','J','H','T').map(findTile(_))
// The tiles are cached to improve performance
  val tileCache: Map[String, Image] = tileadresses.map( t => t -> new Image(FileInputStream(t))).toMap
