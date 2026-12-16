package aurora;

import aurora.Config.Feature;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;

public class AuroraClient implements ClientModInitializer {
    static LivingEntity target;
    static long targetUntil;
    private int ticks;

    @Override
    public void onInitializeClient() {
        Config.load();
        KeyMapping menu = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.aurora_visuals.menu", InputConstants.KEY_RSHIFT, KeyMapping.Category.MISC));

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("aurora_visuals", "hud"), Hud::render);
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, vanilla -> (g, delta) -> {
            if (Feature.CROSSHAIR.on && Minecraft.getInstance().options.getCameraType().isFirstPerson()) Hud.crosshair(g);
            else vanilla.extractRenderState(g, delta);
        });

        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide() && !player.isSpectator() && entity instanceof LivingEntity living) {
                target = living;
                targetUntil = System.currentTimeMillis() + 4000;
                if (Feature.HIT.on) burst(living);
            }
            return InteractionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.consumeClick()) client.gui.setScreen(new Menu());
            if (client.level == null || client.player == null) {
                target = null;
                return;
            }
            if (client.isPaused()) return;
            ticks++;
            if (target != null && (target.isRemoved() || !target.isAlive() || target.level() != client.level
                    || System.currentTimeMillis() > targetUntil)) target = null;

            DustParticleOptions dust = new DustParticleOptions(Config.rgb(), 0.8f);
            if (Feature.RING.on && target != null) {
                double radius = target.getBbWidth() * 0.9;
                double y = target.getY() + target.getBbHeight() * (0.5 + 0.45 * Math.sin(ticks * 0.15));
                for (int i = 0; i < 8; i++) {
                    double a = ticks * 0.1 + i * Math.PI / 4;
                    client.level.addParticle(dust, target.getX() + Math.cos(a) * radius, y,
                            target.getZ() + Math.sin(a) * radius, 0, 0, 0);
                }
            }
            if (Feature.TRAIL.on && client.player.getDeltaMovement().horizontalDistanceSqr() > 0.003) {
                client.level.addParticle(dust, client.player.getX(), client.player.getY() + 0.1,
                        client.player.getZ(), 0, 0, 0);
            }
        });
    }

    private static void burst(LivingEntity e) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        var random = ThreadLocalRandom.current();
        DustParticleOptions dust = new DustParticleOptions(Config.rgb(), 1.2f);
        for (int i = 0; i < 20; i++) {
            double x = e.getX() + random.nextDouble(-0.6, 0.6);
            double y = e.getY() + random.nextDouble(0.2, e.getBbHeight() + 0.2);
            double z = e.getZ() + random.nextDouble(-0.6, 0.6);
            level.addParticle(dust, x, y, z, 0, 0, 0);
            if (i % 3 == 0) level.addParticle(ParticleTypes.END_ROD, x, y, z,
                    random.nextDouble(-0.1, 0.1), 0.08, random.nextDouble(-0.1, 0.1));
        }
    }
}
