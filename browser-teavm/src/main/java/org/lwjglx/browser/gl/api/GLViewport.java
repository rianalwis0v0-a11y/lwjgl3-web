package org.lwjglx.browser.gl.api;
/** Immutable, validated description of a graphics command or resource. */
public record GLViewport(int x,int y,int width,int height){ public GLViewport { if(width<0||height<0) throw new IllegalArgumentException("viewport dimensions must be non-negative"); } }
