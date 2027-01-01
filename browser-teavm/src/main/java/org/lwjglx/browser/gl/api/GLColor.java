package org.lwjglx.browser.gl.api;
/** Immutable, validated description of a graphics command or resource. */
public record GLColor(float red,float green,float blue,float alpha){ public GLColor { check(red,"red"); check(green,"green"); check(blue,"blue"); check(alpha,"alpha"); } private static void check(float v,String n){ if(!Float.isFinite(v)||v<0.0f||v>1.0f) throw new IllegalArgumentException(n+" must be finite and in [0, 1]"); } }
