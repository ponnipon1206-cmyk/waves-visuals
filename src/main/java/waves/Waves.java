package waves;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class Waves implements ClientModInitializer {
    public static LivingEntity target;
    public static long targetTime;
    private boolean wasGround;

    @Override
    public void onInitializeClient() {
        Config.load();
        KeyBinding.Category cat = KeyBinding.Category.create(Identifier.of("waves", "main"));
        KeyBinding menu = key("menu", GLFW.GLFW_KEY_RIGHT_SHIFT, cat);
        KeyBinding swap = key("swap", GLFW.GLFW_KEY_G, cat);
        KeyBinding elytra = key("elytra", GLFW.GLFW_KEY_H, cat);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null) return;
            while (menu.wasPressed()) mc.setScreen(new Menu());
            while (swap.wasPressed()) if (mc.currentScreen == null) Swap.offhand(mc);
            while (elytra.wasPressed()) if (mc.currentScreen == null) Swap.elytra(mc);
            jumpCircle(mc);
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient() && entity instanceof LivingEntity living) {
                target = living;
                targetTime = System.currentTimeMillis();
                if (Config.on("Партиклы удара"))
                    for (int i = 0; i < 14; i++)
                        world.addParticleClient(ParticleTypes.END_ROD, living.getX(), living.getY() + 1, living.getZ(),
                                (Math.random() - .5) * .3, Math.random() * .2, (Math.random() - .5) * .3);
            }
            return ActionResult.PASS;
        });

        HudElementRegistry.addLast(Identifier.of("waves", "hud"), Hud::render);
    }

    private void jumpCircle(MinecraftClient mc) {
        boolean ground = mc.player.isOnGround();
        if (Config.on("Круг прыжка") && wasGround && !ground && mc.player.getVelocity().y > 0)
            for (int i = 0; i < 32; i++) {
                double a = Math.PI * 2 * i / 32;
                mc.world.addParticleClient(ParticleTypes.END_ROD, mc.player.getX() + Math.cos(a) * .6,
                        mc.player.getY(), mc.player.getZ() + Math.sin(a) * .6, Math.cos(a) * .04, 0, Math.sin(a) * .04);
            }
        wasGround = ground;
    }

    private static KeyBinding key(String n, int code, KeyBinding.Category cat) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding("key.waves." + n, InputUtil.Type.KEYSYM, code, cat));
    }
}
