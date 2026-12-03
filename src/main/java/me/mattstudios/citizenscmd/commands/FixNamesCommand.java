package me.mattstudios.citizenscmd.commands;

import static me.mattstudios.citizenscmd.utility.Util.HEADER;
import static me.mattstudios.citizenscmd.utility.Util.LEGACY;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;

import dev.triumphteam.cmd.bukkit.annotation.Permission;
import dev.triumphteam.cmd.core.annotation.Optional;
import dev.triumphteam.cmd.core.annotation.SubCommand;
import me.mattstudios.citizenscmd.CitizensCMD;
import me.mattstudios.citizenscmd.utility.DuplicateNamePlan;
import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.npc.NPC;
import net.citizensnpcs.api.npc.NPCRegistry;
import net.citizensnpcs.api.trait.trait.MobType;

/**
 * {@code /npcmd fixnames [confirm]}: finds player NPCs that share a name and renames all but the oldest
 * so each is unique. Shared names break {@code /npc name} on player NPCs, because their hidden nametag
 * lives on a scoreboard entry keyed by name. Without {@code confirm} it only lists the renames.
 */
public class FixNamesCommand extends Npcmd {

    private static final int PREVIEW_LINES = 15;

    private final CitizensCMD plugin;

    public FixNamesCommand(final CitizensCMD plugin) {
        this.plugin = plugin;
    }

    @SubCommand("fixnames")
    @Permission("citizenscmd.fixnames")
    public void fixNames(final CommandSender sender, @Optional final String confirm) {
        final NPCRegistry registry = CitizensAPI.getNPCRegistry();
        final List<DuplicateNamePlan.Npc> players = new ArrayList<>();
        for (final NPC npc : registry) {
            if (npc.getOrAddTrait(MobType.class).getType() != EntityType.PLAYER) {
                continue;
            }
            final String raw = npc.getName();
            players.add(new DuplicateNamePlan.Npc(npc.getId(), raw,
                    ChatColor.stripColor(ChatColor.translateAlternateColorCodes('&', raw))));
        }
        final List<DuplicateNamePlan.Rename> renames = DuplicateNamePlan.plan(players);

        if (renames.isEmpty()) {
            send(sender, "&aAll &f" + players.size() + " &aplayer NPCs already have unique names.");
            return;
        }

        if (!"confirm".equalsIgnoreCase(confirm)) {
            send(sender, "&7Found &f" + renames.size() + " &7player NPC(s) sharing a name with an older NPC:");
            renames.stream().limit(PREVIEW_LINES).forEach(r -> sender.sendMessage(LEGACY.deserialize(
                    "&8 #" + r.id() + " &f" + r.oldName() + " &7-> &f" + r.newName())));
            if (renames.size() > PREVIEW_LINES) {
                sender.sendMessage(LEGACY.deserialize("&8 ...and " + (renames.size() - PREVIEW_LINES) + " more"));
            }
            send(sender, "&7The oldest NPC with each name keeps it. Run &f/npcmd fixnames confirm &7to rename them.");
            return;
        }

        int renamed = 0;
        final List<String> failed = new ArrayList<>();
        for (final DuplicateNamePlan.Rename rename : renames) {
            final NPC npc = registry.getById(rename.id());
            if (npc == null) {
                continue;
            }
            try {
                npc.setName(rename.newName()); // Citizens respawns a spawned player NPC under its new name
                renamed++;
            } catch (RuntimeException e) {
                failed.add("#" + rename.id() + " " + rename.oldName());
                plugin.getLogger().warning("Could not rename NPC " + rename.id() + ": " + e.getMessage());
            }
        }
        registry.saveToStore();
        send(sender, "&aRenamed &f" + renamed + " &aNPC(s). Use &f/npc name &aon any that should still be hidden.");
        if (!failed.isEmpty()) {
            send(sender, "&cCouldn't rename: &f" + String.join("&7, &f", failed) + " &7(see the console).");
        }
    }

    private static void send(final CommandSender sender, final String message) {
        sender.sendMessage(HEADER);
        sender.sendMessage(LEGACY.deserialize(message));
    }
}
