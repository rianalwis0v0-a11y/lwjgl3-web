package org.lwjglx.browser.gl.api;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
final class GLVertexAttributeTest { @Test void validatesContract(){ assertEquals(3,new GLVertexAttribute(0,3,GLAttributeType.FLOAT,false,12,0).components()); assertThrows(IllegalArgumentException.class,()->new GLVertexAttribute(-1,3,GLAttributeType.FLOAT,false,12,0)); assertThrows(IllegalArgumentException.class,()->new GLVertexAttribute(0,5,GLAttributeType.FLOAT,false,20,0)); } }
