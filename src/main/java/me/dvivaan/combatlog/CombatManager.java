package me.dvivaan.combatlog;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;


public class CombatManager {
    public static final Map<Object, Object> COMBAT = new HashMap<>();
    public static boolean onDamage(LivingEntity entity, DamageSource source, float amount){
        if (entity instanceof Player playerHitted && source.getEntity() instanceof Player playerHit && amount > 0) {
            // attacker should be able to put themselves into combat because it's funny
            long expireTime = System.currentTimeMillis()+30000; // 30000 ms / 30s
            if (!COMBAT.containsKey(playerHit.getUUID())){
                playerHit.displayClientMessage(Component.literal("[SCL] ").withStyle(ChatFormatting.RED).append(Component.literal("You are in combat: 30s remaining").withStyle(ChatFormatting.DARK_RED)),false);
                COMBAT.remove(playerHit.getUUID());
                COMBAT.putIfAbsent(playerHit.getUUID(), expireTime);
            }
            if (!COMBAT.containsKey(playerHitted.getUUID())){
                playerHitted.displayClientMessage(Component.literal("[SCL] ").withStyle(ChatFormatting.RED).append(Component.literal("You are in combat: 30s remaining").withStyle(ChatFormatting.DARK_RED)),false);
                COMBAT.remove(playerHitted.getUUID());
                COMBAT.putIfAbsent(playerHitted.getUUID(), expireTime);
            }
            COMBAT.putIfAbsent(playerHitted.getUUID(), expireTime);
            COMBAT.putIfAbsent(playerHit.getUUID(), expireTime);
            playerHitted.displayClientMessage(Component.literal("You are in combat: 30s remaining").withStyle(ChatFormatting.RED), true);
            playerHit.displayClientMessage(Component.literal("You are in combat: 30s remaining").withStyle(ChatFormatting.RED), true);
            System.out.println("SERVER MODERATION INFO >> " + playerHit.getName().getString() + " hit " + playerHitted + ". Combat timer to 30s.");
        }
        return true;
    }
    public static void onServerTick(MinecraftServer server){
        if (COMBAT.isEmpty()) return;
        long ctime = System.currentTimeMillis();
        COMBAT.entrySet().removeIf(entry -> {
            UUID playeruuid= (UUID) entry.getKey();
            long expireTime= (long) entry.getValue();
            long remainingTime=expireTime-ctime;
            ServerPlayer player = server.getPlayerList().getPlayer(playeruuid);
            if (remainingTime <= 0) {
                if (player != null) {
                    player.displayClientMessage(Component.literal("You are out of combat").withStyle(ChatFormatting.GREEN),true);
                    player.displayClientMessage(Component.literal("[SCL] ").withStyle(ChatFormatting.RED).append(Component.literal("You are out of combat.").withStyle(ChatFormatting.GREEN)),false);
                }
                return true;
            } else {
                if (player != null) {
                    player.displayClientMessage(Component.literal("You are in combat: "+remainingTime/1000+"s").withStyle(ChatFormatting.RED),true);
                }
                return false;
            }
        });
    }
    public static void onLeave(ServerPlayer player) {
        if (COMBAT.containsKey(player.getUUID())) {
            ServerLevel world = player.level();
            ExperienceOrb.award(world,player.position(),Math.min(player.totalExperience, 100)); // ~~give full experience when logging out in combat~~ nvm
            player.getInventory().dropAll();
            player.setExperienceLevels(0);
            player.setExperiencePoints(0);
            player.setHealth(0.0F);
            player.level().playSound(null,player.getX(),player.getY(),player.getZ(), SoundEvents.PLAYER_DEATH, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        COMBAT.remove(player.getUUID());
    }
}