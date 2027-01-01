package org.lwjglx.browser.gl.api;
/** Immutable, validated description of a graphics command or resource. */
public record GLScissorBox(int x,int y,int width,int height){ public GLScissorBox { if(width<0||height<0) throw new IllegalArgumentException("scissor dimensions must be non-negative"); } }
