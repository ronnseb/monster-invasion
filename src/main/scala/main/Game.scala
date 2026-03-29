package main


import model.types.{EnemyPath, Placable, attack, damageTower}
import model.{Cell, Tower}
import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.layout.Pane
import scalafx.scene.paint.Color.*
import scalafx.scene.shape.Rectangle

import scala.util.Random
import java.io.FileInputStream
import scala.collection.mutable.Buffer

class Game {

  val rows = 24
  val columns = 14
  val grid = Array.ofDim[Cell](columns,rows)

  def fillGrid(grid: Array[Array[Cell]] ) =
    for (x <- grid.indices)
      for (y <- grid(x).indices)
          grid(x)(y) = Placable(x,y)


  def placeAttackTower(cell: Cell) =
    val tower = Tower(createUniqueID, damageTower, attack, cell)
    currentTowers += tower


  def createUniqueID: Int =
    val id = Random.nextInt(100)
    val allID = currentTowers.map(_.getID)
    if allID.contains(id) then createUniqueID
    else id


  var balance = 100
  var round = 1
  val currentTowers = Buffer[Tower]()

  //Map one values we transfer to tiles
  val placebleTiles   = Array("A")
  val topToMiddleRoad = Array("A","A","A","A","A","A","A","A","A","A","C","B","B","D","A","A","A","A","A","A","A","A","A","A") // In map one we use this six times
  val middleRoadTop   = Array("E","E","E","E","E","E","E","E","E","E","F","B","B","G","E","E","E","E","E","E","G","A","A","A") // Used once
  val middleRoad      = Array("B","B","B","B","B","B","B","B","B","B","B","B","B","B","B","B","B","B","B","B","H","A","A","A") // Used twice
  val middleRoadBottom= Array("J","J","J","J","J","J","J","J","J","J","J","J","J","J","J","J","J","H","B","B","D","A","A","A") // Used once
  val bottomToBottom  = Array("A","A","A","A","A","A","A","A","A","A","A","A","A","A","A","A","A","C","B","B","D","A","A","A") // Used four times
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
    bottomToBottom)

  val map1Updated = grid.zip(map1).map( (c,s) => c.zip(s))
}

object helper:
  def findTile(id: String) = id match {
    case "A" => "./sprites/map1/grassTile.png"
    case "C" => "./sprites/map1/leftRoad.png"
    case "B" => "./sprites/map1/roadTile.png"
    case "D" => "./sprites/map1/rightRoad.png"
    case "E" => "./sprites/map1/topRoad.png"
    case "F" => "./sprites/map1/turnToLeftTop.png"
    case "G" => "./sprites/map1/turnToRightTop.png"
    case "J" => "./sprites/map1/bottomRoad.png"
    case "H" => "./sprites/map1/turntoright.png"
          }

