# WebGL2 backend status

This branch contains a deliberately bounded graphics slice in `BrowserGL2`,
`BrowserGL2IndexedDraw`, and `BrowserGL2Program`.

## Implemented and mapped to WebGL 2

- Canvas context acquisition: `HTMLCanvasElement.getContext("webgl2")`.
- Clear color, color-buffer clear, and viewport.
- Test primitive: compile/link shaders, configure a float attribute, and issue
  `drawArrays(TRIANGLES)` using a real WebGL2 buffer.
- Array-buffer lifecycle: create an `ARRAY_BUFFER` from non-empty float data
  using `Float32Array` and `STATIC_DRAW`; backend-local handles; bind;
  aligned, in-range float updates through `bufferSubData`; deletion.
- Float vertex input: `enableVertexAttribArray` and `vertexAttribPointer`
  with 1–4 float components, 0–255 byte stride, non-negative aligned offset.
- Vertex-array lifecycle: create, bind, and delete WebGL2 VAOs through
  backend-local handles.
- Indexed smoke test: allocate a real `ELEMENT_ARRAY_BUFFER`, upload
  `Uint16Array([0,1,2])`, configure a temporary VAO/VBO, issue
  `drawElements(TRIANGLES, 3, UNSIGNED_SHORT, 0)`, check `getError()`, and
  delete temporary resources in a `finally` block.
- Reusable unsigned-short element buffers: create backend-owned EBO handles,
  update aligned in-range regions with `bufferSubData`, draw triangle lists
  with `drawElements(TRIANGLES, count, UNSIGNED_SHORT, offset)`, and delete.
  The draw call rebinds the requested EBO in the currently bound VAO.
- Shader/program lifecycle: compile caller-supplied GLSL ES vertex and fragment
  sources with `createShader`, `shaderSource`, and `compileShader`; retain
  compiler diagnostics; attach both compiled stages and `linkProgram`; return
  a backend-local program handle; bind with `useProgram`; and delete the
  linked program. Temporary shader objects are deleted after link attempts.
- Program interface: query active attribute locations with `getAttribLocation`;
  obtain backend-local uniform handles from `getUniformLocation`; upload
  scalar, vec4, and column-major mat4 values through `uniform1f`,
  `uniform4f`, and `uniformMatrix4fv`. Uniform handles are tied to their
  owning program, rejected when that program is not current, and invalidated
  when the program is deleted.

## Not implemented

The reusable indexed path is deliberately narrow: it supports
`UNSIGNED_SHORT` indices and `TRIANGLES` only. The caller must already have a
compatible shader program and VAO/vertex-input configuration bound. Arbitrary
primitive modes, byte/32-bit index types, uniform arrays/blocks and other uniform types, integer attributes
and instancing, textures, framebuffers, raster/depth/stencil/blend state, queries, synchronization, extension
discovery, and full desktop GL error/state compatibility remain open work.

This is not an LWJGL OpenGL binding and does not claim Minecraft compatibility.

## Validation boundary

JUnit sources cover clear-mask, float buffer input/update, float vertex-attribute,
VAO-handle, unsigned-short element-buffer input/update, indexed-draw range,
and shader/program source, name, handle, and mat4-size validation.

### Latest CI finding (2026-12-30)

GitHub Actions run [52729349817](https://github.com/rianalwis0v0-a11y/lwjgl3-web/actions/runs/52729349817)
failed during `:compileJava`: `Main.java` imported
`org.lwjglx.browser.platform.BrowserPlatform`, but that class is absent from
this branch. The preceding standalone Gradle settings and Maven Central
repository configuration were accepted; dependency resolution proceeded far
enough to reach Java compilation.

The demo entry point now performs its small canvas backing-store sizing and
WebGL2 version summary locally, avoiding a dependency on a facade owned by a
different workstream. This change is build glue only; it does not add graphics
API coverage. A fresh CI run for the correction is required before Java
compilation, JUnit execution, or TeaVM JavaScript/WebAssembly GC compilation
can be reported as passing. A browser runtime test must still verify pixels,
EBO/VAO state interactions, and resource cleanup. No Minecraft 1.20.1 launch or
compatibility claim is made.
