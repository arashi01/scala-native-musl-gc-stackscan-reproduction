enablePlugins(ScalaNativePlugin)

scalaVersion := "3.8.3"

import scala.scalanative.build._

nativeConfig := {
  val gc = sys.env.get("SN_GC") match {
    case Some("commix") => GC.commix
    case _              => GC.immix
  }
  val base = nativeConfig.value
    .withGC(gc)
    .withMultithreading(true)
    .withMode(Mode.debug)
    .withLTO(LTO.none)
  if (sys.env.get("SN_STATIC").contains("true"))
    base.withLinkingOptions(base.linkingOptions :+ "-static")
  else
    base
}

crossPaths := false
