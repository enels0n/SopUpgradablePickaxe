package net.enelson.sopupgradablepickaxe.utils;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.annotation.Nullable;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;

import de.tr7zw.nbtapi.NBT;
import de.tr7zw.nbtapi.iface.NBTHandler;
import de.tr7zw.nbtapi.iface.ReadWriteNBT;
import de.tr7zw.nbtapi.iface.ReadWriteNBTList;
import de.tr7zw.nbtapi.iface.ReadableNBT;
import de.tr7zw.nbtapi.iface.ReadableNBTList;
import net.enelson.sopli.lib.SopLib;
import net.enelson.sopupgradablepickaxe.SopUpgradablePickaxe;
import net.enelson.sopupgradablepickaxe.users.User;
import net.kyori.adventure.text.Component;

public class Utils {
	public static String color(String input) {
		return SopLib.getInstance() != null ? SopLib.getInstance().getTextUtils().color(input) : input;
	}

	public static String getMMOItem(ItemStack item) {
		if (item == null || item.getType().equals(Material.AIR))
			return null;
		String type = NBT.get(item, nbt -> (String) nbt.getString("MMOITEMS_ITEM_ID"));
		if (type == null || type.equals(""))
			return null;
		return "mmoitems_"+type.toLowerCase();
	}
	
	public static ItemStack damageItem(@Nullable Player player, ItemStack item) {
		int durability = -1;

		if(getMMOItem(item) != null) {
//			DurabilityItem durabilityItem = new DurabilityItem(player, NBTItem.get(item));
//			durabilityItem.decreaseDurability(1);
//			item = durabilityItem.toItem();
			int currentDurability = NBT.get(item, nbt -> (int)nbt.getInteger("MMOITEMS_DURABILITY"));
			final int maxDurability = NBT.get(item, nbt -> (int)nbt.getInteger("MMOITEMS_MAX_DURABILITY"));
			durability = ((currentDurability > 0) ? currentDurability-1 : maxDurability);

			final int dura = durability;
			// РћР±РЅРѕРІР»СЏРµРј РїСЂРѕС‡РЅРѕСЃС‚СЊ РїСЂРµРґРјРµС‚Р°
			NBT.modify(item, nbt -> { nbt.setInteger("MMOITEMS_DURABILITY", dura); });

			// РџРѕР»СѓС‡Р°РµРј РїСЂРµРґРјРµС‚ Рё РµРіРѕ РјРµС‚Р°РґР°РЅРЅС‹Рµ
			ItemMeta meta = item.getItemMeta();
			String loreString = NBT.get(item, nbt -> {
				return (String)nbt.getString("MMOITEMS_DYNAMIC_LORE");
			});
			
	        // РЎРѕР·РґР°РµРј РѕР±СЉРµРєС‚ Gson
	        Gson gson = new Gson();

	        // РћРїСЂРµРґРµР»СЏРµРј С‚РёРї РґР»СЏ List<String>
	        @SuppressWarnings("serial")
			Type listType = new TypeToken<List<String>>() {}.getType();

	        // РџСЂРµРѕР±СЂР°Р·СѓРµРј JSON СЃС‚СЂРѕРєСѓ РІ List<String>
	        List<String> lore = gson.fromJson(loreString, listType);

			// РћР±РЅРѕРІР»СЏРµРј Р»РѕСЂ РґР»СЏ РєР°Р¶РґРѕРіРѕ СЌР»РµРјРµРЅС‚Р°
			for (int i = 0; i < lore.size(); i++) {
			    String updatedLore = lore.get(i)
			            .replace("#dura#", String.valueOf(durability))
			            .replace("#max_dura#", String.valueOf(maxDurability));
			    lore.set(i, color(updatedLore));
			}

			// РЈСЃС‚Р°РЅР°РІР»РёРІР°РµРј РѕР±РЅРѕРІР»РµРЅРЅРѕРµ Р»РѕСЂ РѕР±СЂР°С‚РЅРѕ РІ РјРµС‚Р°РґР°РЅРЅС‹Рµ
			meta.setLore(lore);
			item.setItemMeta(meta);
		}
		else {
			if (item.getItemMeta() instanceof Damageable && ((Damageable) item.getItemMeta()).hasMaxDamage()) {
				Damageable meta = (Damageable)item.getItemMeta();
				meta.setDamage(meta.getDamage()+1);
				durability = meta.getMaxDamage() - meta.getDamage();
				item.setItemMeta(meta);
			}
		}
		
		
		if (durability == 0 && player != null) {
			player.getLocation().getWorld().playSound(player.getLocation(), Sound.ITEM_SHIELD_BREAK, 1.0f, 1.0f);
			item.setAmount(0);
			return null;
		}

		return item;
	}
	
	public static ItemStack getPickaxe(User user) {
		ItemStack item = new ItemStack(Material.DIAMOND_PICKAXE);
		updatePickaxe(item, user);
		NBT.modify(item, nbt ->  {
			nbt.setBoolean("UPGRADABLE_PICKAXE", true);
		});
		return item;
	}
	
	public static void updatePickaxe(ItemStack item, User user) {
		item.addUnsafeEnchantment(Enchantment.UNBREAKING, 1);
		List<String> lore = SopUpgradablePickaxe.getInstance().getConfigs().getStringList("pickaxe.lore");
		for(int x = 0; x < lore.size(); x++ ) {
			lore.set(x, lore.get(x)
					.replace("%token_boost%", user.getSpeed("token_boost")+"")
					.replace("%money_boost%", user.getSpeed("money_boost")+""));
		}
		
		NBT.modifyComponents(item, nbt -> {
		    nbt.setString("minecraft:item_name", SopUpgradablePickaxe.getInstance().getConfigs().getString("pickaxe.name"));
		    nbt.set("minecraft:lore", lore, Utils.STRING_LIST_HANDLER);
		});
		ItemMeta meta = item.getItemMeta();
		/*List<String> lore = new ArrayList<>();
		lore.add("{\"translate\":\"enchantment.minecraft.telekinesis\"}");
		lore.add(ChatColor.translateAlternateColorCodes('&', "&dRight-click &eto upgrade the Pickaxe"));
		lore.add(ChatColor.translateAlternateColorCodes('&', "&f"));
		lore.add(ChatColor.translateAlternateColorCodes('&', "&eToken extra: &ax1.9"));
		lore.add(ChatColor.translateAlternateColorCodes('&', "&eMoney extra: &ax"+user.getSpeed("money_boost")));
		lore.add(ChatColor.translateAlternateColorCodes('&', "&f"));
		meta.setLore(lore);*/
		meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
		item.setItemMeta(meta);
	}
	
	public static boolean checkItem(ItemStack item) {
		if(item == null)
			return false;
		if(!item.getType().equals(Material.DIAMOND_PICKAXE))
			return false;
		
		return NBT.get(item, nbt -> (Boolean) nbt.getBoolean("UPGRADABLE_PICKAXE"));
	}
	
	public static final NBTHandler<List<String>> STRING_LIST_HANDLER = new NBTHandler<List<String>>() {

	    @Override
	    public boolean fuzzyMatch(Object obj) {
	        return obj instanceof List<?> && ((List<?>) obj).stream().allMatch(item -> item instanceof String);
	    }

	    @Override
	    public void set(ReadWriteNBT nbt, String key, List<String> value) {
	        nbt.removeKey(key);
	        ReadWriteNBTList<String> listTag = nbt.getStringList(key);
	        for (String str : value) {
	            listTag.add(str);
	        }
	    }

	    @Override
	    public List<String> get(ReadableNBT nbt, String key) {
	    	ReadableNBTList<String> listTag = nbt.getStringList(key);
	        if (listTag != null) {
	            List<String> value = new ArrayList<>();
	            for (int i = 0; i < listTag.size(); i++) {
	                value.add(listTag.get(i));
	            }
	            return value;
	        }
	        return Collections.emptyList();
	    }

	};
}

