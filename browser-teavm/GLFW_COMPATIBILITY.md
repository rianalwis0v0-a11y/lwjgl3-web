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
| `glfwDestroyWindow` | Requests browser window close and invalidates the single window handle |
| `glfwWindowShouldClose` / `glfwSetWindowShouldClose` | Reads, sets, and clears browser close state |
| `glfwGetWindowAttrib` | Reports `GLFW_FOCUSED` from document focus, canvas focus, and visibility; reports `GLFW_VISIBLE` from DOM attachment, computed visibility, and layout presence. Other attributes (including `GLFW_ICONIFIED`) throw `UnsupportedOperationException`.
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
| `glfwSetInputMode` / `glfwGetInputMode` (`GLFW_CURSOR` only) | Supports NORMAL (restore browser cursor and release Pointer Lock), HIDDEN (hide cursor over canvas), and DISABLED (hide cursor and request Pointer Lock). Unsupported input-mode selectors throw `UnsupportedOperationException`; unknown cursor values throw `IllegalArgumentException`. |

The public facade exposes the GLFW key constants for digits, A-Z, common
punctuation, navigation keys, F1-F25, the menu key, modifier keys (including
left/right Super), lock/system keys, and numpad keys. F13–F25 and Menu map to
the DOM `F13`–`F25` and `ContextMenu` codes; left/right Super map to
`MetaLeft`/`MetaRight`. The browser event adapter maps the implemented physical keys to
DOM `KeyboardEvent.code` values. Unknown or unmapped key codes are reported
as released by the current polling API. Public constant tests verify the
upstream GLFW numeric values; browser event delivery still requires browser
runtime testing.

The single-window lifecycle is enforced: a second live create is rejected,
destroy invalidates the handle, operations on a destroyed handle fail, and the
canvas can be created again after destruction. The opaque handle value is
reused only after the prior window has been destroyed.

The facade intentionally does not expose callbacks, multiple windows, monitor
enumeration, Vulkan surfaces, native handles, clipboard, cursor-shape APIs,
joysticks, or the rest of GLFW. Cursor input mode is limited to the three
`GLFW_CURSOR_*` values; sticky keys/buttons, raw mouse motion, lock-key mods,
standard cursor objects and other GLFW input modes remain unsupported. Calls outside this implemented subset must not
be assumed to work. This facade is an initial compatibility seam, not the
complete generated LWJGL GLFW class.

### Important compatibility boundaries

- `glfwCreateWindow(width, height, ...)` validates positive dimensions and applies them to canvas CSS and the device-pixel-ratio-scaled backing store before returning the window handle. A framebuffer-size callback and automatic resize observation are not implemented.
- `glfwSetWindowShouldClose(window, false)` clears the close flag; `true` sets it. Destroying the only browser window requests close and invalidates its handle. A subsequent create can reuse the canvas.
- The Java facade has the `org.lwjgl.glfw` package name but is not binary/source complete with upstream LWJGL. Its limited signatures must not be treated as a drop-in replacement for every Minecraft call site.

## Confirmed Minecraft 1.20.1 LWJGL dependency baseline

The Minecraft 1.20.1 launcher metadata declares LWJGL **3.3.1** as its
suggested version. The corresponding 3.3.1 library metadata lists these Java
artifacts (all at version 3.3.1):

| Maven artifact | Compatibility area | Browser status in this project |
|---|---|---|
| `org.lwjgl:lwjgl` | Core system/runtime utilities | Not implemented as an upstream-compatible core module |
| `org.lwjgl:lwjgl-glfw` | Windowing and input | Partial single-canvas facade only |
| `org.lwjgl:lwjgl-opengl` | OpenGL bindings | Not implemented; WebGL2 rendering is not an OpenGL binding |
| `org.lwjgl:lwjgl-openal` | Audio | Not implemented |
| `org.lwjgl:lwjgl-stb` | Image/font utility bindings | Not implemented |
| `org.lwjgl:lwjgl-jemalloc` | Native memory allocator | Not implemented |
| `org.lwjgl:lwjgl-tinyfd` | Native dialogs | Not implemented |

The launcher metadata also lists platform-specific native classifier jars.
Those native binaries are not browser artifacts and are not loaded by TeaVM.
This list is a dependency baseline, **not** a call-site inventory: it does
not prove that every module is directly referenced by the vanilla client or
that every class in a module is reachable. The next required audit is to
extract class and method references from the exact Minecraft 1.20.1 client
jar and the resolved runtime dependency jars.

Sources: Minecraft 1.20.1 launcher metadata (release dated 2023-06-12) and
PrismLauncher's LWJGL 3.3.1 library metadata:
- https://github.com/PrismLauncher/meta-launcher/blob/master/net.minecraft/1.20.1.json
- https://github.com/PrismLauncher/meta-launcher/blob/master/org.lwjgl3/3.3.1.json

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


### Browser-backed window attributes

The public facade supports only two dynamic window attributes:

- `GLFW_FOCUSED`: true only when the document has focus, the document is
  visible, and the canvas contains the active element.
- `GLFW_VISIBLE`: true only when the canvas is connected, has a non-hidden
  computed display/visibility state, and has a client layout rectangle.

Attributes without a reliable DOM equivalent are not guessed. For example,
`GLFW_ICONIFIED` is unsupported because browser tabs do not expose a portable
window-minimized state. Querying an unsupported attribute throws
`UnsupportedOperationException` with the supported attribute names.


### Browser cursor input mode

The facade maps the GLFW cursor mode selector to the canvas DOM style and
Pointer Lock API. `GLFW_CURSOR_NORMAL` restores the normal cursor and exits
Pointer Lock when held by the canvas. `GLFW_CURSOR_HIDDEN` hides the cursor
over the canvas without requesting lock. `GLFW_CURSOR_DISABLED` hides the
cursor and requests Pointer Lock; browser activation policy can reject or
defer that request, so the requested GLFW mode is not proof that the browser
has granted lock. The adapter's actual pointer-lock state remains separately
observable through its browser extension. Only `GLFW_CURSOR` is accepted by
`glfwSetInputMode` and `glfwGetInputMode`.
