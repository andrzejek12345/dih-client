package dih;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

public class DihClient implements ClientModInitializer {
    private static boolean destroyed;

    @Override
    public void onInitializeClient() {
        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Dih menu", GLFW.GLFW_KEY_RIGHT_SHIFT, "Dih client"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.wasPressed())
                if (!destroyed && mc.currentScreen == null) mc.setScreen(new Menu());
            tick(mc);
        });
        WorldRenderEvents.AFTER_TRANSLUCENT.register(Render::draw);
    }

    static boolean isTarget(Entity e) {
        return e != MinecraftClient.getInstance().player
                && (e instanceof PlayerEntity || e instanceof Monster)
                && e instanceof LivingEntity l && l.isAlive() && !e.isSpectator();
    }

    private static void tick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null || mc.interactionManager == null) return;

        if (Module.KILL_AURA.on && mc.currentScreen == null
                && p.getAttackCooldownProgress(0) >= 1) {
            double range = p.getEntityInteractionRange();
            Entity best = null;
            for (Entity e : mc.world.getEntities()) {
                if (isTarget(e) && p.distanceTo(e) <= range && p.canSee(e)
                        && (best == null || p.distanceTo(e) < p.distanceTo(best))) best = e;
            }
            if (best != null) {
                mc.interactionManager.attackEntity(p, best);
                p.swingHand(Hand.MAIN_HAND);
            }
        }
        if (Module.FLY.on) p.getAbilities().allowFlying = true;
        if (Module.SPRINT.on && p.input.hasForwardMovement()) p.setSprinting(true);
        if (Module.NO_FALL.on && p.fallDistance > 2)
            p.networkHandler.sendPacket(
                    new PlayerMoveC2SPacket.OnGroundOnly(true, p.horizontalCollision));
        if (Module.FULLBRIGHT.on)
            p.addStatusEffect(new StatusEffectInstance(
                    StatusEffects.NIGHT_VISION, 400, 0, false, false));
    }

    static void toggle(Module m) {
        m.on = !m.on;
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        if (m.on || p == null) return;
        if (m == Module.FLY && !p.isCreative() && !p.isSpectator()) {
            p.getAbilities().allowFlying = false;
            p.getAbilities().flying = false;
        }
        if (m == Module.FULLBRIGHT) p.removeStatusEffect(StatusEffects.NIGHT_VISION);
    }

    static void selfDestruct() {
        for (Module m : Module.values()) if (m.on) toggle(m);
        destroyed = true;
    }
}
