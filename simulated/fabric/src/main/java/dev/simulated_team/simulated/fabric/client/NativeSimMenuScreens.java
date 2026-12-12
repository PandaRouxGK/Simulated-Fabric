package dev.simulated_team.simulated.fabric.client;

import dev.simulated_team.simulated.content.blocks.redstone.linked_typewriter.screen.LinkedTypewriterScreen;
import dev.simulated_team.simulated.index.SimMenuTypes;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public final class NativeSimMenuScreens {
    public static void register(final WritableRegistry<MenuScreens.ScreenConstructor<?, ?>> registry) {
        dev.simulated_team.simulated.fabric.client.gui.NativePartsPreview.register();
        register(registry, SimMenuTypes.LINKED_TYPEWRITER, LinkedTypewriterScreen::new);
    }

    private static <M extends AbstractContainerMenu, U extends net.minecraft.client.gui.screens.Screen & net.minecraft.client.gui.screens.inventory.MenuAccess<M>>
    void register(final WritableRegistry<MenuScreens.ScreenConstructor<?, ?>> registry,
                  final MenuType<? extends M> type,
                  final MenuScreens.ScreenConstructor<M, U> constructor) {
        Registry.register(registry, ResourceKey.create(ClientRegistries.MENU_SCREEN,
                BuiltInRegistries.MENU.getKey(type)), constructor);
    }

    private NativeSimMenuScreens() {
    }
}
