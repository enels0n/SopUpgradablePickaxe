package net.enelson.sopupgradablepickaxe.blocks;

import org.bukkit.Bukkit;

import net.enelson.sopupgradablepickaxe.SopUpgradablePickaxe;

public class BlockManager {
	
	private boolean ok;

	public BlockManager() {
		this.ok = true;
		this.checkConfig();
	}
	
	public boolean checkBlock(String block) {
		return SopUpgradablePickaxe.getInstance().getConfigs().contains("blocks."+block);
	}
	
	public int getMaxLevel(String block) {
		if(!this.ok)
			return -1;
		return SopUpgradablePickaxe.getInstance().getConfigs().getConfigurationSection("blocks."+block).getKeys(false).size()-1;
	}
	
	public double getPrice(String block, int level) {
		if(!this.ok)
			return -1;
		return SopUpgradablePickaxe.getInstance().getConfigs().getDouble("blocks."+block+"."+level+".price");
	}
	
	public double getSpeed(String block, int level) {
		if(!this.ok)
			return -1;
		return SopUpgradablePickaxe.getInstance().getConfigs().getDouble("blocks."+block+"."+level+".speed");
	}
	
	public double getDefaultSpeed(String block, int level) {
		if(!this.ok)
			return -1;
		return SopUpgradablePickaxe.getInstance().getConfigs().getDouble("blocks."+block+".0.speed");
	}
	
	public boolean checkConfig() {
		boolean ok = true;
		for(String block : SopUpgradablePickaxe.getInstance().getConfigs().getConfigurationSection("blocks").getKeys(false)) {
			int max = this.getMaxLevel(block)+1;
			if(SopUpgradablePickaxe.getInstance().getConfigs().get("blocks."+block+".0") == null) {
				Bukkit.getLogger().warning("РќРµ СѓСЃС‚Р°РЅРѕРІР»РµРЅРѕ СЃС‚Р°РЅРґР°СЂС‚РЅРѕРµ Р·РЅР°С‡РµРЅРёРµ РґР»СЏ Р±Р»РѕРєР° %block%".replace("%block%", block));
				ok = false;
			}
			
			for(int i = 1; i < max; i++) {
				if(SopUpgradablePickaxe.getInstance().getConfigs().get("blocks."+block+"."+i) == null) {
					Bukkit.getLogger().warning("РџСЂРѕРїСѓС‰РµРЅР° РєРѕРЅС„РёРіСѓСЂР°С†РёСЏ СѓСЂРѕРІРЅСЏ %level% РґР»СЏ Р±Р»РѕРєР° %block%"
							.replace("%block%", block).replace("%level%", i+""));
					ok = false;
					max++;
					continue;
				}
				
				if(SopUpgradablePickaxe.getInstance().getConfigs().get("blocks."+block+"."+i+".speed") == null) {
					Bukkit.getLogger().warning("РџСЂРѕРїСѓС‰РµРЅ РїР°СЂР°РјРµС‚СЂ SPEED РґР»СЏ Р±Р»РѕРєР° %block% Рё СѓСЂРѕРІРЅСЏ %level%"
							.replace("%block%", block).replace("%level%", i+""));
					ok = false;
				}
				
				if(i != 1 && SopUpgradablePickaxe.getInstance().getConfigs().get("blocks."+block+"."+i+".price") == null) {
					Bukkit.getLogger().warning("РџСЂРѕРїСѓС‰РµРЅ РїР°СЂР°РјРµС‚СЂ PRICE РґР»СЏ Р±Р»РѕРєР° %block% Рё СѓСЂРѕРІРЅСЏ %level%"
							.replace("%block%", block).replace("%level%", i+""));
				}
			}
		}
		
		this.ok = ok;
		return ok;
	}
}

