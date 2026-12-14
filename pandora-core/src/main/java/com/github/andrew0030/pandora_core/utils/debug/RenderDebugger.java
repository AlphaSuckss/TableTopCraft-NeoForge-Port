package com.github.andrew0030.pandora_core.utils.debug;

import org.lwjgl.opengl.GL11;

public class RenderDebugger {
	public static void checkError(String label) {
		int err = GL11.glGetError();
		if (err != 0) {
			System.out.println(label + " " + err);
		}
	}
}
