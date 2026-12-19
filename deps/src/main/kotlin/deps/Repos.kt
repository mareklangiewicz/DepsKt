package pl.mareklangiewicz.deps

import java.net.URI

object Repos {

  val sonatypeOssSnapshotsOld = URI("https://oss.sonatype.org/content/repositories/snapshots/")
  val sonatypeOssSnapshotsNew = URI("https://s01.oss.sonatype.org/content/repositories/snapshots/")

  /** https://central.sonatype.org/publish/publish-guide/#accessing-repositories */
  val sonatypeOssSnapshots = sonatypeOssSnapshotsNew

  val sonatypeOssNexus = URI("https://s01.oss.sonatype.org/service/local/")

  // maven.pkg.jetbrains.space is gone (host no longer resolves); packages.jetbrains.team replaced it.
  val ktorEap = URI("https://packages.jetbrains.team/maven/p/ktor/eap")

  val composeJbDev = URI("https://packages.jetbrains.team/maven/p/cmp/dev")

  val jitpack = URI("https://jitpack.io")

  val kotlinxSpaceDev = URI("https://packages.jetbrains.team/maven/p/kt/dev")
}
