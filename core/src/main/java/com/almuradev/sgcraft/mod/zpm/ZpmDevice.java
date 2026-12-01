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

package com.almuradev.sgcraft.mod.zpm;

/**
 * The blocks that hold ZPMs for gates and cables, as in the original.
 */
public enum ZpmDevice {

    /** The ZPM console: one ZPM, whose gate energy gates and an energy converter draw on. */
    CONSOLE(1),
    /** The ZPM interface cart: one ZPM, whose gate energy gates and an energy converter draw on. */
    CART(1),
    /**
     * The ZPM hub: three ZPMs, whose gate energy gates and an energy converter draw on. The more it holds, the further
     * each goes: with two it draws half as much from them, with three a third.
     */
    HUB(3);

    private final int slots;

    ZpmDevice(final int slots) {
        this.slots = slots;
    }

    /** @return how many ZPMs it holds */
    public int slots() {
        return this.slots;
    }

    /**
     * @return the most energy it gives other mods' cables and machines each tick, with this many charged ZPMs in it:
     *     the console's and cart's are the server's {@code zpm.output_per_tick}, a tier of TechReborn's, and a hub's
     *     goes up a tier, four times as much, for each charged ZPM past the first, as the original's high, extreme and
     *     insane voltages (512, 2048 and 8192 a tick unless set)
     */
    public long output(final long perTick, final int loaded) {
        if (this != ZpmDevice.HUB || loaded <= 1) {
            return perTick;
        }
        return perTick << (2 * Math.min(loaded - 1, this.slots - 1));
    }

    /**
     * @return the most energy it gives other mods each tick with this many charged ZPMs in it, by the server's
     *     settings as this side knows them; none with none
     */
    public long output(final int loaded) {
        return loaded <= 0 ? 0 : this.output(ZpmSettings.current().outputPerTick(), loaded);
    }

    /**
     * @return the name of TechReborn's tier an amount given each tick falls in, as its machines and cables are rated:
     *     micro 8, low 32, medium 128, high 512, extreme 2048, insane 8192, and infinite past that
     */
    public static String tier(final long perTick) {
        if (perTick <= 8) {
            return "micro";
        }
        if (perTick <= 32) {
            return "low";
        }
        if (perTick <= 128) {
            return "medium";
        }
        if (perTick <= 512) {
            return "high";
        }
        if (perTick <= 2048) {
            return "extreme";
        }
        return perTick <= 8192 ? "insane" : "infinite";
    }

    /** @return how many times further its energy goes with this many ZPMs in it */
    public int efficiency(final int loaded) {
        return this == ZpmDevice.HUB ? Math.max(1, loaded) : 1;
    }
}
