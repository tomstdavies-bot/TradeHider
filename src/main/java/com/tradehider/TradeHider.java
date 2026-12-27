package com.tradehider;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class TradeHider implements ClientModInitializer {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("tradehider.json");
    private static Map<String, Set<String>> hidden = new HashMap<>();
    public static String lastJob;
    public static boolean showHidden;

    @Override
    public void onInitializeClient() {
        try {
            if (Files.exists(FILE)) {
                Map<String, Set<String>> m = new Gson().fromJson(Files.readString(FILE),
                        new TypeToken<HashMap<String, HashSet<String>>>() {}.getType());
                if (m != null) hidden = m;
            }
        } catch (Exception e) {
            System.err.println("[Trade Hider] could not load: " + e);
        }
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide()) {
                lastJob = entity instanceof Villager v
                        ? v.getVillagerData().profession().unwrapKey().map(Object::toString).orElse(null)
                        : null;
            }
            return InteractionResult.PASS;
        });
    }

    private static String id(ItemStack s) {
        return BuiltInRegistries.ITEM.getKey(s.getItem()).toString();
    }

    private static String key(MerchantOffer o) {
        ItemStack r = o.getResult();
        List<String> ench = new ArrayList<>();
        ItemEnchantments e = r.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
        for (var x : e.entrySet()) ench.add(x.getKey().unwrapKey().map(Object::toString).orElse("?") + x.getIntValue());
        Collections.sort(ench);
        return id(o.getBaseCostA()) + "|" + id(o.getCostB()) + "|" + id(r) + ench;
    }

    public static boolean isHidden(String job, MerchantOffer o) {
        return hidden.getOrDefault(job, Set.of()).contains(key(o));
    }

    public static void toggle(String job, MerchantOffer o) {
        Set<String> set = hidden.computeIfAbsent(job, k -> new HashSet<>());
        if (!set.remove(key(o))) set.add(key(o));
        try {
            Files.writeString(FILE, new Gson().toJson(hidden));
        } catch (Exception e) {
            System.err.println("[Trade Hider] could not save: " + e);
        }
    }

    public static MerchantOffers view(String job, MerchantOffers all) {
        if (showHidden) return all;
        MerchantOffers out = new MerchantOffers();
        for (MerchantOffer o : all) if (!isHidden(job, o)) out.add(o);
        return out;
    }
}
