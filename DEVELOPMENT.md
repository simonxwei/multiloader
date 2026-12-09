# DEVELOPMENT

Use this guide to configure the starter Mod, organize code, manage dependencies, and build and test both loaders.

- [README](README.md) — Project overview, modules, and quick start.
- [RELEASING](RELEASING.md) — Versioning, verification, and publishing.

---

## 1. Create a Mod

### Repository and Mod identity

The GitHub repository, Gradle root project, and README heading are named `multiloader`.
The starter Mod has a separate identity: `template` (`mod_id`) and `Template` (`mod_name`).

When adopting the template, rename the repository, `rootProject.name` in `settings.gradle`,
and the README heading together. Keep these project names separate from `mod_id` and `mod_name`.

| Property       | Purpose                         | Starter value                  |
|----------------|---------------------------------|--------------------------------|
| `mod_id`       | Registry and resource namespace | `template`                     |
| `mod_name`     | Display name                    | `Template`                     |
| `mod_package`  | Java package                    | `io.github.simonxwei.template` |
| `mod_group_id` | Maven group                     | `io.github.simonxwei.template` |
| `mod_version`  | Starter Mod version             | `1.0.0`                        |

Edit these values and the remaining `mod_*` metadata in `gradle.properties`.
Update repository URLs for the derived Mod.

Then:

1. Rename `Template*` classes and Java packages.
2. Rename project-defined interface methods and injected members from `template$` to the new Mod ID prefix.
3. Update Fabric entrypoints, NeoForge metadata, Mixin configs, service descriptors, class-tweaker paths, and Access Transformer references.
4. Search for remaining `template` / `Template` identifiers and regenerate affected data.

The archive base name uses `mod_id` and the Gradle subproject name.
The version uses `mod_version` and `minecraft_version`.

Keep the `${...}` placeholders in metadata and Mixin resource templates.
Gradle expands them during resource processing; update the corresponding properties instead of replacing placeholders with literal values.

Rename resource files that contain `template` (including Mixin configs and the class-tweaker file), then keep their metadata and build-file references in sync.

### Rename checklist

- [ ] Rename the repository, `rootProject.name`, and README heading together if the project name changes.
- [ ] Update `mod_id`, `mod_name`, `mod_package`, and `mod_group_id`.
- [ ] Rename Java packages, classes, resources, and service descriptors.
- [ ] Update metadata, URLs, icons, and license information.
- [ ] Search for `template` and `Template` across the repository.
- [ ] Run data generation and review generated files.

## 2. Place Code

| Source directory         | Put here                                                  |
|--------------------------|-----------------------------------------------------------|
| `common/src/main/java`   | Shared code used on both physical sides                   |
| `common/src/client/java` | Shared client-only code                                   |
| `fabric/src/main/java`   | Fabric common-side integration                            |
| `fabric/src/client/java` | Fabric client integration and datagen entrypoint          |
| `neoforge/src/main/java` | NeoForge integration and Dist-aware client initialization |

Rules:

- Common main must not import Fabric, NeoForge, or client-only APIs.
- Put platform lifecycle, registration calls, and loader API usage in the corresponding loader module.
- Use `TemplateServices` for platform implementations called from Common.
- Common sources are compiled into each loader output. The `common` project is a compile and validation module, not an installed runtime Mod; it also compiles shared code against NeoForm.
- Fabric compiles shared client sources into its `client` source set. NeoForge compiles them into `main`; guard client initialization by distribution.

### Platform Services

- Common calls `TemplateServices.PLATFORM` through `TemplatePlatformHelper`.
- Fabric and NeoForge provide the implementations and register them through `META-INF/services/<interface-name>`.
- Add every new interface method to both loader implementations.
- Keep loader API imports inside loader modules. Platform Services do not replace client/server source isolation.

### Mixin Configuration

| Scope                | Configuration                                                          | Location                                                      |
|----------------------|------------------------------------------------------------------------|---------------------------------------------------------------|
| Common main          | `${mod_id}.mixins.json`                                                | `common/src/main/resources/`                                  |
| Common client        | `${mod_id}.client.mixins.json`                                         | `common/src/client/resources/`                                |
| Fabric main / client | `${mod_id}.fabric.mixins.json` / `${mod_id}.fabric.client.mixins.json` | `fabric/src/main/resources/` / `fabric/src/client/resources/` |
| NeoForge             | `${mod_id}.neoforge.mixins.json`                                       | `neoforge/src/main/resources/`                                |

Keep Common injections in Common configurations and loader-specific injections in their loader configurations.
The NeoForge configuration separates main and client injections with its `mixins` and `client` arrays.
Keep all configuration references synchronized with the loader metadata.

## 3. Add Shared Content and Data

1. Put loader-neutral declarations, registry data, codecs, payload definitions, and translation keys in `common`.
2. Connect registration and lifecycle callbacks in Fabric and NeoForge.
3. Keep provider bootstrapping and loader-specific output in each loader module.
4. Regenerate data and review the generated files before committing.

| Task                     | Command                        |
|--------------------------|--------------------------------|
| Fabric data generation   | `./gradlew :fabric:runDatagen` |
| NeoForge data generation | `./gradlew :neoforge:runData`  |

Generated output:

- Fabric: `fabric/src/main/generated/`
- NeoForge: `neoforge/src/generated/resources/`

## 4. Manage Dependencies

Declare Mod dependencies in `gradle/dependencies/`.

| File                                  | Applied by                   | Use for                                 |
|---------------------------------------|------------------------------|-----------------------------------------|
| `gradle-dependencies-common.gradle`   | Common, Fabric, and NeoForge | Dependencies used by shared Common code |
| `gradle-dependencies-fabric.gradle`   | Fabric                       | Fabric-only dependencies                |
| `gradle-dependencies-neoforge.gradle` | NeoForge                     | NeoForge-only dependencies              |

Each module applies its own dependency files in its own `build.gradle`.
The shared file is evaluated independently in all three projects; it does not read or modify another project's configurations.

### Shared dependency

Add a shared Java library to `gradle/dependencies/gradle-dependencies-common.gradle`:

```gradle
dependencies {
    commonBundledImplementation 'group:artifact:version'
}
```

- Use `commonBundledImplementation` by default.
- Use `commonBundledApi` only when public Common APIs expose types from the library.
- The conventions map these declarations to each project's local API or implementation configuration.
- Fabric receives shared dependencies through `include`; NeoForge receives them through `jarJar`.
- These configurations include direct dependencies only. Declare every required runtime library explicitly.
- Keep shared libraries independent of Minecraft and loader APIs.

### Loader-specific dependency

- Add Fabric-only dependencies to `gradle/dependencies/gradle-dependencies-fabric.gradle`.
- Add NeoForge-only dependencies to `gradle/dependencies/gradle-dependencies-neoforge.gradle`.
- Use the platform's appropriate configuration. A dependency being in a platform file does not automatically mean it is embedded.
- Use Fabric `include` or NeoForge `jarJar` only when the library must be bundled with the Mod.
- Keep platform-specific dependencies out of the shared dependency file.

The NeoForge dependency file is intentionally empty until a NeoForge-only dependency is needed.

### Local development Mod dependencies

Use these configurations for optional Mods that should be available in local game runs but must not be bundled or exposed as published dependencies.

| Purpose                         | Fabric            | NeoForge       |
|---------------------------------|-------------------|----------------|
| Compile against a Mod API       | `modCompileOnly`  | `compileOnly`  |
| Load the full Mod in local runs | `modLocalRuntime` | `localRuntime` |

- Declare these dependencies in the corresponding loader dependency file, never in the Common file.
- Use the compile-only configuration only when source code references the Mod API.
- `modLocalRuntime` is provided by Fabric Loom. NeoForge's `localRuntime` is added to the run classpath by the existing `runtimeClasspath` relationship.
- These configurations do not embed the Mod in your JAR or declare it as an optional dependency in loader metadata. Add the appropriate metadata separately when the Mod is optional for end users, and guard optional API access.
- Use `commonBundledImplementation` or `commonBundledApi` for shared Java libraries that must be bundled; do not use local-runtime configurations for that purpose.

### Build dependencies and repositories

- Keep Gradle plugin declarations in the root `build.gradle` or `settings.gradle`.
- Keep shared build-time dependencies, such as Mixin compile and annotation-processing dependencies, in `conventions/src/main/groovy/conventions-module.gradle`.
- Add repositories for dependencies shared by all projects in `conventions-module.gradle`.
- Add a repository used by only one loader in that loader's `build.gradle`.

### Local Maven artifacts

- The default local repository is `<project-root>/repo/`.
- `local_maven_url` is an environment variable that overrides this directory; it is not a `gradle.properties` entry.
- To consume an artifact from a separate project, configure that project's publication repository to the same directory and run `publish` there. Use the same absolute `local_maven_url` in both projects when applying the override.
- Declare the published coordinate in the appropriate dependency file, then reload Gradle.
- `publishToMavenLocal` writes to `~/.m2/repository`; this template does not add `mavenLocal()` to dependency resolution by default.

## 5. Gradle Files

| File                                                          | Change it when                                                                                             |
|---------------------------------------------------------------|------------------------------------------------------------------------------------------------------------|
| `settings.gradle`                                             | Changing plugin repositories, the included build, subprojects, or the Gradle root project name             |
| Root `build.gradle`                                           | Changing Gradle plugin declarations or Wrapper task settings                                               |
| `gradle.properties`                                           | Changing Gradle settings, Minecraft, Java, loader, Mixin, Mod versions, metadata, or client authentication |
| `gradle/wrapper/gradle-wrapper.properties`                    | Changing the Gradle Wrapper version                                                                        |
| `conventions/build.gradle`                                    | Changing the included build's Gradle plugin setup                                                          |
| `conventions/src/main/groovy/conventions-module.gradle`       | Changing shared Java, repositories, compilation, resources, JARs, or Maven publication                     |
| `conventions/src/main/groovy/conventions-dependencies.gradle` | Changing shared dependency configurations or API / implementation mapping                                  |
| `conventions/src/main/groovy/conventions-common.gradle`       | Changing Common source sets or outgoing source and client-class variants                                   |
| `conventions/src/main/groovy/conventions-loader.gradle`       | Changing Common source/resource integration or shared dependency packaging                                 |
| `conventions/src/main/groovy/conventions-variants.gradle`     | Changing loader and source-set variant attributes                                                          |
| `gradle/dependencies/gradle-dependencies-common.gradle`       | Adding or changing shared Mod dependencies                                                                 |
| `gradle/dependencies/gradle-dependencies-fabric.gradle`       | Adding or changing Fabric-only dependencies                                                                |
| `gradle/dependencies/gradle-dependencies-neoforge.gradle`     | Adding or changing NeoForge-only dependencies                                                              |
| `common/build.gradle`                                         | Changing NeoForm validation or Common-specific setup                                                       |
| `fabric/build.gradle`                                         | Changing Fabric runs, datagen, metadata, or platform setup                                                 |
| `neoforge/build.gradle`                                       | Changing NeoForge runs, datagen, metadata, or platform setup                                               |
| `.github/workflows/build.yml`                                 | Changing CI validation, builds, publication checks, or artifact uploads                                    |

Keep the variant attributes configured by `conventions-variants.gradle` and `conventions-common.gradle`.
The Common outgoing source and client-class variants use distinct `common-output` values; do not remove or duplicate these attributes.

For Minecraft 26.1+, use `net.fabricmc.fabric-loom` (not `net.fabricmc.fabric-loom-remap`) and keep `fabric.loom.disableObfuscation=true` in the root `gradle.properties`.
Do not add a `mappings` dependency for these unobfuscated versions.

## 6. Build and Test

Use the Wrapper from the repository root.
On Windows, replace `./gradlew` with `.\gradlew.bat`.

| Check                     | Command                                                           |
|---------------------------|-------------------------------------------------------------------|
| Full build                | `./gradlew clean build --warning-mode all`                        |
| Class Tweaker validation  | `./gradlew :fabric:validateAccessWidener`                         |
| Fabric client / server    | `./gradlew :fabric:runClient` / `./gradlew :fabric:runServer`     |
| NeoForge client / server  | `./gradlew :neoforge:runClient` / `./gradlew :neoforge:runServer` |
| Fabric / NeoForge datagen | `./gradlew :fabric:runDatagen` / `./gradlew :neoforge:runData`    |
| NeoForge GameTestServer    | `./gradlew :neoforge:runGameTestServer`                           |

Run GameTestServer after registering at least one NeoForge GameTest; it runs the tests and exits.
It is not a normal dedicated-server run.
Run clients and dedicated servers one at a time.
Confirm startup and clean shutdown; single-player does not replace a dedicated-server test.

After changing dependencies, inspect both loader JARs under `<module>/build/libs/` and confirm the expected nested libraries are present.
After changing data providers, inspect generated resources.

### Microsoft account login

`microsoft_login` in the root `gradle.properties` controls client development runs.

| Value             | Fabric                                           | NeoForge                           |
|-------------------|--------------------------------------------------|------------------------------------|
| `false` (default) | Offline mode (`--offlineDeveloperMode`)          | DevLogin disabled                  |
| `true`            | Loom Microsoft authentication (`microsoftLogin`) | ModDevGradle DevLogin (`devLogin`) |

When enabled, start the client run and follow the device-code prompt in the Gradle console.
Open <https://www.microsoft.com/link> and sign in with the Microsoft account that owns Minecraft: Java Edition.
Each loader uses a separate credential store, so first-time authentication is required once per loader.

This setting affects client runs only, not server or data-generation runs. Credentials are not packaged with the Mod.
Loom's cache is encrypted; DevLogin tokens are stored in plain text under `~/.devlogin/`. Do not share or commit this directory.

### Publish locally

| Command                         | Destination                                  |
|---------------------------------|----------------------------------------------|
| `./gradlew publishToMavenLocal` | `~/.m2/repository`                           |
| `./gradlew publish`             | Project `repo/`, or `local_maven_url` if set |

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

Use [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/).

For Minecraft branch updates, use a reviewed merge or cherry-pick.
Test each target branch and do not force-push shared history.
