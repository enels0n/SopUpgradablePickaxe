package net.enelson.sopupgradablepickaxe.listeners;

import org.bukkit.GameMode;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerGameModeChangeEvent;

import net.enelson.sopupgradablepickaxe.SopUpgradablePickaxe;
import net.enelson.sopupgradablepickaxe.users.User;

public class ChangeGMAndWorldEvent implements Listener {
	
	@EventHandler
	public void onGamemodeChange(PlayerGameModeChangeEvent e) {
		if(e.isCancelled())
			return;
		
		User user = SopUpgradablePickaxe.getInstance().getUserManager().getUser(e.getPlayer());
		if(user == null)
			return;
			
		if(e.getNewGameMode().equals(GameMode.SURVIVAL)) {
			SopUpgradablePickaxe.getInstance().getUserManager().initPlayer(user);
		}
		else {
			SopUpgradablePickaxe.getInstance().getUserManager().deInitPlayer(user);
		}
	}
	
	@EventHandler
	public void onWorldChange(PlayerChangedWorldEvent e) {
		User user = SopUpgradablePickaxe.getInstance().getUserManager().getUser(e.getPlayer());
		if(user == null)
			return;
		
		if(SopUpgradablePickaxe.getInstance().getUserManager().isEnabledWorld(e.getPlayer())) {
			SopUpgradablePickaxe.getInstance().getUserManager().initPlayer(user);
		}
		else {
			SopUpgradablePickaxe.getInstance().getUserManager().deInitPlayer(user);
		}
	}
}

