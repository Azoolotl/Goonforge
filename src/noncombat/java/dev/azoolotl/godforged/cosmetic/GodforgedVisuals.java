package dev.azoolotl.godforged.cosmetic;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static net.minecraft.server.command.CommandManager.literal;

/**
 * Non-combat cosmetic edition.
 *
 * This initializer intentionally exposes only an optional ambient particle aura.
 * It does not register combat abilities, damage handlers, weapons, boss encounters,
 * gem holders, mob overrides, or terrain-changing actions.
 */
public final class GodforgedVisuals implements ModInitializer {
    private static final Set<UUID> AURA_ENABLED = new HashSet<>();
    private static long tickCounter;

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                registerCommands(dispatcher));

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (++tickCounter % 5L != 0L) {
                return;
            }

            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                if (!AURA_ENABLED.contains(player.getUuid())) {
                    continue;
                }

                ServerWorld world = player.getEntityWorld();
                double centerX = player.getX();
                double centerY = player.getY() + 0.9;
                double centerZ = player.getZ();
                double rotation = tickCounter * 0.10;

                // Small, purely decorative orbit. No entity interaction or gameplay effect.
                for (int i = 0; i < 6; i++) {
                    double angle = rotation + (Math.PI * 2.0 * i / 6.0);
                    double x = centerX + Math.cos(angle) * 0.55;
                    double y = centerY + Math.sin(angle * 2.0) * 0.18;
                    double z = centerZ + Math.sin(angle) * 0.55;
                    ParticleEffect particle = (i % 2 == 0)
                            ? ParticleTypes.END_ROD
                            : ParticleTypes.ENCHANT;

                    world.spawnParticles(
                            player, particle, false, false,
                            x, y, z, 1, 0.0, 0.0, 0.0, 0.0
                    );
                }
            }
        });
    }

    private static void registerCommands(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(literal("gfvisuals")
                .then(literal("aura")
                        .executes(context -> {
                            ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                            UUID playerId = player.getUuid();

                            boolean enabled;
                            if (AURA_ENABLED.remove(playerId)) {
                                enabled = false;
                            } else {
                                AURA_ENABLED.add(playerId);
                                enabled = true;
                            }

                            String message = enabled
                                    ? "Celestial aura enabled. Run /gfvisuals aura again to turn it off."
                                    : "Celestial aura disabled.";
                            context.getSource().sendFeedback(() -> Text.literal(message), false);
                            return 1;
                        })));
    }
}
