# WebGL2 backend status

This branch contains a deliberately bounded graphics slice. Java entry points are
implemented in `BrowserGL2`, `BrowserGL2IndexedDraw`, `BrowserGL2Program`,
and `BrowserGL2Texture`; host methods issue actual WebGL2 calls.

## Explicit supported surface

- Canvas context acquisition with `getContext("webgl2")`.
- Clear color, color-buffer clear, and viewport.
- Test primitive using compiled GLSL ES shaders, a float attribute, and
  `drawArrays(TRIANGLES)`.
- Backend-owned float `ARRAY_BUFFER` lifecycle: create from non-empty float
  data, bind, bounded aligned updates through `bufferSubData`, and delete.
- Float vertex attributes with 1–4 components and validated stride/offset.
- Backend-owned VAOs: create, bind, and delete.
- Indexed drawing using `TRIANGLES` and `UNSIGNED_SHORT` only. The caller
  must bind a compatible program and configure vertex input in a VAO.
- GLSL ES vertex/fragment shader compilation, program linking, use, and delete.
- Attribute lookup and backend-local uniform handles.
- Uniform uploads: scalar float, vec4, and one column-major mat4.
- RGBA8 `TEXTURE_2D` creation from tightly packed CPU RGBA bytes, explicit
  LINEAR min/mag filtering, CLAMP_TO_EDGE wrapping, texture-unit binding, and
  deletion. The host validates texture-unit limits and checks WebGL errors.

Backend-created buffer, VAO, program, uniform, and texture handles are
backend-local handles. They are not native OpenGL object names.

## Not implemented

- Arbitrary primitive modes, `UNSIGNED_BYTE`/`UNSIGNED_INT` indexed drawing,
  and general draw-call state translation.
- Integer vertex attributes, instancing, additional uniform types, uniform
  arrays, and uniform blocks.
- Texture image-source overloads, subimages, mipmap generation, sampler
  objects, cube maps, 3D textures, and texture arrays.
- Framebuffer objects, renderbuffers, depth/stencil, blending, raster state,
  queries, synchronization, and extension discovery.
- Full desktop OpenGL state/error semantics or a drop-in `org.lwjgl.opengl`
  binding.

This is not a general OpenGL implementation and does not claim Minecraft
1.20.1 compatibility.

## Validation boundary

JUnit sources include Java-side validation for clear masks, buffer input and
updates, vertex attributes, VAO handles, indexed draw ranges, shader/program
inputs and handles, uniform sizes, and RGBA8 texture dimensions, exact byte
length, overflow, texture handles, and texture-unit arguments.

GitHub Actions runs associated with commit
`e715a555d30a236afe0990b908098438be49048f` completed successfully on
2027-01-02:
- Push run [53122027137](https://github.com/rianalwis0v0-a11y/lwjgl3-web/actions/runs/53122027137) — success.
- Pull-request run [53122032524](https://github.com/rianalwis0v0-a11y/lwjgl3-web/actions/runs/53122032524) — success.

Those workflows run `gradle -p browser-teavm test build`, including JUnit,
TeaVM JavaScript and WebAssembly GC compilation, and browser distribution
assembly. These results verify the Java-side tests and build pipeline, not
browser rendering behavior. No browser pixel/sampling test, context-loss
recovery test, or Minecraft 1.20.1 launch has been performed.
