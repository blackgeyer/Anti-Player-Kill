package org.blackgeyer.antipk;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Base64;

public class Dump {
    private final int id;
    private final String playerName;
    private final String killerName;
    private final String killType;
    private final long timestamp;
    private boolean expired;
    private final String itemsBase64;

    private transient ItemStack[] cachedItems;

    public Dump(int id, String playerName, String killerName, String killType, long timestamp, boolean expired, String itemsBase64) {
        this.id = id;
        this.playerName = playerName;
        this.killerName = killerName;
        this.killType = killType;
        this.timestamp = timestamp;
        this.expired = expired;
        this.itemsBase64 = itemsBase64;
    }

    public static Dump fromPlayer(int id, Player victim, String killerName, String killType) {
        ItemStack[] contents = victim.getInventory().getContents().clone();
        for (int i = 0; i < contents.length; i++) {
            if (contents[i] != null) {
                contents[i] = contents[i].clone();
            }
        }
        String base64 = serializeItems(contents);
        Dump dump = new Dump(id, victim.getName(), killerName, killType, System.currentTimeMillis(), false, base64);
        dump.cachedItems = contents;
        return dump;
    }

    public ItemStack[] getItems() {
        if (cachedItems == null) {
            cachedItems = deserializeItems(itemsBase64);
        }
        return cachedItems;
    }

    public boolean canFitInInventory(Player target) {
        Inventory copy = Bukkit.createInventory(null, 36);
        copy.setStorageContents(target.getInventory().getStorageContents().clone());
        for (ItemStack item : getItems()) {
            if (item == null) continue;
            if (!copy.addItem(item.clone()).isEmpty()) return false;
        }
        return true;
    }

    public void applyToPlayer(Player target) {
        for (ItemStack item : getItems()) {
            if (item == null) continue;
            target.getInventory().addItem(item.clone());
        }
    }

    private static String serializeItems(ItemStack[] items) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             BukkitObjectOutputStream data = new BukkitObjectOutputStream(out)) {
            data.writeObject(items);
            data.flush();
            return Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    private static ItemStack[] deserializeItems(String base64) {
        if (base64 == null || base64.isEmpty()) return new ItemStack[0];
        try (ByteArrayInputStream in = new ByteArrayInputStream(Base64.getDecoder().decode(base64));
             BukkitObjectInputStream data = new BukkitObjectInputStream(in)) {
            return (ItemStack[]) data.readObject();
        } catch (Exception e) {
            e.printStackTrace();
            return new ItemStack[0];
        }
    }

    public int getId() { return id; }
    public String getPlayerName() { return playerName; }
    public String getKillerName() { return killerName; }
    public String getKillType() { return killType; }
    public long getTimestamp() { return timestamp; }
    public boolean isExpired() { return expired; }
    public void setExpired(boolean expired) { this.expired = expired; }
}