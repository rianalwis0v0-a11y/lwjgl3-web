# WebGL2 backend status

This branch contains a deliberately bounded graphics slice in `BrowserGL2`
and `BrowserGL2IndexedDraw`.

## Implemented and mapped to WebGL 2

- Canvas context acquisition: `HTMLCanvasElement.getContext("webgl2")`.
- Clear color, color-buffer clear, and viewport.
- Test primitive: compile/link shaders, configure a float attribute, and issue
  `drawArrays(TRIANGLES)` using a real WebGL2 buffer.
- Buffer lifecycle: create an `ARRAY_BUFFER` from non-empty float data using
  `Float32Array` and `STATIC_DRAW`; backend-local handles; bind; aligned,
  in-range float updates through `bufferSubData`; deletion.
- Float vertex input: `enableVertexAttribArray` and `vertexAttribPointer`
  with 1–4 float components, 0–255 byte stride, non-negative aligned offset.
- Vertex-array lifecycle: create, bind, and delete WebGL2 VAOs through
  backend-local handles.
- Indexed smoke test: allocate a real `ELEMENT_ARRAY_BUFFER`, upload
  `Uint16Array([0,1,2])`, configure a temporary VAO/VBO, issue
  `drawElements(TRIANGLES, 3, UNSIGNED_SHORT, 0)`, check `getError()`, and
  delete temporary resources in a `finally` block.

## Not implemented

The indexed draw is a fixed smoke test, not a general index-buffer API.
Arbitrary EBO allocation/binding/update, arbitrary draw parameters and
program selection are not exposed. General shader/program management,
integer attributes and instancing, textures, framebuffers, uniforms,
raster/depth/stencil/blend state, queries, synchronization, extension
discovery, and full desktop GL error/state compatibility remain open work.

This is not an LWJGL OpenGL binding and does not claim Minecraft compatibility.

## Validation boundary

JUnit tests cover clear-mask, buffer input/update, float vertex-attribute,
VAO-handle, and indexed-draw range validation. CI must validate Java
compilation, JUnit execution, and TeaVM JavaScript/WebAssembly GC compilation.
A browser runtime test must still verify pixels and resource cleanup. No
Minecraft 1.20.1 launch or compatibility claim is made.
