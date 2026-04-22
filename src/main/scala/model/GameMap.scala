package model

/** Case classes necessary for reading data for the map
 *
 * @constructor create a game map
 * @param tiles a map of the tile and corresponding char
 * @param grid  a list of chars that represents the whole grid
 */

case class GameMap(tiles: Map[String, Tile], grid: List[String]) derives upickle.default.ReadWriter

case class Tile(path: String, placeable: Boolean) derives upickle.default.ReadWriter


