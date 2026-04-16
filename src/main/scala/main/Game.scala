package main


import model.types.{EnemyPath, Placable, damageTower, enemyType, ghost, kingSlime, projectile, slime}
import model.{Cell, Enemy, Tower}
import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.image.Image
import scalafx.scene.layout.Pane
import scalafx.scene.paint.Color.*
import scalafx.scene.shape.Rectangle

import java.math
import scala.util.Random
import java.io.FileInputStream
import scala.collection.mutable
import scala.collection.mutable.{Buffer, Queue}

class Game {

  val rows = 14
  val columns = 24
  val grid = Array.ofDim[Cell](columns,rows)
  private var balance = 100
  private var health = 100
  private var round = 0
  val cellSize = 50
  val currentTowers = Buffer[Tower]()
  val currentEnemies = Buffer[Enemy]()
  val currentProjectiles = Buffer[projectile]()
  val roundEnemies = Queue[enemyType]()
  private var enemySpawnRate = 2000_000_000L
  private var lastSpawned = 0L


  def getHealth = this.health
  def getBalance = this.balance
  def getSpawnrate = this.enemySpawnRate
  def getRound = this.round

  def placeAttackTower(cell: Cell) =
    this.balance = balance - 25
    val tower = Tower(createUniqueID, damageTower, cell)
    currentTowers += tower
    
  def removeTower(tower: Tower) =
    this.balance = balance - 10
    val idx = this.currentTowers.map(_.getID).indexOf(tower.getID)
    this.currentTowers.remove(idx)

  def fire(tower: Tower, TowerX: Double, TowerY: Double, enemyX: Double, enemyY: Double, a: Long) =
    if tower.canFire(a) then
      val dx = enemyX - (TowerX)
      val dy = enemyY - (TowerY)
      val distance = Math.sqrt(dx*dx + dy*dy)
      val vx = (dx / distance) * 12.0
      val vy = (dy / distance) * 12.0
      tower.lastShot = a
      currentProjectiles += projectile(TowerX, TowerY, vx, vy)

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

  def towerRadar(tower: Tower, enemies: Buffer[Enemy]) =
    val (botX, topX) =
      (tower.getLocation.getPixelPos._1-cellSize*tower.currentRange,
      tower.getLocation.getPixelPos._1+cellSize*tower.currentRange)
    val (botY, topY) =
      (tower.getLocation.getPixelPos._2-cellSize*tower.currentRange,
      tower.getLocation.getPixelPos._2+cellSize*tower.currentRange)

    val inReach = enemies.filter( e =>
        val (ex,ey) = e.getLoc
        ex >= botX && ex <= topX && ey >= botY && ey <= topY && e.isAlive
    )
    inReach
  end towerRadar

  def takeDamage() = this.health -= 5

  def canSpawn(time: Long) =
    (time-lastSpawned) >= enemySpawnRate

  def increaseSpawnrate() = this.enemySpawnRate = this.enemySpawnRate * 0.9.toLong

  def nextRound() =
    this.round += 1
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
  val placebleTiles   = Array('A','D','T','J','E')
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

  def timer(time: Long, timer: Long, lastTime: Long) =
    (time-lastTime) >= timer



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

  val tileCache: Map[String, Image] = tileadresses.map( t => t -> new Image(FileInputStream(t))).toMap // The tiles are cached to improve performance

