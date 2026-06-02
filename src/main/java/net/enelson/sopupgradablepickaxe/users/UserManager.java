package net.enelson.sopupgradablepickaxe.users;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import net.enelson.sopupgradablepickaxe.SopUpgradablePickaxe;
import net.enelson.sopupgradablepickaxe.utils.Utils;

public class UserManager {
	
	List<User> users;
	
	public UserManager() {
		this.users = new ArrayList<>();
		for(Player player : Bukkit.getOnlinePlayers()) {
			this.addPlayer(player);
		}
	}
	
	public User getUser(Player player) {
		return this.users.stream().filter(u -> u.getPlayer().equals(player)).findFirst().orElse(null);
	}
	
	public void addPlayer(Player player) {
		if (this.getUser(player) != null) {
			return;
		}
		User user = new User(player);
		if(player.getGameMode().equals(GameMode.SURVIVAL))
			this.initPlayer(user);
		this.users.add(user);
	}
	
	public void removePlayer(User user) {
		this.deInitPlayer(user);
		this.users.remove(user);
	}
	
	public void initPlayer(User user) {
		this.deInitPlayer(user);
		if(!this.isEnabledWorld(user.getPlayer()))
			return;
		
		ItemStack item = Utils.getPickaxe(user);
		Player player = user.getPlayer();
		ItemStack previousMainHand = player.getInventory().getItemInMainHand();
		if (previousMainHand == null || previousMainHand.getType().isAir()) {
			player.getInventory().setItemInMainHand(item);
			return;
		}
		if(player.getInventory().addItem(item).size() != 0) {
			player.getWorld().dropItem(player.getLocation(), item);
		}
	}
	
	public void deInitPlayer(User user) {
		Iterator<ItemStack> iterator = user.getPlayer().getInventory().iterator();
		while (iterator.hasNext()) {
			ItemStack item = iterator.next();
			if (Utils.checkItem(item)) {
				iterator.remove();
			}
		}
	}
	
	public void updatePlayer(User user) {
		for (int slot = 0; slot < user.getPlayer().getInventory().getSize(); slot++) {
			ItemStack item = user.getPlayer().getInventory().getItem(slot);
			if(Utils.checkItem(item)) {
				user.getPlayer().getInventory().setItem(slot, Utils.getPickaxe(user));
			}
		}
	}

	public boolean isEnabledWorld(Player player) {
		return SopUpgradablePickaxe.getInstance().getConfigs().getStringList("worlds")
				.contains(player.getWorld().getName().toLowerCase());
	}
	
	public void deInit() {
		for(User user : users) {
			this.deInitPlayer(user);
		}
	}
}

