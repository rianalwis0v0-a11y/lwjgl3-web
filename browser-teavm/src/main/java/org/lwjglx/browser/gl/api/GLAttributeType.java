package org.lwjglx.browser.gl.api;
/** WebGL 2 numeric token for the corresponding graphics operation. */
public enum GLAttributeType {
 FLOAT(0x1406),
 BYTE(0x1400),
 UNSIGNED_BYTE(0x1401),
 SHORT(0x1402),
 UNSIGNED_SHORT(0x1403),
 INT(0x1404),
 UNSIGNED_INT(0x1405),
 HALF_FLOAT(0x140B),
 private final int value;
 GLAttributeType(int value){this.value=value;}
 /** Returns the WebGL/OpenGL-compatible numeric token. */
 public int value(){return value;}
}
