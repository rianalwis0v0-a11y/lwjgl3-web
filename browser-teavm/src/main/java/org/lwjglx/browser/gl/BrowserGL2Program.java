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

    /** Returns the linked program's attribute location, or -1 when inactive/absent. */
    public static int getAttributeLocation(int programHandle, String name) {
        validateProgramHandle(programHandle);
        validateName(name);
        int location = hostGetAttributeLocation(programHandle, name);
        if (location == -2) {
            throw new IllegalArgumentException("unknown or deleted BrowserGL2 program handle: " + programHandle);
        }
        return location;
    }

    /**
     * Returns a backend-local uniform location handle, or 0 when the uniform
     * is absent or inactive. The returned handle is not a native GL location.
     */
    public static int getUniformLocation(int programHandle, String name) {
        validateProgramHandle(programHandle);
        validateName(name);
        int handle = hostGetUniformLocation(programHandle, name);
        if (handle < 0) {
            throw new IllegalArgumentException("unknown or deleted BrowserGL2 program handle: " + programHandle);
        }
        return handle;
    }

    /** Uploads one float to a uniform belonging to the currently bound program. */
    public static void uniform1f(int locationHandle, float value) {
        validateUniformHandle(locationHandle);
        if (!hostUniform1f(locationHandle, value)) {
            throw new IllegalArgumentException("uniform handle is invalid or its program is not current");
        }
    }

    /** Uploads four floats to a uniform belonging to the currently bound program. */
    public static void uniform4f(int locationHandle, float x, float y, float z, float w) {
        validateUniformHandle(locationHandle);
        if (!hostUniform4f(locationHandle, x, y, z, w)) {
            throw new IllegalArgumentException("uniform handle is invalid or its program is not current");
        }
    }

    /** Uploads one column-major 4x4 matrix (16 floats) without transposition. */
    public static void uniformMatrix4fv(int locationHandle, float[] values) {
        validateUniformHandle(locationHandle);
        validateMatrix4(values);
        if (!hostUniformMatrix4fv(locationHandle, values)) {
            throw new IllegalArgumentException("uniform handle is invalid or its program is not current");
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

    static void validateProgramHandle(int handle) {
        if (handle <= 0) throw new IllegalArgumentException("program handle must be positive");
    }

    static void validateUniformHandle(int handle) {
        if (handle <= 0) throw new IllegalArgumentException("uniform handle must be positive");
    }

    static void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("shader variable name must not be null or blank");
        }
    }

    static void validateMatrix4(float[] values) {
        if (values == null || values.length != 16) {
            throw new IllegalArgumentException("mat4 uniform requires exactly 16 floats");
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
                window.__lwjglWebGL2Uniforms = window.__lwjglWebGL2Uniforms || new Map();
                window.__lwjglWebGL2NextUniform = window.__lwjglWebGL2NextUniform || 1;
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
            return true;
            """)
    private static native boolean hostUseProgram(int handle);

    @JSBody(params = { "programHandle", "name" }, script = """
            const gl = window.__lwjglWebGL2;
            const programs = window.__lwjglWebGL2Programs;
            if (!gl || !programs || !programs.has(programHandle)) return -2;
            return gl.getAttribLocation(programs.get(programHandle), name);
            """)
    private static native int hostGetAttributeLocation(int programHandle, String name);

    @JSBody(params = { "programHandle", "name" }, script = """
            const gl = window.__lwjglWebGL2;
            const programs = window.__lwjglWebGL2Programs;
            if (!gl || !programs || !programs.has(programHandle)) return -1;
            const program = programs.get(programHandle);
            const location = gl.getUniformLocation(program, name);
            if (location === null) return 0;
            const uniforms = window.__lwjglWebGL2Uniforms || (window.__lwjglWebGL2Uniforms = new Map());
            const handle = window.__lwjglWebGL2NextUniform || 1;
            window.__lwjglWebGL2NextUniform = handle + 1;
            uniforms.set(handle, { program: program, location: location });
            return handle;
            """)
    private static native int hostGetUniformLocation(int programHandle, String name);

    @JSBody(params = { "handle", "value" }, script = """
            const gl = window.__lwjglWebGL2;
            const uniforms = window.__lwjglWebGL2Uniforms;
            if (!gl || !uniforms || !uniforms.has(handle)) return false;
            const entry = uniforms.get(handle);
            if (gl.getParameter(gl.CURRENT_PROGRAM) !== entry.program) return false;
            gl.uniform1f(entry.location, value);
            return true;
            """)
    private static native boolean hostUniform1f(int handle, float value);

    @JSBody(params = { "handle", "x", "y", "z", "w" }, script = """
            const gl = window.__lwjglWebGL2;
            const uniforms = window.__lwjglWebGL2Uniforms;
            if (!gl || !uniforms || !uniforms.has(handle)) return false;
            const entry = uniforms.get(handle);
            if (gl.getParameter(gl.CURRENT_PROGRAM) !== entry.program) return false;
            gl.uniform4f(entry.location, x, y, z, w);
            return true;
            """)
    private static native boolean hostUniform4f(int handle, float x, float y, float z, float w);

    @JSBody(params = { "handle", "values" }, script = """
            const gl = window.__lwjglWebGL2;
            const uniforms = window.__lwjglWebGL2Uniforms;
            if (!gl || !uniforms || !uniforms.has(handle)) return false;
            const entry = uniforms.get(handle);
            if (gl.getParameter(gl.CURRENT_PROGRAM) !== entry.program) return false;
            gl.uniformMatrix4fv(entry.location, false, new Float32Array(values));
            return true;
            """)
    private static native boolean hostUniformMatrix4fv(int handle, float[] values);

    @JSBody(params = { "handle" }, script = """
            const gl = window.__lwjglWebGL2;
            const programs = window.__lwjglWebGL2Programs;
            if (!gl || !programs || !programs.has(handle)) return false;
            const program = programs.get(handle);
            if (gl.getParameter(gl.CURRENT_PROGRAM) === program) gl.useProgram(null);
            gl.deleteProgram(program);
            programs.delete(handle);
            const uniforms = window.__lwjglWebGL2Uniforms;
            if (uniforms) {
                for (const [uniformHandle, entry] of uniforms) {
                    if (entry.program === program) uniforms.delete(uniformHandle);
                }
            }
            return true;
            """)
    private static native boolean hostDeleteProgram(int handle);
}
