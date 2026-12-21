# TeaVM LWJGL compatibility inventory — Minecraft 1.20.1

This is a working inventory for the first target, not a claim that every listed
class or method has been verified against a specific 1.20.1 client jar. Before
widening this surface, capture the exact LWJGL artifact versions and bytecode
call sites from Mojang's 1.20.1 version metadata and client libraries.

## First vertical slice: GLFW window and input

Implemented in this branch under the binary package name `org.lwjgl.glfw`:

| API | Browser behavior |
|---|---|
| `glfwInit` | Initializes the single `lwjgl-canvas` browser canvas; repeated initialization on the same canvas is idempotent and a different canvas is rejected |
| `glfwCreateWindow` | Returns one opaque window handle; rejects monitor/share contexts and applies requested dimensions to the canvas backing store and CSS size |
| `glfwDestroyWindow` | Requests browser window close |
| `glfwWindowShouldClose` / `glfwSetWindowShouldClose` | Reads, sets, and clears browser close state |
| `glfwSetWindowTitle` | Updates document title |
| `glfwPollEvents` | Pumps browser host state |
| `glfwSwapBuffers` | Browser-present operation (no native swap chain) |
| `glfwGetKey` / `glfwGetMouseButton` | Reads DOM keyboard/mouse state |
| `glfwGetWindowSize` / `glfwGetFramebufferSize` / `glfwGetWindowContentScale` / `glfwGetCursorPos` | Writes CSS-layout dimensions, device-pixel-ratio-scaled backing-store dimensions, content scale, and cursor coordinates to NIO buffers |
| `glfwRequestPointerLock` | Requests DOM Pointer Lock; browser user-gesture rules apply |

The facade intentionally does not expose callbacks, multiple windows, monitor
enumeration, Vulkan surfaces, native handles, clipboard, cursor-shape APIs,
joysticks, or the rest of GLFW. Calls outside this implemented subset must not
be assumed to work. This facade is an initial compatibility seam, not the
complete generated LWJGL GLFW class.

### Important compatibility boundaries

- `glfwCreateWindow(width, height, ...)` and `glfwSetWindowSize` set the canvas backing-store and CSS dimensions. `glfwGetWindowSize` reports CSS-layout dimensions; `glfwGetFramebufferSize` reports backing-store pixels scaled by the current device-pixel ratio, and `glfwGetWindowContentScale` reports that ratio. Automatic responsive-layout observation, framebuffer-size callbacks, and live device-pixel-ratio change tracking are not implemented.
- `glfwSetWindowShouldClose(window, false)` clears the close flag; `true` sets it. Destroying the only browser window requests close, clears held input state, and exits Pointer Lock when active; it does not create a replacement window. Re-creating the browser window clears the close flag and reuses the one canvas handle.
- The Java facade has the `org.lwjgl.glfw` package name but is not binary/source complete with upstream LWJGL. Its limited signatures must not be treated as a drop-in replacement for every Minecraft call site.

## Candidate Minecraft 1.20.1 dependency inventory

The following modules/classes are the next audit targets. Exact methods and
reachability must be derived from the selected client and library jars rather
than inferred from package names alone.

| Area | Candidate classes / modules | Browser replacement |
|---|---|---|
| Window/input | `org.lwjgl.glfw.GLFW`, `GLFWErrorCallback`, `GLFWVidMode` | DOM canvas, keyboard/mouse, Pointer Lock; callback and monitor surface still missing |
| OpenGL bootstrap | `org.lwjgl.opengl.GL`, `GLCapabilities`, `GL11`, `GL13`, `GL15`, `GL20`, `GL30` | WebGL2 translation layer; not implemented by this branch |
| Core memory | `org.lwjgl.system.MemoryUtil`, `MemoryStack`, `Pointer`, `Callback` | TeaVM-managed buffers/objects and explicit handle tables; not implemented |
| Audio | `org.lwjgl.openal.AL`, `ALC10`, `AL10`, `ALC` | Web Audio; not implemented |
| Native utilities | `org.lwjgl.system.Configuration`, `Platform`, `Library` | Browser-specific configuration and no native library loading; not implemented |

## Unsupported behavior policy

No JNI/native library loading is performed. Unsupported operations must fail
with a descriptive exception or remain absent from the supported API surface;
they must never return fabricated handles, capabilities, or successful results.

## Validation gates

1. Extract exact LWJGL versions from Minecraft 1.20.1 version metadata.
2. Scan the client and dependency jars for reachable LWJGL class/method references.
3. Add compatibility tests for every newly supported method.
4. Build both TeaVM JavaScript and WebAssembly GC outputs.
5. Run browser tests for canvas creation, keyboard, mouse, pointer lock, resize,
   rendering, and close behavior.
6. Do not claim Minecraft 1.20.1 support until the actual client boots and passes
   launch, title-screen, world-load, rendering, input, and audio smoke tests.
