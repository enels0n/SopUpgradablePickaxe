package net.enelson.sopupgradablepickaxe.event;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class PickaxeUpgradeEvent extends Event {

	private static final HandlerList HANDLERS = new HandlerList();

	private final Player player;
	private final int level;

	public PickaxeUpgradeEvent(Player player, int level) {
		this.player = player;
		this.level = level;
	}

	public Player getPlayer() {
		return this.player;
	}

	public int getLevel() {
		return this.level;
	}

	@Override
	public HandlerList getHandlers() {
		return HANDLERS;
	}

	public static HandlerList getHandlerList() {
		return HANDLERS;
	}
}
