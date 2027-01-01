package org.lwjglx.browser.gl.api;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
final class GLScissorBoxTest { @Test void validatesContract(){ assertEquals(10,new GLScissorBox(2,3,10,20).width()); assertThrows(IllegalArgumentException.class,()->new GLScissorBox(0,0,1,-1)); } }
