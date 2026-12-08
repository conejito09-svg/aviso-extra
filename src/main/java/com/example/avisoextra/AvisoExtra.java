package com.example.avisoextra;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;

public class AvisoExtra implements ClientModInitializer {
    private static final int DURACION = 20 * 10; // 20 ticks = 1 segundo
    private static final String MENSAJE = "¡Inventario lleno! Vacíalo o no podrás recoger objetos nuevos";

    private static final SoundEvent SONIDO = SoundEvent.createVariableRangeEvent(
            Identifier.fromNamespaceAndPath("avisoextra", "aviso"));

    private boolean estabaLleno = false;
    private int ticksRestantes = 0;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            LocalPlayer player = client.player;
            if (player == null) {
                estabaLleno = false;
                ticksRestantes = 0;
                return;
            }

            // Los 36 huecos normales (sin armadura ni mano secundaria)
            boolean lleno = player.getInventory().getNonEquipmentItems()
                    .stream().noneMatch(ItemStack::isEmpty);

            // Avisa solo en el momento en que pasa a estar lleno
            if (lleno && !estabaLleno) {
                ticksRestantes = DURACION;
                player.playSound(SONIDO, 1.0F, 1.0F);
            }
            if (!lleno) {
                ticksRestantes = 0;
            }

            // Reenvía el mensaje cada segundo para que no se desvanezca
            if (ticksRestantes > 0) {
                if (ticksRestantes % 20 == 0) {
                    player.sendOverlayMessage(
                            Component.literal(MENSAJE).withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
                }
                ticksRestantes--;
            }
            estabaLleno = lleno;
        });
    }
}
