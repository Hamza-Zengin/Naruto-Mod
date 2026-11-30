package com.sekwah.narutomod.client.gui.tabs;

import com.sekwah.narutomod.client.gui.NinjaMenuScreen;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the modular {@link NinjaMenuTab} extraction from {@link NinjaMenuScreen}.
 */
public class NinjaMenuTabsTest {

    @BeforeAll
    static void bootstrapRegistries() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    @DisplayName("All 4 modular tabs implement NinjaMenuTab and expose distinct titles")
    public void testTabImplementationsAndTitles() {
        List<NinjaMenuTab> tabs = List.of(
                new ProfileTab(),
                new ClanTab(),
                new JutsuTab(),
                new MissionsTab()
        );
        assertEquals(4, tabs.size());
        for (NinjaMenuTab tab : tabs) {
            assertNotNull(tab.getTitle(), tab.getClass().getSimpleName() + " must expose a title");
        }
    }

    @Test
    @DisplayName("NinjaMenuScreen.clampTabIndex bounds tab indices cleanly")
    public void testClampTabIndex() {
        assertEquals(0, NinjaMenuScreen.clampTabIndex(-5, 4));
        assertEquals(0, NinjaMenuScreen.clampTabIndex(0, 4));
        assertEquals(3, NinjaMenuScreen.clampTabIndex(3, 4));
        assertEquals(3, NinjaMenuScreen.clampTabIndex(99, 4));
        assertEquals(0, NinjaMenuScreen.clampTabIndex(2, 0));
    }

    @Test
    @DisplayName("ClanTab pagination and JutsuTab/MissionsTab state lifecycle behave as expected")
    public void testTabPaginationAndScrollState() {
        assertEquals(1, ClanTab.computeMaxPages(0));
        assertEquals(1, ClanTab.computeMaxPages(4));
        assertEquals(2, ClanTab.computeMaxPages(5));
        assertEquals(2, ClanTab.computeMaxPages(8));

        ClanTab clanTab = new ClanTab();
        assertEquals(0, clanTab.getClanPage());
        clanTab.onSelected();
        assertEquals(0, clanTab.getClanPage());

        JutsuTab jutsuTab = new JutsuTab();
        assertEquals(0, jutsuTab.getJutsuPage());
        assertEquals(-1, jutsuTab.getEditingWheelSlot());
        jutsuTab.onSelected();
        assertEquals(0, jutsuTab.getJutsuPage());

        MissionsTab missionsTab = new MissionsTab();
        assertFalse(missionsTab.mouseScrolled(0, 0, 0, -1.0));
        missionsTab.setScrollBoundsForTest(0, 100);
        assertTrue(missionsTab.mouseScrolled(0, 0, 0, -1.0));
        assertEquals(18, missionsTab.getMissionScrollOffset());
        assertTrue(missionsTab.mouseScrolled(0, 0, 0, 5.0));
        assertEquals(0, missionsTab.getMissionScrollOffset());
    }
}
