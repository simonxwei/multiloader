<img src="common/src/main/resources/icon.png" width="128" alt="mod icon">

# multiloader

A Gradle template for developing one Minecraft mod for **Fabric** and **NeoForge**.

- [DEVELOPMENT](DEVELOPMENT.md) — Mod setup, source layout, dependencies, build, and testing.
- [RELEASING](RELEASING.md) — Versioning, verification, and publishing.

---

## Start

1. Install the JDK specified by `java_version` in `gradle.properties`.
2. Open the repository root in IntelliJ IDEA as a Gradle project and use the project Wrapper.
3. Follow the [mod setup guide](DEVELOPMENT.md#1-create-a-mod).
4. Run `./gradlew clean build` (`.\gradlew.bat clean build` on Windows).
5. Test both loaders, including dedicated servers.

## Modules

| Module        | Responsibility                                                      |
|---------------|---------------------------------------------------------------------|
| `common`      | Shared code, data definitions, and loader-neutral Java dependencies |
| `fabric`      | Fabric integration, client setup, and data generation               |
| `neoforge`    | NeoForge integration, client setup, and data generation             |
| `conventions` | Included build providing shared Gradle convention plugins           |

`conventions` is a Gradle included build, not a mod runtime module.

The repository, Gradle root project, and README heading identify the template project as `multiloader`.
The starter Mod ID is `template`, with the display name `Template`; these identities are intentionally separate.

## Upstream

Based on [Jaredlll08's MultiLoader Template](https://github.com/jaredlll08/MultiLoader-Template), maintained independently.
This is not an official Fabric, NeoForge, or upstream template project.

## License

The template's original content is dedicated under [CC0 1.0 Universal](LICENSE).
Derived projects may license their own contributions separately;
preserve the terms and notices that apply to inherited and third-party content.
