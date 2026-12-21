package org.lwjglx.browser.gl.api;
/** WebGL 2 numeric token for the corresponding graphics operation. */
public enum GLBufferUsage {
 STREAM_DRAW(0x88E0),
 STATIC_DRAW(0x88E4),
 DYNAMIC_DRAW(0x88E8),
 private final int value;
 GLBufferUsage(int value){this.value=value;}
 /** Returns the WebGL/OpenGL-compatible numeric token. */
 public int value(){return value;}
}
