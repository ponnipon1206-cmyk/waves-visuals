package waves;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.*;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;

public class Swap {
    public static final String[] NAMES = {"Тотем / Голова (сфера)", "Тотем / Щит", "Тотем / Золотое яблоко"};
    private static final Item[] SECOND = {Items.PLAYER_HEAD, Items.SHIELD, Items.GOLDEN_APPLE};

    public static void offhand(MinecraftClient mc) {
        Item second = SECOND[Math.floorMod(Config.swapMode, SECOND.length)];
        Item want = mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING) ? second : Items.TOTEM_OF_UNDYING;
        int slot = find(mc, want);
        if (slot < 0) { msg(mc, "Нет предмета для свапа"); return; }
        click(mc, slot, 40, SlotActionType.SWAP);
    }

    public static void elytra(MinecraftClient mc) {
        boolean wearing = mc.player.playerScreenHandler.getSlot(6).getStack().isOf(Items.ELYTRA);
        int slot = wearing ? find(mc, Items.NETHERITE_CHESTPLATE) : find(mc, Items.ELYTRA);
        if (slot < 0 && wearing) slot = find(mc, Items.DIAMOND_CHESTPLATE);
        if (slot < 0) { msg(mc, "Нет элитры/нагрудника"); return; }
        click(mc, slot, 0, SlotActionType.PICKUP);
        click(mc, 6, 0, SlotActionType.PICKUP);
        click(mc, slot, 0, SlotActionType.PICKUP);
    }

    // слоты 9..44: инвентарь и хотбар
    private static int find(MinecraftClient mc, Item item) {
        for (int i = 9; i <= 44; i++)
            if (mc.player.playerScreenHandler.getSlot(i).getStack().isOf(item)) return i;
        return -1;
    }

    private static void click(MinecraftClient mc, int slot, int button, SlotActionType type) {
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, slot, button, type, mc.player);
    }

    private static void msg(MinecraftClient mc, String s) { mc.player.sendMessage(Text.literal("§7[Waves] " + s), true); }
}
