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

The first graphics slice lives in `org.lwjglx.browser.gl.BrowserGL2`.
It owns one canvas WebGL 2 context and exposes this explicit, limited surface:

| Java method | Browser mapping | Status |
|---|---|---|
| `initialize(canvasId)` | `HTMLCanvasElement.getContext("webgl2")` | Implemented |
| `clearColor(r,g,b,a)` | `WebGL2RenderingContext.clearColor` | Implemented |
| `clear(COLOR_BUFFER_BIT)` | `WebGL2RenderingContext.clear` | Implemented; other clear bits throw |
| `viewport(x,y,w,h)` | `WebGL2RenderingContext.viewport` | Implemented; negative dimensions rejected |
| `createStaticArrayBuffer(float[])` | Create/bind `ARRAY_BUFFER`, upload `Float32Array` with `STATIC_DRAW` | Implemented; returns backend-local handle |
| `bindArrayBuffer(handle)` | Bind a backend-owned buffer to `ARRAY_BUFFER` | Implemented |
| `updateArrayBuffer(handle,offset,float[])` | Bind backend-owned buffer, validate byte range, call `bufferSubData(ARRAY_BUFFER, offset, Float32Array)` | Implemented; float-aligned in-range updates only |
| `configureFloatVertexAttribute(index,components,stride,offset)` | Enable attribute and call `vertexAttribPointer(..., FLOAT, false, ...)` | Implemented; requires a bound array buffer |
| `deleteBuffer(handle)` | `deleteBuffer` and release handle | Implemented for buffers created by this backend |
| `createVertexArray()` | `createVertexArray` and return backend-local handle | Implemented |
| `bindVertexArray(handle)` | Bind a backend-owned VAO | Implemented; unknown handles rejected |
| `deleteVertexArray(handle)` | `deleteVertexArray` and release handle | Implemented for VAOs created by this backend |
| `drawTestTriangle()` | Shader compile/link, buffer upload, vertex attribute setup, `drawArrays(TRIANGLES)` | Fixed smoke-test primitive |

The JUnit contract tests cover clear-mask validation, buffer creation input, and buffer-update offset/input validation. The triangle path is a concrete WebGL2 call sequence, but it is
not a reusable shader, vertex-array-object, texture, or draw-state API. The added buffer binding and float-attribute methods form a small reusable vertex-input slice; they do not expose VAO creation or the full LWJGL vertex-input API.

### Deliberately unsupported

This slice does not implement the `org.lwjgl.opengl.GL11`, `GL13`, `GL20`,
`GL30`, or `GL32` classes and is not source/binary compatible with LWJGL.
There is no general mapping yet for indexed buffers,
vertex array objects, textures, framebuffer objects, uniforms,
blending/depth/stencil state, queries, sync objects, extensions, GL error
semantics, or desktop GL capability reporting. Vulkan, native GL contexts,
and desktop JNI are unsupported. Do not wire Minecraft rendering to this
slice until the required API surface is implemented and validated against the
exact Minecraft 1.20.1 call surface.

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
