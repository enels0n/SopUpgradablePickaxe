package net.enelson.sopupgradablepickaxe.listeners;

import java.util.Iterator;

import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;

import net.enelson.sopupgradablepickaxe.SopUpgradablePickaxe;
import net.enelson.sopupgradablepickaxe.users.User;
import net.enelson.sopupgradablepickaxe.utils.Utils;

public class PreventDropHandler implements Listener {

	@EventHandler
	public void onDrop(PlayerDropItemEvent e) {
		if(e.isCancelled())
			return;
		
		if(Utils.checkItem(e.getItemDrop().getItemStack())) {
			e.setCancelled(true);
			ItemStack test = new ItemStack(Material.AIR);
			if(e.getPlayer().getInventory().addItem(test).size() != 0) {
				User user = SopUpgradablePickaxe.getInstance().getUserManager().getUser(e.getPlayer());
				SopUpgradablePickaxe.getInstance().getUserManager().initPlayer(user);
			}
		}
	}
	
	@EventHandler(priority = EventPriority.LOWEST)
	public void onDeath(PlayerDeathEvent e) {
		Player player = e.getEntity();
		
		if(!player.getGameMode().equals(GameMode.SURVIVAL))
			return;
		
		if(e.getDrops().isEmpty())
			return;
		
		Iterator<ItemStack> it = e.getDrops().iterator();
		while(it.hasNext()) {
			ItemStack item = it.next();
			if(Utils.checkItem(item)) {
				it.remove();
			}
		}
	}
	

	@EventHandler(priority = EventPriority.LOWEST)
	public void onRespawn(PlayerRespawnEvent e) {
		User user = SopUpgradablePickaxe.getInstance().getUserManager().getUser(e.getPlayer());
		if(user == null)
			return;
		
		if(!e.getPlayer().getGameMode().equals(GameMode.SURVIVAL))
			return;
		
		SopUpgradablePickaxe.getInstance().getUserManager().initPlayer(user);
	}

	@EventHandler(priority = EventPriority.HIGHEST)
	public void onInvInteract(InventoryClickEvent e) {
		if(e.isCancelled())
			return;
		if(Utils.checkItem(e.getCurrentItem()) && !e.getInventory().getType().equals(InventoryType.CRAFTING)) {
			e.setCancelled(true);
		}
	}
	
	@EventHandler(priority = EventPriority.MONITOR)
	public void onCraft(PrepareItemCraftEvent e) {
		if(!e.getInventory().getType().equals(InventoryType.CRAFTING))
			return;
		
		for (ItemStack item : e.getInventory()) {
			if(Utils.checkItem(item)) {
				e.getInventory().setResult(null);
			}
		}
	}
}

