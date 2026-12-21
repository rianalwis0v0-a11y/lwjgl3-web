package org.lwjglx.browser.gl.api;
/** WebGL 2 numeric token for the corresponding graphics operation. */
public enum GLBufferTarget {
 ARRAY_BUFFER(0x8892),
 ELEMENT_ARRAY_BUFFER(0x8893),
 COPY_READ_BUFFER(0x8F36),
 COPY_WRITE_BUFFER(0x8F37),
 PIXEL_PACK_BUFFER(0x88EB),
 PIXEL_UNPACK_BUFFER(0x88EC),
 UNIFORM_BUFFER(0x8A11),
 TRANSFORM_FEEDBACK_BUFFER(0x8C8E),
 private final int value;
 GLBufferTarget(int value){this.value=value;}
 /** Returns the WebGL/OpenGL-compatible numeric token. */
 public int value(){return value;}
}
