/*
 * This file is part of SGCraft, licensed under the MIT License (MIT).
 *
 * Copyright (c) AlmuraDev <https://github.com/AlmuraDev>
 * Copyright (c) contributors
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */

package com.almuradev.sgcraft.mod.shield;

import com.almuradev.sgcraft.mod.network.SGNetwork;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Tells players about the city shields raised in their world, so their clients draw a dome whose generator is too far
 * off for them to have loaded: a shield may reach 1200 blocks from it. Once a second, each player is sent their
 * world's domes if they differ from what they were last sent, which covers joining, changing worlds and a shield
 * rising, falling or changing size.
 */
public final class CityShieldSync {

    private static final int EVERY_TICKS = 20;
    // What each player was last sent: their world and its domes
    private static final Map<UUID, ShieldPayloads.Domes> SENT = new HashMap<>();

    private CityShieldSync() {
    }

    /** Sends players their world's domes as they change; called each server tick. */
    public static void tick(final MinecraftServer server) {
        if (server.getTickCount() % CityShieldSync.EVERY_TICKS != 0) {
            return;
        }
        final Map<ResourceKey<Level>, List<ShieldPayloads.Dome>> domes = CityShields.domes();
        for (final ServerPlayer player : server.getPlayerList().getPlayers()) {
            final ResourceKey<Level> world = player.level().dimension();
            final ShieldPayloads.Domes now = new ShieldPayloads.Domes(world.identifier().toString(),
                    domes.getOrDefault(world, List.of()));
            if (!now.equals(CityShieldSync.SENT.get(player.getUUID()))) {
                CityShieldSync.SENT.put(player.getUUID(), now);
                SGNetwork.send(player, now);
            }
        }
        CityShieldSync.SENT.keySet().removeIf(uuid -> server.getPlayerList().getPlayer(uuid) == null);
    }

    /** Forgets what was sent, as the server stops. */
    public static void clear() {
        CityShieldSync.SENT.clear();
    }
}
