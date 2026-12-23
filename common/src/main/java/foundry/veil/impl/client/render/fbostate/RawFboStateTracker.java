package foundry.veil.impl.client.render.fbostate;

import org.jetbrains.annotations.ApiStatus;
import org.joml.Vector4i;
import org.lwjgl.system.MemoryStack;

import java.nio.IntBuffer;

import static org.lwjgl.opengl.GL11C.*;
import static org.lwjgl.opengl.GL30C.GL_DRAW_FRAMEBUFFER_BINDING;
import static org.lwjgl.opengl.GL30C.GL_READ_FRAMEBUFFER_BINDING;

@ApiStatus.Internal
public enum RawFboStateTracker implements FboStateTracker {
    INSTANCE;

    @Override
    public Vector4i getViewport(Vector4i store) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer bufer = stack.mallocInt(4);
            glGetIntegerv(GL_VIEWPORT, bufer);
            return store.set(bufer);
        }
    }

    @Override
    public int getReadFramebuffer() {
        return glGetInteger(GL_READ_FRAMEBUFFER_BINDING);
    }

    @Override
    public int getDrawFramebuffer() {
        return glGetInteger(GL_DRAW_FRAMEBUFFER_BINDING);
    }
}
