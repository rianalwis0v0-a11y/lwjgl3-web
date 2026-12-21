package org.lwjglx.browser.gl.api;
/** WebGL 2 numeric token for the corresponding graphics operation. */
public enum GLShaderStage {
 VERTEX(0x8B31),
 FRAGMENT(0x8B30),
 private final int value;
 GLShaderStage(int value){this.value=value;}
 /** Returns the WebGL/OpenGL-compatible numeric token. */
 public int value(){return value;}
}
