package andrews.table_top_craft.util.shader_compat;

import java.util.concurrent.atomic.AtomicBoolean;

/** NeoForge port: OptiFine does not exist on NeoForge, and Oculus is replaced by Iris itself. */
public class ShaderCompatHandler
{
    private static final AtomicBoolean IRIS_LOADED = new AtomicBoolean(false);

    public static void initIrisCompat()
    {
        ShaderCompatHandler.IRIS_LOADED.set(true);
        ShaderCompatOculus.init();
    }

    /**
     * @return Whether there are any active Shaders
     */
    public static boolean isShaderActive()
    {
        if(ShaderCompatHandler.IRIS_LOADED.get())
            return ShaderCompatOculus.isShaderLoaded();
        return false;
    }
}
