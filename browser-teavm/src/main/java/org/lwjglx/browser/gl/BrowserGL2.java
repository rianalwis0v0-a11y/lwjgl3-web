package org.lwjglx.browser.gl;

import org.teavm.jso.JSBody;

/**
 * Deliberately small WebGL 2 graphics slice.
 *
 * <p>This is not the org.lwjgl.opengl.GL11/GL20 API and does not load desktop
 * LWJGL. The methods below map directly to WebGL 2 operations.</p>
 */
public final class BrowserGL2 {
    public static final int COLOR_BUFFER_BIT = 0x00004000;

    private static boolean initialized;

    private BrowserGL2() {
    }

    /** Creates and retains a WebGL 2 context for the canvas. */
    public static boolean initialize(String canvasId) {
        if (canvasId == null || canvasId.isEmpty()) {
            throw new IllegalArgumentException("canvas id must not be empty");
        }
        initialized = createContext(canvasId);
        return initialized;
    }

    /** Maps to WebGL2RenderingContext.clearColor. */
    public static void clearColor(float red, float green, float blue, float alpha) {
        requireInitialized();
        hostClearColor(red, green, blue, alpha);
    }

    /** Maps the supported COLOR_BUFFER_BIT flag to WebGL2 clear. */
    public static void clear(int mask) {
        requireInitialized();
        validateClearMask(mask);
        hostClear(mask);
    }

    /**
     * Creates an immutable WebGL2 ARRAY_BUFFER from float data and returns a
     * backend-local positive handle. The handle is not a native GL name.
     */
    public static int createStaticArrayBuffer(float[] values) {
        requireInitialized();
        validateBufferData(values);
        int handle = hostCreateStaticArrayBuffer(values);
        if (handle <= 0) {
            throw new IllegalStateException("WebGL2 could not allocate the array buffer");
        }
        return handle;
    }

    /** Deletes a buffer created by createStaticArrayBuffer. */
    public static void deleteBuffer(int handle) {
        requireInitialized();
        if (handle <= 0) {
            throw new IllegalArgumentException("buffer handle must be positive");
        }
        if (!hostDeleteBuffer(handle)) {
            throw new IllegalArgumentException("unknown or already deleted BrowserGL2 buffer handle: " + handle);
        }
    }

    static void validateBufferData(float[] values) {
        if (values == null || values.length == 0) {
            throw new IllegalArgumentException("buffer data must contain at least one float");
        }
    }

    /** Maps to WebGL2RenderingContext.viewport. */
    public static void viewport(int x, int y, int width, int height) {
        requireInitialized();
        if (width < 0 || height < 0) {
            throw new IllegalArgumentException("viewport dimensions must be non-negative");
        }
        hostViewport(x, y, width, height);
    }

    /**
     * Draws one test triangle through real WebGL2 shader, buffer, attribute,
     * program and drawArrays calls. This is a verified primitive path, not a
     * general shader or vertex-array API.
     */
    public static void drawTestTriangle() {
        requireInitialized();
        if (!hostDrawTestTriangle()) {
            throw new IllegalStateException("WebGL2 test triangle failed; inspect browser console");
        }
    }

    static void validateClearMask(int mask) {
        if ((mask & ~COLOR_BUFFER_BIT) != 0) {
            throw new UnsupportedOperationException(
                    "BrowserGL2.clear supports COLOR_BUFFER_BIT only; requested mask=0x"
                            + Integer.toHexString(mask));
        }
    }

    private static void requireInitialized() {
        if (!initialized) {
            throw new IllegalStateException("BrowserGL2.initialize(canvasId) must succeed first");
        }
    }

    @JSBody(params = { "canvasId" }, script = """
            const canvas = document.getElementById(canvasId);
            if (!(canvas instanceof HTMLCanvasElement)) return false;
            const gl = canvas.getContext('webgl2');
            if (!gl) return false;
            window.__lwjglWebGL2 = gl;
            return true;
            """)
    private static native boolean createContext(String canvasId);

    @JSBody(params = { "r", "g", "b", "a" }, script = """
            window.__lwjglWebGL2.clearColor(r, g, b, a);
            """)
    private static native void hostClearColor(float r, float g, float b, float a);

    @JSBody(params = { "mask" }, script = """
            window.__lwjglWebGL2.clear(mask);
            """)
    private static native void hostClear(int mask);

    @JSBody(params = { "values" }, script = """
            const gl = window.__lwjglWebGL2;
            if (!window.__lwjglWebGL2Buffers) window.__lwjglWebGL2Buffers = new Map();
            if (!window.__lwjglWebGL2NextBuffer) window.__lwjglWebGL2NextBuffer = 1;
            const buffer = gl.createBuffer();
            if (!buffer) return 0;
            gl.bindBuffer(gl.ARRAY_BUFFER, buffer);
            gl.bufferData(gl.ARRAY_BUFFER, new Float32Array(values), gl.STATIC_DRAW);
            const handle = window.__lwjglWebGL2NextBuffer++;
            window.__lwjglWebGL2Buffers.set(handle, buffer);
            return handle;
            """)
    private static native int hostCreateStaticArrayBuffer(float[] values);

    @JSBody(params = { "handle" }, script = """
            const gl = window.__lwjglWebGL2;
            const buffers = window.__lwjglWebGL2Buffers;
            if (!buffers || !buffers.has(handle)) return false;
            const buffer = buffers.get(handle);
            gl.deleteBuffer(buffer);
            buffers.delete(handle);
            return true;
            """)
    private static native boolean hostDeleteBuffer(int handle);

    @JSBody(params = { "x", "y", "width", "height" }, script = """
            window.__lwjglWebGL2.viewport(x, y, width, height);
            """)
    private static native void hostViewport(int x, int y, int width, int height);

    @JSBody(script = """
            const gl = window.__lwjglWebGL2;
            const vertexSource = `#version 300 es
            in vec2 position;
            void main() { gl_Position = vec4(position, 0.0, 1.0); }`;
            const fragmentSource = `#version 300 es
            precision mediump float;
            out vec4 color;
            void main() { color = vec4(0.15, 0.65, 1.0, 1.0); }`;
            function compile(type, source) {
                const shader = gl.createShader(type);
                if (!shader) return null;
                gl.shaderSource(shader, source);
                gl.compileShader(shader);
                if (!gl.getShaderParameter(shader, gl.COMPILE_STATUS)) {
                    console.error(gl.getShaderInfoLog(shader));
                    gl.deleteShader(shader);
                    return null;
                }
                return shader;
            }
            const vs = compile(gl.VERTEX_SHADER, vertexSource);
            const fs = compile(gl.FRAGMENT_SHADER, fragmentSource);
            if (!vs || !fs) return false;
            const program = gl.createProgram();
            if (!program) return false;
            gl.attachShader(program, vs);
            gl.attachShader(program, fs);
            gl.linkProgram(program);
            if (!gl.getProgramParameter(program, gl.LINK_STATUS)) {
                console.error(gl.getProgramInfoLog(program));
                return false;
            }
            const vertices = new Float32Array([0.0, 0.7, -0.7, -0.6, 0.7, -0.6]);
            const buffer = gl.createBuffer();
            if (!buffer) return false;
            gl.bindBuffer(gl.ARRAY_BUFFER, buffer);
            gl.bufferData(gl.ARRAY_BUFFER, vertices, gl.STATIC_DRAW);
            gl.useProgram(program);
            const location = gl.getAttribLocation(program, 'position');
            if (location < 0) return false;
            gl.enableVertexAttribArray(location);
            gl.vertexAttribPointer(location, 2, gl.FLOAT, false, 0, 0);
            gl.drawArrays(gl.TRIANGLES, 0, 3);
            return true;
            """)
    private static native boolean hostDrawTestTriangle();
}
