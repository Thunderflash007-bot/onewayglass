package de.tth.giveglass.manager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class GlassManager {

    private final NamespacedKey typeKey;
    private final NamespacedKey materialKey;
    private final Map<Location, List<UUID>> displayEntityMap;

    public GlassManager(@NotNull Plugin plugin) {
        this.typeKey = new NamespacedKey(plugin, "giveglass_type");
        this.materialKey = new NamespacedKey(plugin, "giveglass_material");
        this.displayEntityMap = new HashMap<>();
    }

    public ItemStack createGiveGlassItem(@NotNull Material backMaterial) {
        ItemStack itemStack = new ItemStack(Material.BARRIER);
        ItemMeta itemMeta = itemStack.getItemMeta();

        itemMeta.displayName(Component.text("Hybrid Glass: " + backMaterial.name(), NamedTextColor.AQUA));
        itemMeta.lore(List.of(
                Component.text("Front: Glass", NamedTextColor.GRAY),
                Component.text("Back: " + backMaterial.name(), NamedTextColor.GRAY)
        ));

        PersistentDataContainer pdc = itemMeta.getPersistentDataContainer();
        pdc.set(typeKey, PersistentDataType.BYTE, (byte) 1);
        pdc.set(materialKey, PersistentDataType.STRING, backMaterial.name());

        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    public boolean isGiveGlassItem(@Nullable ItemStack itemStack) {
        if (itemStack == null || itemStack.getType() != Material.BARRIER || !itemStack.hasItemMeta()) {
            return false;
        }

        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null) {
            return false;
        }

        PersistentDataContainer pdc = itemMeta.getPersistentDataContainer();
        return pdc.has(typeKey, PersistentDataType.BYTE) && pdc.has(materialKey, PersistentDataType.STRING);
    }

    public Optional<Material> getBackMaterial(@Nullable ItemStack itemStack) {
        if (!isGiveGlassItem(itemStack)) {
            return Optional.empty();
        }

        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null) {
            return Optional.empty();
        }

        String materialName = itemMeta.getPersistentDataContainer().get(materialKey, PersistentDataType.STRING);
        if (materialName == null || materialName.isBlank()) {
            return Optional.empty();
        }

        Material material = Material.matchMaterial(materialName, true);
        if (material == null || !material.isBlock() || material.isAir() || material == Material.BARRIER) {
            return Optional.empty();
        }

        return Optional.of(material);
    }

    public void registerDisplays(@NotNull Location location, @NotNull UUID firstDisplayUuid, @NotNull UUID secondDisplayUuid) {
        Location key = toBlockKey(location);
        removeDisplaysAt(key);

        List<UUID> displayUuids = new ArrayList<>(2);
        displayUuids.add(firstDisplayUuid);
        displayUuids.add(secondDisplayUuid);
        displayEntityMap.put(key, displayUuids);
    }

    public boolean hasDisplaysAt(@NotNull Location location) {
        return displayEntityMap.containsKey(toBlockKey(location));
    }

    public void removeDisplaysAt(@NotNull Location location) {
        Location key = toBlockKey(location);
        List<UUID> displayUuids = displayEntityMap.remove(key);
        if (displayUuids == null || displayUuids.isEmpty()) {
            return;
        }

        for (UUID displayUuid : displayUuids) {
            if (displayUuid == null) {
                continue;
            }

            Entity entity = Bukkit.getEntity(displayUuid);
            if (entity == null || entity.getType() != EntityType.BLOCK_DISPLAY) {
                continue;
            }

            entity.remove();
        }
    }

    public void cleanupAllDisplays() {
        List<Location> locations = new ArrayList<>(displayEntityMap.keySet());
        for (Location location : locations) {
            removeDisplaysAt(location);
        }
        displayEntityMap.clear();
    }

    private Location toBlockKey(@NotNull Location location) {
        return location.getBlock().getLocation();
    }
}
