package io.github.anilken.wynnlabs.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class GuildMapLookTest {

    @Test
    void aTagShrinksToItsTerritoryButNotToNothing() {
        assertEquals(1f, GuildMapLook.fit(40, 17, 0.4f));
        assertEquals(0.5f, GuildMapLook.fit(10.5f, 17, 0.4f), 1e-6);
        assertEquals(0.4f, GuildMapLook.fit(3, 17, 0.4f));
        assertEquals(1f, GuildMapLook.fit(3, 0, 0.4f));
    }
}
