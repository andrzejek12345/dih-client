package dih;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class Menu extends Screen {
    public Menu() { super(Text.literal("Dih client")); }

    @Override
    protected void init() {
        int x = width / 2 - 75, y = 40;
        for (Module m : Module.values()) {
            addDrawableChild(ButtonWidget.builder(name(m), b -> {
                DihClient.toggle(m);
                b.setMessage(name(m));
            }).dimensions(x, y, 150, 20).build());
            y += 22;
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("§cSelf Destruct"), b -> {
            DihClient.selfDestruct();
            close();
        }).dimensions(x, y + 6, 150, 20).build());
    }

    private Text name(Module m) {
        return Text.literal(m.label + (m.on ? " §aON" : " §7OFF"));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 20, 0xFFFFFF);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean shouldPause() { return false; }
}
