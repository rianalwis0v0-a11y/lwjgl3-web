package org.lwjglx.browser.gl.api;
/** WebGL 2 numeric token for the corresponding graphics operation. */
public enum GLCapability {
 BLEND(0xBE2),
 CULL_FACE(0xB44),
 DEPTH_TEST(0xB71),
 DITHER(0xBD0),
 POLYGON_OFFSET_FILL(0x8037),
 SAMPLE_ALPHA_TO_COVERAGE(0x809E),
 SAMPLE_COVERAGE(0x80A0),
 SCISSOR_TEST(0xC11),
 STENCIL_TEST(0xB90),
 RASTERIZER_DISCARD(0x8C89),
 private final int value;
 GLCapability(int value){this.value=value;}
 /** Returns the WebGL/OpenGL-compatible numeric token. */
 public int value(){return value;}
}
