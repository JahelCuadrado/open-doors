package com.einsteinmods.opendoors.client.mixin;

import com.einsteinmods.opendoors.client.OpenDoorsClient;
import com.einsteinmods.opendoors.client.screen.FriendsListHosting;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.friends.FriendsOverlayScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The Friends List ({@code FriendsOverlayScreen}): in this player's own world a host row ("My
 * world", "Players…") sits between the tab bar and the tabs' content, inside the panel ({@code
 * extractBackground} draws it around the content only, so it grows up to cover the row; {@code
 * mouseClicked} treats the row as inside), and the tabs give up its height ({@code
 * repositionElements} sizes both); opening it refreshes whose worlds are open. Joinable friends are
 * sorted first by {@code FriendsTabMixin}.
 */
@Mixin(FriendsOverlayScreen.class)
abstract class FriendsOverlayScreenMixin extends Screen {
  /** Vertical spacing of vanilla's tab bar / content column ({@code init}: {@code spacing(8)}). */
  @Unique private static final int COLUMN_SPACING = 8;

  @Unique private int opendoors$hostRowHeight;

  private FriendsOverlayScreenMixin() {
    super(Component.empty());
  }

  /**
   * {@code init} builds the column with the tab bar (first {@code addChild}) and then the content
   * (second): the host row goes between them.
   */
  @WrapOperation(
      method = "init",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/client/gui/layouts/LinearLayout;addChild(Lnet/minecraft/client/gui/layouts/LayoutElement;)Lnet/minecraft/client/gui/layouts/LayoutElement;",
              ordinal = 1))
  private LayoutElement opendoors$addHostRow(
      LinearLayout column, LayoutElement content, Operation<LayoutElement> original) {
    LinearLayout row = FriendsListHosting.hostRow(minecraft, this);
    opendoors$hostRowHeight = row == null ? 0 : FriendsListHosting.HOST_ROW_HEIGHT + COLUMN_SPACING;
    if (row != null) {
      column.addChild(row);
    }
    return original.call(column, content);
  }

  @Inject(method = "init", at = @At("TAIL"))
  private void opendoors$queryDirectory(CallbackInfo info) {
    OpenDoorsClient.online().queryDirectory(true);
  }

  @ModifyArg(
      method = "repositionElements",
      at =
          @At(
              value = "INVOKE",
              target = "Lnet/minecraft/client/gui/screens/friends/FriendsTab;setHeight(I)V"))
  private int opendoors$shrinkFriendsTab(int height) {
    return height - opendoors$hostRowHeight;
  }

  @ModifyArg(
      method = "repositionElements",
      at =
          @At(
              value = "INVOKE",
              target = "Lnet/minecraft/client/gui/screens/friends/PendingTab;setHeight(I)V"))
  private int opendoors$shrinkPendingTab(int height) {
    return height - opendoors$hostRowHeight;
  }

  /** Panel background top: up by the host row. */
  @ModifyArg(
      method = "extractBackground",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V"),
      index = 3)
  private int opendoors$panelTop(int y) {
    return y - opendoors$hostRowHeight;
  }

  /** Panel background height: plus the host row. */
  @ModifyArg(
      method = "extractBackground",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V"),
      index = 5)
  private int opendoors$panelHeight(int height) {
    return height + opendoors$hostRowHeight;
  }

  /** A click on the host row's free space stays in the screen instead of closing it. */
  @ModifyExpressionValue(
      method = "mouseClicked",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/client/gui/layouts/LinearLayout;getRectangle()Lnet/minecraft/client/gui/navigation/ScreenRectangle;"))
  private ScreenRectangle opendoors$panelArea(ScreenRectangle content) {
    if (opendoors$hostRowHeight == 0) {
      return content;
    }
    return new ScreenRectangle(
        content.left(),
        content.top() - opendoors$hostRowHeight,
        content.width(),
        content.height() + opendoors$hostRowHeight);
  }
}
