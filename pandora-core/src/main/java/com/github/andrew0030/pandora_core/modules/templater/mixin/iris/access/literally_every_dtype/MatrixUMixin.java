package com.github.andrew0030.pandora_core.modules.templater.mixin.iris.access.literally_every_dtype;

import com.github.andrew0030.pandora_core.mixin_interfaces.shader.iris.IPaCoPainReducer;
import net.irisshaders.iris.gl.uniform.MatrixUniform;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value = MatrixUniform.class, remap = false)
public class MatrixUMixin implements IPaCoPainReducer {
	@Final @Mutable @Shadow private Matrix4f cachedValue; // final in Iris 1.8
	
	@Override
	public Object pandoraCore$getCachedValue() {
		return cachedValue;
	}
	
	@Override
	public void pandoraCore$setCachedValue(Object object) {
		// Iris 1.8 calls cachedValue.equals/set, so it must never be null; NaN never compares equal, forcing the next upload.
		cachedValue = object == null ? new Matrix4f().zero().m00(Float.NaN) : (Matrix4f) object;
	}
}