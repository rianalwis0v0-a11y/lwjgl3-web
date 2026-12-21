package org.lwjglx.browser.gl.api;
/** WebGL 2 numeric token for the corresponding graphics operation. */
public enum GLPrimitive {
 POINTS(0x0),
 LINES(0x1),
 LINE_LOOP(0x2),
 LINE_STRIP(0x3),
 TRIANGLES(0x4),
 TRIANGLE_STRIP(0x5),
 TRIANGLE_FAN(0x6),
 private final int value;
 GLPrimitive(int value){this.value=value;}
 /** Returns the WebGL/OpenGL-compatible numeric token. */
 public int value(){return value;}
}
