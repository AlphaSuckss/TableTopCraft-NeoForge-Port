package andrews.table_top_craft.util.instancing;

import com.github.andrew0030.pandora_core.modules.instancer.state.PaCoRenderState;
import andrews.table_top_craft.config.TTCClientConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import org.joml.Matrix4f;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * Port addition: picks how detailed a chess piece mesh to draw in the world, from how tall the piece is on screen.
 * Level 0 is the model as made, 1 and 2 are simplified copies (see ChessPieceModels). Shader packs draw every piece
 * twice (scene and shadow map), and the piece geometry is most of their cost with many boards, so far pieces use the
 * simpler meshes; the shadow map, which has fewer pixels per block than the screen, switches sooner.
 */
@OnlyIn(Dist.CLIENT)
public final class PieceLod {
    public static final int LEVELS = 3;
    /** Pieces at least this many pixels tall use the full model (a board piece: about 11 blocks away at 1080p). */
    private static final double FULL_PX = 12;
    /**
     * Pieces at least this many pixels tall use level 1; smaller ones level 2 (about 13 blocks at 1080p). Level 1 has
     * thin parts that flicker as light streaks when a piece is only a few pixels tall, so it stops here.
     */
    private static final double MEDIUM_PX = 10;
    /** The shadow map picks as if pieces were this much smaller on screen. */
    private static final double SHADOW_SCALE = 0.5;


    private static double lastYScale = 1 / Math.tan(Math.toRadians(70) * 0.5);

    private PieceLod() {
    }

    /**
     * @param distSq      squared distance from the camera to the piece (or the board)
     * @param worldHeight roughly how tall the piece is, in blocks
     */
    public static int select(double distSq, double worldHeight) {
        if (TTCClientConfig.fullDetail()) return 0;
        Minecraft mc = Minecraft.getInstance();
        // Pixels per block at distance 1: half the window height times the projection's y scale (1 / tan(fov / 2)).
        // Read from the scene projection, so sprinting, spyglasses and zoom mods count; the shadow pass has its own
        // orthographic projection and reuses the last scene value.
        double yScale;
        if (PaCoRenderState.isShadowPass()) {
            yScale = lastYScale;
        } else {
            Matrix4f projection = RenderSystem.getProjectionMatrix();
            yScale = projection.m11();
            boolean perspective = projection.m23() != 0 && projection.m33() == 0;
            if (!perspective || !(yScale > 0) || !Float.isFinite(projection.m11()))
                yScale = 1 / Math.tan(Math.toRadians(mc.options.fov().get()) * 0.5);
            lastYScale = yScale;
        }
        double px = worldHeight * mc.getWindow().getHeight() * 0.5 * yScale;
        if (PaCoRenderState.isShadowPass())
            px *= SHADOW_SCALE;
        double pxSq = px * px;
        if (pxSq >= FULL_PX * FULL_PX * distSq) return 0;
        if (pxSq >= MEDIUM_PX * MEDIUM_PX * distSq) return 1;
        return 2;
    }
}
