package io.github.boblercat.gamblenelite.event;

import io.github.boblercat.gamblenelite.Tags;
import io.github.boblercat.gamblenelite.item.IMetalTool;
import io.github.boblercat.gamblenelite.item.ToolMetal;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Silver tools deal extra damage to undead, like Smite II.
 *
 * <p>The hurt event alone cannot tell a direct hit from a sword sweep, and by then the attack cooldown has been
 * reset. So the attack event, which fires just before it, remembers the target and how charged the swing was.
 */
@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class SilverToolHandler {

    private static final float UNDEAD_BONUS = 5.0F;
    private static final int NONE = -1;

    // Only touched by the server thread. Entity IDs, so no entity is kept in memory.
    private static int attackerId = NONE;
    private static int targetId = NONE;
    private static float charge;

    private SilverToolHandler() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onAttack(AttackEntityEvent event) {
        EntityPlayer player = event.getEntityPlayer();
        if (player.world.isRemote) {
            return;
        }
        attackerId = NONE;
        targetId = NONE;
        if (isSilverTool(player.getHeldItemMainhand().getItem())) {
            attackerId = player.getEntityId();
            targetId = event.getTarget().getEntityId();
            // Vanilla scales Smite by this same value.
            charge = player.getCooledAttackStrength(0.5F);
        }
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        Entity attacker = event.getSource().getImmediateSource();
        if (!(attacker instanceof EntityPlayer) || attacker.world.isRemote
                || !"player".equals(event.getSource().getDamageType())
                || attacker.getEntityId() != attackerId
                || event.getEntityLiving().getEntityId() != targetId) {
            return;
        }
        attackerId = NONE;
        targetId = NONE;
        if (event.getEntityLiving().getCreatureAttribute() == EnumCreatureAttribute.UNDEAD) {
            event.setAmount(event.getAmount() + UNDEAD_BONUS * charge);
        }
    }

    private static boolean isSilverTool(Item item) {
        return item instanceof IMetalTool && ((IMetalTool) item).getMetal() == ToolMetal.SILVER;
    }

}
