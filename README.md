# Goonforge — Fabric build project

This repository is configured for **Minecraft Java 1.21.11**, **Fabric Loader 0.20.1**, and **Java 21**.

## Where to put your source code

- **Common/server Java code:** `src/main/java/`
- **Client-only Java code** (renderers, screens, client events): `src/client/java/`
- **Mod resources:** `src/main/resources/` (including `fabric.mod.json`, mixin configs, textures, models, sounds, and data)

Keep the Java package folders exactly as they are in your source. For example, a file declared as `package example.mod;` belongs in `src/main/java/example/mod/`.

When adding an existing mod's source, copy the contents of its `src/main/java`, `src/client/java` (if present), and `src/main/resources` folders into the matching folders here. Do not upload a ZIP file into the Java folder.

**Important:** Replace the starter `src/main/resources/fabric.mod.json` with the metadata from your actual mod, or update its `entrypoints` to the actual initializer class. If your source needs extra libraries beyond Fabric API, add those dependencies to `build.gradle` before building.

## Build

Every push to `main` starts a GitHub Actions build. You can also start one manually from the **Actions → Build Goonforge Mod → Run workflow** page.

After a successful run, open that run and download the artifact named **Goonforge-Fabric-1.21.11**. The mod JAR is built from `build/libs/`.

For a local build with JDK 21 and Gradle 9.9.4 installed, run:

```bash
gradle clean build
```

Minecraft 1.21.11 uses Mojang's official mappings in this template. Source written against older Yarn names may need mapping/API updates before it compiles.
