package org.lwjglx.browser.gl.api;
/** WebGL 2 numeric token for the corresponding graphics operation. */
public enum GLCullFace {
 FRONT(0x404),
 BACK(0x405),
 FRONT_AND_BACK(0x408),
 private final int value;
 GLCullFace(int value){this.value=value;}
 /** Returns the WebGL/OpenGL-compatible numeric token. */
 public int value(){return value;}
}
