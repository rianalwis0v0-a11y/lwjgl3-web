package org.lwjglx.browser.gl.api;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
final class GLViewportTest { @Test void validatesContract(){ assertEquals(800,new GLViewport(0,0,800,600).width()); assertThrows(IllegalArgumentException.class,()->new GLViewport(0,0,-1,2)); } }
