package org.lwjglx.browser.gl.api;
import org.junit.jupiter.api.Test;
import java.util.HashSet;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
final class GLTextureTargetTest { @Test void exposesUniqueNonNegativeWebGlTokens(){ Set<Integer> values=new HashSet<>(); for(GLTextureTarget item:GLTextureTarget.values()){ assertTrue(item.value()>=0,item.name()); assertTrue(values.add(item.value()),"duplicate token: "+item.name()); } assertFalse(values.isEmpty()); } }
