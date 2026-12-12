package io.github.anilken.wynnlabs.game.wynntils;

import com.wynntils.core.components.Models;
import com.wynntils.models.territories.TerritoryInfo;
import com.wynntils.services.map.pois.TerritoryPoi;
import net.minecraft.core.Position;

import java.lang.reflect.Method;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * A territory's bounds, owner and taken time, on every Wynntils we run with. Until 4.2.20 they
 * sit on a TerritoryProfile (TerritoryPoi.getTerritoryProfile(), the model's
 * getTerritoryProfileForPosition and its "from advancement" lists); 4.2.21 dropped that class and
 * keeps them on TerritoryInfo (getStartX..getEndZ, getGuild, getGuildInfo, getAcquired,
 * hasDetails). Everything is called by name, so this compiles against both.
 */
final class Territories {

    private Territories() {}

    /** The object holding the territory's bounds and owner: its profile (old) or its info (4.2.21). */
    private static Object holder(TerritoryPoi p) {
        Optional<Method> profile = Bridge.method(TerritoryPoi.class, "getTerritoryProfile");
        return profile.isPresent() ? Bridge.call(profile.get(), p) : p.getTerritoryInfo();
    }

    /** {startX, startZ, endX, endZ}, or null when not known yet. */
    static int[] bounds(TerritoryPoi p) {
        Object h = holder(p);
        if (h == null) {
            return null;
        }
        return new int[] {(Integer) Bridge.call(h, "getStartX"), (Integer) Bridge.call(h, "getStartZ"),
            (Integer) Bridge.call(h, "getEndX"), (Integer) Bridge.call(h, "getEndZ")};
    }

    /** The owner's colour (RGB), or {@code fallback}. */
    static int colour(TerritoryPoi p, int fallback) {
        Object h = holder(p);
        Object gi = h == null ? null : Bridge.call(h, "getGuildInfo");
        if (gi == null) {
            return fallback;
        }
        Object c = Bridge.call(gi, "color");
        return c instanceof Optional<?> o && o.isPresent() ? (Integer) Bridge.call(o.get(), "asInt") & 0xFFFFFF : fallback;
    }

    /** When the owner took it (epoch ms), 0 when unknown. */
    static long acquired(TerritoryPoi p) {
        Object h = holder(p);
        Object at = h == null ? null : Bridge.call(h, "getAcquired");
        return at instanceof Instant i ? i.toEpochMilli() : 0;
    }

    /** The owner's name and prefix from the holder, for a territory without details. */
    static String guild(TerritoryPoi p) {
        Object h = holder(p);
        return h == null ? "" : String.valueOf(Bridge.call(h, "getGuild"));
    }

    static String prefix(TerritoryPoi p) {
        Object h = holder(p);
        return h == null ? "" : String.valueOf(Bridge.call(h, "getGuildPrefix"));
    }

    /** The owner named in the game's own details: getGuildName until 4.2.20, getGuild after. */
    static String guild(TerritoryInfo info) {
        Optional<Method> old = Bridge.method(TerritoryInfo.class, "getGuildName");
        return (String) (old.isPresent() ? Bridge.call(old.get(), info) : Bridge.call(info, "getGuild"));
    }

    /** Whether the game told us the territory's details (resources, routes): not a placeholder. */
    static boolean detailed(TerritoryPoi p) {
        Optional<Method> fake = Bridge.method(TerritoryPoi.class, "isFakeTerritoryInfo");
        if (fake.isPresent()) {
            return !(Boolean) Bridge.call(fake.get(), p) && p.getTerritoryInfo() != null;
        }
        TerritoryInfo info = p.getTerritoryInfo();
        return info != null && (Boolean) Bridge.call(info, "hasDetails");
    }

    /** Every territory on the map: the advancement list until 4.2.20, the one list after. */
    @SuppressWarnings("unchecked")
    static List<TerritoryPoi> pois() {
        Optional<Method> old = Bridge.method(Models.Territory.getClass(), "getTerritoryPoisFromAdvancement");
        Object all = old.isPresent() ? Bridge.call(old.get(), Models.Territory)
                : Bridge.call(Models.Territory, "getTerritoryPois");
        return new ArrayList<>((Collection<TerritoryPoi>) all);
    }

    /** The territory of this name, or null. */
    static TerritoryPoi poi(String name) {
        Optional<Method> old = Bridge.method(Models.Territory.getClass(), "getTerritoryPoiFromAdvancement", String.class);
        if (old.isPresent()) {
            return (TerritoryPoi) Bridge.call(old.get(), Models.Territory, name);
        }
        for (TerritoryPoi p : pois()) {
            if (p.getName().equals(name)) {
                return p;
            }
        }
        return null;
    }

    /** The name of the territory at this position, or null. */
    static String nameAt(Position pos) {
        Optional<Method> old = Bridge.method(Models.Territory.getClass(), "getTerritoryProfileForPosition", Position.class);
        Object t = old.isPresent() ? Bridge.call(old.get(), Models.Territory, pos)
                : Bridge.call(Bridge.method(Models.Territory.getClass(), "getApiTerritoryInfoForPosition", Position.class)
                        .orElseThrow(() -> Bridge.missing("TerritoryModel.getApiTerritoryInfoForPosition")), Models.Territory, pos);
        return t == null ? null : (String) Bridge.call(t, "getName");
    }
}
