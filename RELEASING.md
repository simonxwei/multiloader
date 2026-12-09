# RELEASING

Use this guide to version, verify, and publish the `multiloader` template repository or a Mod created from it.

- [README](README.md) — Project overview, modules, and quick start.
- [DEVELOPMENT](DEVELOPMENT.md) — Mod setup, source layout, dependencies, build, and testing.

---

## 1. Release Targets

Choose the release target before changing versions.

| Target                 | What is published                     | Version source                       |
|------------------------|---------------------------------------|--------------------------------------|
| `multiloader` template | Repository snapshot and release notes | Template Git tag                     |
| Derived Mod            | Fabric and NeoForge Mod JARs          | `mod_version` in `gradle.properties` |

The template release version and the starter Mod's `mod_version` are independent.
Change `mod_version` only when intentionally updating the starter Mod version or releasing a derived Mod.

## 2. Versioning

Use [Semantic Versioning](https://semver.org/spec/v2.0.0.html) for both template and Mod versions.
Never reuse a published tag or version.

### Template repository

Use this tag format:

```text
mc<minecraft_version>-<template_version>
```

Example: `mc26.1-0.1.0`.

`template_version` is the version of the repository release.
It is a Git tag value, not a Gradle property.

### Derived Mod

Set `mod_version` in `gradle.properties`.
The JAR version also includes the Minecraft version:

```text
<mod_id>-fabric-<mod_version>+mc<minecraft_version>.jar
<mod_id>-neoforge-<mod_version>+mc<minecraft_version>.jar
```

Use the derived Mod repository's own tag convention.
Do not use the template release version as the Mod version.

## 3. Prepare

1. Select a tested commit on the target Minecraft branch.
2. For a derived Mod, update `mod_version`, metadata, URLs, and release notes.
3. Confirm the supported Minecraft, Java, Fabric Loader, Fabric API, and NeoForge versions.
4. Review generated resources and the final changes with `git diff`.
5. Review licenses and distribution permissions for dependencies declared in `gradle/dependencies/` and for bundled assets.

## 4. Verify

Run the checks from the repository root:

```shell
./gradlew clean build --warning-mode all
./gradlew :fabric:validateAccessWidener
./gradlew :fabric:runDatagen
./gradlew :neoforge:runData
```

Then:

- [ ] Test Fabric and NeoForge clients.
- [ ] If changes use authenticated Minecraft services, test both loader clients with `microsoft_login=true`.
- [ ] Test Fabric and NeoForge dedicated servers.
- [ ] Inspect generated data and confirm it is up to date.
- [ ] Inspect both JARs under `fabric/build/libs/` and `neoforge/build/libs/`.
- [ ] Check metadata, version, license, and embedded libraries.
- [ ] Keep only the intended release JARs for distribution; do not distribute development, sources, or Javadoc JARs as Mod binaries.
- [ ] Record known limitations and the checks performed.

A successful build does not replace runtime testing.

The included GitHub Actions workflow validates the Gradle Wrapper, validates and builds the project,
verifies Maven publication to Maven Local, and uploads CI artifacts.
It does not create a GitHub Release or publish to Modrinth or CurseForge.

## 5. Publish

Review release notes and assets before publishing.
Treat published tags and release binaries as immutable.

### Template repository

1. Push the verified commit.
2. Create and push a tag. For example:

   ```shell
   git tag -a mc26.1-0.1.0 -m "mc26.1-0.1.0"
   git push origin mc26.1-0.1.0
   ```

   Replace the Minecraft and template versions with the release values.
3. Create a GitHub Release for that tag and add concise release notes.
4. Verify the tag points to the intended commit before publishing.

GitHub provides source archives for the tagged commit.
No Mod JAR attachment is required for a template release unless you intentionally distribute the starter Mod binary.

### Derived Mod

1. Push the verified commit and create a release tag using the derived repository's convention:

   ```shell
   git tag -a <tag> -m "<tag>"
   git push origin <tag>
   ```

2. Create a GitHub Release with the Mod version, Minecraft version, supported loaders, and release notes.
3. Attach the Fabric and NeoForge release JARs.
4. Publish to Modrinth or CurseForge separately unless a release workflow has been configured.
5. Verify the published files and project metadata.

Check the actual filenames under each module's `build/libs/` before uploading.

## 6. Maintain Branches

- Keep Minecraft-version branches aligned with their target game and loader versions.
- Backport with reviewed merges or cherry-picks; test each target branch.
- Do not rewrite released history or force-push shared branches.
- Never move or reuse a published tag.
