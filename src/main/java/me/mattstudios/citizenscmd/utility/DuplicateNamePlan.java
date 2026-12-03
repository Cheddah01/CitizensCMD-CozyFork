package me.mattstudios.citizenscmd.utility;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Decides which player NPCs {@code /npcmd fixnames} renames. Player NPCs hide their nametag through a
 * scoreboard team entry keyed by their name (at most 16 characters), so two NPCs with the same name fight
 * over one entry and {@code /npc name} stops working on one of them. In each group that shares a name the
 * lowest id keeps it; the others get a free name with a number on the end that fits in 16 characters.
 */
public final class DuplicateNamePlan {

    /** Longest name a player profile, and so a scoreboard entry, can have. */
    public static final int MAX_NAME = 16;

    /** One player NPC: its name as stored (may hold colour codes) and the same name with colours removed. */
    public record Npc(int id, String rawName, String plainName) {}

    public record Rename(int id, String oldName, String newName) {}

    private DuplicateNamePlan() {}

    public static List<Rename> plan(final List<Npc> npcs) {
        final Map<String, List<Npc>> groups = new LinkedHashMap<>();
        final Set<String> taken = new HashSet<>();
        for (final Npc npc : npcs) {
            final String key = key(npc.plainName());
            groups.computeIfAbsent(key, k -> new ArrayList<>()).add(npc);
            taken.add(key);
        }

        final List<Rename> renames = new ArrayList<>();
        for (final List<Npc> group : groups.values()) {
            if (group.size() < 2) {
                continue;
            }
            group.sort(Comparator.comparingInt(Npc::id));
            int number = 2;
            for (final Npc npc : group.subList(1, group.size())) {
                Candidate candidate;
                do {
                    candidate = numbered(npc, number++);
                } while (taken.contains(key(candidate.plain())));
                taken.add(key(candidate.plain()));
                renames.add(new Rename(npc.id(), npc.rawName(), candidate.raw()));
            }
        }
        renames.sort(Comparator.comparingInt(Rename::id));
        return List.copyOf(renames);
    }

    private record Candidate(String raw, String plain) {}

    /** The name with " n" on the end, keeping colour codes when the result still fits in 16 characters. */
    private static Candidate numbered(final Npc npc, final int number) {
        final String suffix = " " + number;
        final String plain = npc.plainName().trim();
        if (plain.length() + suffix.length() <= MAX_NAME) {
            return new Candidate(npc.rawName().trim() + suffix, plain + suffix);
        }
        final String cut = plain.substring(0, Math.max(0, MAX_NAME - suffix.length())).trim() + suffix;
        return new Candidate(cut, cut);
    }

    /** Names that only differ in case, or after the 16th character, still collide. */
    private static String key(final String plainName) {
        final String trimmed = plainName.trim();
        return trimmed.substring(0, Math.min(MAX_NAME, trimmed.length())).toLowerCase(Locale.ROOT);
    }
}
