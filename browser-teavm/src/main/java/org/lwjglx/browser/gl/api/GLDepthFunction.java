package org.lwjglx.browser.gl.api;
/** WebGL 2 numeric token for the corresponding graphics operation. */
public enum GLDepthFunction {
 NEVER(0x200),
 LESS(0x201),
 EQUAL(0x202),
 LEQUAL(0x203),
 GREATER(0x204),
 NOTEQUAL(0x205),
 GEQUAL(0x206),
 ALWAYS(0x207),
 private final int value;
 GLDepthFunction(int value){this.value=value;}
 /** Returns the WebGL/OpenGL-compatible numeric token. */
 public int value(){return value;}
}
