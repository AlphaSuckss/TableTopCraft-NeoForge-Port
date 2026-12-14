package andrews.table_top_craft.util.instancing;

import com.github.andrew0030.pandora_core.modules.instancer.state.PaCoRenderState;
import net.minecraft.client.Minecraft;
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
    /** Pieces at least this many pixels tall use the full model. */
    private static final double FULL_PX = 28;
    /** Pieces at least this many pixels tall use level 1; smaller ones level 2. */
    private static final double MEDIUM_PX = 10;
    /** The shadow map picks as if pieces were this much smaller on screen. */
    private static final double SHADOW_SCALE = 0.5;


    private PieceLod() {
    }

    /**
     * @param distSq      squared distance from the camera to the piece (or the board)
     * @param worldHeight roughly how tall the piece is, in blocks
     */
    public static int select(double distSq, double worldHeight) {
        Minecraft mc = Minecraft.getInstance();
        // Pixels per block at distance 1: half the window height over tan(half the vertical field of view).
        double halfFov = Math.toRadians(mc.options.fov().get()) * 0.5;
        double px = worldHeight * (mc.getWindow().getHeight() * 0.5 / Math.tan(halfFov));
        if (PaCoRenderState.isShadowPass())
            px *= SHADOW_SCALE;
        double pxSq = px * px;
        if (pxSq >= FULL_PX * FULL_PX * distSq) return 0;
        if (pxSq >= MEDIUM_PX * MEDIUM_PX * distSq) return 1;
        return 2;
    }
}
