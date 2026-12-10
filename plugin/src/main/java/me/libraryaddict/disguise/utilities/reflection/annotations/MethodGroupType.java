package me.libraryaddict.disguise.utilities.reflection.annotations;

import lombok.Getter;
import me.libraryaddict.disguise.disguisetypes.DisguiseType;

import java.util.Arrays;

@Getter
public enum MethodGroupType {
    NO_LOOK(DisguiseType.AREA_EFFECT_CLOUD, DisguiseType.BREEZE_WIND_CHARGE, DisguiseType.DRAGON_FIREBALL, DisguiseType.DROPPED_ITEM,
        DisguiseType.EGG, DisguiseType.ENDER_CRYSTAL, DisguiseType.ENDER_PEARL, DisguiseType.ENDER_SIGNAL, DisguiseType.EXPERIENCE_ORB,
        DisguiseType.FALLING_BLOCK, DisguiseType.FIREBALL, DisguiseType.FIREWORK, DisguiseType.FISHING_HOOK, DisguiseType.ICE_BALL,
        DisguiseType.INTERACTION, DisguiseType.LEASH_HITCH, DisguiseType.LINGERING_POTION, DisguiseType.MARKER,
        DisguiseType.OMINOUS_ITEM_SPAWNER, DisguiseType.PRIMED_TNT, DisguiseType.SHULKER, DisguiseType.SMALL_FIREBALL,
        DisguiseType.SNOWBALL, DisguiseType.SPLASH_POTION, DisguiseType.THROWN_EXP_BOTTLE, DisguiseType.WIND_CHARGE),

    EQUIPPABLE(DisguiseType.ARMOR_STAND, DisguiseType.BOGGED, DisguiseType.DROWNED, DisguiseType.FROSTBITE, DisguiseType.GIANT,
        DisguiseType.HUSK, DisguiseType.MANNEQUIN, DisguiseType.MODDED_LIVING, DisguiseType.MODDED_MISC, DisguiseType.PARCHED,
        DisguiseType.PIG_ZOMBIE, DisguiseType.PIGLIN, DisguiseType.PIGLIN_BRUTE, DisguiseType.PLAYER, DisguiseType.SKELETON,
        DisguiseType.STRAY, DisguiseType.WITHER_SKELETON, DisguiseType.ZOMBIE, DisguiseType.ZOMBIE_VILLAGER),

    HOLDABLE(EQUIPPABLE, DisguiseType.ALLAY, DisguiseType.COPPER_GOLEM, DisguiseType.DOLPHIN, DisguiseType.ENDERMAN, DisguiseType.EVOKER,
        DisguiseType.FOX, DisguiseType.ILLUSIONER, DisguiseType.PANDA, DisguiseType.PILLAGER, DisguiseType.VEX, DisguiseType.VILLAGER,
        DisguiseType.VINDICATOR, DisguiseType.WANDERING_TRADER, DisguiseType.WITCH),

    NONE();

    private final DisguiseType[] disguiseTypes;

    MethodGroupType(DisguiseType... types) {
        this.disguiseTypes = types;
    }

    MethodGroupType(MethodGroupType inheritFrom, DisguiseType... types) {
        this.disguiseTypes = Arrays.copyOf(types, types.length + inheritFrom.getDisguiseTypes().length);

        System.arraycopy(inheritFrom.getDisguiseTypes(), 0, getDisguiseTypes(), types.length, inheritFrom.getDisguiseTypes().length);
    }
}
