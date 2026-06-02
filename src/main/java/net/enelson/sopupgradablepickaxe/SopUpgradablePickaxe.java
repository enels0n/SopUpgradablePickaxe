package net.enelson.sopupgradablepickaxe;

import java.io.File;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.Listener;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import com.google.common.reflect.ClassPath;

import me.ogali.blockhardness.BlockHardnessPlugin;

import net.enelson.sopupgradablepickaxe.api.PlaceholderAPI;
import net.enelson.sopupgradablepickaxe.blocks.BlockManager;
import net.enelson.sopupgradablepickaxe.commands.MainCommand;
import net.enelson.sopupgradablepickaxe.users.UserManager;

public class SopUpgradablePickaxe extends JavaPlugin {

	private static SopUpgradablePickaxe plugin;
	private BlockHardnessPlugin blockHardness;
	private YamlConfiguration config;
	private UserManager userManager;
	private BlockManager blockManager;

	public void onEnable() {
		plugin = this;
		this.reloadConfigs();
		
		this.blockHardness = (BlockHardnessPlugin) getServer().getPluginManager().getPlugin("BlockHardness");
		if (this.blockHardness == null) {
			getLogger().severe("BlockHardness is required. Disabling SopUpgradablePickaxe.");
			getServer().getPluginManager().disablePlugin(this);
			return;
		}
		
		PluginManager pluginManager = Bukkit.getPluginManager();
		try {
			String pac = "net.enelson.sopupgradablepickaxe.listeners";
			for (ClassPath.ClassInfo clazzInfo : ClassPath.from(getClassLoader()).getTopLevelClasses(pac)) {
				Class<?> clazz = Class.forName(clazzInfo.getName());
				if (Listener.class.isAssignableFrom(clazz)) {
					pluginManager.registerEvents((Listener) clazz.getDeclaredConstructor().newInstance(), this);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		this.blockManager = new BlockManager();
		this.userManager = new UserManager();
		
		getCommand("sopupgradablepickaxe").setExecutor(new MainCommand());

		if (getServer().getPluginManager().isPluginEnabled("PlaceholderAPI")) {
			new PlaceholderAPI().register();
		}
	}
	
	public void reloadConfigs() {
		File file = new File(this.getDataFolder(), "config.yml");
		if (!file.exists()) this.saveResource("config.yml", false);
		this.config = YamlConfiguration.loadConfiguration(file);
	}
	
	public YamlConfiguration getConfigs() {
		return this.config;
	}

	public static SopUpgradablePickaxe getInstance() {
		return plugin;
	}

	public BlockHardnessPlugin getBlockHardnessPlugin() {
		return this.blockHardness;
	}
	
	public UserManager getUserManager() {
		return this.userManager;
	}
	
	public BlockManager getBlockManager() {
		return this.blockManager;
	}
	
	public void onDisable() {
		if (this.userManager != null) {
			this.userManager.deInit();
		}
	}
}

