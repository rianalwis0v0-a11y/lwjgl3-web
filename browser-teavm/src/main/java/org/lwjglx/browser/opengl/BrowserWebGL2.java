package org.lwjglx.browser.opengl;

import org.teavm.jso.JSBody;

/**
 * Small WebGL 2 command surface for the browser backend.
 *
 * <p>Handles are opaque integers owned by this class; they are not native
 * pointers and must never be passed to desktop LWJGL bindings. This first
 * slice covers the buffer, shader and draw operations used by the bootstrap
 * renderer. It is not an implementation of the complete OpenGL API.</p>
 */
public final class BrowserWebGL2 {
    public static final int ARRAY_BUFFER = 0x8892;
    public static final int ELEMENT_ARRAY_BUFFER = 0x8893;
    public static final int STATIC_DRAW = 0x88E4;
    public static final int FLOAT = 0x1406;
    public static final int UNSIGNED_SHORT = 0x1403;
    public static final int UNSIGNED_INT = 0x1405;
    public static final int TRIANGLES = 0x0004;
    public static final int COLOR_BUFFER_BIT = 0x4000;
    public static final int VERTEX_SHADER = 0x8B31;
    public static final int FRAGMENT_SHADER = 0x8B30;
    public static final int TEXTURE_2D = 0x0DE1;
    public static final int TEXTURE0 = 0x84C0;
    public static final int MAX_COMBINED_TEXTURE_IMAGE_UNITS = 0x8B4D;
    public static final int RGBA = 0x1908;
    public static final int UNSIGNED_BYTE = 0x1401;
    public static final int TEXTURE_MIN_FILTER = 0x2801;
    public static final int TEXTURE_MAG_FILTER = 0x2800;
    public static final int NEAREST = 0x2600;
    public static final int LINEAR = 0x2601;
    public static final int FALSE = 0;
    public static final int FRAMEBUFFER = 0x8D40;
    public static final int RENDERBUFFER = 0x8D41;
    public static final int COLOR_ATTACHMENT0 = 0x8CE0;
    public static final int DEPTH_ATTACHMENT = 0x8D00;
    public static final int FRAMEBUFFER_COMPLETE = 0x8CD5;
    public static final int DEPTH_COMPONENT16 = 0x81A5;

    private BrowserWebGL2() {
    }

    /** Creates or retrieves a WebGL 2 context for the supplied canvas. */
    @JSBody(params = { "canvasId" }, script = """
            const canvas = document.getElementById(canvasId);
            if (!(canvas instanceof HTMLCanvasElement)) return false;
            const gl = canvas.getContext('webgl2');
            if (!gl) return false;
            const host = window.__lwjglWebGL2 || (window.__lwjglWebGL2 = {
                gl: null, next: 1, objects: new Map(), uniformOwners: new Map()
            });
            host.gl = gl;
            host.next = 1;
            host.objects.clear();
            host.uniformOwners.clear();
            return true;
            """)
    public static native boolean createContext(String canvasId);

    @JSBody(script = "const h = window.__lwjglWebGL2; return h && h.gl ? h.gl.drawingBufferWidth : 0;")
    public static native int getDrawingBufferWidth();

    @JSBody(script = "const h = window.__lwjglWebGL2; return h && h.gl ? h.gl.drawingBufferHeight : 0;")
    public static native int getDrawingBufferHeight();

    @JSBody(params = { "x", "y", "width", "height" }, script = """
            const h = window.__lwjglWebGL2;
            if (!h || !h.gl) throw new Error('BrowserWebGL2 context is not initialized');
            h.gl.viewport(x, y, width, height);
            """)
    public static native void viewport(int x, int y, int width, int height);

    @JSBody(params = { "red", "green", "blue", "alpha" }, script = """
            const h = window.__lwjglWebGL2;
            if (!h || !h.gl) throw new Error('BrowserWebGL2 context is not initialized');
            h.gl.clearColor(red, green, blue, alpha);
            """)
    public static native void clearColor(float red, float green, float blue, float alpha);

    @JSBody(params = { "mask" }, script = """
            const h = window.__lwjglWebGL2;
            if (!h || !h.gl) throw new Error('BrowserWebGL2 context is not initialized');
            h.gl.clear(mask);
            """)
    public static native void clear(int mask);

    @JSBody(params = { "type" }, script = """
            const h = window.__lwjglWebGL2;
            if (!h || !h.gl) throw new Error('BrowserWebGL2 context is not initialized');
            const object = h.gl.createShader(type);
            if (!object) return 0;
            const id = h.next++;
            h.objects.set(id, object);
            return id;
            """)
    public static native int createShader(int type);

    @JSBody(params = { "shader", "source" }, script = """
            const h = window.__lwjglWebGL2;
            const object = h && h.objects.get(shader);
            if (!object || !h.gl) throw new Error('Invalid WebGL shader handle: ' + shader);
            h.gl.shaderSource(object, source);
            """)
    public static native void shaderSource(int shader, String source);

    @JSBody(params = { "shader" }, script = """
            const h = window.__lwjglWebGL2;
            const object = h && h.objects.get(shader);
            if (!object || !h.gl) throw new Error('Invalid WebGL shader handle: ' + shader);
            h.gl.compileShader(object);
            return !!h.gl.getShaderParameter(object, h.gl.COMPILE_STATUS);
            """)
    public static native boolean compileShader(int shader);

    @JSBody(params = { "shader" }, script = """
            const h = window.__lwjglWebGL2;
            const object = h && h.objects.get(shader);
            if (!object || !h.gl) throw new Error('Invalid WebGL shader handle: ' + shader);
            return h.gl.getShaderInfoLog(object) || '';
            """)
    public static native String getShaderInfoLog(int shader);

    @JSBody(script = """
            const h = window.__lwjglWebGL2;
            if (!h || !h.gl) throw new Error('BrowserWebGL2 context is not initialized');
            const object = h.gl.createProgram();
            if (!object) return 0;
            const id = h.next++;
            h.objects.set(id, object);
            return id;
            """)
    public static native int createProgram();

    @JSBody(params = { "program", "shader" }, script = """
            const h = window.__lwjglWebGL2;
            const p = h && h.objects.get(program), s = h && h.objects.get(shader);
            if (!h || !h.gl || !p || !s) throw new Error('Invalid WebGL program or shader handle');
            h.gl.attachShader(p, s);
            """)
    public static native void attachShader(int program, int shader);

    @JSBody(params = { "program" }, script = """
            const h = window.__lwjglWebGL2, p = h && h.objects.get(program);
            if (!h || !h.gl || !p) throw new Error('Invalid WebGL program handle: ' + program);
            h.gl.linkProgram(p);
            return !!h.gl.getProgramParameter(p, h.gl.LINK_STATUS);
            """)
    public static native boolean linkProgram(int program);

    @JSBody(params = { "program" }, script = """
            const h = window.__lwjglWebGL2, p = h && h.objects.get(program);
            if (!h || !h.gl || !p) throw new Error('Invalid WebGL program handle: ' + program);
            return h.gl.getProgramInfoLog(p) || '';
            """)
    public static native String getProgramInfoLog(int program);

    @JSBody(params = { "program" }, script = """
            const h = window.__lwjglWebGL2, p = h && h.objects.get(program);
            if (!h || !h.gl || !p) throw new Error('Invalid WebGL program handle: ' + program);
            h.gl.useProgram(p);
            """)
    public static native void useProgram(int program);

    @JSBody(script = """
            const h = window.__lwjglWebGL2;
            if (!h || !h.gl) throw new Error('BrowserWebGL2 context is not initialized');
            const object = h.gl.createBuffer();
            if (!object) return 0;
            const id = h.next++;
            h.objects.set(id, object);
            return id;
            """)
    public static native int createBuffer();

    @JSBody(params = { "target", "buffer" }, script = """
            const h = window.__lwjglWebGL2, object = h && h.objects.get(buffer);
            if (!h || !h.gl || !object) throw new Error('Invalid WebGL buffer handle: ' + buffer);
            h.gl.bindBuffer(target, object);
            """)
    public static native void bindBuffer(int target, int buffer);

    @JSBody(params = { "target", "values", "usage" }, script = """
            const h = window.__lwjglWebGL2;
            if (!h || !h.gl) throw new Error('BrowserWebGL2 context is not initialized');
            h.gl.bufferData(target, new Float32Array(values), usage);
            """)
    public static native void bufferData(int target, float[] values, int usage);

    /** Uploads raw vertex/index bytes to the currently bound buffer. */
    @JSBody(params = { "target", "values", "usage" }, script = """
            const h = window.__lwjglWebGL2;
            if (!h || !h.gl) throw new Error('BrowserWebGL2 context is not initialized');
            h.gl.bufferData(target, new Uint8Array(values), usage);
            """)
    public static native void bufferData(int target, byte[] values, int usage);

    @JSBody(params = { "shader" }, script = """
            const h = window.__lwjglWebGL2, object = h && h.objects.get(shader);
            if (!h || !h.gl || !object) throw new Error('Invalid WebGL shader handle: ' + shader);
            h.gl.deleteShader(object);
            h.objects.delete(shader);
            """)
    public static native void deleteShader(int shader);

    @JSBody(params = { "program" }, script = """
            const h = window.__lwjglWebGL2, object = h && h.objects.get(program);
            if (!h || !h.gl || !object) throw new Error('Invalid WebGL program handle: ' + program);
            h.gl.deleteProgram(object);
            h.objects.delete(program);
            for (const [location, owner] of h.uniformOwners) {
                if (owner === program) {
                    h.uniformOwners.delete(location);
                    h.objects.delete(location);
                }
            }
            """)
    public static native void deleteProgram(int program);

    @JSBody(params = { "buffer" }, script = """
            const h = window.__lwjglWebGL2, object = h && h.objects.get(buffer);
            if (!h || !h.gl || !object) throw new Error('Invalid WebGL buffer handle: ' + buffer);
            h.gl.deleteBuffer(object);
            h.objects.delete(buffer);
            """)
    public static native void deleteBuffer(int buffer);

    @JSBody(script = """
            const h = window.__lwjglWebGL2;
            if (!h || !h.gl) throw new Error('BrowserWebGL2 context is not initialized');
            const object = h.gl.createTexture();
            if (!object) return 0;
            const id = h.next++;
            h.objects.set(id, object);
            return id;
            """)
    public static native int createTexture();

    /**
     * Selects the active texture unit. The WebGL context owns the per-unit
     * binding state, so no parallel Java-side state cache is maintained.
     */
    @JSBody(params = { "texture" }, script = """
            const h = window.__lwjglWebGL2;
            if (!h || !h.gl) throw new Error('BrowserWebGL2 context is not initialized');
            h.gl.activeTexture(texture);
            """)
    public static native void activeTexture(int texture);

    /**
     * Binds a texture handle to the active unit, or zero to unbind the target.
     * WebGL owns the per-unit binding state and deletion/unbinding semantics.
     */
    @JSBody(params = { "target", "texture" }, script = """
            const h = window.__lwjglWebGL2;
            if (!h || !h.gl) throw new Error('BrowserWebGL2 context is not initialized');
            if (texture === 0) {
                h.gl.bindTexture(target, null);
                return;
            }
            const object = h.objects.get(texture);
            if (!object) throw new Error('Invalid WebGL texture handle: ' + texture);
            h.gl.bindTexture(target, object);
            """)
    public static native void bindTexture(int target, int texture);

    @JSBody(params = { "target", "parameter", "value" }, script = """
            const h = window.__lwjglWebGL2;
            if (!h || !h.gl) throw new Error('BrowserWebGL2 context is not initialized');
            h.gl.texParameteri(target, parameter, value);
            """)
    public static native void texParameteri(int target, int parameter, int value);

    /**
     * Uploads tightly packed RGBA8 pixels to the currently bound texture.
     * Zero-sized images are allowed; dimensions whose byte count cannot fit
     * in a Java array are rejected before crossing the JavaScript boundary.
     */
    public static void texImage2DRgba8(int target, int width, int height, byte[] pixels) {
        validateRgba8TextureData(width, height, pixels);
        texImage2DRgba8Native(target, width, height, pixels);
    }

    static void validateRgba8TextureData(int width, int height, byte[] pixels) {
        if (width < 0 || height < 0) {
            throw new IllegalArgumentException("RGBA8 texture dimensions must be non-negative");
        }
        if (pixels == null) {
            throw new NullPointerException("pixels");
        }

        long pixelCount = (long) width * height;
        if (pixelCount > Integer.MAX_VALUE / 4) {
            throw new IllegalArgumentException("RGBA8 texture data exceeds Java array capacity");
        }
        int expectedLength = (int) (pixelCount * 4);
        if (pixels.length != expectedLength) {
            throw new IllegalArgumentException(
                    "RGBA8 texture data length must equal width * height * 4");
        }
    }

    @JSBody(params = { "target", "width", "height", "pixels" }, script = """
            const h = window.__lwjglWebGL2;
            if (!h || !h.gl) throw new Error('BrowserWebGL2 context is not initialized');
            h.gl.texImage2D(target, 0, h.gl.RGBA8, width, height, 0,
                    h.gl.RGBA, h.gl.UNSIGNED_BYTE, new Uint8Array(pixels));
            """)
    private static native void texImage2DRgba8Native(
            int target, int width, int height, byte[] pixels);

    @JSBody(params = { "texture" }, script = """
            const h = window.__lwjglWebGL2, object = h && h.objects.get(texture);
            if (!h || !h.gl || !object) throw new Error('Invalid WebGL texture handle: ' + texture);
            h.gl.deleteTexture(object);
            h.objects.delete(texture);
            """)
    public static native void deleteTexture(int texture);


    /**
     * Returns an opaque handle for a linked program's uniform location.
     * A zero result represents an inactive or missing uniform.
     */
    @JSBody(params = { "program", "name" }, script = """
            const h = window.__lwjglWebGL2, p = h && h.objects.get(program);
            if (!h || !h.gl || !p) throw new Error('Invalid WebGL program handle: ' + program);
            const location = h.gl.getUniformLocation(p, name);
            if (location === null) return 0;
            const id = h.next++;
            h.objects.set(id, location);
            h.uniformOwners.set(id, program);
            return id;
            """)

    public static native int getUniformLocation(int program, String name);

    /** Creates a browser-managed framebuffer object. */
    @JSBody(script = """
            const h = window.__lwjglWebGL2;
            if (!h || !h.gl) throw new Error('BrowserWebGL2 context is not initialized');
            const object = h.gl.createFramebuffer();
            if (!object) return 0;
            const id = h.next++;
            h.objects.set(id, object);
            return id;
            """)
    public static native int createFramebuffer();

    /** Binds a framebuffer handle, or zero for the default framebuffer. */
    @JSBody(params = { "target", "framebuffer" }, script = """
            const h = window.__lwjglWebGL2;
            if (!h || !h.gl) throw new Error('BrowserWebGL2 context is not initialized');
            if (framebuffer === 0) {
                h.gl.bindFramebuffer(target, null);
                return;
            }
            const object = h.objects.get(framebuffer);
            if (!object) throw new Error('Invalid WebGL framebuffer handle: ' + framebuffer);
            h.gl.bindFramebuffer(target, object);
            """)
    public static native void bindFramebuffer(int target, int framebuffer);

    /** Attaches a texture image to the currently bound framebuffer. */
    @JSBody(params = { "target", "attachment", "textureTarget", "texture", "level" }, script = """
            const h = window.__lwjglWebGL2, object = h && h.objects.get(texture);
            if (!h || !h.gl || !object) throw new Error('Invalid WebGL texture handle: ' + texture);
            h.gl.framebufferTexture2D(target, attachment, textureTarget, object, level);
            """)
    public static native void framebufferTexture2D(
            int target, int attachment, int textureTarget, int texture, int level);

    /** Returns the WebGL framebuffer completeness status unchanged. */
    @JSBody(params = { "target" }, script = """
            const h = window.__lwjglWebGL2;
            if (!h || !h.gl) throw new Error('BrowserWebGL2 context is not initialized');
            return h.gl.checkFramebufferStatus(target);
            """)
    public static native int checkFramebufferStatus(int target);

    /** Deletes a framebuffer and invalidates its opaque handle. */
    @JSBody(params = { "framebuffer" }, script = """
            const h = window.__lwjglWebGL2, object = h && h.objects.get(framebuffer);
            if (!h || !h.gl || !object) throw new Error('Invalid WebGL framebuffer handle: ' + framebuffer);
            h.gl.deleteFramebuffer(object);
            h.objects.delete(framebuffer);
            """)
    public static native void deleteFramebuffer(int framebuffer);

    /** Creates a browser-managed renderbuffer object. */
    @JSBody(script = """
            const h = window.__lwjglWebGL2;
            if (!h || !h.gl) throw new Error('BrowserWebGL2 context is not initialized');
            const object = h.gl.createRenderbuffer();
            if (!object) return 0;
            const id = h.next++;
            h.objects.set(id, object);
            return id;
            """)
    public static native int createRenderbuffer();

    @JSBody(params = { "target", "renderbuffer" }, script = """
            const h = window.__lwjglWebGL2, object = h && h.objects.get(renderbuffer);
            if (!h || !h.gl || !object) throw new Error('Invalid WebGL renderbuffer handle: ' + renderbuffer);
            h.gl.bindRenderbuffer(target, object);
            """)
    public static native void bindRenderbuffer(int target, int renderbuffer);

    @JSBody(params = { "target", "internalFormat", "width", "height" }, script = """
            const h = window.__lwjglWebGL2;
            if (!h || !h.gl) throw new Error('BrowserWebGL2 context is not initialized');
            h.gl.renderbufferStorage(target, internalFormat, width, height);
            """)
    public static native void renderbufferStorage(int target, int internalFormat, int width, int height);

    @JSBody(params = { "target", "attachment", "renderbufferTarget", "renderbuffer" }, script = """
            const h = window.__lwjglWebGL2, object = h && h.objects.get(renderbuffer);
            if (!h || !h.gl || !object) throw new Error('Invalid WebGL renderbuffer handle: ' + renderbuffer);
            h.gl.framebufferRenderbuffer(target, attachment, renderbufferTarget, object);
            """)
    public static native void framebufferRenderbuffer(
            int target, int attachment, int renderbufferTarget, int renderbuffer);

    @JSBody(params = { "renderbuffer" }, script = """
            const h = window.__lwjglWebGL2, object = h && h.objects.get(renderbuffer);
            if (!h || !h.gl || !object) throw new Error('Invalid WebGL renderbuffer handle: ' + renderbuffer);
            h.gl.deleteRenderbuffer(object);
            h.objects.delete(renderbuffer);
            """)
    public static native void deleteRenderbuffer(int renderbuffer);



    @JSBody(params = { "location", "value" }, script = """
            if (location === 0) return;
            const h = window.__lwjglWebGL2, object = h && h.objects.get(location);
            if (!h || !h.gl || !object || !h.uniformOwners.has(location)) {
                throw new Error('Invalid WebGL uniform handle: ' + location);
            }
            h.gl.uniform1i(object, value);
            """)
    public static native void uniform1i(int location, int value);

    @JSBody(params = { "location", "value" }, script = """
            if (location === 0) return;
            const h = window.__lwjglWebGL2, object = h && h.objects.get(location);
            if (!h || !h.gl || !object || !h.uniformOwners.has(location)) {
                throw new Error('Invalid WebGL uniform handle: ' + location);
            }
            h.gl.uniform1f(object, value);
            """)
    public static native void uniform1f(int location, float value);

    /** Uploads one column-major 4x4 matrix to the currently active program. */
    @JSBody(params = { "location", "values" }, script = """
            if (location === 0) return;
            const h = window.__lwjglWebGL2, object = h && h.objects.get(location);
            if (!h || !h.gl || !object || !h.uniformOwners.has(location)) {
                throw new Error('Invalid WebGL uniform handle: ' + location);
            }
            if (values.length !== 16) {
                throw new Error('A mat4 uniform requires exactly 16 float values');
            }
            h.gl.uniformMatrix4fv(object, false, new Float32Array(values));
            """)
    public static native void uniformMatrix4fv(int location, float[] values);

    @JSBody(params = { "program", "name" }, script = """
            const h = window.__lwjglWebGL2, p = h && h.objects.get(program);
            if (!h || !h.gl || !p) throw new Error('Invalid WebGL program handle: ' + program);
            return h.gl.getAttribLocation(p, name);
            """)
    public static native int getAttribLocation(int program, String name);

    @JSBody(params = { "index" }, script = """
            const h = window.__lwjglWebGL2;
            if (!h || !h.gl) throw new Error('BrowserWebGL2 context is not initialized');
            h.gl.enableVertexAttribArray(index);
            """)
    public static native void enableVertexAttribArray(int index);

    @JSBody(params = { "index", "size", "type", "normalized", "stride", "offset" }, script = """
            const h = window.__lwjglWebGL2;
            if (!h || !h.gl) throw new Error('BrowserWebGL2 context is not initialized');
            h.gl.vertexAttribPointer(index, size, type, normalized, stride, offset);
            """)
    public static native void vertexAttribPointer(
            int index, int size, int type, boolean normalized, int stride, int offset);


    /** Uploads unsigned 16-bit element indices to the currently bound element buffer. */
    @JSBody(params = { "target", "values", "usage" }, script = """
            const h = window.__lwjglWebGL2;
            if (!h || !h.gl) throw new Error('BrowserWebGL2 context is not initialized');
            h.gl.bufferData(target, new Uint16Array(values), usage);
            """)
    public static native void bufferDataUnsignedShort(int target, short[] values, int usage);

    /** Uploads unsigned 32-bit element indices to the currently bound element buffer. */
    @JSBody(params = { "target", "values", "usage" }, script = """
            const h = window.__lwjglWebGL2;
            if (!h || !h.gl) throw new Error('BrowserWebGL2 context is not initialized');
            h.gl.bufferData(target, new Uint32Array(values), usage);
            """)
    public static native void bufferDataUnsignedInt(int target, int[] values, int usage);

    /** Draws primitives using the currently bound element-array buffer. */
    @JSBody(params = { "mode", "count", "type", "offset" }, script = """
            const h = window.__lwjglWebGL2;
            if (!h || !h.gl) throw new Error('BrowserWebGL2 context is not initialized');
            h.gl.drawElements(mode, count, type, offset);
            """)
    public static native void drawElements(int mode, int count, int type, int offset);

    @JSBody(params = { "mode", "first", "count" }, script = """
            const h = window.__lwjglWebGL2;
            if (!h || !h.gl) throw new Error('BrowserWebGL2 context is not initialized');
            h.gl.drawArrays(mode, first, count);
            """)
    public static native void drawArrays(int mode, int first, int count);
}
