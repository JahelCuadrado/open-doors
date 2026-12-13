package com.einsteinmods.opendoors.client.mixin;

import com.einsteinmods.opendoors.client.screen.FriendsListHosting;
import java.util.Comparator;
import net.minecraft.client.gui.screens.friends.FriendEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Friends with a joinable world are listed first in the Friends tab: {@code
 * FriendsTab#updateEntries} sorts the entries by the player's chosen order ({@code
 * FriendsListOrder}); joinable worlds go ahead of it, each group keeping that order.
 */
@Mixin(targets = "net.minecraft.client.gui.screens.friends.FriendsTab")
abstract class FriendsTabMixin {
  @ModifyArg(
      method = "updateEntries",
      at = @At(value = "INVOKE", target = "Ljava/util/List;sort(Ljava/util/Comparator;)V"))
  private Comparator<FriendEntry> opendoors$joinableFirst(Comparator<FriendEntry> order) {
    return FriendsListHosting.<FriendEntry>joinableFirst(FriendEntry::playerId)
        .thenComparing(order);
  }
}
