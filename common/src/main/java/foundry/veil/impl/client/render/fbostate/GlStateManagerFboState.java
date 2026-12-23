package foundry.veil.impl.client.render.fbostate;

import com.mojang.blaze3d.platform.GlStateManager;
import org.jetbrains.annotations.ApiStatus;
import org.joml.Vector4i;

@ApiStatus.Internal
public final class GlStateManagerFboState implements FboStateTracker {

    private int readFramebuffer;
    private int drawFramebuffer;

    public void setReadFramebuffer(int readFramebuffer) {
        this.readFramebuffer = readFramebuffer;
    }

    public void setDrawFramebuffer(int drawFramebuffer) {
        this.drawFramebuffer = drawFramebuffer;
    }

    @Override
    public Vector4i getViewport(Vector4i store) {
        return store.set(
                GlStateManager.Viewport.x(),
                GlStateManager.Viewport.y(),
                GlStateManager.Viewport.width(),
                GlStateManager.Viewport.height());
    }

    @Override
    public int getReadFramebuffer() {
        return this.readFramebuffer;
    }

    @Override
    public int getDrawFramebuffer() {
        return this.drawFramebuffer;
    }
}
