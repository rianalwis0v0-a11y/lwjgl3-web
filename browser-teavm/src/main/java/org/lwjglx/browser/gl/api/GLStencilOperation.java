package org.lwjglx.browser.gl.api;
/** WebGL 2 numeric token for the corresponding graphics operation. */
public enum GLStencilOperation {
 KEEP(0x1E00),
 ZERO(0x0),
 REPLACE(0x1E01),
 INCR(0x1E02),
 INCR_WRAP(0x8507),
 DECR(0x1E03),
 DECR_WRAP(0x8508),
 INVERT(0x150A),
 private final int value;
 GLStencilOperation(int value){this.value=value;}
 /** Returns the WebGL/OpenGL-compatible numeric token. */
 public int value(){return value;}
}
