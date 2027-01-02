# Browser GLFW port status

## Implemented in this module

`org.lwjglx.browser.glfw.BrowserGLFW` is the first browser-hosted window/input facade:

- One canvas-backed browser window and document title.
- DOM keyboard state for printable keys, modifiers, function keys, navigation keys and numpad keys, using GLFW-compatible key values.
- JVM unit coverage for representative physical-key mappings (letters, digits, punctuation, modifiers, navigation and numpad).
- Mouse buttons, canvas-relative cursor coordinates and accumulated wheel deltas.
- Pointer Lock request/status.
- Gamepad count, axes and pressed-button polling.
- Close flag and a browser event-pump hook.
- Explicit initialization checks instead of silently using an uninitialized host.

## Initial WebGL 2 bridge

`org.lwjglx.browser.opengl.BrowserWebGL2` provides a narrow, real WebGL 2
command surface for context creation, viewport/clear, shader compilation,
program linking, buffer upload, RGBA8 texture creation/upload, framebuffer and
renderbuffer creation/binding/attachment/completeness checks, vertex attributes
array draws, unsigned 16/32-bit indexed draws, plus integer, float and mat4 uniform uploads. Uniform locations
are stored as opaque browser-side handles, like other WebGL resources. Inactive
uniforms return handle zero and uniform updates to that handle are no-ops, matching
OpenGL semantics. Deleting a program also invalidates its uniform-location handles. It uses
browser-managed opaque handles rather than pretending WebGL objects are native
pointers. It is not a drop-in implementation of LWJGL's generated OpenGL
classes, is now exercised by the triangle smoke test through Java calls, and does not cover state queries,
texture formats beyond tightly packed RGBA8, mipmap generation, multisample renderbuffers or general
OpenGL state tracking.

## Deliberate differences from desktop GLFW

This is not yet a drop-in replacement for `org.lwjgl.glfw.GLFW`. Browser security and lifecycle rules differ:

- Browsers expose one page/canvas rather than arbitrary native top-level windows.
- Pointer Lock and fullscreen generally require a user gesture.
- Browser event delivery is asynchronous; `pollEvents()` cannot block like a native event loop.
- The browser controls presentation; `swapBuffers()` is therefore a no-op.
- Clipboard, monitor enumeration, native cursors, raw mouse motion, file drops and several GLFW hints are not implemented here.
- Key callbacks, character/text input, focus/window callbacks, touch controls, precise high-DPI framebuffer callbacks and gamepad hot-plug callbacks remain to be added.

## Next porting work

1. Add complete GLFW key and mouse constants plus callback registration/dispatch.
2. Add resize/focus/visibility/fullscreen and pointer-lock lifecycle callbacks.
3. Implement a stable per-frame input snapshot and gamepad hot-plug handling.
4. Extend the WebGL2 bridge with resource deletion, textures, uniforms, indexed draws, framebuffer/state support, then adapt the LWJGL OpenGL entry points Minecraft uses.
5. Implement browser-safe memory/struct/buffer primitives in the LWJGL core compatibility layer.
6. Add audio and a Minecraft version metadata-driven launch adapter.

No Minecraft version is considered supported until its actual client boots, renders a world, accepts input and passes runtime tests.
