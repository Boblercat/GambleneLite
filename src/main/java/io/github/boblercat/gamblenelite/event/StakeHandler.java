package io.github.boblercat.gamblenelite.event;

import io.github.boblercat.gamblenelite.Tags;
import io.github.boblercat.gamblenelite.init.ModItems;
import io.github.boblercat.gamblenelite.stake.StakeData;
import io.github.boblercat.gamblenelite.stake.StakeInstance;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatList;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Calls the hooks of every stake on a player's gear. Stakes never register events themselves. */
@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class StakeHandler {

    private static final EntityEquipmentSlot[] GEAR_SLOTS = EntityEquipmentSlot.values();

    /** Only touched by the server thread. */
    private static final Map<UUID, GearSnapshot> SNAPSHOTS = new HashMap<>();

    private StakeHandler() {
    }

    /** Low priority, so stakes see the damage after bonuses such as the silver one. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingHurt(LivingHurtEvent event) {
        DamageSource source = event.getSource();
        Entity attacker = source.getTrueSource();
        if (!(attacker instanceof EntityPlayer) || attacker.world.isRemote) {
            return;
        }
        // Leaves out Thorns and other damage that does not come from the held item.
        if (!"player".equals(source.getDamageType()) && !source.isProjectile()) {
            return;
        }

        EntityPlayer player = (EntityPlayer) attacker;
        ItemStack weapon = player.getHeldItemMainhand();
        // A book only carries stakes. They do nothing until they are on an item.
        if (weapon.getItem() == ModItems.STAKED_BOOK) {
            return;
        }
        float amount = event.getAmount();
        for (StakeInstance instance : StakeData.getStakes(weapon)) {
            amount = instance.stake.modifyDamageDealt(weapon, player, event.getEntityLiving(), instance.level, amount);
        }
        event.setAmount(amount);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingDamage(LivingDamageEvent event) {
        if (!(event.getEntityLiving() instanceof EntityPlayer) || event.getEntityLiving().world.isRemote) {
            return;
        }

        EntityPlayer player = (EntityPlayer) event.getEntityLiving();
        float amount = event.getAmount();
        for (ItemStack armor : player.getArmorInventoryList()) {
            for (StakeInstance instance : StakeData.getStakes(armor)) {
                amount = instance.stake.modifyDamageTaken(armor, player, event.getSource(), instance.level, amount);
            }
        }
        event.setAmount(amount);
    }

    /**
     * 1.12.2 has no event for lost durability, so this compares each held and worn item with the last tick.
     *
     * <p>It checks the remembered item even if it has just left its slot. Otherwise switching items right after a hit
     * would skip the stakes.
     */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.world.isRemote) {
            return;
        }
        GearSnapshot snapshot = SNAPSHOTS.computeIfAbsent(event.player.getUniqueID(), id -> new GearSnapshot());
        for (int i = 0; i < GEAR_SLOTS.length; i++) {
            applyDurabilityHooks(event.player, snapshot.stacks[i], snapshot.damages[i]);
        }
        // Remembered after all corrections, so a correction never counts as new damage.
        for (int i = 0; i < GEAR_SLOTS.length; i++) {
            ItemStack stack = event.player.getItemStackFromSlot(GEAR_SLOTS[i]);
            snapshot.stacks[i] = stack;
            snapshot.damages[i] = stack.getItemDamage();
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        SNAPSHOTS.remove(event.player.getUniqueID());
    }

    private static void applyDurabilityHooks(EntityPlayer player, ItemStack stack, int oldDamage) {
        if (stack.isEmpty() || !stack.isItemStackDamageable()) {
            return;
        }
        int lost = stack.getItemDamage() - oldDamage;
        if (lost <= 0) {
            return;
        }

        int newLost = lost;
        for (StakeInstance instance : StakeData.getStakes(stack)) {
            newLost = instance.stake.modifyDurabilityLoss(stack, player, instance.level, newLost);
        }
        if (newLost == lost) {
            return;
        }

        int newDamage = oldDamage + Math.max(newLost, 0);
        if (newDamage > stack.getMaxDamage()) {
            breakItem(player, stack);
        } else {
            stack.setItemDamage(newDamage);
        }
    }

    /** Same steps as the end of ItemStack.damageItem, which cannot be used because Unbreaking would apply again. */
    private static void breakItem(EntityPlayer player, ItemStack stack) {
        Item item = stack.getItem();
        player.renderBrokenItemStack(stack);
        stack.shrink(1);
        StatBase breakStat = StatList.getObjectBreakStats(item);
        if (breakStat != null) {
            player.addStat(breakStat);
        }
        stack.setItemDamage(0);
    }

    /** What a player had in each gear slot at the end of the last tick. */
    private static final class GearSnapshot {

        private final ItemStack[] stacks = new ItemStack[GEAR_SLOTS.length];
        private final int[] damages = new int[GEAR_SLOTS.length];

        private GearSnapshot() {
            Arrays.fill(stacks, ItemStack.EMPTY);
        }

    }

}
