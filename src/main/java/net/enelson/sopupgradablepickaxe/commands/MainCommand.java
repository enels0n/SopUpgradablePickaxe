package net.enelson.sopupgradablepickaxe.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import net.enelson.sopupgradablepickaxe.SopUpgradablePickaxe;
import net.enelson.sopupgradablepickaxe.event.PickaxeUpgradeEvent;
import net.enelson.sopupgradablepickaxe.users.User;
import net.enelson.sopupgradablepickaxe.utils.Utils;

public class MainCommand implements CommandExecutor {

	@Override
	public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
		if(!sender.hasPermission("sopupgradablepickaxe.admin"))
			return true;
		
		if(args.length > 0) {
			if(args[0].equalsIgnoreCase("reload")) {
				SopUpgradablePickaxe.getInstance().reloadConfigs();
				if(SopUpgradablePickaxe.getInstance().getBlockManager().checkConfig())
					sender.sendMessage(Utils.color("&aThe plugin has been reloaded."));
				else
					sender.sendMessage(Utils.color("&cThe config file contains errors! Check the console."));
				return true;
			}
			
			if(args[0].equalsIgnoreCase("addLevel")
				|| args[0].equalsIgnoreCase("removeLevel")
				|| args[0].equalsIgnoreCase("setLevel")) {
				
				if(args.length < 3 || args.length > 4 || (args.length != 4 && args[0].equalsIgnoreCase("setLevel"))) {
					this.sendHelp(sender);
					return true;
				}
				
				Player player = Bukkit.getPlayer(args[1]);
				if(player == null) {
					sender.sendMessage(Utils.color("&cThis player is not online."));
					return true;
				}
				
				int level = 1;
				if(args.length == 4) {
					try {
						level = Integer.parseInt(args[3]);
					}
					catch(NumberFormatException ex) {
						if(args[0].equalsIgnoreCase("setLevel")) {
							sender.sendMessage(Utils.color("&cThe level must be numeric."));
							return true;
						}
					}
				}
				
				String block = args[2].toLowerCase();
				
				if(!SopUpgradablePickaxe.getInstance().getBlockManager().checkBlock(block)) {
					sender.sendMessage(Utils.color("&cThis block is missing from the configuration."));
					return true;
				}
				
				User user = SopUpgradablePickaxe.getInstance().getUserManager().getUser(player);
				int oldLevel = user.getLevel(block);
				
				if(args[0].equalsIgnoreCase("addLevel")) {
					user.addLevel(block, level);
				}
				else if(args[0].equalsIgnoreCase("removeLevel")) {
					user.removeLevel(block, level);
				}
				else if(args[0].equalsIgnoreCase("setLevel")) {
					user.setLevel(block, level);
				}

				int newLevel = user.getLevel(block);
				if(newLevel > oldLevel) {
					Bukkit.getPluginManager().callEvent(new PickaxeUpgradeEvent(player, newLevel));
				}
				sender.sendMessage(Utils.color("&aThe player's level has been changed. &7(" + block + ": " + oldLevel + " -> " + newLevel + ")"));
				return true;
			}
		}
		
		this.sendHelp(sender);
		return false;
	}
	
	private void sendHelp(CommandSender sender) {
		sender.sendMessage(Utils.color("&e/sopupgradablepickaxe addLevel <player> <block> [level]"));
		sender.sendMessage(Utils.color("&e/sopupgradablepickaxe removeLevel <player> <block> [level]"));
		sender.sendMessage(Utils.color("&e/sopupgradablepickaxe setLevel <player> <block> <level>"));
	}
}

