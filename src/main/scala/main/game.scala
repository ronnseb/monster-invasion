package main


import model.types.{EnemyPath, Placable}
import model.{Cell, Tower}
import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.layout.Pane
import scalafx.scene.paint.Color.*
import scalafx.scene.shape.Rectangle

import java.io.FileInputStream
import scala.collection.mutable.Buffer

class game {

  val rows = 24
  val columns = 18
  val grid = Array.ofDim[Cell](rows,columns)

  def fillGrid(grid: Array[Array[Cell]] ) =
    for (x <- grid.indices)
      for (y <- grid(x).indices)
        if y == 10 then grid(x)(y) = EnemyPath(x,y)
        else
          grid(x)(y) = Placable(x,y)

  var balance = 100
  var round = 1
  val currentTowers = Buffer[Tower]()

}