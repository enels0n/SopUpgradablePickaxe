package net.enelson.sopupgradablepickaxe.listeners;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import org.bukkit.Bukkit;
import org.bukkit.Effect;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDamageAbortEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import me.ogali.blockhardness.events.BlockHardnessBlockInteractEvent;
import me.ogali.blockhardness.events.CustomHardnessBlockBreakEvent;
import me.ogali.blockhardness.player.domain.BreakPlayer;
import net.enelson.sopupgradablepickaxe.SopUpgradablePickaxe;
import net.enelson.sopupgradablepickaxe.users.User;
import net.enelson.sopupgradablepickaxe.utils.Utils;

public class StartBlockBreakHandler implements Listener {

	private final Set<Player> players;

	public StartBlockBreakHandler() {
		this.players = new HashSet<>();
	}

	@EventHandler
	public void onStart(BlockDamageEvent e) {
		Player player = e.getPlayer();
		if(player.getGameMode().equals(GameMode.CREATIVE))
			return;
		Block block = e.getBlock();

		String blockType = block.getType().name().toLowerCase();

		double speed = this.getSpeed(blockType, player);
		if(speed <= 0)
			return;
		

		this.addPlayer(player);
	}

	@EventHandler
	public void onBreaking(BlockHardnessBlockInteractEvent e) {
		Player player = e.getPlayer();
		if(player.getGameMode().equals(GameMode.CREATIVE))
			return;
		
		Block block = e.getBlock();

		String blockType = block.getType().name().toLowerCase();
		
		double speed = this.getSpeed(blockType, player);
		if(speed < 0)
			return;

		if(speed == 0) {
			this.breakBlock(block, player);
			return;
		}
		
		Optional<BreakPlayer> opt = SopUpgradablePickaxe.getInstance().getBlockHardnessPlugin().getBreakPlayerRegistry()
				.getBreakPlayer(player);
		if (opt.isPresent()) {
			BreakPlayer breakPlayer = opt.get();
			breakPlayer.startMining(block, speed, false);
			this.addPlayer(player);
		}
	}

	@EventHandler
	public void onEnd(CustomHardnessBlockBreakEvent e) {
//		if (e.getBlock() != null && e.getBlock().getType() != Material.AIR) {
//			Bukkit.getPluginManager().callEvent(new BlockBreakEvent(e.getBlock(), e.getPlayer()));
//			e.getPlayer().playEffect(e.getBlock().getLocation(), Effect.STEP_SOUND, e.getBlock().getType());
//			e.getBlock().setType(Material.AIR);
//		}
		if (e.getBlock() != null && e.getBlock().getType() != Material.AIR) {
			Block block = e.getBlock();
			Player player = e.getPlayer();

			this.breakBlock(block, player);
		}
		removePlayer(e.getPlayer());
	}

	@EventHandler
	public void onAbort(BlockDamageAbortEvent e) {
		Optional<BreakPlayer> opt = SopUpgradablePickaxe.getInstance().getBlockHardnessPlugin().getBreakPlayerRegistry()
				.getBreakPlayer(e.getPlayer());
		if (opt.isPresent()) {
			BreakPlayer breakPlayer = opt.get();
			if (breakPlayer.getCurrentBlockBeingBroken() != null) {
				breakPlayer.stopMiningAndResetAnimation();
			}
		}
		removePlayer(e.getPlayer());
	}

	private void addPlayer(Player player) {
		players.add(player);
		player.addPotionEffect(new PotionEffect(PotionEffectType.MINING_FATIGUE, -1, 3, false, false, false));
	}

	private void removePlayer(Player player) {
		if (players.remove(player)) {
			player.removePotionEffect(PotionEffectType.MINING_FATIGUE);
		}
	}
	
	private void breakBlock(Block block, Player player) {
		BlockBreakEvent blockBreakEvent = new BlockBreakEvent(block, player);
		Bukkit.getPluginManager().callEvent(blockBreakEvent);

		if (!blockBreakEvent.isCancelled()) {
			Material matertial = block.getType();
//			Bukkit.getScheduler().runTaskLaterAsynchronously(SopUpgradablePickaxe.getInstance(), new Runnable() {
//				@Override
//				public void run() {
					for (Player p : block.getWorld().getPlayers()) {
						if (p.getLocation().distance(block.getLocation()) <= 15 && !p.equals(player)) {
							p.playEffect(block.getLocation(), Effect.STEP_SOUND, matertial);
						}
					}
//				}
//
//			}, 0);
//
//			Bukkit.getScheduler().runTaskLater(SopUpgradablePickaxe.getInstance(), new Runnable() {
//				@Override
//				public void run() {
					block.setType(Material.AIR);
//				}
//
//			}, 0);
		}
	}
	
	private double getSpeed(String block, Player player) {
		YamlConfiguration config = SopUpgradablePickaxe.getInstance().getConfigs();
		if (!config.contains("blocks." + block))
			return -1;
		
		ItemStack item = player.getEquipment().getItemInMainHand();
		if(!Utils.checkItem(item)) {
			return config.getDouble("blocks." + block + ".0.speed");
		}
		
		User user = SopUpgradablePickaxe.getInstance().getUserManager().getUser(player);
		int level = user.getLevel(block);
		if(!config.contains("blocks." + block + "." + level)) {
			level = config.getConfigurationSection("blocks." + block).getKeys(false).size();
		}
		return config.getDouble("blocks." + block + "." + level + ".speed");
	}
}
