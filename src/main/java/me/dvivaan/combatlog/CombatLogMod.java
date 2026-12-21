package me.dvivaan.combatlog;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CombatLogMod implements ModInitializer {
	public static final String MOD_ID = "simplecombatlog";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		System.out.println("Simple Combat Log >> Mod initializing");
		ServerLivingEntityEvents.ALLOW_DAMAGE.register(CombatManager::onDamage);
		ServerTickEvents.END_SERVER_TICK.register(CombatManager::onServerTick);
		ServerPlayerEvents.LEAVE.register(CombatManager::onLeave);
	}


	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
