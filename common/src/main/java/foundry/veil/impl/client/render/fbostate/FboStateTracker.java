package foundry.veil.impl.client.render.fbostate;

import foundry.veil.mixinhelper.fbostate.client.FboStateGlStateManagerMixinHelper;
import org.jetbrains.annotations.ApiStatus;
import org.joml.Vector4i;

@ApiStatus.Internal
public interface FboStateTracker {

    static FboStateTracker getInstance() {
        return FboStateGlStateManagerMixinHelper.tracker != null ? FboStateGlStateManagerMixinHelper.tracker : RawFboStateTracker.INSTANCE;
    }

    Vector4i getViewport(Vector4i store);

    int getReadFramebuffer();

    int getDrawFramebuffer();
}
