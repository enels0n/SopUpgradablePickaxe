package net.enelson.sopupgradablepickaxe.users;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map.Entry;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import net.enelson.sopupgradablepickaxe.SopUpgradablePickaxe;

public class User {
	
	private Player player;
	private HashMap<String, Integer> levels;
	private FileConfiguration config;
	
	User(Player player) {
		this.player = player;
		this.levels = new HashMap<>();
		this.loadConfigs();
		for(String block : this.config.getConfigurationSection("levels").getKeys(false)) {
			this.levels.put(block, this.config.getInt("levels."+block));
		}
	}
	
	public Player getPlayer() {
		return this.player;
	}
	
	public void saveConfig() {
		File file = this.getFile();
		
		for(Entry<String, Integer> level : levels.entrySet()) {
			this.config.set("levels."+level.getKey(), level.getValue());
		}
		
		try {
			this.config.save(file);
		} catch (IOException e) {
		}
	}

	public void loadConfigs() {
		File file = this.getFile();
		this.config = YamlConfiguration.loadConfiguration(file);
	}
	
	private File getFile() {
		String filePath = SopUpgradablePickaxe.getInstance().getDataFolder().getAbsolutePath() + File.separator + "users/"
				+ this.player.getUniqueId().toString() + ".yml";
		File file = new File(filePath);
		if (!file.exists()) {
			try {
				file.createNewFile();
			} catch (IOException e) {
			}
			YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
			cfg.set("name", this.player.getName());
			cfg.set("levels", new HashMap<>());

			try {
				cfg.save(file);
			} catch (IOException e) {
			}
		}
		
		return file;
	}

	public int getLevel(String block) {
		if(!this.levels.containsKey(block)) {
			this.setLevel(block, 0);
		}
		return this.levels.get(block);
	}

	public double getSpeed(String block) {
		return SopUpgradablePickaxe.getInstance().getBlockManager().getSpeed("money_boost", this.getLevel(block));
	}
	
	public void addLevel(String block, int level) {
		this.setLevel(block, this.getLevel(block) + level);
	}
	
	public void addLevel(String block) {
		this.addLevel(block, 1);
	}
	
	public void removeLevel(String block, int level) {
		this.setLevel(block, this.getLevel(block) - level);
	}
	
	public void removeLevel(String block) {
		this.removeLevel(block, 1);
	}
	
	public void setLevel(String block, int level) {
		this.levels.put(block, (level <= 0 ? 0 : level));
		this.saveConfig();
		if(SopUpgradablePickaxe.getInstance().getUserManager() != null)
			SopUpgradablePickaxe.getInstance().getUserManager().updatePlayer(this);
	}
}

