package model

/**
 * Data model for level layout and tile definitions. Used by uPickle to parse JSON map files.
 * @param tiles a map of the tile and corresponding char
 * @param grid  a list of strings where each string represents a row
 */
case class GameMap(tiles: Map[String, Tile], grid: List[String]) derives upickle.default.ReadWriter

/**
 * Defines properties and visuals for a specific tile type
 * @param path the path of the tile image
 * @param placeable if this tile is placable
 * */
case class Tile(path: String, placeable: Boolean) derives upickle.default.ReadWriter


