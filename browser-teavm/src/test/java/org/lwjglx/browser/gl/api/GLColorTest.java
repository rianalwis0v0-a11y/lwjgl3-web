package org.lwjglx.browser.gl.api;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
final class GLColorTest { @Test void validatesContract(){ assertEquals(1.0f,new GLColor(0,0.5f,1,1).blue()); assertThrows(IllegalArgumentException.class,()->new GLColor(Float.NaN,0,0,1)); assertThrows(IllegalArgumentException.class,()->new GLColor(0,0,0,1.1f)); } }
