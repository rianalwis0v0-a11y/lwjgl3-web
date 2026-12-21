package org.lwjglx.browser.gl.api;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
final class GLBufferDataTest { @Test void validatesContract(){ assertEquals(256L,new GLBufferData(256,GLBufferUsage.STATIC_DRAW).byteSize()); assertThrows(IllegalArgumentException.class,()->new GLBufferData(-1,GLBufferUsage.STATIC_DRAW)); assertThrows(NullPointerException.class,()->new GLBufferData(0,null)); } }
