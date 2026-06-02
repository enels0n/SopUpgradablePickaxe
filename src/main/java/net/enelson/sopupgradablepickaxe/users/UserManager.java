package net.enelson.sopupgradablepickaxe.users;

import java.util.ArrayList;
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
		if(!SopUpgradablePickaxe.getInstance().getConfigs().getStringList("worlds").contains(user.getPlayer().getWorld().getName().toLowerCase()))
			return;
		
		ItemStack item = Utils.getPickaxe(user);
		if(user.getPlayer().getInventory().addItem(item).size() != 0) {
			ItemStack dropItem = user.getPlayer().getInventory().getItemInMainHand();
			user.getPlayer().getInventory().setItemInMainHand(item);
			user.getPlayer().getWorld().dropItem(user.getPlayer().getLocation(), dropItem);
		}
	}
	
	public void deInitPlayer(User user) {
		for(ItemStack item : user.getPlayer().getInventory()) {
			if(Utils.checkItem(item)) {
				user.getPlayer().getInventory().remove(item);
			}
		}
	}
	
	public void updatePlayer(User user) {
		for(ItemStack item : user.getPlayer().getInventory()) {
			if(Utils.checkItem(item)) {
				item = Utils.getPickaxe(user);
			}
		}
	}
	
	public void deInit() {
		for(User user : users) {
			this.deInitPlayer(user);
		}
	}
}

