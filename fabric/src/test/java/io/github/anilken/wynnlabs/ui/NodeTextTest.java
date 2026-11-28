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
    }
}
