package dev.simulated_team.simulated.index.sounds;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.sounds.BlockSoundSet;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 26.4 replaces {@code SoundType} with the data-driven {@code BlockSoundSet} registry, so a block only
 * stores a key. Each former custom sound type is now one {@code data/<namespace>/block_sound_set/<path>.json}
 * entry with the same five events.
 */
public final class SimLazySoundType {
    private static final Map<Identifier, ResourceKey<BlockSoundSet>> CACHE = new ConcurrentHashMap<>();

    public static ResourceKey<BlockSoundSet> of(final String namespace, final String path) {
        return CACHE.computeIfAbsent(Identifier.fromNamespaceAndPath(namespace, path),
                id -> ResourceKey.create(Registries.BLOCK_SOUND_SET, id));
    }

    private SimLazySoundType() {
    }
}
