package net.enelson.sopupgradablepickaxe.api;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.bukkit.entity.Player;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import net.enelson.sopupgradablepickaxe.SopUpgradablePickaxe;
import net.enelson.sopupgradablepickaxe.users.User;

public class PlaceholderAPI extends PlaceholderExpansion {
	private String PLACEHOLDER_PATTERN = "(level|nextLevel|maxLevel|isMaxLevel|price|nextLevelPrice|speed|nextLevelSpeed)_(\\w+)(?:_(\\d+))?";
	
	@Override
	public boolean canRegister() {
		return true;
	}

	@Override
	public String getAuthor() {
		return "E.NeLsOn";
	}

	@Override
	public String getIdentifier() {
		return "SopUpgradablePickaxe";
	}

	@Override
	public String getPlugin() {
		return null;
	}

	@Override
	public String getVersion() {
		return "1.0.0";
	}

	@Override
	public boolean persist() {
		return true;
	}

	@Override
	public String onPlaceholderRequest(Player player, String identifier) {
        Pattern pattern = Pattern.compile(PLACEHOLDER_PATTERN);
        Matcher matcher = pattern.matcher(identifier);

        if (matcher.matches()) {
            String type = matcher.group(1); // С‚РёРї Р·Р°РїРѕР»РЅРёС‚РµР»СЏ
            String block = matcher.group(2); // РЅР°Р·РІР°РЅРёРµ Р±Р»РѕРєР°
            String level = matcher.group(3); // СѓСЂРѕРІРµРЅСЊ (РјРѕР¶РµС‚ Р±С‹С‚СЊ null)
            
    		if(!SopUpgradablePickaxe.getInstance().getBlockManager().checkBlock(block))
    			return "Unknown block: "+block;
            
    		User user = SopUpgradablePickaxe.getInstance().getUserManager().getUser(player);

            if(type.equals("level")) {
            	return user.getLevel(block)+"";
            }
            
            if(type.equals("nextLevel")) {
    			if(user.getLevel(block) == SopUpgradablePickaxe.getInstance().getBlockManager().getMaxLevel(block))
        			return "-1";
    			return (user.getLevel(block)+1)+"";
            }
            
    		if(type.equals("maxLevel")) {
    			return SopUpgradablePickaxe.getInstance().getBlockManager().getMaxLevel(block)+"";
    		}
    		
    		if(type.equals("isMaxLevel")) {
    			if(user.getLevel(block) == SopUpgradablePickaxe.getInstance().getBlockManager().getMaxLevel(block))
    				return "yes";
    			return "no";
    		}
    		
    		if(type.equals("price")) {
    			int levelInt = user.getLevel(block);
    			if(level != null) {
    				try {
    					levelInt = Integer.parseInt(level);
    				}
    				catch(NumberFormatException ex) {
    					return "Invalid level";
    				}
    			}
    			return SopUpgradablePickaxe.getInstance().getBlockManager().getPrice(block, levelInt)+"";
    		}
    		
    		if(type.equals("nextLevelPrice")) {
    			if(user.getLevel(block) == SopUpgradablePickaxe.getInstance().getBlockManager().getMaxLevel(block))
    				return "-1";
    			return SopUpgradablePickaxe.getInstance().getBlockManager().getPrice(block, user.getLevel(block)+1)+"";
    		}

    		if(type.equals("speed")) {
    			int levelInt = user.getLevel(block);
    			if(level != null) {
    				try {
    					levelInt = Integer.parseInt(level);
    				}
    				catch(NumberFormatException ex) {
    					return "Invalid level";
    				}
    			}
    			return SopUpgradablePickaxe.getInstance().getBlockManager().getSpeed(block, levelInt)+"";
    		}

    		if(type.equals("nextLevelSpeed")) {
    			if(user.getLevel(block) == SopUpgradablePickaxe.getInstance().getBlockManager().getMaxLevel(block))
    				return "-1";
    			return SopUpgradablePickaxe.getInstance().getBlockManager().getSpeed(block, user.getLevel(block)+1)+"";
    		}
        }
        return "Error " + identifier;
	}

	//// %aupgradablepickaxe_level_<block>% 
	//// %aupgradablepickaxe_nextLevel_<block>% 
	//// %aupgradablepickaxe_maxLevel_<block>%
	//// %aupgradablepickaxe_isMaxLevel_<block>%
	//// %aupgradablepickaxe_price_<block>%
	//// %aupgradablepickaxe_price_<block>_<level>%
	//// %aupgradablepickaxe_nextLevelPrice_<block>%
	//// %aupgradablepickaxe_speed_<block>%
	//// %aupgradablepickaxe_speed_<block>_<level>%
	//// %aupgradablepickaxe_nextLevelSpeed_<block>%
}

