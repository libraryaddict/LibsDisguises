package me.libraryaddict.disguise.disguisetypes.watchers;

import me.libraryaddict.disguise.disguisetypes.Disguise;
import me.libraryaddict.disguise.disguisetypes.MetaIndex;
import me.libraryaddict.disguise.utilities.reflection.annotations.MethodDescription;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public class SulfurCubeWatcher extends SlimeWatcher {
    public SulfurCubeWatcher(Disguise disguise) {
        super(disguise);
    }

    public void setFuseTicks(int ticks) {
        sendData(MetaIndex.SULFUR_CUBE_MAX_FUSE, ticks);
    }

    public int getFuseTicks() {
        return getData(MetaIndex.SULFUR_CUBE_MAX_FUSE);
    }

    public ItemStack getBlock() {
        return getItemStack(EquipmentSlot.BODY);
    }

    @MethodDescription("The block shown inside the sulfur cube")
    public void setBlock(ItemStack block) {
        setItemStack(EquipmentSlot.BODY, block);
    }
}
