class Cell (x: Int, y: Int, placable: Boolean) {
  
  var occupied = false
  
  def occupy(): Unit = occupied = true
  
  def getCenter: (Double,Double) =
    (((x/2.toDouble)*10).round/10.0
      ,((y/2.toDouble)*10).round/10.0)
    
}
