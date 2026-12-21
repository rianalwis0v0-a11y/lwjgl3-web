package org.lwjglx.browser.gl.api;
/** WebGL 2 numeric token for the corresponding graphics operation. */
public enum GLTextureWrap {
 CLAMP_TO_EDGE(0x812F),
 MIRRORED_REPEAT(0x8370),
 REPEAT(0x2901),
 private final int value;
 GLTextureWrap(int value){this.value=value;}
 /** Returns the WebGL/OpenGL-compatible numeric token. */
 public int value(){return value;}
}
