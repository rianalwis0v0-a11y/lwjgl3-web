# Minecraft 1.20.1 LWJGL API inventory

## Version pin

Minecraft 1.20.1 is a Java 17 release. Its expected LWJGL line is **3.3.1**; do not silently substitute the newer LWJGL 3.3.3 commonly seen in 1.20.6/1.21 installations. The final source of truth for a specific launch is Mojang's 1.20.1 version JSON and the resolved library artifacts, not a generic LWJGL version table.

This inventory is a work plan, not a completed client-jar call-site report. Exact reachable signatures still need to be extracted from the official 1.20.1 client jar and resolved libraries.

## Runtime API areas

| Priority | LWJGL package/classes to audit | Browser mapping | Current status in this repository |
|---|---|---|---|
| P0 | `org.lwjgl.glfw.GLFW` | One DOM canvas, keyboard/mouse events, pointer lock, title, close state, canvas metrics, monotonic timer | Partial facade in `org.lwjgl.glfw.GLFW`; not upstream-complete |
| P0 | `org.lwjgl.opengl.GL`, `GLCapabilities`, `GL11`, `GL13`, `GL15`, `GL20`, `GL30` | WebGL2 context and explicit GL-to-WebGL2 translation | Separate demo/backend work exists; no drop-in LWJGL OpenGL facade here |
| P0 | `org.lwjgl.system.MemoryUtil`, `MemoryStack`, `Pointer` | Typed arrays, Java NIO buffers, managed object/handle tables | Not implemented; raw native addresses cannot be emulated as ordinary browser pointers |
| P1 | `org.lwjgl.openal.AL`, `ALC10`, `AL10` | Web Audio graph, browser audio context, explicit user-gesture resume | Not implemented |
| P1 | `org.lwjgl.stb.STBImage` | Decode supported image formats using browser image/typed-array APIs | Not implemented |
| P1 | `org.lwjgl.system.Configuration`, `Platform`, `Library` | Browser platform constants and no-op/explicitly rejected native loading | Not implemented |
| P2 | `org.lwjgl.glfw.GLFWErrorCallback`, callback interfaces, monitor/joystick APIs | DOM events and browser diagnostics where semantics match | Not implemented or intentionally unsupported |

The class list is a candidate audit set. It must be refined against bytecode references from the exact client jar; class presence in an LWJGL module does not prove Minecraft calls that class.

## Implemented GLFW subset

The current `org.lwjgl.glfw.GLFW` facade exposes a single-window subset:

- `glfwInit`, `glfwCreateWindow`, `glfwDestroyWindow`
- `glfwWindowShouldClose`, `glfwSetWindowShouldClose`, `glfwGetWindowAttrib` (focused/visible only), `glfwSetWindowTitle`
- `glfwPollEvents`, `glfwSwapBuffers`
- `glfwGetKey`, `glfwGetMouseButton`
- `glfwGetWindowSize`, `glfwSetWindowSize`, `glfwGetFramebufferSize`, `glfwGetWindowContentScale`, `glfwGetCursorPos`
- Project extension `glfwRequestPointerLock`

The browser implementation uses a canvas with id `lwjgl-canvas`. It does not support native monitor handles, shared contexts, multiple windows, Vulkan surfaces, arbitrary GLFW callbacks, clipboard, cursor modes/shapes, or full joystick semantics. Browser pointer lock remains subject to user-gesture policy.

The current facade's `glfwSwapBuffers` maps to browser presentation semantics; it is not a native swap chain. `glfwSetWindowSize` applies CSS dimensions and device-pixel-ratio-aware canvas backing-store dimensions; `glfwGetFramebufferSize` reports physical backing-store pixels. `glfwCreateWindow` now applies its initial positive width/height arguments to canvas CSS and the DPR-scaled backing store. Automatic resize observation/callbacks remain absent.

## Required follow-up audit

1. Download Mojang's official 1.20.1 version JSON and resolve every LWJGL artifact at the exact declared version.
2. Run `jdeps`/ASM or an equivalent bytecode scan over the client and runtime jars to extract exact owner/name/descriptor tuples for reachable LWJGL calls.
3. Group the tuples by GLFW, OpenGL, system/memory, OpenAL, and image APIs; distinguish direct calls from reflection/service-loaded paths.
4. Add each supported signature to a machine-readable compatibility manifest and a contract test.
5. For native-pointer APIs, require an explicit managed-memory design; do not represent arbitrary native pointers with fabricated integers.
6. Build both TeaVM JavaScript and Wasm-GC targets, then run browser-level behavior tests.
7. Only mark Minecraft 1.20.1 supported after an actual browser client launch and title-screen/world-load/render/input/audio smoke tests.

## References

- Minecraft 1.20.1 LWJGL version identification: Sodium's compatibility note records LWJGL 3.3.1 for 1.20.1: https://github.com/CaffeineMC/sodium/issues/2561
- Official Minecraft version metadata endpoint: https://piston-meta.mojang.com/mc/game/version_manifest_v2.json
- LWJGL module distribution and native-loading model: https://github.com/LWJGL/lwjgl3


## Additional implemented window-attribute slice

The public `org.lwjgl.glfw.GLFW.glfwGetWindowAttrib(long, int)` method now
supports `GLFW_FOCUSED` and `GLFW_VISIBLE` using live DOM state. The browser
adapter deliberately rejects attributes without a portable browser equivalent,
including `GLFW_ICONIFIED`, with `UnsupportedOperationException`. Contract
tests cover the public method signature, upstream attribute constants, the
supported-attribute set, and explicit rejection of unsupported attributes.

This remains a hand-selected compatibility slice. It is not a substitute for
the required exact bytecode owner/name/descriptor scan of the Minecraft 1.20.1
client and resolved LWJGL jars.
