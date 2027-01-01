package org.lwjglx.browser.gl.api;
/** WebGL 2 numeric token for the corresponding graphics operation. */
public enum GLBlendEquation {
 FUNC_ADD(0x8006),
 FUNC_SUBTRACT(0x800A),
 FUNC_REVERSE_SUBTRACT(0x800B),
 MIN(0x8007),
 MAX(0x8008),
 private final int value;
 GLBlendEquation(int value){this.value=value;}
 /** Returns the WebGL/OpenGL-compatible numeric token. */
 public int value(){return value;}
}
