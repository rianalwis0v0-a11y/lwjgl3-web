# WebGL2 backend status

This branch contains the first bounded graphics slice in `BrowserGL2`.

## Implemented and mapped to WebGL 2

- Canvas context acquisition: `HTMLCanvasElement.getContext("webgl2")`.
- Clear color: `clearColor`.
- Color-buffer clear: `clear(COLOR_BUFFER_BIT)`.
- Test primitive: compile/link vertex and fragment shaders, configure one vertex attribute, and issue `drawArrays(TRIANGLES)` using a real WebGL2 buffer.\n- Buffer lifecycle: create an immutable `ARRAY_BUFFER` from non-empty float data using `Float32Array` + `STATIC_DRAW`; receive a backend-local handle; delete the buffer and release its handle.

Unsupported clear bits fail with `UnsupportedOperationException`. Calls made before successful initialization fail with `IllegalStateException`.

## Not implemented

This is not an LWJGL OpenGL binding. General shader/program management, generic vertex-array configuration, buffer sub-data/dynamic usage/indexed buffers, textures, framebuffers, uniforms, raster/depth/stencil/blend state, queries, synchronization, extension discovery, and desktop GL error/state compatibility remain open work.

## Validation boundary

The TeaVM CI build validates JavaScript and WebAssembly GC compilation plus the Java unit tests. A browser runtime test is still required to validate actual rendering in a browser. No Minecraft 1.20.1 launch or compatibility claim is made.
