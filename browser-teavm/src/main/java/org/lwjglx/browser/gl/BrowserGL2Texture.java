package org.lwjglx.browser.gl;

import org.teavm.jso.JSBody;

/**
 * A deliberately narrow RGBA8 2D texture path backed by real WebGL2 objects.
 * Handles are backend-local and are not native OpenGL texture names.
 */
public final class BrowserGL2Texture {
    private BrowserGL2Texture() {
    }

    /**
     * Allocates an RGBA8 2D texture from tightly packed unsigned-byte RGBA
     * pixels. The dimensions must be positive and pixels must contain exactly
     * width * height * 4 bytes. Filtering is LINEAR and wrapping is CLAMP_TO_EDGE.
     */
    public static int createRgba8(int width, int height, byte[] rgbaPixels) {
        validateImage(width, height, rgbaPixels);
        int handle = hostCreateRgba8(width, height, rgbaPixels);
        if (handle <= 0) {
            throw new IllegalStateException("WebGL2 could not allocate or upload the RGBA8 texture");
        }
        return handle;
    }

    /** Binds a backend-owned 2D texture to the specified zero-based texture unit. */
    public static void bind2D(int handle, int textureUnit) {
        validateHandle(handle);
        if (textureUnit < 0) {
            throw new IllegalArgumentException("texture unit must be non-negative");
        }
        if (!hostBind2D(handle, textureUnit)) {
            throw new IllegalArgumentException("unknown texture handle or texture unit exceeds WebGL2 limits");
        }
    }

    /** Deletes a texture created by createRgba8. */
    public static void delete(int handle) {
        validateHandle(handle);
        if (!hostDelete(handle)) {
            throw new IllegalArgumentException("unknown or already deleted BrowserGL2 texture handle: " + handle);
        }
    }

    static void validateHandle(int handle) {
        if (handle <= 0) {
            throw new IllegalArgumentException("texture handle must be positive");
        }
    }

    static void validateImage(int width, int height, byte[] rgbaPixels) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("texture dimensions must be positive");
        }
        long expected = (long) width * (long) height * 4L;
        if (expected > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("RGBA8 texture is too large for a Java byte array");
        }
        if (rgbaPixels == null || rgbaPixels.length != (int) expected) {
            throw new IllegalArgumentException("RGBA8 pixel data must contain exactly width * height * 4 bytes");
        }
    }

    @JSBody(params = { "width", "height", "pixels" }, script = """
            const gl = window.__lwjglWebGL2;
            if (!gl) return 0;
            const texture = gl.createTexture();
            if (!texture) return 0;
            try {
                gl.bindTexture(gl.TEXTURE_2D, texture);
                gl.pixelStorei(gl.UNPACK_ALIGNMENT, 1);
                gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGBA8, width, height, 0,
                              gl.RGBA, gl.UNSIGNED_BYTE, new Uint8Array(pixels));
                gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MIN_FILTER, gl.LINEAR);
                gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MAG_FILTER, gl.LINEAR);
                gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_S, gl.CLAMP_TO_EDGE);
                gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_T, gl.CLAMP_TO_EDGE);
                if (gl.getError() !== gl.NO_ERROR) {
                    gl.deleteTexture(texture);
                    return 0;
                }
                const textures = window.__lwjglWebGL2Textures ||
                    (window.__lwjglWebGL2Textures = new Map());
                const handle = window.__lwjglWebGL2NextTexture || 1;
                window.__lwjglWebGL2NextTexture = handle + 1;
                textures.set(handle, texture);
                return handle;
            } catch (error) {
                gl.deleteTexture(texture);
                throw error;
            }
            """)
    private static native int hostCreateRgba8(int width, int height, byte[] pixels);

    @JSBody(params = { "handle", "textureUnit" }, script = """
            const gl = window.__lwjglWebGL2;
            const textures = window.__lwjglWebGL2Textures;
            if (!gl || !textures || !textures.has(handle)) return false;
            const maxUnits = gl.getParameter(gl.MAX_COMBINED_TEXTURE_IMAGE_UNITS);
            if (textureUnit >= maxUnits) return false;
            gl.activeTexture(gl.TEXTURE0 + textureUnit);
            gl.bindTexture(gl.TEXTURE_2D, textures.get(handle));
            return gl.getError() === gl.NO_ERROR;
            """)
    private static native boolean hostBind2D(int handle, int textureUnit);

    @JSBody(params = { "handle" }, script = """
            const gl = window.__lwjglWebGL2;
            const textures = window.__lwjglWebGL2Textures;
            if (!gl || !textures || !textures.has(handle)) return false;
            gl.deleteTexture(textures.get(handle));
            textures.delete(handle);
            return true;
            """)
    private static native boolean hostDelete(int handle);
}
