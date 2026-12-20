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
