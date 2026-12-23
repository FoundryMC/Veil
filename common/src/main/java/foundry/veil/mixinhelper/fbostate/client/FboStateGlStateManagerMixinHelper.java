package foundry.veil.mixinhelper.fbostate.client;

import foundry.veil.impl.client.render.fbostate.GlStateManagerFboState;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

@ApiStatus.Internal
public final class FboStateGlStateManagerMixinHelper {

    @Nullable
    public static GlStateManagerFboState tracker;

    private FboStateGlStateManagerMixinHelper() {
    }
}
