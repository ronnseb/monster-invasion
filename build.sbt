ThisBuild / version := "0.1.0-SNAPSHOT"

ThisBuild / scalaVersion := "3.3.0"

lazy val root = (project in file("."))
  .settings(
    name := "OS2TowerDefenseSR2026"
  )

libraryDependencies += "org.scalafx" % "scalafx_3" % "22.0.0-R33"
