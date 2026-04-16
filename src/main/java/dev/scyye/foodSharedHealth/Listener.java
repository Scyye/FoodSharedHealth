package dev.scyye.foodSharedHealth;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.ArrayList;
import java.util.List;

public class Listener implements org.bukkit.event.Listener {
	static int health = 2;
	static List<Material> foodsEaten = new ArrayList<>();

	@EventHandler
	public void onPlayerJoin(PlayerJoinEvent event) {
		Player player = event.getPlayer();
		if (player.getAttribute(Attribute.MAX_HEALTH) == null) {
			player.registerAttribute(Attribute.MAX_HEALTH);
		}
		player.getAttribute(Attribute.MAX_HEALTH).setBaseValue(health);
		player.setHealth(Math.min(health, player.getAttribute(Attribute.MAX_HEALTH).getBaseValue()));
	}

	@EventHandler
	public void onPlayerEat(PlayerItemConsumeEvent event) {
		Material foodType = event.getItem().getType();
		if (foodType.isEdible() && !foodsEaten.contains(foodType)) {
			foodsEaten.add(foodType);
			health += 2;

			for (Player player : Bukkit.getOnlinePlayers()) {
				if (player.getAttribute(Attribute.MAX_HEALTH) != null) {
					player.getAttribute(Attribute.MAX_HEALTH).setBaseValue(health);
					player.setHealth(Math.min(player.getHealth() + 2, health));
				}
				player.sendMessage(Component.text(event.getPlayer().getName() + " has eaten " + foodType.name() + "! Hearts increased to " + health/2 + "."));
				player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 4, 4);
			}
		}
	}

	@EventHandler
	public void onPlayerHurt(EntityDamageEvent event) {
		if (!(event.getEntity() instanceof Player player)) return;

		for (Player p : Bukkit.getOnlinePlayers()) {
			if (p.getUniqueId().equals(player.getUniqueId())) continue;

			// Avoid recursive damage calls
			if (event.getCause() == EntityDamageEvent.DamageCause.CUSTOM) continue;

			p.damage(event.getDamage());
		}
	}

	@EventHandler
	public void onPlayerHeal(EntityRegainHealthEvent event) {
		if (!(event.getEntity() instanceof Player player)) return;

		for (Player otherPlayer : Bukkit.getOnlinePlayers()) {
			if (!otherPlayer.getUniqueId().equals(player.getUniqueId())) {
				double newHealth = Math.min(otherPlayer.getHealth() + event.getAmount(), health);
				otherPlayer.setHealth(newHealth);
			}
		}
	}
}
