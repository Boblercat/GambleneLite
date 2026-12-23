package io.github.boblercat.gamblenelite.event;

import io.github.boblercat.gamblenelite.Tags;
import io.github.boblercat.gamblenelite.item.ItemSilverArmor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class SilverArmorHandler {

    private static final float REDUCTION_PER_PIECE = 0.08F;

    private SilverArmorHandler() {
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        // The true source is the shooter for arrows, so skeletons count too.
        Entity attacker = event.getSource().getTrueSource();
        if (!(attacker instanceof EntityLivingBase)
                || ((EntityLivingBase) attacker).getCreatureAttribute() != EnumCreatureAttribute.UNDEAD) {
            return;
        }

        int pieces = 0;
        for (ItemStack armor : event.getEntityLiving().getArmorInventoryList()) {
            if (armor.getItem() instanceof ItemSilverArmor) {
                pieces++;
            }
        }
        if (pieces > 0) {
            event.setAmount(event.getAmount() * (1.0F - REDUCTION_PER_PIECE * pieces));
        }
    }

}
