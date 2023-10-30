package fr.akiramc.uhc.profile.info.log;

import org.bukkit.inventory.ItemStack;

import java.util.*;

public abstract class AbstractGameProfileLog {

    private final UUID logId = UUID.randomUUID();

    private final long time;
    private final ItemStack display;

    private final Map<String, PlaceholderLogValue> placeholders = new HashMap<>();

    public AbstractGameProfileLog(long time, ItemStack display) {
        this.time = time;
        this.display = display;
    }

    public UUID getLogId(){
        return this.logId;
    }

    public long getTime(){
        return this.time;
    }

    public ItemStack getDisplay(){
        return this.display;
    }

    public Collection<PlaceholderLogValue> getPlaceholders(){
        return Collections.unmodifiableCollection(this.placeholders.values());
    }

    public void addPlaceholder(PlaceholderLogValue placeholder){
        this.placeholders.put(placeholder.getKey(), placeholder);
    }

    public void removePlaceholder(String key){
        this.placeholders.remove(key);
    }

    public class PlaceholderLogValue {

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
