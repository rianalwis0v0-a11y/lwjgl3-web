# Minecraft Java Edition compatibility scope

## Target range

The project targets **Minecraft: Java Edition versions that use LWJGL 3**:

- The first 1.13 development snapshots that adopted LWJGL 3 (starting with 17w43a).
- Every subsequent 1.13.x, 1.14.x, 1.15.x, 1.16.x, 1.17.x, 1.18.x, 1.19.x, 1.20.x and 1.21.x release that ships with LWJGL 3.
- Later version-numbering lines are included when their official game metadata specifies LWJGL 3.

Minecraft 1.12.2 and older are outside this target because they use LWJGL 2. They would require a separate LWJGL 2 compatibility layer.

## Important compatibility rule

"Uses LWJGL 3" is a target-selection rule, **not** a claim that one browser build can already run every Minecraft version.

Minecraft releases differ in their Java runtime baseline, game classes, rendering implementation, resource formats, and exact LWJGL artifact versions. The browser port therefore needs:

1. A version-independent browser platform layer for the LWJGL services Minecraft actually calls.
2. Version-specific launch/runtime adapters where Minecraft internals or Java requirements differ.
3. A tested compatibility entry for each Minecraft release (or explicitly tested release family).
4. A real client boot test, followed by world-load, input, audio, and gameplay tests.

The implementation must identify the selected Minecraft version and its declared LWJGL artifacts from version metadata. It must not silently substitute arbitrary native LWJGL binaries: browser builds replace native services with browser implementations.

## Current implementation status

This repository currently contains a TeaVM/WebGL 2 bootstrap demo only. It does **not** yet provide GLFW compatibility, the LWJGL OpenGL call surface required by Minecraft, OpenAL compatibility, a Minecraft launcher/runtime adapter, or a working Minecraft client.

A version is not marked supported until its client can launch in the browser and pass the relevant smoke tests. A successful TeaVM demo build alone is not Minecraft compatibility.

## Compatibility matrix

| Target | LWJGL family | Status |
|---|---|---|
| 1.12.2 and older | LWJGL 2 | Out of scope |
| 1.13.x through 1.21.x | LWJGL 3 | Target range; not yet implemented/tested |
| Later releases | Verify official version metadata | Included when they use LWJGL 3; not yet implemented/tested |

## References

- Mojang's 1.13 snapshot announcement identifies LWJGL 3 as a technical change: https://www.minecraft.net/article/minecraft-snapshot-17w43a
- Mojang's 23w35a announcement documents an LWJGL 3.3.2 upgrade: https://www.minecraft.net/article/minecraft-snapshot-23w35a
- LWJGL project overview: https://www.lwjgl.org/

## Mod-loader compatibility targets

Both major Java mod-loader ecosystems are explicit project targets:

- **Fabric Loader + Fabric API** — required target.
- **Minecraft Forge** — required target.
- **NeoForge** — a later additional target, not a substitute for Forge.

These are compatibility goals, not currently working features. Neither loader is integrated or tested in the browser build yet.

### Required runtime work

Mod-loader support requires more than implementing LWJGL calls. The browser runtime must also provide compatible Java class loading, resource access, reflection, service loading, threading behavior, class transformation and instrumentation hooks, and the Java runtime APIs expected by each loader and mod.

Fabric is the first loader integration target because it is the smaller initial compatibility milestone. Forge follows with its additional launch, coremod and bytecode-transformation requirements. Shared infrastructure must be designed so Forge support is not blocked by Fabric-specific assumptions.

### Mod compatibility policy

- Pure Java mods can be supported when their Java/runtime and loader APIs are available.
- Mods that call JNI, native libraries, unsupported filesystem/process APIs, or desktop-only graphics/audio APIs need browser replacements or will be incompatible.
- Mods that patch Minecraft internals may need version-specific compatibility work.
- A loader is not marked supported until a real modded client launches, loads a world, and passes input, rendering, audio, and representative mod tests.

