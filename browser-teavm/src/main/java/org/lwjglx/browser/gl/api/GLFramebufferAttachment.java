package org.lwjglx.browser.gl.api;
/** WebGL 2 numeric token for the corresponding graphics operation. */
public enum GLFramebufferAttachment {
 COLOR_ATTACHMENT0(0x8CE0),
 DEPTH_ATTACHMENT(0x8D00),
 STENCIL_ATTACHMENT(0x8D20),
 DEPTH_STENCIL_ATTACHMENT(0x821A),
 private final int value;
 GLFramebufferAttachment(int value){this.value=value;}
 /** Returns the WebGL/OpenGL-compatible numeric token. */
 public int value(){return value;}
}
