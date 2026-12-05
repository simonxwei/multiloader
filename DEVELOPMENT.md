# Development Guide

## 1. Create a Mod

### Update identity

Edit `gradle.properties`:

| Property | Purpose |
|---|---|
| `mod_id` | Registry and resource namespace |
| `mod_name` | Display name |
| `mod_package` | Java package |
| `mod_group_id` | Maven group; independent of the project name |
| `mod_author`, `mod_license`, `mod_*` URLs | Published metadata |

Then:

1. Rename `Template*` classes and Java packages.
2. Rename project-defined interface methods and injected members from `template$` to the new Mod ID prefix.
3. Update Fabric entrypoints, NeoForge metadata, Mixin configs, service descriptors, class-tweaker paths, and Access Transformer references.
4. Search for remaining `template` / `Template` identifiers and regenerate affected data.

Keep `mod_version=1.0.0` as the starter mod version unless preparing a mod release. The template repository has its own release version.

For a reusable template, keep `${mod_id}`, `${mod_package}`, `${mod_icon}`, and `${mod_banner}` expansion. For a derived mod, use literal values for Mixin packages, entrypoint class names, and class-tweaker paths where required; keep metadata value expansion.

## 2. Place Code

| Source directory | Put here |
|---|---|
| `common/src/main/java` | Shared code used on both physical sides |
| `common/src/client/java` | Shared client-only code |
| `fabric/src/main/java` | Fabric common-side integration |
| `fabric/src/client/java` | Fabric client integration and datagen entrypoint |
| `neoforge/src/main/java` | NeoForge integration and Dist-aware client initialization |

Rules:

- Common main must not import Fabric, NeoForge, or client-only APIs.
- Put platform lifecycle, registration calls, and loader API usage in the corresponding loader module.
- Use `TemplateServices` for platform implementations called from Common.
- Common sources are compiled into each loader output; `common` is a compile/validation module, not an installed runtime mod. It also compiles against NeoForm to check shared code.
- Fabric compiles shared client sources into its `client` source set. NeoForge compiles them into `main`; guard client initialization by distribution.

## 3. Add Shared Content and Data

1. Put loader-neutral declarations, registry data, codecs, payload definitions, and translation keys in `common`.
2. Connect registration and lifecycle callbacks in Fabric and NeoForge.
3. Keep provider bootstrapping and loader-specific output in each loader module.
4. Regenerate data and review the generated files before committing.

| Task | Command |
|---|---|
| Fabric data generation | `./gradlew :fabric:runDatagen` |
| NeoForge data generation | `./gradlew :neoforge:runData` |

Generated output:

- Fabric: `fabric/src/main/generated/`
- NeoForge: `neoforge/src/generated/resources/`

## 4. Add Dependencies

### Shared plain-Java library

Declare it once in `common/build.gradle`:

```gradle
dependencies {
    commonBundledImplementation('com.example:my-math:1.0.0') {
        version {
            strictly '[1.0.0, 2.0.0)'
            prefer '1.0.0'
        }
    }
}
```

- Use `commonBundledImplementation` by default.
- Use `commonBundledApi` only when public Common APIs expose types from the library.
- `build-logic` forwards the dependency to Fabric Loom `include` and NeoForge `jarJar`.
- Do not repeat this dependency in `fabric/build.gradle` or `neoforge/build.gradle`.
- Fabric `include` is not transitive. Declare every runtime library that must be embedded. Prefer a self-contained Math library.
- Keep shared libraries independent of Minecraft and loader APIs.

### Loader-specific dependency

Declare Fabric mod dependencies in `fabric/build.gradle` and NeoForge mod dependencies in `neoforge/build.gradle`. Do not put loader-specific mods in the shared dependency configurations.

Add a repository for a shared library in `build-logic/src/main/groovy/multiloader-base.gradle`. Add a loader-only repository to that loader's build file.

## 5. Gradle Files

| File | Change it when |
|---|---|
| `settings.gradle` | Changing plugin repositories, included build, or modules |
| Root `build.gradle` | Changing plugin declarations or Wrapper task settings |
| `gradle.properties` | Changing Minecraft, Java, loader, Mixin, mod versions, or metadata |
| `gradle/wrapper/gradle-wrapper.properties` | Changing the Gradle Wrapper version |
| `build-logic/multiloader-base.gradle` | Changing conventions shared by all three modules |
| `build-logic/multiloader-common.gradle` | Changing Common-only dependency configurations |
| `build-logic/multiloader-loader.gradle` | Changing shared source routing or dependency forwarding |
| `common/build.gradle` | Changing NeoForm validation, Common source sets, or shared dependencies |
| `fabric/build.gradle` | Changing Fabric dependencies, runs, datagen, or Fabric variant attributes |
| `neoforge/build.gradle` | Changing NeoForge dependencies, runs, metadata, or NeoForge variant attributes |

Keep the `loaderAttribute` blocks in `common`, `fabric`, and `neoforge`. They select the correct Gradle project variants; they are unrelated to Minecraft mappings.

For Minecraft 26.1+, use `net.fabricmc.fabric-loom` (not `net.fabricmc.fabric-loom-remap`) and keep `fabric.loom.disableObfuscation=true` in the root `gradle.properties`. Do not add a `mappings` dependency for these unobfuscated versions.

## 6. Build and Test

Use the Wrapper from the project root. On Windows, replace `./gradlew` with `.\gradlew.bat`.

| Check | Command |
|---|---|
| Full build | `./gradlew clean build --warning-mode all` |
| Access validation | `./gradlew :fabric:validateAccessWidener` |
| Fabric client / server | `./gradlew :fabric:runClient` / `./gradlew :fabric:runServer` |
| NeoForge client / server | `./gradlew :neoforge:runClient` / `./gradlew :neoforge:runServer` |
| Fabric / NeoForge datagen | `./gradlew :fabric:runDatagen` / `./gradlew :neoforge:runData` |

Run clients and dedicated servers one at a time. Confirm startup and clean shutdown; single-player does not replace a dedicated-server test.

After changing dependencies, inspect both loader JARs under `<module>/build/libs/` and confirm the expected nested libraries are present. After changing providers, inspect generated resources.

### Publish locally

| Command | Destination |
|---|---|
| `./gradlew publishToMavenLocal` | `~/.m2/repository` |
| `./gradlew publish` | Project `repo/`, or `local_maven_url` if set |

## 7. Code Rules

- Use the Mod ID prefix for project-defined interface methods and injected members, e.g. `template$add`; preserve upstream method contracts and `@Shadow` names.
- Name Mixins `<TargetName>Mixin`; use `@Unique` for new members when needed.
- Keep comments concise and in English. Explain non-obvious constraints; do not narrate obvious code.
- Preserve exception types, causes, and log levels. Use `{}` for log values. For validation messages, use `Type#member: reason` where useful; omit trailing periods and `Error:` prefixes.
- Prefer minimal visibility. Use `final` for concrete classes and method/constructor parameters unless extension is intended.
- Do not rewrite valid Gradle DSL solely to satisfy an IDE inspection; verify the actual Gradle error first.

## 8. Git Workflow

```shell
git switch dev
git pull --ff-only origin dev
git switch -c feat/short-description
# Edit and test.
git diff --check
git add -A
git diff --cached
git commit -m "feat(scope): describe change"
git push -u origin feat/short-description
```

Use [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/). For Minecraft branch updates, use a reviewed merge or cherry-pick; test each target branch and do not force-push shared history.
