package org.lwjglx.browser.gl;

import org.teavm.jso.JSBody;

/**
 * A bounded indexed-draw smoke test. This is not a general GL draw API.
 * It issues a real WebGL2 drawElements call using UNSIGNED_SHORT indices.
 */
public final class BrowserGL2IndexedDraw {
    private BrowserGL2IndexedDraw() {
    }

    /** Draws a single indexed triangle using temporary WebGL2 resources. */
    public static void drawTestIndexedTriangle() {
        validateIndexDraw(3, 0, 6);
        if (!hostDrawTestIndexedTriangle()) {
            throw new IllegalStateException("WebGL2 indexed triangle failed; initialize BrowserGL2 first and inspect browser console");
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
