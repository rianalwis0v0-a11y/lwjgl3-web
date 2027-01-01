package org.lwjglx.browser.gl.api;
/** WebGL 2 numeric token for the corresponding graphics operation. */
public enum GLTextureFormat {
 R8(0x8229),
 RG8(0x822B),
 RGB8(0x8051),
 RGBA8(0x8058),
 SRGB8_ALPHA8(0x8C43),
 DEPTH_COMPONENT16(0x81A5),
 DEPTH_COMPONENT24(0x81A6),
 DEPTH24_STENCIL8(0x88F0),
 private final int value;
 GLTextureFormat(int value){this.value=value;}
 /** Returns the WebGL/OpenGL-compatible numeric token. */
 public int value(){return value;}
}
