package com.github.andrew0030.pandora_core.modules.instancer.mixin.render.sodium;

import com.github.andrew0030.pandora_core.modules.instancer.renderers.backend.InstancingResults;
import net.caffeinemc.mods.sodium.client.render.chunk.RenderSection;
import net.caffeinemc.mods.sodium.client.render.chunk.data.BuiltSectionInfo;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = RenderSection.class, remap = false)
public class RenderSectionMixin implements InstancingResults {
    @Unique public List<BlockEntity> pandoraCore$instancableBlockEntities = List.of();

    @Override
    public void pandoraCore$addInstancer(BlockEntity be) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<BlockEntity> pandoraCore$getAll() {
        return pandoraCore$instancableBlockEntities;
    }

    @Override
    public void pandoraCore$addAll(List<BlockEntity> all) {
        this.pandoraCore$instancableBlockEntities = all;
    }

    @Inject(at = @At("RETURN"), method = "setRenderState")
    private void pandoraCore$postSetRenderState(BuiltSectionInfo info, CallbackInfoReturnable<Boolean> cir) {
        pandoraCore$instancableBlockEntities = ((InstancingResults) info).pandoraCore$getAll();
    }

    @Inject(at = @At("RETURN"), method = "clearRenderState")
    private void pandoraCore$postClearRenderState(CallbackInfoReturnable<Boolean> cir) {
        pandoraCore$instancableBlockEntities = List.of();
    }
}
