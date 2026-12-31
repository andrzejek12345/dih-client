package dih;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.*;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class Render {
    public static void draw(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) return;
        if (!Module.FULL_BOX.on && !Module.TRACERS.on) return;

        Camera cam = ctx.camera();
        Vec3d c = cam.getPos();
        Matrix4f mat = ctx.matrixStack().peek().getPositionMatrix();
        float delta = ctx.tickCounter().getTickDelta(false);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        if (Module.FULL_BOX.on) {
            BufferBuilder buf = Tessellator.getInstance()
                    .begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
            for (Entity e : mc.world.getEntities()) {
                if (!DihClient.isTarget(e)) continue;
                Vec3d off = e.getLerpedPos(delta).subtract(e.getPos()).subtract(c);
                box(buf, mat, e.getBoundingBox().offset(off), 0x50FF3030);
            }
            end(buf);
        }
        if (Module.TRACERS.on) {
            BufferBuilder buf = Tessellator.getInstance()
                    .begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
            Vec3d from = Vec3d.fromPolar(cam.getPitch(), cam.getYaw());
            for (Entity e : mc.world.getEntities()) {
                if (!DihClient.isTarget(e)) continue;
                Vec3d to = e.getLerpedPos(delta).add(0, e.getHeight() / 2, 0).subtract(c);
                v(buf, mat, from.x, from.y, from.z, 0xFF30FF30);
                v(buf, mat, to.x, to.y, to.z, 0xFF30FF30);
            }
            end(buf);
        }

        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    private static void end(BufferBuilder buf) {
        BuiltBuffer built = buf.endNullable();
        if (built != null) BufferRenderer.drawWithGlobalProgram(built);
    }

    private static void v(BufferBuilder b, Matrix4f m, double x, double y, double z, int color) {
        b.vertex(m, (float) x, (float) y, (float) z).color(color);
    }

    private static void box(BufferBuilder b, Matrix4f m, Box k, int col) {
        double x = k.minX, y = k.minY, z = k.minZ, X = k.maxX, Y = k.maxY, Z = k.maxZ;
        double[][] p = {
            {x,y,z, X,y,z, X,y,Z, x,y,Z}, {x,Y,z, x,Y,Z, X,Y,Z, X,Y,z},
            {x,y,z, x,Y,z, X,Y,z, X,y,z}, {x,y,Z, X,y,Z, X,Y,Z, x,Y,Z},
            {x,y,z, x,y,Z, x,Y,Z, x,Y,z}, {X,y,z, X,Y,z, X,Y,Z, X,y,Z}
        };
        for (double[] f : p)
            for (int i = 0; i < 12; i += 3) v(b, m, f[i], f[i + 1], f[i + 2], col);
    }
}
