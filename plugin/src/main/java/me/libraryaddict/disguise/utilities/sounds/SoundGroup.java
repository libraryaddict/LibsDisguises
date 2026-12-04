package me.libraryaddict.disguise.utilities.sounds;

import com.github.retrooper.packetevents.protocol.entity.data.struct.WeatheringCopperState;
import com.github.retrooper.packetevents.protocol.entity.wolfvariant.WolfSoundVariant;
import com.github.retrooper.packetevents.protocol.entity.wolfvariant.WolfSoundVariants;
import com.github.retrooper.packetevents.resources.ResourceLocation;
import lombok.Getter;
import lombok.Setter;
import me.libraryaddict.disguise.DisguiseConfig;
import me.libraryaddict.disguise.disguisetypes.Disguise;
import me.libraryaddict.disguise.disguisetypes.DisguiseType;
import me.libraryaddict.disguise.disguisetypes.watchers.AgeableWatcher;
import me.libraryaddict.disguise.disguisetypes.watchers.CopperGolemWatcher;
import me.libraryaddict.disguise.disguisetypes.watchers.WolfWatcher;
import me.libraryaddict.disguise.utilities.DisguiseUtilities;
import me.libraryaddict.disguise.utilities.reflection.NmsVersion;
import me.libraryaddict.disguise.utilities.reflection.ReflectionManager;
import me.libraryaddict.disguise.utilities.wrapped.IWrappedEntity;
import org.apache.commons.lang.math.RandomUtils;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.HappyGhast;
import org.bukkit.entity.Wolf;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SoundGroup {
    public enum SoundType {
        CANCEL,
        DEATH,
        HURT,
        IDLE,
        STEP
    }

    @Getter
    private final static LinkedHashMap<String, SoundGroup> groups = new LinkedHashMap<>();
    private final static HashSet<ResourceLocation> allSounds = new HashSet<>();
    @Getter
    @Setter
    private float damageAndIdleSoundVolume = 1F;
    @Getter
    private final LinkedHashMap<ResourceLocation, SoundType> disguiseSoundTypes = new LinkedHashMap<>();
    @Getter
    private final LinkedHashMap<SoundType, DisguiseSound[]> disguiseSounds = new LinkedHashMap<>();
    private final LinkedHashMap<ResourceLocation, DisguiseSound[]> remappedSounds = new LinkedHashMap<>();
    private boolean customSounds, hasWeights;
    private final DisguiseSoundCategory soundCategory;

    public SoundGroup(String name) {
        this(name, null);
    }

    public SoundGroup(String name, DisguiseSoundCategory category) {
        groups.put(name, this);
        this.soundCategory = category;

        try {
            DisguiseType.valueOf(name.split("\\$")[0]);
        } catch (Exception ex) {
            customSounds = true;
        }
    }

    public DisguiseSoundCategory getCategory() {
        if (soundCategory == null) {
            return DisguiseConfig.getSoundCategory();
        }

        return soundCategory;
    }

    public static void clearGroups() {
        groups.clear();
        allSounds.clear();
    }

    public static boolean isReplaceableSound(ResourceLocation sound) {
        return allSounds.contains(sound);
    }

    public void addRemappedSound(ResourceLocation oldSound, DisguiseSound disguiseSound) {
        allSounds.add(oldSound);

        remappedSounds.compute(oldSound, (key, value) -> {
            if (disguiseSound == null) {
                return new DisguiseSound[]{null};
            }

            if (value == null || (value.length == 1 && value[0] == null)) {
                value = new DisguiseSound[]{disguiseSound};
            } else {
                value = Arrays.copyOf(value, value.length + 1);
                value[value.length - 1] = disguiseSound;
            }

            return value;
        });
    }

    /**
     * Registers a sound as belonging to this type, without it becoming a sound this group plays.
     * <p>
     * Used for the regex entries in SOUND_MAPPINGS.txt, such as PLAYER's "^block\.[a-z_]+\.step" which matches every
     * block's step sound.
     */
    public void addRecognizedSound(SoundType type, ResourceLocation sound) {
        disguiseSoundTypes.putIfAbsent(sound, type);
        allSounds.add(sound);
    }

    public void addSound(SoundType type, @Nullable ResourceLocation disguiseSound) {
        addSound(type, disguiseSound != null ? new DisguiseSound(disguiseSound) : null);
    }

    public void addSound(SoundType type, @Nullable DisguiseSound disguiseSound) {
        if (disguiseSound != null) {
            disguiseSoundTypes.putIfAbsent(disguiseSound.getSound(), type);
            allSounds.add(disguiseSound.getSound());
        }

        if (disguiseSounds.containsKey(type)) {
            DisguiseSound[] array = disguiseSounds.get(type);

            if (disguiseSound == null) {
                // No sound
                array = new DisguiseSound[0];
            } else {
                array = Arrays.copyOf(array, array.length + 1);
                array[array.length - 1] = disguiseSound;
            }

            disguiseSounds.put(type, array);
            // Weights only matter if there are at least 2
            if (disguiseSound != null) {
                hasWeights = hasWeights || Math.abs(1 - disguiseSound.getWeight()) > 0.000001;
            }
        } else {
            disguiseSounds.put(type, new DisguiseSound[]{disguiseSound});
        }
    }

    /**
     * The sound this group plays in place of one the disguised entity made.
     *
     * @param type        the type actualSound was recognized as, by entityGroup
     * @param actualSound the sound the entity played
     * @param entityGroup the group of the entity wearing this disguise
     * @return the replacement, or null for the sound to be cancelled
     */
    public @Nullable DisguiseSound getSound(SoundType type, ResourceLocation actualSound, SoundGroup entityGroup) {
        if (remappedSounds.containsKey(actualSound)) {
            return getRandomSound(remappedSounds.get(actualSound));
        }

        // The entity already sounds like this disguise, eg a player disguise stone step
        if (entityGroup == this) {
            return new DisguiseSound(actualSound);
        }

        return getSound(type);
    }

    public @Nullable DisguiseSound getSound(SoundType type) {
        // Ignored sounds are registered so they can be silenced, not played back
        if (type == null || type == SoundType.CANCEL) {
            return null;
        }

        if (customSounds) {
            return getRandomSound(type);
        }

        DisguiseSound[] sounds = disguiseSounds.get(type);

        if (sounds == null || sounds.length == 0) {
            return null;
        }

        return sounds[0];
    }

    private DisguiseSound getRandomSound(SoundType type) {
        if (type == null) {
            return null;
        }

        return getRandomSound(disguiseSounds.get(type));
    }

    private DisguiseSound getRandomSound(DisguiseSound[] sounds) {
        if (sounds == null || sounds.length == 0) {
            return null;
        }

        if (hasWeights) {
            float totalWeight = 0;

            for (DisguiseSound sound : sounds) {
                totalWeight += sound.getWeight();
            }

            float selected = RandomUtils.nextFloat() * totalWeight;

            for (DisguiseSound sound : sounds) {
                selected -= sound.getWeight();

                if (selected > 0) {
                    continue;
                }

                return sound;
            }
        }

        return sounds[RandomUtils.nextInt(sounds.length)];
    }

    public SoundType getSound(ResourceLocation sound) {
        if (sound == null) {
            return null;
        }

        return disguiseSoundTypes.get(sound);
    }

    /**
     * Used to check if this sound name is owned by this disguise sound.
     */
    public SoundType getType(ResourceLocation sound) {
        if (sound == null) {
            return SoundType.CANCEL;
        }

        return getSound(sound);
    }

    public static SoundGroup getGroup(Disguise disguise) {
        if (disguise.getSoundGroup() != null) {
            SoundGroup dSoundGroup = getGroup(disguise.getSoundGroup());

            if (dSoundGroup != null) {
                return dSoundGroup;
            }
        }

        String variantName = null;

        if (NmsVersion.v1_21_R4.isSupported() && disguise.getWatcher() instanceof WolfWatcher) {
            WolfSoundVariant variant = ((WolfWatcher) disguise.getWatcher()).getSoundVariant();

            variantName = variant.getName().getKey();
        } else if (NmsVersion.v1_21_R6.isSupported() && disguise.getWatcher() instanceof CopperGolemWatcher) {
            WeatheringCopperState variant = ((CopperGolemWatcher) disguise.getWatcher()).getOxidation();

            // Only these two variants
            if (variant == WeatheringCopperState.WEATHERED || variant == WeatheringCopperState.OXIDIZED) {
                variantName = variant.name().toLowerCase(Locale.ENGLISH);
            }
        }

        String entityName = disguise.getType().name();

        if (disguise.getType() == DisguiseType.HAPPY_GHAST && disguise.getWatcher() instanceof AgeableWatcher &&
            ((AgeableWatcher) disguise.getWatcher()).isBaby()) {
            entityName = "GHASTLING";
        }

        return getGroup(entityName, variantName);
    }

    public static SoundGroup getGroup(IWrappedEntity<?> entity) {
        return entity.getSoundGroup();
    }

    public static SoundGroup getGroup(Entity entity) {
        String name = entity.getType().name();
        String variantName = null;

        if (entity instanceof Wolf && NmsVersion.v1_21_R4.isSupported()) {
            // At the point of writing, spigot does not have a Wolf.SoundVariants
            // Paper on the contrary, has implemented it in their version
            if (DisguiseUtilities.isRunningPaper()) {
                variantName = ((Wolf) entity).getSoundVariant().getKey().getKey();
            } else {
                variantName = ReflectionManager.getNmsReflection().getVariant(entity, WolfSoundVariants.getRegistry());
            }
        } else if (NmsVersion.v1_21_R5.isSupported() && entity instanceof HappyGhast && !((Ageable) entity).isAdult()) {
            name = "GHASTLING";
        }

        return getGroup(name, variantName);
    }

    /**
     * Returns the group by this name, and its variants
     */
    public static SoundGroup[] getGroups(String name) {
        List<SoundGroup> list = new ArrayList<>();

        for (Map.Entry<String, SoundGroup> entry : groups.entrySet()) {
            if (!entry.getKey().split("\\$")[0].equals(name)) {
                continue;
            }

            list.add(entry.getValue());
        }

        return list.toArray(new SoundGroup[0]);
    }

    public static SoundGroup getGroup(String name) {
        return getGroup(name, null);
    }

    public static SoundGroup getGroup(String name, String variant) {
        if (variant != null) {
            return groups.getOrDefault(name + "$" + variant, groups.get(name));
        }

        return groups.get(name);
    }
}
