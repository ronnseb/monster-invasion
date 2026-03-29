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
  val columns = 16
  val grid = Array.ofDim[Cell](rows,columns)

  def fillGrid(grid: Array[Array[Cell]] ) =
    for (x <- grid.indices)
      for (y <- grid(x).indices)
        if y == 10 then grid(x)(y) = EnemyPath(x,y)
        else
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

}