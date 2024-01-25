package fr.akiramc.uhc.log;

import org.bukkit.inventory.ItemStack;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public abstract class AbstractLog {
    private final UUID logId = UUID.randomUUID();

    private final long time;
    private final ItemStack display;
    private final boolean announce;
    private final String announceMessage;

    private final Map<String, PlaceholderLogValue> placeholders = new HashMap<>();

    public AbstractLog(long time, ItemStack display) {
        this.time = time;
        this.display = display;
        this.announce = false;
        this.announceMessage = null;
    }

    public AbstractLog(long time, ItemStack display, String announceMessage) {
        this.time = time;
        this.display = display;
        this.announce = true;
        this.announceMessage = announceMessage;
    }

    public UUID getLogId() {
        return this.logId;
    }

    public long getTime() {
        return this.time;
    }

    public ItemStack getDisplay() {
        return this.display;
    }

    public boolean isAnnounce() {
        return announce;
    }

    public String getAnnounceMessage() {
        return announceMessage;
    }

    public Collection<PlaceholderLogValue> getPlaceholders() {
        return this.placeholders.values();
    }

    public void addPlaceholder(PlaceholderLogValue placeholder) {
        this.placeholders.put(placeholder.getKey(), placeholder);
    }

    public void removePlaceholder(String key) {
        this.placeholders.remove(key);
    }

    public static class PlaceholderLogValue {
        private final String key;
        private final String name;
        private final String value;

        public PlaceholderLogValue(String key, String name, String value) {
            this.key = key;
            this.name = name;
            this.value = value;
        }

        public String getKey() {
            return key;
        }

        public String getName() {
            return name;
        }

        public String getValue() {
            return value;
        }
    }
}
