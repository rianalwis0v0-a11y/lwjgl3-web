# WebGL2 backend status

This branch contains a deliberately bounded graphics slice in `BrowserGL2`.

## Implemented and mapped to WebGL 2

- Canvas context acquisition: `HTMLCanvasElement.getContext("webgl2")`.
- Clear color: `clearColor`.
- Color-buffer clear: `clear(COLOR_BUFFER_BIT)`.
- Viewport: `viewport(x, y, width, height)`, with non-negative dimension validation.
- Test primitive: compile/link vertex and fragment shaders, configure one vertex attribute, and issue `drawArrays(TRIANGLES)` using a real WebGL2 buffer.
- Buffer lifecycle: create an `ARRAY_BUFFER` from non-empty float data using `Float32Array` and `STATIC_DRAW`; receive a backend-local handle; bind that handle to `ARRAY_BUFFER`; delete the buffer and release its handle.\n- Vertex-array lifecycle: create, bind, and delete WebGL2 vertex array objects through backend-local handles; unknown handles are rejected.\n- Float vertex input: enable an attribute and call `vertexAttribPointer` with 1–4 float components, a 0–255 byte stride, and a non-negative 4-byte-aligned offset. A bound array buffer is required.

Unsupported clear bits fail with `UnsupportedOperationException`. Calls made before successful initialization fail with `IllegalStateException`. Invalid buffer input and invalid handles fail explicitly.

## Not implemented

This is not an LWJGL OpenGL binding. General shader/program management, buffer sub-data/dynamic usage/indexed buffers, integer attributes and instancing, textures, framebuffers, uniforms, raster/depth/stencil/blend state, queries, synchronization, extension discovery, and desktop GL error/state compatibility remain open work.

## Validation boundary

JUnit tests cover clear-mask, buffer-input, and float vertex-attribute descriptor validation. The TeaVM CI build is needed to validate JavaScript and WebAssembly GC compilation. A browser runtime test is still required to validate actual rendering. No Minecraft 1.20.1 launch or compatibility claim is made.
