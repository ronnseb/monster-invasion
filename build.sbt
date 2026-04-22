ThisBuild / version := "0.1.0-SNAPSHOT"

ThisBuild / scalaVersion := "3.3.5"

lazy val root = (project in file("."))
  .settings(
    name := "OS2TowerDefenseSR2026"
  )

scalacOptions += "-Yno-deep-subtypes"


libraryDependencies += "org.scalafx" %% "scalafx" % "21.0.0-R32"
libraryDependencies += "com.lihaoyi" %% "upickle" % "3.1.0"
libraryDependencies += "org.scalatest" %% "scalatest" % "3.2.19" % Test

val javaFXVersion = "21.0.1"

libraryDependencies ++= {
  val osName = System.getProperty("os.name") match {
    case n if n.startsWith("Linux")   => "linux"
    case n if n.startsWith("Mac")     => "mac"
    case n if n.startsWith("Windows") => "win"
    case _ => throw new Exception("Unknown OS")
  }
  Seq("base", "controls", "fxml", "graphics", "media", "swing", "web").map(m =>
    "org.openjfx" % s"javafx-$m" % javaFXVersion classifier osName
  )
}