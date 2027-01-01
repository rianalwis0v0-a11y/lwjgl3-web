package org.lwjglx.browser.gl.api;
/** WebGL 2 numeric token for the corresponding graphics operation. */
public enum GLTextureTarget {
 TEXTURE_2D(0xDE1),
 TEXTURE_CUBE_MAP(0x8513),
 TEXTURE_3D(0x806F),
 TEXTURE_2D_ARRAY(0x8C1A),
 private final int value;
 GLTextureTarget(int value){this.value=value;}
 /** Returns the WebGL/OpenGL-compatible numeric token. */
 public int value(){return value;}
}
