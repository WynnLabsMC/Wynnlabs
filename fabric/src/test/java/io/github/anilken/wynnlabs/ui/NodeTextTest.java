package io.github.anilken.wynnlabs.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class NodeTextTest {

    @Test
    void aNodesMaterialDropsTheWordOnlyTheNodeHas() {
        assertEquals("Silver Ingot", NodeText.item("Silver", "Ingot"));
        assertEquals("Gylia Meat", NodeText.item("Gylia Fish", "Meat"));
        assertEquals("Gylia Oil", NodeText.item("Gylia Fish", "Oil"));
        assertEquals("Decay Grains", NodeText.item("Decay Roots", "Grains"));
        assertEquals("Molten Meat", NodeText.item("Molten Eel", "Meat"));
        assertEquals("Starfish Oil", NodeText.item("Starfish", "Oil"));
        assertEquals("Dernic Paper", NodeText.item("Dernic Tree", "Paper"));
    }

    @Test
    void aNodeOverYourLevelStillNamesItsMaterials() {
        assertEquals(java.util.List.of("String", "Grains"), NodeText.materials("Decay Roots §c✖ Farming Lv. Min: §f70 Equipped Tool: Scythe"));
        assertEquals(java.util.List.of("Oil", "Meat"), NodeText.materials("Gylia Fish Fishing Lv. Min: 100"));
        assertEquals(java.util.List.of(), NodeText.materials("Dark Forest Village"));
    }
}
