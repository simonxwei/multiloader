# Release Guide

The template repository and each derived mod use independent version sequences.

## 1. Prepare

1. Select a tested commit on the target Minecraft branch.
2. Update `mod_version`, metadata, and release notes for a derived mod.
3. Use the template tag format `mc<minecraft_version>-<project_version>`, e.g. `mc26.3-0.1.0`.
4. Use the mod's own `mod_version` for its JARs; do not use the template repository version.

Follow [Semantic Versioning](https://semver.org/spec/v2.0.0.html). Never reuse a published tag.

## 2. Verify

- [ ] Run the full build and access validation.
- [ ] Test Fabric and NeoForge clients and dedicated servers.
- [ ] Regenerate and inspect affected data.
- [ ] Inspect both JARs: metadata, license, version, and embedded libraries.
- [ ] Record checks and known limitations.

A successful build does not replace runtime testing.

## 3. Publish

1. Push the verified commit and create a tag at that commit.
2. Draft a GitHub Release with the matching Minecraft version and project/mod version.
3. Attach the Fabric and NeoForge release JARs for derived mods.
4. Verify the tag, commit, compatibility, release notes, and attachments before publishing.
5. Publish to Modrinth or CurseForge separately unless automated.

Release JAR names follow:

```text
<mod_id>-fabric-<mod_version>+mc<minecraft_version>.jar
<mod_id>-neoforge-<mod_version>+mc<minecraft_version>.jar
```

Check the actual files under each module's `build/libs/`. Do not distribute development, sources, or Javadoc JARs as mod binaries.

## 4. Maintain Branches

- Backport with reviewed merges or cherry-picks; test each Minecraft branch.
- Do not rewrite released history or force-push shared branches.
- For immutable GitHub Releases, attach all assets before publishing.
