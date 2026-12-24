package org.lwjglx.browser.demo;

import org.lwjglx.browser.opengl.BrowserWebGL2;
import org.lwjglx.browser.platform.BrowserPlatform;

/** First browser-host smoke test for the LWJGL browser backend. */
public final class Main {
    private static final String VERTEX_SOURCE = """
            #version 300 es
            in vec2 position;
            void main() { gl_Position = vec4(position, 0.0, 1.0); }
            """;
    private static final String FRAGMENT_SOURCE = """
            #version 300 es
            precision mediump float;
            out vec4 color;
            void main() { color = vec4(0.15, 0.65, 1.0, 1.0); }
            """;

    private Main() {
    }

    public static void main(String[] args) {
        BrowserPlatform.resizeCanvasForDisplay("lwjgl-canvas");
        boolean rendered = drawTriangle();
        String status = rendered
                ? "TeaVM started; BrowserWebGL2 triangle rendered."
                : "TeaVM started, but BrowserWebGL2 rendering failed.";
        BrowserPlatform.setStatus(status + " " + BrowserPlatform.getCapabilitiesSummary());
    }

    /**
     * Exercises the same Java-to-WebGL2 command surface intended for the
     * future LWJGL adapter. Handles remain browser-owned opaque IDs.
     */
    private static boolean drawTriangle() {
        if (!BrowserWebGL2.createContext("lwjgl-canvas")) {
            return false;
        }

        int vertexShader = 0;
        int fragmentShader = 0;
        int program = 0;
        int buffer = 0;
        try {
            vertexShader = BrowserWebGL2.createShader(BrowserWebGL2.VERTEX_SHADER);
            fragmentShader = BrowserWebGL2.createShader(BrowserWebGL2.FRAGMENT_SHADER);
            if (vertexShader == 0 || fragmentShader == 0) {
                return false;
            }

            BrowserWebGL2.shaderSource(vertexShader, VERTEX_SOURCE);
            BrowserWebGL2.shaderSource(fragmentShader, FRAGMENT_SOURCE);
            if (!BrowserWebGL2.compileShader(vertexShader)) {
                BrowserPlatform.setStatus("Vertex shader compilation failed: "
                        + BrowserWebGL2.getShaderInfoLog(vertexShader));
                return false;
            }
            if (!BrowserWebGL2.compileShader(fragmentShader)) {
                BrowserPlatform.setStatus("Fragment shader compilation failed: "
                        + BrowserWebGL2.getShaderInfoLog(fragmentShader));
                return false;
            }

            program = BrowserWebGL2.createProgram();
            if (program == 0) {
                return false;
            }
            BrowserWebGL2.attachShader(program, vertexShader);
            BrowserWebGL2.attachShader(program, fragmentShader);
            if (!BrowserWebGL2.linkProgram(program)) {
                BrowserPlatform.setStatus("Shader program linking failed: "
                        + BrowserWebGL2.getProgramInfoLog(program));
                return false;
            }

            buffer = BrowserWebGL2.createBuffer();
            if (buffer == 0) {
                return false;
            }
            BrowserWebGL2.bindBuffer(BrowserWebGL2.ARRAY_BUFFER, buffer);
            BrowserWebGL2.bufferData(BrowserWebGL2.ARRAY_BUFFER,
                    new float[] { 0.0f, 0.7f, -0.7f, -0.6f, 0.7f, -0.6f },
                    BrowserWebGL2.STATIC_DRAW);

            BrowserWebGL2.viewport(0, 0,
                    BrowserWebGL2.getDrawingBufferWidth(),
                    BrowserWebGL2.getDrawingBufferHeight());
            BrowserWebGL2.clearColor(0.035f, 0.055f, 0.09f, 1.0f);
            BrowserWebGL2.clear(BrowserWebGL2.COLOR_BUFFER_BIT);
            BrowserWebGL2.useProgram(program);
            int position = BrowserWebGL2.getAttribLocation(program, "position");
            if (position < 0) {
                BrowserPlatform.setStatus("WebGL2 shader has no active position attribute.");
                return false;
            }
            BrowserWebGL2.enableVertexAttribArray(position);
            BrowserWebGL2.vertexAttribPointer(position, 2, BrowserWebGL2.FLOAT,
                    false, 0, 0);
            BrowserWebGL2.drawArrays(BrowserWebGL2.TRIANGLES, 0, 3);
            return true;
        } finally {
            if (buffer != 0) {
                BrowserWebGL2.deleteBuffer(buffer);
            }
            if (program != 0) {
                BrowserWebGL2.deleteProgram(program);
            }
            if (vertexShader != 0) {
                BrowserWebGL2.deleteShader(vertexShader);
            }
            if (fragmentShader != 0) {
                BrowserWebGL2.deleteShader(fragmentShader);
            }
        }
    }
}
