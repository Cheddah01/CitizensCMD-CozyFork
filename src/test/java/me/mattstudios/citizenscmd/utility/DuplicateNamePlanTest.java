package me.mattstudios.citizenscmd.utility;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class DuplicateNamePlanTest {
    private static DuplicateNamePlan.Npc npc(int id, String name) { return new DuplicateNamePlan.Npc(id, name, name.replaceAll("&[0-9a-fk-or]", "")); }
    private static DuplicateNamePlan.Rename rename(int id, String from, String to) { return new DuplicateNamePlan.Rename(id, from, to); }

    @Test
    void uniqueNamesAreLeftAlone() {
        assertTrue(DuplicateNamePlan.plan(List.of(npc(1, "Santa"), npc(2, "Elf"))).isEmpty());
    }

    @Test
    void lowestIdKeepsTheNameAndTheRestAreNumbered() {
        var plan = DuplicateNamePlan.plan(List.of(npc(9, "Santa"), npc(1, "Santa"), npc(4, "Santa"), npc(2, "Elf")));
        assertEquals(List.of(rename(4, "Santa", "Santa 2"), rename(9, "Santa", "Santa 3")), plan);
    }

    @Test
    void caseAndColourDifferencesStillCount() {
        var plan = DuplicateNamePlan.plan(List.of(npc(1, "Santa"), npc(2, "&csanta")));
        assertEquals(List.of(rename(2, "&csanta", "&csanta 2")), plan, "colour codes are kept");
    }

    @Test
    void skipsNumbersAnotherNpcAlreadyUses() {
        var plan = DuplicateNamePlan.plan(List.of(npc(1, "Santa"), npc(2, "Santa"), npc(3, "Santa 2")));
        assertEquals(List.of(rename(2, "Santa", "Santa 3")), plan);
    }

    @Test
    void namesThatOnlyDifferAfter16CharactersCollideAndResultsFit() {
        var plan = DuplicateNamePlan.plan(List.of(npc(1, "Christmas Market North"), npc(2, "Christmas Market South")));
        assertEquals(1, plan.size());
        assertEquals("Christmas Mark 2", plan.get(0).newName());
        assertTrue(plan.get(0).newName().length() <= DuplicateNamePlan.MAX_NAME);
    }
}
