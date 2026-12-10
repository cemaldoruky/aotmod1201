package com.doruk.aotmod.item;

import com.doruk.aotmod.AotMod;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModItems {
    public static final Item ODM_GEAR = registerItem("odm_gear",
            new OdmGearItem(new FabricItemSettings().maxCount(1).maxDamage(500)));

    public static final Item ULTRAHARD_BLADE = registerItem("ultrahard_blade",
            new UltrahardBladeItem(new FabricItemSettings().maxDamage(120)));

    public static final Item GAS_CANISTER = registerItem("gas_canister",
            new GasCanisterItem(new FabricItemSettings().maxCount(16)));

    private static Item registerItem(String name, Item item) {
        return Registry.register(Registries.ITEM, new Identifier(AotMod.MOD_ID, name), item);
    }

    public static void registerModItems() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> {
            entries.add(ODM_GEAR);
            entries.add(ULTRAHARD_BLADE);
            entries.add(GAS_CANISTER);
        });
    }
}
