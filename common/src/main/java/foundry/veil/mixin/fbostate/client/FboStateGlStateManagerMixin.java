package foundry.veil.mixin.fbostate.client;

import com.mojang.blaze3d.platform.GlStateManager;
import foundry.veil.impl.client.render.fbostate.GlStateManagerFboState;
import foundry.veil.mixinhelper.fbostate.client.FboStateGlStateManagerMixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static org.lwjgl.opengl.GL30C.*;

@Mixin(GlStateManager.class)
public class FboStateGlStateManagerMixin {

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void init(CallbackInfo ci) {
        FboStateGlStateManagerMixinHelper.tracker = new GlStateManagerFboState();
    }

    @Inject(method = "_glBindFramebuffer", at = @At("TAIL"))
    private static void viewport(int target, int framebuffer, CallbackInfo ci) {
        if (target == GL_FRAMEBUFFER || target == GL_READ_FRAMEBUFFER) {
            FboStateGlStateManagerMixinHelper.tracker.setReadFramebuffer(framebuffer);
        }
        if (target == GL_FRAMEBUFFER || target == GL_DRAW_FRAMEBUFFER) {
            FboStateGlStateManagerMixinHelper.tracker.setDrawFramebuffer(framebuffer);
        }
    }
}
