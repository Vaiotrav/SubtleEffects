package einstein.subtle_effects.data;

import einstein.subtle_effects.data.splash_types.SplashTypeReloadListener;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static einstein.subtle_effects.SubtleEffects.LOGGER;

public class DynamicSpriteSetsManager {

    public static final Map<Identifier, SpriteSetHolder> STATIC_SPRITE_SETS = new HashMap<>();
    private static final Map<Identifier, SpriteSetHolder> ADD_QUEUE = new HashMap<>();
    private static final Map<Identifier, SpriteSetHolder> ACTIVE_SPRITE_SETS = new HashMap<>();
    private static final List<Identifier> REMOVE_QUEUE = new ArrayList<>();

    public static SpriteSetHolder getOrCreate(Identifier id) {
        if (ADD_QUEUE.containsKey(id)) {
            return ADD_QUEUE.get(id);
        }
        else if (STATIC_SPRITE_SETS.containsKey(id)) {
            return STATIC_SPRITE_SETS.get(id);
        }

        SpriteSetHolder holder = new SpriteSetHolder();
        ADD_QUEUE.put(id, holder);
        return holder;
    }

    // 26.4: vanilla keys its sprite sets by particle provider registry key instead of Identifier
    public static ResourceKey<ParticleProvider<?>> key(Identifier id) {
        return ResourceKey.create(ClientRegistries.PARTICLE_PROVIDER, id);
    }

    public static void beginReload(Map<ResourceKey<ParticleProvider<?>>, ParticleResources.MutableSpriteSet> spriteSets) {
        LOGGER.info("Began loading dynamic sprite sets");
        if (!SplashTypeReloadListener.HAS_PREPARED) {
            LOGGER.warn("Splash Types not prepared in time for Dynamic Sprite Sets");
        }

        Map<Identifier, SpriteSetHolder> preparedHolders = new HashMap<>(STATIC_SPRITE_SETS);
        ADD_QUEUE.forEach((id, holder) -> {
            if (preparedHolders.containsKey(id)) {
                LOGGER.error("Found duplicate sprite set holder with id '{}'", id);
                return;
            }

            preparedHolders.put(id, holder);
        });
        ADD_QUEUE.clear();

        ACTIVE_SPRITE_SETS.forEach((id, holder) -> {
            if (!preparedHolders.containsKey(id) && !holder.referencesPreExisting()) {
                REMOVE_QUEUE.add(id);
            }
        });
        ACTIVE_SPRITE_SETS.clear();
        ACTIVE_SPRITE_SETS.putAll(preparedHolders);
        ACTIVE_SPRITE_SETS.forEach((id, holder) -> {
            ResourceKey<ParticleProvider<?>> key = key(id);
            if (!spriteSets.containsKey(key)) {
                ParticleResources.MutableSpriteSet spriteSet = new ParticleResources.MutableSpriteSet();
                holder.set(spriteSet, false);
                spriteSets.put(key, spriteSet);
                return;
            }

            holder.set(spriteSets.get(key), true);
        });
    }

    public static void finishReload(Map<ResourceKey<ParticleProvider<?>>, ParticleResources.MutableSpriteSet> spriteSets) {
        REMOVE_QUEUE.forEach(id -> spriteSets.remove(key(id)));
        REMOVE_QUEUE.clear();
        LOGGER.info("Finished loading dynamic sprite sets");
    }
}
