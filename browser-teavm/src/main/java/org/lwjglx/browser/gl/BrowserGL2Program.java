package org.lwjglx.browser.gl;

import org.teavm.jso.JSBody;

/**
 * Explicit shader/program subset backed by real WebGL2 shader and program objects.
 *
 * <p>Shader objects are temporary: both are compiled, attached and deleted
 * after link. The returned handle identifies the linked WebGLProgram, not a
 * native OpenGL name.</p>
 */
public final class BrowserGL2Program {
    private BrowserGL2Program() {
    }

    /** Compiles GLSL ES vertex/fragment sources and links a WebGL2 program. */
    public static int createProgram(String vertexSource, String fragmentSource) {
        validateShaderSource(vertexSource, "vertex");
        validateShaderSource(fragmentSource, "fragment");
        int handle = hostCreateProgram(vertexSource, fragmentSource);
        if (handle <= 0) {
            String diagnostic = hostLastProgramError();
            throw new IllegalArgumentException("WebGL2 shader program creation failed: "
                    + (diagnostic == null || diagnostic.isEmpty() ? "unknown shader or link error" : diagnostic));
        }
        return handle;
    }

    /** Makes a program created by createProgram current for subsequent draws. */
    public static void useProgram(int handle) {
        if (handle <= 0) {
            throw new IllegalArgumentException("program handle must be positive");
        }
        if (!hostUseProgram(handle)) {
            throw new IllegalArgumentException("unknown or deleted BrowserGL2 program handle: " + handle);
        }
    }

    /** Deletes a program created by createProgram. */
    public static void deleteProgram(int handle) {
        if (handle <= 0) {
            throw new IllegalArgumentException("program handle must be positive");
        }
        if (!hostDeleteProgram(handle)) {
            throw new IllegalArgumentException("unknown or already deleted BrowserGL2 program handle: " + handle);
        }
    }

    static void validateShaderSource(String source, String stage) {
        if (source == null || source.trim().isEmpty()) {
            throw new IllegalArgumentException(stage + " shader source must not be null or blank");
        }
    }

    @JSBody(params = { "vertexSource", "fragmentSource" }, script = """
            const gl = window.__lwjglWebGL2;
            if (!gl) {
                window.__lwjglWebGL2ProgramError = "BrowserGL2 context is not initialized";
                return 0;
            }
            window.__lwjglWebGL2ProgramError = "";
            const compile = (type, source, label) => {
                const shader = gl.createShader(type);
                if (!shader) {
                    window.__lwjglWebGL2ProgramError = "could not allocate " + label + " shader";
                    return null;
                }
                gl.shaderSource(shader, source);
                gl.compileShader(shader);
                if (!gl.getShaderParameter(shader, gl.COMPILE_STATUS)) {
                    window.__lwjglWebGL2ProgramError = label + " shader: " + (gl.getShaderInfoLog(shader) || "compile failed");
                    gl.deleteShader(shader);
                    return null;
                }
                return shader;
            };
            let vertex = null;
            let fragment = null;
            let program = null;
            try {
                vertex = compile(gl.VERTEX_SHADER, vertexSource, "vertex");
                if (!vertex) return 0;
                fragment = compile(gl.FRAGMENT_SHADER, fragmentSource, "fragment");
                if (!fragment) return 0;
                program = gl.createProgram();
                if (!program) {
                    window.__lwjglWebGL2ProgramError = "could not allocate program";
                    return 0;
                }
                gl.attachShader(program, vertex);
                gl.attachShader(program, fragment);
                gl.linkProgram(program);
                if (!gl.getProgramParameter(program, gl.LINK_STATUS)) {
                    window.__lwjglWebGL2ProgramError = "program link: " + (gl.getProgramInfoLog(program) || "link failed");
                    gl.deleteProgram(program);
                    program = null;
                    return 0;
                }
                const programs = window.__lwjglWebGL2Programs || (window.__lwjglWebGL2Programs = new Map());
                const handle = window.__lwjglWebGL2NextProgram || 1;
                window.__lwjglWebGL2NextProgram = handle + 1;
                programs.set(handle, program);
                return handle;
            } finally {
                if (vertex) gl.deleteShader(vertex);
                if (fragment) gl.deleteShader(fragment);
            }
            """)
    private static native int hostCreateProgram(String vertexSource, String fragmentSource);

    @JSBody(script = """
            return window.__lwjglWebGL2ProgramError || "";
            """)
    private static native String hostLastProgramError();

    @JSBody(params = { "handle" }, script = """
            const gl = window.__lwjglWebGL2;
            const programs = window.__lwjglWebGL2Programs;
            if (!gl || !programs || !programs.has(handle)) return false;
            gl.useProgram(programs.get(handle));
            return gl.getError() === gl.NO_ERROR;
            """)
    private static native boolean hostUseProgram(int handle);

    @JSBody(params = { "handle" }, script = """
            const gl = window.__lwjglWebGL2;
            const programs = window.__lwjglWebGL2Programs;
            if (!gl || !programs || !programs.has(handle)) return false;
            const program = programs.get(handle);
            if (gl.getParameter(gl.CURRENT_PROGRAM) === program) gl.useProgram(null);
            gl.deleteProgram(program);
            programs.delete(handle);
            return true;
            """)
    private static native boolean hostDeleteProgram(int handle);
}
