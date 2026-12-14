package andrews.table_top_craft.particles.options;

import andrews.table_top_craft.registry.TTCParticles;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** NeoForge port: 1.20.5 replaced ParticleOptions.Deserializer and writeToNetwork with a map codec and a stream codec. */
public class ChessShatterParticleOptions implements ParticleOptions
{
    // Colors
    private final int red;
    private final int green;
    private final int blue;
    // Codecs
    public static final MapCodec<ChessShatterParticleOptions> CODEC = RecordCodecBuilder.mapCodec((builder) -> builder.group(
        Codec.INT.fieldOf("red").forGetter(ChessShatterParticleOptions::getRed),
        Codec.INT.fieldOf("green").forGetter(ChessShatterParticleOptions::getGreen),
        Codec.INT.fieldOf("blue").forGetter(ChessShatterParticleOptions::getBlue)
    ).apply(builder, ChessShatterParticleOptions::new));
    public static final StreamCodec<ByteBuf, ChessShatterParticleOptions> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.INT, ChessShatterParticleOptions::getRed,
        ByteBufCodecs.INT, ChessShatterParticleOptions::getGreen,
        ByteBufCodecs.INT, ChessShatterParticleOptions::getBlue,
        ChessShatterParticleOptions::new
    );

    public ChessShatterParticleOptions(int red, int green, int blue)
    {
        this.red = red;
        this.green = green;
        this.blue = blue;
    }

    @Override
    public ParticleType<?> getType()
    {
        return TTCParticles.CHESS_SHATTER.get();
    }

    public int getRed()
    {
        return red;
    }

    public int getGreen()
    {
        return green;
    }

    public int getBlue()
    {
        return blue;
    }
}
