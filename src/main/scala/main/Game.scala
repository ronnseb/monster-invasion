package main


import model.types.{EnemyPath, Placable, damageTower, enemyType, projectile}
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
import scala.collection.mutable.Buffer

class Game {

  val rows = 14
  val columns = 24
  val grid = Array.ofDim[Cell](columns,rows)
  var balance = 100
  var round = 1
  val cellSize = 50
  val currentTowers = Buffer[Tower]()
  val currentEnemies = Buffer[Enemy]()
  val currentProjectiles = Buffer[projectile]()



  def placeAttackTower(cell: Cell) =
    val tower = Tower(createUniqueID, damageTower, cell)
    currentTowers += tower

  def fire(tower: Tower, TowerX: Double, TowerY: Double, enemyX: Double, enemyY: Double, a: Long) =
    //if tower.attackCooldown % tower.getTowerType.baseCooldown == 0 then
    if tower.canFire(a) then
      val dx = enemyX - (TowerX)
      val dy = enemyY - (TowerY)
      val distance = Math.sqrt(dx*dx + dy*dy)
      val vx = (dx / distance) * 5.0
      val vy = (dy / distance) * 5.0
      tower.lastShot = a
      currentProjectiles += projectile(TowerX, TowerY, vx, vy)
//    else
//      tower.attackCooldown += 1

  def createUniqueID: Int =
    val id = Random.nextInt(100)
    val allID = currentTowers.map(_.getID) ++ currentEnemies.map(_.getID)
    if allID.contains(id) then createUniqueID
    else id

  def spawnEnemyLeft(enemytype: enemyType) =
    val spawningCell = EnemyPath(-1, Random.between(7,9))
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

