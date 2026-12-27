package com.tradehider.mixin;

import com.tradehider.TradeHider;
import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.trading.MerchantOffers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

// Keeps hover tooltips matched to the filtered list
@Mixin(targets = "net.minecraft.client.gui.screens.inventory.MerchantScreen$TradeOfferButton")
public class TradeButtonMixin {
    @Redirect(method = "renderToolTip", require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/MerchantMenu;getOffers()Lnet/minecraft/world/item/trading/MerchantOffers;"))
    private MerchantOffers th$filter(MerchantMenu menu) {
        var screen = Minecraft.getInstance().screen;
        String job = TradeHider.lastJob != null ? TradeHider.lastJob : screen == null ? "" : screen.getTitle().getString();
        return TradeHider.view(job, menu.getOffers());
    }
}
