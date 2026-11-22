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

package com.almuradev.sgcraft.mod.client.shield;

import com.almuradev.sgcraft.mod.shield.CityShieldBlockEntity;
import com.almuradev.sgcraft.mod.shield.ShieldPayloads;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Util;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/**
 * The city shields the server says are raised in the player's world, drawn by each loader's world rendering where the
 * generator isn't loaded on this client: a shield reaches far beyond the chunks a client has, and its generator's own
 * renderer draws it only while the generator is loaded. A dome that rises or falls spreads or draws back as the
 * generator's renderer would draw it.
 */
public final class CityShieldDomes {

    // Milliseconds in a tick, to count a dome's spreading in ticks as its generator's renderer does
    private static final double TICK_MILLIS = 50.0;

    // A dome, and since when, by the clock, it has been rising, or falling if it is no longer raised
    private record Shown(ShieldPayloads.Dome dome, long since, boolean up) {
    }

    private static String world = "";
    private static final Map<BlockPos, Shown> SHOWN = new HashMap<>();

    private CityShieldDomes() {
    }

    /** Takes the domes the server says are raised in the player's world. */
    public static void receive(final ShieldPayloads.Domes domes) {
        final long now = Util.getMillis();
        // A world's domes first heard of were raised before the player came, so stand already
        final boolean fresh = !domes.world().equals(CityShieldDomes.world);
        if (fresh) {
            CityShieldDomes.SHOWN.clear();
            CityShieldDomes.world = domes.world();
        }
        final Set<BlockPos> raised = new HashSet<>();
        for (final ShieldPayloads.Dome dome : domes.domes()) {
            raised.add(dome.pos());
            final Shown old = CityShieldDomes.SHOWN.get(dome.pos());
            final long since = fresh ? Long.MIN_VALUE / 2 : old != null && old.up() ? old.since() : now;
            CityShieldDomes.SHOWN.put(dome.pos(), new Shown(dome, since, true));
        }
        for (final Map.Entry<BlockPos, Shown> entry : CityShieldDomes.SHOWN.entrySet()) {
            if (entry.getValue().up() && !raised.contains(entry.getKey())) {
                entry.setValue(new Shown(entry.getValue().dome(), now, false));
            }
        }
    }

    /** Forgets the domes, as the client leaves the server. */
    public static void clear() {
        CityShieldDomes.SHOWN.clear();
        CityShieldDomes.world = "";
    }

    /** Draws the domes whose generators aren't loaded here; each loader calls this as the world's geometry is sent. */
    public static void submit(final PoseStack poseStack, final SubmitNodeCollector collector,
            final LevelRenderState state) {
        final ClientLevel level = Minecraft.getInstance().level;
        if (level == null || CityShieldDomes.SHOWN.isEmpty()
                || !level.dimension().identifier().toString().equals(CityShieldDomes.world)) {
            return;
        }
        final Vec3 camera = state.cameraRenderState.pos;
        final long now = Util.getMillis();
        final double time = level.getGameTime();
        final Iterator<Shown> shown = CityShieldDomes.SHOWN.values().iterator();
        while (shown.hasNext()) {
            final Shown entry = shown.next();
            final ShieldPayloads.Dome dome = entry.dome();
            final float step = CityShieldBlockEntity.spreadStep(dome.above(), dome.below());
            final double ticks = Math.max(0, (now - entry.since()) / CityShieldDomes.TICK_MILLIS);
            final float spread = (float) (entry.up() ? Math.min(1, ticks * step) : Math.max(0, 1 - ticks * step));
            if (spread <= 0 && !entry.up()) {
                shown.remove();
                continue;
            }
            // Its generator's renderer draws it while the generator is loaded here
            if (level.hasChunkAt(dome.pos()) && level.getBlockEntity(dome.pos()) instanceof CityShieldBlockEntity) {
                continue;
            }
            CityShieldRenderer.submitDome(poseStack, collector, camera, dome.pos(), dome.width(), dome.above(),
                    dome.below(), time, spread);
        }
    }
}
