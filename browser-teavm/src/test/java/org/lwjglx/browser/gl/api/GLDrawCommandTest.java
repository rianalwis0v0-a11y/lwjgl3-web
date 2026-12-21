package org.lwjglx.browser.gl.api;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
final class GLDrawCommandTest { @Test void validatesContract(){ assertEquals(3,new GLDrawCommand(GLPrimitive.TRIANGLES,0,3).count()); assertThrows(IllegalArgumentException.class,()->new GLDrawCommand(GLPrimitive.TRIANGLES,-1,3)); } }
