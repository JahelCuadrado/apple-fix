package com.einsteinmods.applefix.mixin;

import com.einsteinmods.applefix.input.DropShortcut;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ContainerInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Command + drop key throws the hovered stack in containers; see DropShortcut.
 *
 * <p>{@code AbstractContainerScreen#keyPressed} (26.4) throws with {@code slotClicked(slot, id,
 * getContainerClickButton(event), ContainerInput.THROW)}, where button 1 (Control held) means the
 * whole stack. Since 26.4 the same helper also drives keyboard slot navigation, so only the THROW
 * call is changed. Once per key press over a slot.
 */
@Mixin(AbstractContainerScreen.class)
abstract class AbstractContainerScreenMixin {
  private static final int WHOLE_STACK_BUTTON = 1;

  @WrapOperation(
      method = "keyPressed",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;slotClicked(Lnet/minecraft/client/gui/components/inventory/SlotWidget;IILnet/minecraft/world/inventory/ContainerInput;)V"))
  private void applefix$commandDropsStack(
      AbstractContainerScreen<?> screen,
      SlotWidget slotWidget,
      int slotId,
      int button,
      ContainerInput input,
      Operation<Void> original) {
    boolean wholeStack = input == ContainerInput.THROW && DropShortcut.commandDropsStack();
    original.call(screen, slotWidget, slotId, wholeStack ? WHOLE_STACK_BUTTON : button, input);
  }
}
