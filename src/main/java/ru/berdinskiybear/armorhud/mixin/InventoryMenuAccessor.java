package ru.berdinskiybear.armorhud.mixin;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(InventoryMenu.class)
public interface InventoryMenuAccessor {
    // DISABLED: TEXTURE_EMPTY_SLOTS field doesn't exist in Minecraft 1.19.4
    // Empty slot textures are handled differently in this version
    /*
    @Accessor
    static Map<EquipmentSlot, ResourceLocation> getTEXTURE_EMPTY_SLOTS() {
        throw new UnsupportedOperationException();
    }
    */

    @Accessor
    static EquipmentSlot[] getSLOT_IDS() {
        throw new UnsupportedOperationException();
    }
}
