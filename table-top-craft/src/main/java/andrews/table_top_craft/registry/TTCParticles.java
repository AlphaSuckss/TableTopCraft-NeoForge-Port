package andrews.table_top_craft.registry;

import andrews.table_top_craft.particles.ChessShatterParticle;
import andrews.table_top_craft.particles.TinyPoofParticle;
import andrews.table_top_craft.particles.options.ChessShatterParticleOptions;
import andrews.table_top_craft.util.Reference;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public class TTCParticles
{
    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, Reference.MODID);

    public static final DeferredHolder<ParticleType<?>, ParticleType<ChessShatterParticleOptions>> CHESS_SHATTER = PARTICLES.register("chess_shatter", () -> new ParticleType<>(false) {
        @Override
        public MapCodec<ChessShatterParticleOptions> codec()
        {
            return ChessShatterParticleOptions.CODEC;
        }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, ChessShatterParticleOptions> streamCodec()
        {
            return ChessShatterParticleOptions.STREAM_CODEC;
        }
    });
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> TINY_POOF = PARTICLES.register("tiny_poof", () -> new SimpleParticleType(false));

    public static void registerParticles(RegisterParticleProvidersEvent event)
    {
        event.registerSpriteSet(CHESS_SHATTER.get(), ChessShatterParticle.Provider::new);
        event.registerSpriteSet(TINY_POOF.get(), TinyPoofParticle.Provider::new);
    }
}