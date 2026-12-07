package me.example.universalsize;

import org.bukkit.*;
import org.bukkit.attribute.*;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.plugin.java.JavaPlugin;
import java.util.regex.*;

public class UniversalSizePlugin extends JavaPlugin implements Listener {

    private static final Pattern P = Pattern.compile(
        "\\{.*Size:\\s*(-?\\d+(?:\\.\\d+)?).*}",
        Pattern.CASE_INSENSITIVE
    );

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler
    public void onCmd(PlayerCommandPreprocessEvent e) {
        String msg = e.getMessage();
        String low = msg.toLowerCase();
        boolean isSummon = low.startsWith("/summon ") || low.startsWith("/minecraft:summon ");
        if (!isSummon) return;

        Matcher m = P.matcher(msg);
        if (!m.find()) return;

        Player p = e.getPlayer();
        if (!p.isOp()) return;

        e.setCancelled(true);

        String[] parts = msg.trim().split("\\s+");
        if (parts.length < 2) {
            p.sendMessage(ChatColor.RED + "Ты забыл написать, кого призывать!");
            return;
        }

        double s = Double.parseDouble(m.group(1));

        EntityType type;
        try {
            type = EntityType.valueOf(parts[1].replace("minecraft:", "").toUpperCase());
        } catch (Exception ex) {
            p.sendMessage(ChatColor.RED + "Эй, такого покемона не существует: " + parts[1] + "! Проверь буквы!");
            return;
        }

        double scale = s < 0
            ? Math.max(0.0625, 1.0 / (Math.abs(s) + 1.0))
            : (s == 0 ? 0.5 : Math.min(16.0, s));

        Entity ent;
        try {
            ent = p.getWorld().spawnEntity(p.getLocation(), type);
        } catch (Exception ex) {
            p.sendMessage(ChatColor.RED + "Не удалось призвать: " + ex.getMessage());
            return;
        }
        if (ent == null) {
            p.sendMessage(ChatColor.RED + "Моб не захотел появляться. Попробуй ещё раз.");
            return;
        }

        if (ent instanceof Slime slime && s >= 1) {
            slime.setSize((int) s);
        } else if (ent instanceof LivingEntity l) {
            AttributeInstance a = l.getAttribute(Attribute.SCALE);
            if (a != null) a.setBaseValue(scale);
        }

        if (scale < 0.5) {
            p.sendMessage(ChatColor.AQUA + "Вжух! Сжали моба до размера атома (x" + String.format("%.2f", scale) + "). Смотри не наступи!");
        } else if (scale > 2.0) {
            p.sendMessage(ChatColor.GOLD + "ОГО! Ты призвал Годзиллу размером x" + String.format("%.1f", scale) + "! Спасайся кто может!");
        } else {
            p.sendMessage(ChatColor.GREEN + "Бабах! Моб готов, идеальный размер: x" + String.format("%.2f", scale) + "!");
        }
    }
}
