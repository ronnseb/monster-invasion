package model

//Case classes necessary for reading data for the map

case class Tile(path: String, placeable: Boolean) derives upickle.default.ReadWriter

case class GameMap(tiles: Map[String, Tile], grid: List[String]) derives upickle.default.ReadWriter
