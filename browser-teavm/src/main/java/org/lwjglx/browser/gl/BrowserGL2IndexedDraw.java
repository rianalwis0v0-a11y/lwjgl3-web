package org.lwjglx.browser.gl;

import org.teavm.jso.JSBody;

/**
 * Bounded indexed drawing backed by real WebGL2 element-array buffers.
 * The reusable API currently supports unsigned-short triangle indices only.
 */
public final class BrowserGL2IndexedDraw {
    private BrowserGL2IndexedDraw() {
    }

    /** Creates a backend-owned ELEMENT_ARRAY_BUFFER from unsigned-short index bit patterns. */
    public static int createElementArrayBuffer(short[] indices) {
        validateIndexData(indices);
        int handle = hostCreateElementArrayBuffer(indices);
        if (handle <= 0) {
            throw new IllegalStateException("WebGL2 could not allocate the element array buffer");
        }
        return handle;
    }

    /** Updates an in-range region of a backend-owned element buffer. Offset is in bytes. */
    public static void updateElementArrayBuffer(int handle, int offsetBytes, short[] indices) {
        if (handle <= 0) {
            throw new IllegalArgumentException("element buffer handle must be positive");
        }
        validateIndexUpdate(offsetBytes, indices, hostElementBufferByteLength(handle));
        if (!hostUpdateElementArrayBuffer(handle, offsetBytes, indices)) {
            throw new IllegalArgumentException("unknown element buffer handle or update exceeds its allocated range");
        }
    }

    /**
     * Draws TRIANGLES from a backend-owned element buffer using UNSIGNED_SHORT.
     * A compatible program and VAO/vertex-input configuration must already be bound.
     */
    public static void drawTriangles(int elementBufferHandle, int count, int offsetBytes) {
        if (elementBufferHandle <= 0) {
            throw new IllegalArgumentException("element buffer handle must be positive");
        }
        validateIndexDraw(count, offsetBytes, hostElementBufferByteLength(elementBufferHandle));
        if (!hostDrawElements(elementBufferHandle, count, offsetBytes)) {
            throw new IllegalStateException("WebGL2 drawElements failed; inspect browser console and current program/VAO state");
        }
    }

    /** Deletes a backend-owned element buffer. */
    public static void deleteElementArrayBuffer(int handle) {
        if (handle <= 0) {
            throw new IllegalArgumentException("element buffer handle must be positive");
        }
        if (!hostDeleteElementArrayBuffer(handle)) {
            throw new IllegalArgumentException("unknown or already deleted element buffer handle: " + handle);
        }
    }

    static void validateIndexData(short[] indices) {
        if (indices == null || indices.length == 0) {
            throw new IllegalArgumentException("index data must contain at least one unsigned-short value");
        }
    }

    static void validateIndexUpdate(int offsetBytes, short[] indices) {
        if (offsetBytes < 0 || offsetBytes % Short.BYTES != 0) {
            throw new IllegalArgumentException("UNSIGNED_SHORT update offset must be non-negative and 2-byte aligned");
        }
        validateIndexData(indices);
    }

    static void validateIndexUpdate(int offsetBytes, short[] indices, int bufferByteLength) {
        validateIndexUpdate(offsetBytes, indices);
        if (bufferByteLength < 0 || offsetBytes > bufferByteLength
                || (long) indices.length * Short.BYTES > (long) bufferByteLength - offsetBytes) {
            throw new IllegalArgumentException("element buffer update exceeds the allocated range");
        }
    }

    static void validateIndexDraw(int count, int offsetBytes, int indexBufferByteLength) {
        if (count <= 0) {
            throw new IllegalArgumentException("index count must be positive");
        }
        if (offsetBytes < 0 || offsetBytes % Short.BYTES != 0) {
            throw new IllegalArgumentException("UNSIGNED_SHORT index offset must be non-negative and 2-byte aligned");
        }
        if (indexBufferByteLength < 0 || offsetBytes > indexBufferByteLength
                || (long) count * Short.BYTES > (long) indexBufferByteLength - offsetBytes) {
            throw new IllegalArgumentException("indexed draw exceeds the index buffer range");
        }
    }

    @JSBody(params = { "indices" }, script = """
            const gl = window.__lwjglWebGL2;
            if (!gl) return 0;
            const buffer = gl.createBuffer();
            if (!buffer) return 0;
            gl.bindBuffer(gl.ELEMENT_ARRAY_BUFFER, buffer);
            gl.bufferData(gl.ELEMENT_ARRAY_BUFFER, new Uint16Array(indices), gl.STATIC_DRAW);
            const buffers = window.__lwjglWebGL2ElementBuffers || (window.__lwjglWebGL2ElementBuffers = new Map());
            const handle = window.__lwjglWebGL2NextElementBuffer || 1;
            window.__lwjglWebGL2NextElementBuffer = handle + 1;
            buffers.set(handle, { buffer: buffer, byteLength: indices.length * Uint16Array.BYTES_PER_ELEMENT });
            return handle;
            """)
    private static native int hostCreateElementArrayBuffer(short[] indices);

    @JSBody(params = { "handle" }, script = """
            const buffers = window.__lwjglWebGL2ElementBuffers;
            if (!buffers || !buffers.has(handle)) return -1;
            return buffers.get(handle).byteLength;
            """)
    private static native int hostElementBufferByteLength(int handle);

    @JSBody(params = { "handle", "offsetBytes", "indices" }, script = """
            const gl = window.__lwjglWebGL2;
            const buffers = window.__lwjglWebGL2ElementBuffers;
            if (!gl || !buffers || !buffers.has(handle)) return false;
            const entry = buffers.get(handle);
            const data = new Uint16Array(indices);
            const byteLength = data.length * Uint16Array.BYTES_PER_ELEMENT;
            if (offsetBytes + byteLength > entry.byteLength) return false;
            gl.bindBuffer(gl.ELEMENT_ARRAY_BUFFER, entry.buffer);
            gl.bufferSubData(gl.ELEMENT_ARRAY_BUFFER, offsetBytes, data);
            return gl.getError() === gl.NO_ERROR;
            """)
    private static native boolean hostUpdateElementArrayBuffer(int handle, int offsetBytes, short[] indices);

    @JSBody(params = { "handle", "count", "offsetBytes" }, script = """
            const gl = window.__lwjglWebGL2;
            const buffers = window.__lwjglWebGL2ElementBuffers;
            if (!gl || !buffers || !buffers.has(handle)) return false;
            gl.bindBuffer(gl.ELEMENT_ARRAY_BUFFER, buffers.get(handle).buffer);
            gl.drawElements(gl.TRIANGLES, count, gl.UNSIGNED_SHORT, offsetBytes);
            return gl.getError() === gl.NO_ERROR;
            """)
    private static native boolean hostDrawElements(int handle, int count, int offsetBytes);

    @JSBody(params = { "handle" }, script = """
            const gl = window.__lwjglWebGL2;
            const buffers = window.__lwjglWebGL2ElementBuffers;
            if (!gl || !buffers || !buffers.has(handle)) return false;
            gl.deleteBuffer(buffers.get(handle).buffer);
            buffers.delete(handle);
            return true;
            """)
    private static native boolean hostDeleteElementArrayBuffer(int handle);

    /** Draws a single indexed triangle using temporary WebGL2 resources. */
    public static void drawTestIndexedTriangle() {
        validateIndexDraw(3, 0, 6);
        if (!hostDrawTestIndexedTriangle()) {
            throw new IllegalStateException("WebGL2 indexed triangle failed; initialize BrowserGL2 first and inspect browser console");
        }
    }

    @JSBody(script = """
            const gl = window.__lwjglWebGL2;
            if (!gl) return false;
            let vs = null, fs = null, program = null, vao = null, vertexBuffer = null, indexBuffer = null;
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
            try {
                vs = compile(gl.VERTEX_SHADER, `#version 300 es
                    in vec2 position;
                    void main() { gl_Position = vec4(position, 0.0, 1.0); }`);
                fs = compile(gl.FRAGMENT_SHADER, `#version 300 es
                    precision mediump float;
                    out vec4 color;
                    void main() { color = vec4(0.95, 0.55, 0.15, 1.0); }`);
                if (!vs || !fs) return false;
                program = gl.createProgram();
                if (!program) return false;
                gl.attachShader(program, vs);
                gl.attachShader(program, fs);
                gl.linkProgram(program);
                if (!gl.getProgramParameter(program, gl.LINK_STATUS)) {
                    console.error(gl.getProgramInfoLog(program));
                    return false;
                }
                vao = gl.createVertexArray();
                vertexBuffer = gl.createBuffer();
                indexBuffer = gl.createBuffer();
                if (!vao || !vertexBuffer || !indexBuffer) return false;
                gl.bindVertexArray(vao);
                gl.bindBuffer(gl.ARRAY_BUFFER, vertexBuffer);
                gl.bufferData(gl.ARRAY_BUFFER,
                    new Float32Array([0.0, 0.7, -0.7, -0.6, 0.7, -0.6]), gl.STATIC_DRAW);
                gl.bindBuffer(gl.ELEMENT_ARRAY_BUFFER, indexBuffer);
                gl.bufferData(gl.ELEMENT_ARRAY_BUFFER, new Uint16Array([0, 1, 2]), gl.STATIC_DRAW);
                const location = gl.getAttribLocation(program, 'position');
                if (location < 0) return false;
                gl.enableVertexAttribArray(location);
                gl.vertexAttribPointer(location, 2, gl.FLOAT, false, 0, 0);
                gl.useProgram(program);
                gl.drawElements(gl.TRIANGLES, 3, gl.UNSIGNED_SHORT, 0);
                return gl.getError() === gl.NO_ERROR;
            } finally {
                gl.bindVertexArray(null);
                if (vertexBuffer) gl.deleteBuffer(vertexBuffer);
                if (indexBuffer) gl.deleteBuffer(indexBuffer);
                if (vao) gl.deleteVertexArray(vao);
                if (program) gl.deleteProgram(program);
                if (vs) gl.deleteShader(vs);
                if (fs) gl.deleteShader(fs);
            }
            """)
    private static native boolean hostDrawTestIndexedTriangle();
}
