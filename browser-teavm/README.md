# LWJGL Browser — TeaVM bootstrap

This is an isolated prototype module. It does **not** claim that desktop LWJGL
bindings or arbitrary Minecraft builds run in a browser yet.

## Goal

Compile Java bytecode with TeaVM to WebAssembly GC (primary) and JavaScript
(fallback), then provide browser implementations for the platform services
that desktop LWJGL normally obtains through JNI and native libraries.

## Build

Requires JDK 17+ and Gradle 8. Run from this directory:

```sh
gradle build
```

The build compiles both TeaVM targets and creates a static site in
`build/browserDist/`. Serve that directory over HTTP (not `file://`), for
example:

```sh
python3 -m http.server 8000 --directory build/browserDist
```

Open `http://localhost:8000`. The page tries WebAssembly GC first and loads
the JavaScript build if the Wasm runtime cannot be loaded.

Generated compiler output is under `build/generated/teavm/`:
- `wasm-gc/lwjgl-browser.wasm` and its runtime loader.
- `js/lwjgl-browser.js`.

## Current proof of concept

- TeaVM WebAssembly GC and JavaScript compilation targets.
- Java entry point compiled by TeaVM.
- A small JSO bridge obtains a WebGL 2 context and draws a triangle.
- Browser platform diagnostics for WebGL, pointer lock, gamepads, fullscreen and device pixel ratio.
- Canvas backing-buffer sizing that accounts for the browser's device pixel ratio.
- No desktop JNI/native library is loaded.

## WebGL 2 graphics slice

The graphics backend lives in `org.lwjglx.browser.gl`. It is a deliberately
bounded Java-to-WebGL2 bridge, not a source- or binary-compatible LWJGL API.

| Java API | WebGL2 operation | Status |
|---|---|---|
| `BrowserGL2.initialize(canvasId)` | `canvas.getContext("webgl2")` | Implemented |
| `clearColor`, `clear(COLOR_BUFFER_BIT)`, `viewport` | Core context state/clear | Implemented; other clear bits rejected |
| `createStaticArrayBuffer`, `bindArrayBuffer`, `updateArrayBuffer`, `deleteBuffer` | `createBuffer`, `bindBuffer(ARRAY_BUFFER)`, `bufferData`, `bufferSubData`, `deleteBuffer` | Implemented for backend-owned float buffers |
| `configureFloatVertexAttribute` | `enableVertexAttribArray`, `vertexAttribPointer(FLOAT)` | Implemented for float attributes |
| `createVertexArray`, `bindVertexArray`, `deleteVertexArray` | WebGL2 VAO lifecycle | Implemented with backend-local handles |
| `drawTestTriangle` | Shader compile/link, vertex input, `drawArrays(TRIANGLES)` | Fixed smoke test |
| `BrowserGL2IndexedDraw.drawTestIndexedTriangle` | Temporary VAO, VBO, EBO, `drawElements(TRIANGLES, UNSIGNED_SHORT)` | Fixed indexed smoke test; temporary resources are deleted |
| `createElementArrayBuffer`, `updateElementArrayBuffer`, `drawTriangles`, `deleteElementArrayBuffer` | EBO lifecycle, `bufferSubData`, `drawElements(TRIANGLES, count, UNSIGNED_SHORT, offset)` | Reusable unsigned-short triangle-list path; caller supplies current program and VAO/vertex input |
| `BrowserGL2Program.createProgram`, `useProgram`, `deleteProgram` | Shader compile/link, `useProgram`, `deleteProgram` | Real GLSL ES program lifecycle; backend-local handles and compiler/link diagnostics |
| `getAttributeLocation`, `getUniformLocation` | `getAttribLocation`, `getUniformLocation` | Attribute index or backend-local uniform handle |
| `uniform1f`, `uniform4f`, `uniformMatrix4fv` | Matching WebGL2 uniform uploads | Scalar, vec4, and column-major mat4 only; owning program must be current |\n| `BrowserGL2Texture.createRgba8`, `bind2D`, `delete` | `createTexture`, `texImage2D(RGBA8)`, `texParameteri`, `activeTexture`, `bindTexture`, `deleteTexture` | CPU RGBA8 bytes; LINEAR filtering; CLAMP_TO_EDGE wrapping; backend-local handles |

The shader API compiles caller-supplied GLSL ES vertex/fragment stages and links real WebGL2 program objects. Uniform handles are backend-local and tied to the program that produced them; uploads are rejected unless that program is current. The supported uploads are float, vec4, and a 16-float column-major mat4. Other uniform types, arrays, and uniform blocks remain unsupported.\n\nThe indexed smoke test allocates a real `ELEMENT_ARRAY_BUFFER`, uploads three
16-bit indices, configures vertex input, and issues `drawElements`. A separate
reusable path now supports backend-owned unsigned-short EBO creation, aligned
in-range updates, triangle-list drawing with caller-provided count/byte offset,
and deletion. The draw operation rebinds the requested EBO to the currently
bound VAO; the caller must supply a compatible program and vertex-input state.
Other index widths and primitive modes remain unsupported.

JUnit contract tests cover clear-mask validation, buffer input/update
validation, float attribute descriptors, VAO handles, indexed-draw range,
shader-source/name/handle validation, and mat4 length validation. Test source presence is not evidence that Gradle or TeaVM builds
passed; consult the exact commit's CI result.

### Deliberately unsupported

This slice does not implement `org.lwjgl.opengl.GL11`, `GL13`, `GL20`,
`GL30`, or `GL32`, and is not source/binary compatible with LWJGL. Other uniform types/arrays/blocks, arbitrary indexed draw modes and byte/32-bit index
types, integer attributes, instancing, texture subimages/mipmaps/sampler objects/cube maps/3D arrays, framebuffer objects,
blending/depth/stencil state, queries, sync objects, extensions, complete GL
error/state semantics, and desktop GL capability reporting remain
unimplemented. Vulkan, native GL contexts, and desktop JNI are unsupported.

Do not wire Minecraft rendering to this slice until the required API surface
is extracted from the exact Minecraft 1.20.1 call paths and validated.

## Planned browser backend layers

1. `lwjgl-browser-core`: browser lifecycle, canvas sizing, event loop and errors.
2. `lwjgl-glfw-browser`: GLFW-compatible window/input subset backed by DOM events,
   Pointer Lock and Gamepad APIs.
3. `lwjgl-opengl-browser`: OpenGL ES-compatible subset mapped to WebGL 2.
4. `lwjgl-openal-browser`: audio subset mapped to Web Audio.
5. TeaVM compatibility audit: replace JNI, Unsafe/native memory, reflection,
   threads and APIs unsupported by the selected TeaVM backend.

## Compatibility contract

The browser backend will expose explicit capability checks. Unsupported desktop
operations must fail with a descriptive exception; they must never silently
pretend to work. Initial scope is a small Java demo, not full LWJGL API parity.
