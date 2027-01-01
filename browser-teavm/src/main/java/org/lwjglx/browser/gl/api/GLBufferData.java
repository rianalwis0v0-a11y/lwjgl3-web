package org.lwjglx.browser.gl.api;
/** Immutable, validated description of a graphics command or resource. */
public record GLBufferData(long byteSize,GLBufferUsage usage){ public GLBufferData { if(byteSize<0) throw new IllegalArgumentException("buffer size must be non-negative"); if(usage==null) throw new NullPointerException("usage"); } }
