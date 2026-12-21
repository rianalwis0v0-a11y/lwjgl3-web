package org.lwjglx.browser.gl.api;
/** WebGL 2 numeric token for the corresponding graphics operation. */
public enum GLBlendFactor {
 ZERO(0x0),
 ONE(0x1),
 SRC_COLOR(0x300),
 ONE_MINUS_SRC_COLOR(0x301),
 SRC_ALPHA(0x302),
 ONE_MINUS_SRC_ALPHA(0x303),
 DST_ALPHA(0x304),
 ONE_MINUS_DST_ALPHA(0x305),
 DST_COLOR(0x306),
 ONE_MINUS_DST_COLOR(0x307),
 SRC_ALPHA_SATURATE(0x308),
 CONSTANT_COLOR(0x8001),
 ONE_MINUS_CONSTANT_COLOR(0x8002),
 CONSTANT_ALPHA(0x8003),
 ONE_MINUS_CONSTANT_ALPHA(0x8004),
 private final int value;
 GLBlendFactor(int value){this.value=value;}
 /** Returns the WebGL/OpenGL-compatible numeric token. */
 public int value(){return value;}
}
