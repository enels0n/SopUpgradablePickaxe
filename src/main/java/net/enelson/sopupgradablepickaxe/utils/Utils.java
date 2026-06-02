package net.enelson.sopupgradablepickaxe.utils;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Function;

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
import de.tr7zw.nbtapi.iface.ReadWriteItemNBT;
import de.tr7zw.nbtapi.iface.ReadableItemNBT;
import de.tr7zw.nbtapi.iface.NBTHandler;
import de.tr7zw.nbtapi.iface.ReadWriteNBT;
import de.tr7zw.nbtapi.iface.ReadWriteNBTList;
import de.tr7zw.nbtapi.iface.ReadableNBT;
import de.tr7zw.nbtapi.iface.ReadableNBTList;
import net.enelson.sopli.lib.SopLib;
import net.enelson.sopupgradablepickaxe.SopUpgradablePickaxe;
import net.enelson.sopupgradablepickaxe.users.User;

public class Utils {

	private static final String MMOITEMS_ITEM_ID = "MMOITEMS_ITEM_ID";
	private static final String MMOITEMS_DURABILITY = "MMOITEMS_DURABILITY";
	private static final String MMOITEMS_MAX_DURABILITY = "MMOITEMS_MAX_DURABILITY";
	private static final String MMOITEMS_DYNAMIC_LORE = "MMOITEMS_DYNAMIC_LORE";
	private static final String UPGRADABLE_PICKAXE = "UPGRADABLE_PICKAXE";

	private Utils() {
	}

	public static String color(String input) {
		return SopLib.getInstance() != null ? SopLib.getInstance().getTextUtils().color(input) : input;
	}

	public static String getMMOItem(ItemStack item) {
		if (item == null || item.getType() == Material.AIR) {
			return null;
		}

		String type = NBT.get(item, (Function<ReadableItemNBT, String>) nbt -> nbt.getString(MMOITEMS_ITEM_ID));
		if (type == null || type.isBlank()) {
			return null;
		}

		return "mmoitems_" + type.toLowerCase(Locale.ROOT);
	}

	public static ItemStack damageItem(@Nullable Player player, @Nullable ItemStack item) {
		if (item == null || item.getType() == Material.AIR) {
			return null;
		}

		int durability = -1;

		if (getMMOItem(item) != null) {
			int currentDurability = NBT.get(item, (Function<ReadableItemNBT, Integer>) nbt -> nbt.getInteger(MMOITEMS_DURABILITY));
			final int maxDurability = NBT.get(item, (Function<ReadableItemNBT, Integer>) nbt -> nbt.getInteger(MMOITEMS_MAX_DURABILITY));
			durability = currentDurability > 0 ? currentDurability - 1 : maxDurability;

			final int updatedDurability = durability;
			NBT.modify(item, (Consumer<ReadWriteItemNBT>) nbt -> nbt.setInteger(MMOITEMS_DURABILITY, updatedDurability));

			ItemMeta meta = item.getItemMeta();
			List<String> lore = parseDynamicLore(NBT.get(item, (Function<ReadableItemNBT, String>) nbt -> nbt.getString(MMOITEMS_DYNAMIC_LORE)));
			if (meta != null && !lore.isEmpty()) {
				for (int i = 0; i < lore.size(); i++) {
					String updatedLore = lore.get(i)
							.replace("#dura#", String.valueOf(durability))
							.replace("#max_dura#", String.valueOf(maxDurability));
					lore.set(i, color(updatedLore));
				}
				meta.setLore(lore);
				item.setItemMeta(meta);
			}
		} else if (item.getItemMeta() instanceof Damageable damageable && damageable.hasMaxDamage()) {
			damageable.setDamage(damageable.getDamage() + 1);
			durability = damageable.getMaxDamage() - damageable.getDamage();
			item.setItemMeta(damageable);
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
		NBT.modify(item, (Consumer<ReadWriteItemNBT>) nbt -> nbt.setBoolean(UPGRADABLE_PICKAXE, true));
		return item;
	}

	public static void updatePickaxe(ItemStack item, User user) {
		item.addUnsafeEnchantment(Enchantment.UNBREAKING, 1);

		List<String> lore = new ArrayList<>(SopUpgradablePickaxe.getInstance().getConfigs().getStringList("pickaxe.lore"));
		for (int i = 0; i < lore.size(); i++) {
			lore.set(i, lore.get(i)
					.replace("%token_boost%", String.valueOf(user.getSpeed("token_boost")))
					.replace("%money_boost%", String.valueOf(user.getSpeed("money_boost"))));
		}

		NBT.modifyComponents(item, nbt -> {
			nbt.setString("minecraft:item_name",
					SopUpgradablePickaxe.getInstance().getConfigs().getString("pickaxe.name", ""));
			nbt.set("minecraft:lore", lore, STRING_LIST_HANDLER);
		});

		ItemMeta meta = item.getItemMeta();
		if (meta != null) {
			meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
			item.setItemMeta(meta);
		}
	}

	public static boolean checkItem(ItemStack item) {
		if (item == null || item.getType() != Material.DIAMOND_PICKAXE) {
			return false;
		}

		return NBT.get(item, (Function<ReadableItemNBT, Boolean>) nbt -> nbt.getBoolean(UPGRADABLE_PICKAXE));
	}

	private static List<String> parseDynamicLore(@Nullable String loreString) {
		if (loreString == null || loreString.isBlank()) {
			return Collections.emptyList();
		}

		Gson gson = new Gson();
		Type listType = new TypeToken<List<String>>() {}.getType();
		List<String> lore = gson.fromJson(loreString, listType);
		return lore != null ? lore : Collections.emptyList();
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
