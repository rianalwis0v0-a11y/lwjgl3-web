package org.lwjglx.browser.demo;

import org.teavm.jso.JSBody;
import org.lwjglx.browser.platform.BrowserPlatform;

/** First browser-host smoke test for the LWJGL browser backend. */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        BrowserPlatform.resizeCanvasForDisplay("lwjgl-canvas");
        boolean rendered = BrowserGL.drawTriangle("lwjgl-canvas");
        String status = rendered
                ? "TeaVM started; WebGL 2 triangle rendered."
                : "TeaVM started, but WebGL 2 is unavailable.";
        BrowserGL.setStatus(status + " " + BrowserPlatform.getCapabilitiesSummary());
    }

    private static final class BrowserGL {
        private BrowserGL() {
        }

        @JSBody(params = { "canvasId" }, script = """
                const canvas = document.getElementById(canvasId);
                if (!canvas) return false;
                const gl = canvas.getContext('webgl2');
                if (!gl) return false;

                const vertexSource = `#version 300 es
in vec2 position;
void main() { gl_Position = vec4(position, 0.0, 1.0); }`;
                const fragmentSource = `#version 300 es
precision mediump float;
out vec4 color;
void main() { color = vec4(0.15, 0.65, 1.0, 1.0); }`;

                function compile(type, source) {
                    const shader = gl.createShader(type);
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
                gl.attachShader(program, vs);
                gl.attachShader(program, fs);
                gl.linkProgram(program);
                if (!gl.getProgramParameter(program, gl.LINK_STATUS)) {
                    console.error(gl.getProgramInfoLog(program));
                    return false;
                }

                const vertices = new Float32Array([0.0, 0.7, -0.7, -0.6, 0.7, -0.6]);
                const buffer = gl.createBuffer();
                gl.bindBuffer(gl.ARRAY_BUFFER, buffer);
                gl.bufferData(gl.ARRAY_BUFFER, vertices, gl.STATIC_DRAW);
                gl.viewport(0, 0, canvas.width, canvas.height);
                gl.clearColor(0.035, 0.055, 0.09, 1.0);
                gl.clear(gl.COLOR_BUFFER_BIT);
                gl.useProgram(program);
                const location = gl.getAttribLocation(program, 'position');
                gl.enableVertexAttribArray(location);
                gl.vertexAttribPointer(location, 2, gl.FLOAT, false, 0, 0);
                gl.drawArrays(gl.TRIANGLES, 0, 3);
                return true;
                """)
        static native boolean drawTriangle(String canvasId);

        @JSBody(params = { "message" }, script = """
                const status = document.getElementById('status');
                if (status) status.textContent = message;
                """)
        static native void setStatus(String message);
    }
}
