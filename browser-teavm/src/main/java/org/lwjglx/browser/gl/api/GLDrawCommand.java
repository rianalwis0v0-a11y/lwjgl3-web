package org.lwjglx.browser.gl.api;
/** Immutable, validated description of a graphics command or resource. */
public record GLDrawCommand(GLPrimitive primitive,int first,int count){ public GLDrawCommand { if(primitive==null) throw new NullPointerException("primitive"); if(first<0||count<0) throw new IllegalArgumentException("first and count must be non-negative"); } }
