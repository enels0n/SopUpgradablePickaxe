package net.enelson.sopupgradablepickaxe.listeners;

import org.bukkit.Bukkit;
import org.bukkit.block.Container;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;

import net.enelson.sopupgradablepickaxe.SopUpgradablePickaxe;
import net.enelson.sopupgradablepickaxe.utils.Utils;

public class RightClickHandler implements Listener {

	private String getRightClickCommand() {
		String command = SopUpgradablePickaxe.getInstance().getConfigs().getString("right-click-command", "").trim();
		if (command.startsWith("/")) {
			command = command.substring(1);
		}
		return command;
	}
	
	@EventHandler
	public void onClick(PlayerInteractEvent e) {
		if(!Utils.checkItem(e.getPlayer().getInventory().getItemInMainHand()))
			return;
		String command = getRightClickCommand();
		if (command.isEmpty()) {
			return;
		}
		if(e.getAction().equals(Action.RIGHT_CLICK_AIR) ||
				(e.getAction().equals(Action.RIGHT_CLICK_BLOCK)
			&& (e.getClickedBlock() == null || !(e.getClickedBlock().getState() instanceof Container)))) {
			Bukkit.dispatchCommand(e.getPlayer(), command);
		}
	}
	
	@EventHandler(priority = EventPriority.HIGHEST)
	public void onInvInteract(InventoryClickEvent e) {
		if(e.isCancelled() || !(e.getWhoClicked() instanceof Player))
			return;
		
		String command = getRightClickCommand();
		if (command.isEmpty()) {
			return;
		}
		if(!Utils.checkItem(e.getCurrentItem()) || !e.getAction().equals(InventoryAction.PICKUP_HALF))
			return;
		
		e.setCancelled(true);
		Bukkit.dispatchCommand(e.getWhoClicked(), command);
	}
}

