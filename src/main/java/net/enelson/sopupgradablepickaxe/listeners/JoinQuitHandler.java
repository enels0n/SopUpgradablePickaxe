package net.enelson.sopupgradablepickaxe.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import net.enelson.sopupgradablepickaxe.SopUpgradablePickaxe;
import net.enelson.sopupgradablepickaxe.users.User;

public class JoinQuitHandler implements Listener {

	@EventHandler
	public void onJoin(PlayerJoinEvent e) {
		SopUpgradablePickaxe.getInstance().getUserManager().addPlayer(e.getPlayer());
	}
	
	@EventHandler
	public void onQuit(PlayerQuitEvent e) {
		User user = SopUpgradablePickaxe.getInstance().getUserManager().getUser(e.getPlayer());
		if(user == null)
			return;
		
		SopUpgradablePickaxe.getInstance().getUserManager().removePlayer(user);
	}
}

