package jikui.seasonalchests;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;

/** Entry point: apply the look on startup and add a button to the pause menu. */
public class SeasonalChestsClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // Wait until client resources are loaded before touching the pack repository.
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> VariantManager.applyOnStartup());

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof PauseScreen) {
                Button entry = Button.builder(
                        Component.translatable("seasonalchests.pause_button"),
                        b -> client.setScreenAndShow(new ChestScreen()))
                        .bounds(6, scaledHeight - 26, 120, 20)
                        .build();
                Screens.getWidgets(screen).add(entry);
            }
        });
    }
}
