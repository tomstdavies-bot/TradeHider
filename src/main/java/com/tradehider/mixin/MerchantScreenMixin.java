package com.tradehider.mixin;

import com.tradehider.CleanButton;
import com.tradehider.TradeHider;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.trading.MerchantOffers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MerchantScreen.class)
public abstract class MerchantScreenMixin extends AbstractContainerScreen<MerchantMenu> {
    @Shadow private int shopItem;
    @Shadow private int scrollOff;

    @Unique private final CleanButton[] th$rows = new CleanButton[7];
    @Unique private CleanButton th$all;
    @Unique private String th$job;
    @Unique private int th$saved;

    private MerchantScreenMixin(MerchantMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
    }

    @Unique private String th$job() {
        return th$job != null ? th$job : title.getString();
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void th$init(CallbackInfo ci) {
        if (th$job == null) th$job = TradeHider.lastJob;
        TradeHider.showHidden = false;
        th$all = addRenderableWidget(new CleanButton(leftPos - 17, topPos + 2, "+", () -> {
            TradeHider.showHidden = !TradeHider.showHidden;
            shopItem = 0;
            scrollOff = 0;
        }));
        for (int i = 0; i < 7; i++) {
            final int row = i;
            th$rows[i] = addRenderableWidget(new CleanButton(leftPos - 17, topPos + 21 + i * 20, "-", () -> {
                MerchantOffers view = TradeHider.view(th$job(), menu.getOffers());
                int n = row + scrollOff;
                if (n < view.size()) {
                    TradeHider.toggle(th$job(), view.get(n));
                    shopItem = 0;
                }
            }));
        }
    }

    @Inject(method = "renderContents", at = @At("HEAD"))
    private void th$update(GuiGraphics g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        MerchantOffers view = TradeHider.view(th$job(), menu.getOffers());
        scrollOff = Math.max(0, Math.min(scrollOff, view.size() - 7));
        if (shopItem >= view.size()) shopItem = 0;
        th$all.setMessage(Component.literal(TradeHider.showHidden ? "x" : "+"));
        for (int i = 0; i < 7; i++) {
            int n = i + scrollOff;
            th$rows[i].visible = n < view.size();
            if (n < view.size()) {
                th$rows[i].setMessage(Component.literal(TradeHider.isHidden(th$job(), view.get(n)) ? "+" : "-"));
            }
        }
        if (view.isEmpty()) {
            for (var child : children()) {
                if (child instanceof Button b && b.getClass().getEnclosingClass() == MerchantScreen.class) b.visible = false;
            }
        }
    }

    @Redirect(method = {"renderContents", "mouseClicked", "mouseDragged", "mouseScrolled"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/MerchantMenu;getOffers()Lnet/minecraft/world/item/trading/MerchantOffers;"))
    private MerchantOffers th$filter(MerchantMenu m) {
        return TradeHider.view(th$job(), m.getOffers());
    }

    // The server needs the trade's real position, not its position in the filtered list
    @Inject(method = "postButtonClick", at = @At("HEAD"))
    private void th$toReal(CallbackInfo ci) {
        th$saved = shopItem;
        MerchantOffers view = TradeHider.view(th$job(), menu.getOffers());
        if (shopItem >= 0 && shopItem < view.size()) shopItem = menu.getOffers().indexOf(view.get(shopItem));
    }

    @Inject(method = "postButtonClick", at = @At("RETURN"))
    private void th$restore(CallbackInfo ci) {
        shopItem = th$saved;
    }
}
