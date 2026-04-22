import main.Game
import main.Helper
import main.DataLoader
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

class UnitTest extends AnyFlatSpec with Matchers{


  "initMap" should "initilize a 14x24 grid with correct properties" in {
  DataLoader.initMap()
  val grid = DataLoader.getGrid

  grid.length shouldBe 14      // Rows
  grid.head.length shouldBe 24 // Columns

  val enemypath = grid(7)(18)  // Assuming Cell at x=7 and y=18 is a road/enemypath tile
  enemypath.isPlaceable shouldBe false

  val placable = grid(0)(0)    // Assuming Cell at x=0 and y=0 is a grass/placable tile
  placable.isPlaceable shouldBe true
  }

  "initTower" should "init correctly" in {
  DataLoader.initTower()

  val data = DataLoader.getTowerData
  data.isEmpty shouldBe false

  val damageTowerData = data("damageTower")
  damageTowerData.rangeConstant shouldBe 2.5


  }


}
