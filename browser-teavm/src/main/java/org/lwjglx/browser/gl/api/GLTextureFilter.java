package org.lwjglx.browser.gl.api;
/** WebGL 2 numeric token for the corresponding graphics operation. */
public enum GLTextureFilter {
 NEAREST(0x2600),
 LINEAR(0x2601),
 NEAREST_MIPMAP_NEAREST(0x2700),
 LINEAR_MIPMAP_NEAREST(0x2701),
 NEAREST_MIPMAP_LINEAR(0x2702),
 LINEAR_MIPMAP_LINEAR(0x2703),
 private final int value;
 GLTextureFilter(int value){this.value=value;}
 /** Returns the WebGL/OpenGL-compatible numeric token. */
 public int value(){return value;}
}
