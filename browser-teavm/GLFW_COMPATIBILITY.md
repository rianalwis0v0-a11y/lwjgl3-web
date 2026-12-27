# TeaVM LWJGL compatibility inventory — Minecraft 1.20.1

This is a working inventory for the first target, not a claim that every listed
class or method has been verified against a specific 1.20.1 client jar. Before
widening this surface, capture the exact LWJGL artifact versions and bytecode
call sites from Mojang's 1.20.1 version metadata and client libraries.

## First vertical slice: GLFW window and input

Implemented in this branch under the binary package name `org.lwjgl.glfw`:

| API | Browser behavior |
|---|---|
| `glfwInit` | Initializes the single `lwjgl-canvas` browser canvas |
| `glfwCreateWindow` | Returns one opaque window handle; rejects monitor/share contexts. Validates and applies initial dimensions to canvas CSS and the DPR-scaled backing store |
| `glfwDestroyWindow` | Requests browser window close |
| `glfwWindowShouldClose` / `glfwSetWindowShouldClose` | Reads, sets, and clears browser close state |
| `glfwSetWindowTitle` | Updates document title |
| `glfwPollEvents` | Pumps browser host state |
| `glfwGetTime` / `glfwSetTime` | Monotonic `performance.now()` clock in seconds; set resets the elapsed-time origin |
| `glfwSwapBuffers` | Browser-present operation (no native swap chain) |
| `glfwGetKey` / `glfwGetMouseButton` | Reads DOM keyboard/mouse state; mouse buttons 1–5 map to browser button indices 0–4 |
| `glfwGetWindowSize` / `glfwGetCursorPos` | Writes logical CSS window metrics and cursor coordinates to NIO buffers |
| `glfwSetWindowSize` | Sets canvas CSS dimensions and resizes the backing store using `devicePixelRatio` |
| `glfwGetFramebufferSize` | Reports physical canvas backing-store dimensions (drawing-buffer pixels), distinct from CSS window dimensions |
| `glfwGetWindowContentScale` | Reports `window.devicePixelRatio` on both axes; defaults to 1 when unavailable |
| `glfwRequestPointerLock` | Requests DOM Pointer Lock; browser user-gesture rules apply |

The public facade exposes the GLFW key constants for digits, A-Z, common
punctuation, navigation keys, F1-F12, modifier keys, lock/system keys, and
numpad keys. The browser event adapter maps the implemented physical keys to
DOM `KeyboardEvent.code` values. Unknown or unmapped key codes are reported
as released by the current polling API. Public constant tests verify the
upstream GLFW numeric values; browser event delivery still requires browser
runtime testing.

The facade intentionally does not expose callbacks, multiple windows, monitor
enumeration, Vulkan surfaces, native handles, clipboard, cursor-shape APIs,
joysticks, or the rest of GLFW. Calls outside this implemented subset must not
be assumed to work. This facade is an initial compatibility seam, not the
complete generated LWJGL GLFW class.

### Important compatibility boundaries

- `glfwCreateWindow(width, height, ...)` validates positive dimensions and applies them to canvas CSS and the device-pixel-ratio-scaled backing store before returning the window handle. A framebuffer-size callback and automatic resize observation are not implemented.
- `glfwSetWindowShouldClose(window, false)` clears the close flag; `true` sets it. Destroying the only browser window requests close and does not create a replacement window.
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

### GLFW clock slice

`glfwGetTime()` returns elapsed seconds from a browser monotonic clock
(`performance.now()`, with `Date.now()` fallback). `glfwSetTime(seconds)`
resets the clock origin and offset. Negative, NaN, and infinite values are
rejected. The clock is initialized by the first get/set call after
`glfwInit()`; it is not wall-clock time.
