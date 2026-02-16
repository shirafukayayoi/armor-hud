package ru.berdinskiybear.armorhud.mixin;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import java.util.Collections;
import java.util.Random;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.berdinskiybear.armorhud.ArmorHudMod;
import ru.berdinskiybear.armorhud.config.ArmorHudConfig;

import java.util.List;
import java.util.Optional;

import static ru.berdinskiybear.armorhud.ArmorHudMod.*;

@Mixin(Gui.class)
public abstract class MixinGui extends GuiComponent {
    // DISABLED: random field Shadow doesn't work in 1.19.4 runtime
    // Using our own Random instance instead
    /*
    @Shadow
    @Final
    private Random random;
    */
    
    @Unique
    private final Random random = new Random();

    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    @Final
    private ItemRenderer itemRenderer;

    @Unique
    private static final ResourceLocation WARNING_TEXTURE = new ResourceLocation(MOD_ID, "textures/gui/warn.png");

    @Unique
    private static final ResourceLocation HOTBAR_TEXTURE = new ResourceLocation("textures/gui/widgets.png");

    // DISABLED: renderSlot @Shadow method doesn't work in 1.19.4 runtime
    // Using ItemRenderer directly instead
    /*
    @Shadow
    protected abstract void renderSlot(int x, int y, float partialTick, Player player, ItemStack stack, int seed);
    */

    @Shadow
    public abstract Font getFont();

    @Inject(method = "renderHotbar", at = @At("TAIL"))
    public void renderArmorHud(float partialTick, PoseStack poseStack, CallbackInfo ci) {
        this.minecraft.getProfiler().push(MOD_ID);

        // this was extracted to a different method to be able to return whenever I want
        // without messing up the profiler
        drawArmorHud(poseStack, partialTick);

        // pop this out of profiler
        this.minecraft.getProfiler().pop();
    }

    @Unique
    private void drawArmorHud(PoseStack poseStack, float partialTick) {
        ArmorHudConfig config = getManager().getConfig();
        if (!config.isEnabled()) return;

        Player player = getCameraPlayer();
        if (player == null) return;

        int screenWidth = this.minecraft.getWindow().getGuiScaledWidth();
        int screenHeight = this.minecraft.getWindow().getGuiScaledHeight();

        final Optional<Rect2i> rect = getWidgetRect(screenWidth, screenHeight, player);
        // return if there is nothing to draw
        if (rect.isEmpty()) return;

        // fetch armor items
        List<ItemStack> armorItems = getArmorItems(player);
        if (config.isReversed()) {
            Collections.reverse(armorItems);
        }

        final int textureWidth = SIZE + ((armorItems.size() - 1) * STEP);

        // here I draw the slots
        poseStack.pushPose();
        poseStack.translate(rect.get().getX(), rect.get().getY(), 0);

        if (config.getOrientation() == ArmorHudConfig.Orientation.VERTICAL) {
            // In 1.19.4: Axis.ZP (not Vector3f.ZP)
            poseStack.mulPose(com.mojang.math.Axis.ZP.rotation(Mth.HALF_PI));
            poseStack.translate(0, -SIZE, 0);
        }

        // int opacity = ArmorHudMod.getBedrockifyCompat() != null ? ArmorHudMod.getBedrockifyCompat().hudOpacity() : 255;
        int opacity = 255; // BedrockifyCompat disabled for 1.19.4

        RenderSystem.setShaderTexture(0, HOTBAR_TEXTURE);
        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, opacity / 255.0F);

        switch (config.getStyle()) {
            case HOTBAR -> {
                // Hotbar texture from widgets.png
                blit(poseStack, 0, 0, 0, 0, textureWidth - 3, SIZE, 256, 256);
                blit(poseStack, textureWidth - 3, 0, 182 - 3, 0, 3, SIZE, 256, 256);
            }
            case ROUNDED_CORNERS -> {
                if (armorItems.size() > 1) {
                    // Use offhand slot texture (rounded corners)
                    blit(poseStack, 0, 0, 24, 23, 3, SIZE, 256, 256);
                    blit(poseStack, 3, 0, 3, 0, textureWidth - 6, SIZE, 256, 256);
                    blit(poseStack, textureWidth - 3, 0, 53, 23, 3, SIZE, 256, 256);
                } else {
                    blit(poseStack, 0, 0, 24, 23, SIZE, SIZE, 256, 256);
                }
            }
            case ROUNDED -> {
                if (armorItems.size() > 1) {
                    int borderWidth = (SIZE - STEP) / 2;
                    blit(poseStack, 0, 0, 24, 23, SIZE - borderWidth, SIZE, 256, 256);
                    // nothing happens if slots <= 2
                    for (int i = 1; i < armorItems.size() - 1; i++) {
                        blit(poseStack, borderWidth + i * STEP, 0, 24 + borderWidth, 23, STEP, SIZE, 256, 256);
                    }
                    blit(poseStack, textureWidth - STEP - borderWidth, 0, 24 + 1, 23, SIZE - borderWidth, SIZE, 256, 256);
                } else {
                    blit(poseStack, 0, 0, 24, 23, SIZE, SIZE, 256, 256);
                }
            }
            // case NONE -> // nothing to draw ^_^
        }

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();

        for (int i = 0; i < armorItems.size(); i++) {
            ItemStack stack = armorItems.get(i);
            int x = rect.get().getX();
            int y = rect.get().getY();

            switch (config.getOrientation()) {
                case HORIZONTAL -> x += (STEP * i);
                case VERTICAL -> y += (STEP * i);
            }

            // Empty slot icons disabled for 1.19.4 (TEXTURE_EMPTY_SLOTS not available)
            // TODO: Implement alternative empty slot texture rendering for 1.19.4
            /*
            // here I blend in slot icons if so tells the current config
            if (config.isIconsShown() && config.getWidgetShown().shouldDrawEmptySlots() && stack.isEmpty()) {
                int slotIndex = config.isReversed() ? 3 - i : i;
                ResourceLocation identifier = InventoryMenuAccessor.getTEXTURE_EMPTY_SLOTS().get(SLOT_IDS[slotIndex]);
                RenderSystem.setShaderTexture(0, identifier);
                blit(poseStack, x + 3, y + 3, 0, 0, 16, 16, 16, 16);
            }
            */

            // here I draw the armour items
            // Using ItemRenderer directly instead of renderSlot (1.19.4 compatibility)
            if (!stack.isEmpty()) {
                // In 1.19.4: renderAndDecorateItem(PoseStack, LivingEntity, ItemStack, int, int, int)
                this.itemRenderer.renderAndDecorateItem(poseStack, player, stack, x + 3, y + 3, i + 1);
                this.itemRenderer.renderGuiItemDecorations(poseStack, this.getFont(), stack, x + 3, y + 3);
            }

            // when anchoring to the hotbar, we want the warning to be on the other side to avoid clipping with the hotbar
            ArmorHudConfig.Side extrasSide = config.getAnchor() == ArmorHudConfig.Anchor.HOTBAR ? config.getSide() : config.getSide().getOpposite();

            if (config.getAnchor().isTop() && config.getOrientation() == ArmorHudConfig.Orientation.HORIZONTAL) {
                y += SIZE;
            } else if (extrasSide == ArmorHudConfig.Side.RIGHT && config.getOrientation() == ArmorHudConfig.Orientation.VERTICAL) {
                x += SIZE;
            }

            if (config.getDurabilityDisplay() != ArmorHudConfig.DurabilityDisplay.BAR && !stack.isEmpty() && stack.isDamageableItem()) {
                String dura = switch (config.getDurabilityDisplay()) {
                    case NUMERIC -> String.valueOf(stack.getMaxDamage() - stack.getDamageValue());
                    case PERCENTAGE -> {
                        double percentage = 1 - (double) stack.getDamageValue() / stack.getMaxDamage();
                        yield (int) Math.floor(percentage * 100) + "%";
                    }
                    case BAR -> throw new IllegalStateException("unreachable");
                };
                int textHeight = this.getFont().lineHeight;
                int textColor = 0xFF000000 | stack.getBarColor();

                if (config.getOrientation() == ArmorHudConfig.Orientation.HORIZONTAL) {
                    if (!config.getAnchor().isTop()) y -= textHeight;
                    this.getFont().drawShadow(poseStack, dura, x + (SIZE / 2) - this.getFont().width(dura) / 2, y, textColor);
                    if (config.getAnchor().isTop()) y += textHeight;
                } else {
                    int textWidth = this.getFont().width(dura) + 2;
                    int textY = (SIZE - textHeight) / 2;

                    if (extrasSide == ArmorHudConfig.Side.LEFT) x -= textWidth;
                    this.getFont().draw(poseStack, dura, x + 1, y + textY, textColor);
                    if (extrasSide == ArmorHudConfig.Side.RIGHT) x += textWidth;
                }
            }

            // here I draw warning icons if necessary
            if (config.isWarningShown() && shouldShowWarning(stack)) {
                if (config.getWarningBobIntensity() != 0) {
                    int intensity = config.getWarningBobIntensity();
                    y += (int) (this.random.nextInt(intensity) - Math.ceil(intensity / 2F));
                }

                RenderSystem.setShaderTexture(0, WARNING_TEXTURE);

                if (config.getOrientation() == ArmorHudConfig.Orientation.HORIZONTAL) {
                    if (!config.getAnchor().isTop()) y -= WARNING_SIZE + 2;

                    int warnX = (SIZE - WARNING_SIZE) / 2;
                    blit(poseStack, x + warnX, y + 1, 0, 0, WARNING_SIZE, WARNING_SIZE, WARNING_SIZE, WARNING_SIZE);
                } else {
                    if (extrasSide == ArmorHudConfig.Side.LEFT) x -= WARNING_SIZE + 2;

                    int warnY = (SIZE - WARNING_SIZE) / 2;
                    blit(poseStack, x + 1, y + warnY, 0, 0, WARNING_SIZE, WARNING_SIZE, WARNING_SIZE, WARNING_SIZE);
                }

            }
        }
    }

    @Inject(method = "renderEffects", at = @At(value = "INVOKE", target = "Ljava/util/List;iterator()Ljava/util/Iterator;"))
    public void calculateStatusEffectIconsOffset(PoseStack poseStack, CallbackInfo ci, @Share("shift") LocalIntRef shiftRef) {
        ArmorHudConfig config = getManager().getConfig();
        if (!config.isEnabled() || !config.isPushStatusEffectIcons() || config.getAnchor() != ArmorHudConfig.Anchor.TOP
                || config.getSide() != ArmorHudConfig.Side.RIGHT) return;

        Player player = getCameraPlayer();
        if (player == null) return;

        int screenWidth = this.minecraft.getWindow().getGuiScaledWidth();
        int screenHeight = this.minecraft.getWindow().getGuiScaledHeight();

        Optional<Rect2i> rect = getEffectiveWidgetRect(screenWidth, screenHeight, player);
        if (rect.isEmpty()) return;

        shiftRef.set(rect.get().getY() + rect.get().getHeight());
    }

    @ModifyVariable(method = "renderEffects", at = @At(value = "STORE"), ordinal = 3)
    public int statusEffectIconsOffset(int y, @Share("shift") LocalIntRef shiftRef) {
        return y + shiftRef.get();
    }
}
