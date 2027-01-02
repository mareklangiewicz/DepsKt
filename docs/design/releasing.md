# How DepsKt is released

Status: **decided 2027-01-02, first used for 0.4.80 or later.** A `v*.*.*` tag makes GitHub publish the plugins to the
Gradle Plugin Portal, which is the only place these artifacts exist. Up to 0.4.79 releases were published from Marek's
machine. That still works, as a fallback.

## The actual release

```
gh release create vX.Y.Z --target <tested-full-SHA> --notes '' --latest
```

The tag starts [drelease](../../.github/workflows/drelease.yml): `build` without any secrets, then `publishPlugins`.
Every `publishPlugins` task depends on `:checkReleaseTag`, so a tag that differs from the version in
`settings.gradle.kts` publishes nothing. Only the last step sees secrets: `GRADLE_PUBLISH_KEY`,
`GRADLE_PUBLISH_SECRET` and the three `KL_SIGNINGINMEMORYKEY*`. The workflow is generated in KGround
(`kgroundx-workflows`, `MyWorkflows.kt`), so change it there.

Fallback, from a clean checkout of the pushed commit, with the same credentials in the environment:
`gndx gradle run publishPlugins --no-stage`. Without `GITHUB_REF` the tag check passes.

Four plugin ids ship from this one build:

- `pl.mareklangiewicz.deps`
- `pl.mareklangiewicz.deps.settings`
- `pl.mareklangiewicz.templatefun`
- `pl.mareklangiewicz.sourcefun`

**Ask Marek before publishing, every time.** Publishing is irreversible: a version number on the
portal is spent. The three modules upload one after another, so a failure between them can leave a version partly
published. Then prepare the next version.

Around the publish there is a fixed order, because several literals in this repo may only ever name
a version that is ALREADY published:

1. Bump the two synced sources — `Vers.DepsPlug` and `settings.gradle.kts`'s `extLib` version.
   They point at each other in comments; there is no single source of truth yet, but
   `BasicDepsKtTest` fails when they differ.
2. Commit, push, let CI go green. Then try that commit on KGround and its templates, in the KGround repo:
   `gh workflow run dtemplates.yml -f depskt_ref=<full-SHA> -f build=all`. A bad Kotlin version should be caught here.
3. Create the GitHub release on that commit, watch `drelease`, and check the version on the portal.
4. Only then bump the deliberately-lagging `deps.settings` literals: `settings.gradle.kts` and
   `samplefun/settings.gradle.kts`. Those are the only two left: the settings plugin is what
   brings `plugs` into scope, so it cannot name itself through `plugs`. Every other self-applied
   plugin goes through `plugs.TemplateFun` / `plugs.SourceFun`, which carry the version the
   published settings plugin shipped as -- so they follow this bump with nothing to edit.

0.4.63 has an unusually large step 4: `LibPublish` replaces `LibFlags.withCentralPublish` and
`LibAndro.publishVariant`, and `defaultPublishing` changed signature, so this repo's OWN scripts
(`deps/build.gradle.kts` including its `tfDefaultPublishing` arity probe, `templatefun/build.gradle.kts`,
`sourcefun/build.gradle.kts`) must migrate in the same step that bumps their pins — they do not
compile against both models. `samplefun` is already migrated and does not wait, because it
substitutes the local build with `includeBuild("..")`.

Step 4 is also when anything waiting on the new version gets switched on. This repo bootstraps
itself — build scripts here apply the PUBLISHED `deps.settings` and `templatefun` — so a new
`Plugs` entry, or a new parameter on an exported function, is invisible to this repo's own build
scripts until it ships. Both of those happened on 2026-09-16 (0.4.52 and 0.4.53); see
`lib-details-denesting.md` and `templatefun-off-kotlin-dsl.md`.

0.4.73 is required before upgrading this repo to Gradle 9.9. Gradle 9.9's embedded Kotlin
compiler rejects the flattened `Project::defaultPublishing` contextual reference in flagless
build scripts. 0.4.73 adds `defaultPublishing(info, publish)` as an ordinary entry point. Publish
it on Gradle 9.8 first, then bump the settings pins and migrate the calls in `deps/build.gradle.kts`
and `sourcefun/build.gradle.kts` before upgrading both wrappers.

## Why GitHub, and not local

It publishes exactly the pushed commit, leaves a tag for each version, needs no credentials or free memory on
Marek's machine, and works like KGround's release. Creating the GitHub release is the "ask before publishing"
checkpoint. The price is portal credentials in repository secrets, as with KGround's Central credentials.

## Maven Central

Nothing here is published to Maven Central. `LibPublish.toCentral` defaults to `false` and no module sets it, see
`publish-intent-per-module.md`. Until 2027-01-02 `drelease` was generated for Central, but it never ran, because
nothing created `v*.*.*` tags.

Measured, not inferred: `pl.mareklangiewicz.deps:templatefun:0.4.53` and
`pl.mareklangiewicz.deps:DepsKt:0.4.53` both 404 on `repo1.maven.org`, while the same coordinate
returns 200 from `plugins.gradle.org/m2/`.

**Consequence worth stating:** these artifacts are resolvable from the Gradle Plugin Portal's Maven
repository and NOT from Maven Central. A consumer that only declares `mavenCentral()` cannot resolve
`pl.mareklangiewicz.deps:DepsKt` — it needs `gradlePluginPortal()`. That is the current bargain, and
it is fine while these are consumed as gradle plugins.

If Central publishing is ever wanted, the first step is passing `LibPublish(toCentral = true)` to each module that
should ship. The generated workflow comes after that. Note the unit changed with 0.4.63: there is no longer a repo-wide switch to flip, because a
repo-wide switch is precisely what leaked six sample apps into a USpek release.

## Related

- `lib-details-denesting.md` — the sibling layout, publication coordinates, and the artifactId story.
- `publish-intent-per-module.md` — why publish intent left `LibFlags` in 0.4.63, and the consumer
  migration that a release unblocks.
- `templatefun-off-kotlin-dsl.md` — the other bootstrap that a publish unblocked.
