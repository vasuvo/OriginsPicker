package io.vasuvo.originspicker;

import com.starshootercity.AddonLoader;
import com.starshootercity.Origin;
import com.starshootercity.OriginSwapper;
import com.starshootercity.events.PlayerSwapOriginEvent;
import com.starshootercity.events.PlayerSwapOriginEvent.SwapReason;
import com.starshootercity.util.ShortcutUtils;
import java.util.UUID;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * The orb clears every layer (element, race) and opens the picker for the first one. As soon as that is
 * chosen, Origins fills the other empty layers with their defaults, so their picker never opens. While a
 * player is still picking, this plugin turns those defaults down; Origins then asks for the next layer
 * itself, as it does for any player without an origin.
 */
public final class OriginsPickerPlugin extends JavaPlugin implements Listener {

    private static final long NEXT_FORM_DELAY_TICKS = 10L;

    /** On the player, so leaving halfway through doesn't hand them the defaults either. */
    private NamespacedKey pickingKey;
    /** The player whose click is being handled, until the origin they clicked has been set. */
    private UUID clicking;

    @Override
    public void onEnable() {
        pickingKey = new NamespacedKey(this, "picking");
        getServer().getPluginManager().registerEvents(this, this);
    }

    // First, because Origins' own listener teleports the player to spawn for every default it sees
    @EventHandler(priority = EventPriority.LOWEST)
    public void onSwap(PlayerSwapOriginEvent event) {
        Player player = event.getPlayer();
        if (event.getNewOrigin() == null) {
            if (event.getReason() == SwapReason.ORB_OF_ORIGIN) {
                setPicking(player, true);
            }
            return;
        }
        if (!isPicking(player)) {
            return;
        }
        boolean clicked = player.getUniqueId().equals(clicking);
        clicking = null;
        if (event.getReason() == SwapReason.INITIAL && !clicked) {
            event.setNewOrigin(null);
            event.setCancelled(true);
            return;
        }
        getServer().getScheduler().runTask(this, () -> afterChoice(player));
    }

    private void afterChoice(Player player) {
        if (!player.isOnline() || !isPicking(player)) {
            return;
        }
        String next = AddonLoader.getFirstUnselectedLayer(player);
        if (next == null) {
            setPicking(player, false);
        } else if (ShortcutUtils.isBedrockPlayer(player.getUniqueId())) {
            // Origins only asks Java players for the next layer by itself
            getServer().getScheduler().runTaskLater(this, () -> {
                if (player.isOnline() && OriginSwapper.getOrigin(player, next) == null) {
                    OriginSwapper.openOriginSwapper(player, SwapReason.ORB_OF_ORIGIN, 0, 0, next);
                }
            }, NEXT_FORM_DELAY_TICKS);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onClick(InventoryClickEvent event) {
        clicking = event.getWhoClicked().getUniqueId();
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void afterClick(InventoryClickEvent event) {
        clicking = null;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (!isPicking(player)) {
            return;
        }
        String next = AddonLoader.getFirstUnselectedLayer(player);
        if (next == null) {
            setPicking(player, false);
        } else if (ShortcutUtils.isBedrockPlayer(player.getUniqueId())) {
            // A form while a Bedrock client is still loading gets it kicked, so these do get the defaults.
            // With reason PLUGIN, because INITIAL would also send them to spawn.
            for (String layer : AddonLoader.layers) {
                Origin fallback = AddonLoader.getDefaultOrigin(layer);
                if (fallback != null && OriginSwapper.getOrigin(player, layer) == null) {
                    OriginSwapper.setOrigin(player, fallback, SwapReason.PLUGIN, false, layer);
                }
            }
            setPicking(player, false);
        } else {
            // Continue as an orb choice. Origins would reopen it as a first choice and teleport them.
            OriginSwapper.openOriginSwapper(player, SwapReason.ORB_OF_ORIGIN, 0, 0, next);
        }
    }

    private boolean isPicking(Player player) {
        return player.getPersistentDataContainer().has(pickingKey, PersistentDataType.BOOLEAN);
    }

    private void setPicking(Player player, boolean picking) {
        if (picking) {
            player.getPersistentDataContainer().set(pickingKey, PersistentDataType.BOOLEAN, true);
        } else {
            player.getPersistentDataContainer().remove(pickingKey);
        }
    }
}
