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

package com.almuradev.sgcraft.mod.client.tool;

import com.almuradev.sgcraft.api.address.Address;
import com.almuradev.sgcraft.mod.client.ClientPlatform;
import com.almuradev.sgcraft.mod.gate.DialStyle;
import com.almuradev.sgcraft.mod.gate.GlyphText;
import com.almuradev.sgcraft.mod.tool.ToolPayloads.BookEntry;
import com.almuradev.sgcraft.mod.tool.ToolPayloads.GateInfo;
import com.almuradev.sgcraft.mod.tool.ToolPayloads.PddAction;
import com.almuradev.sgcraft.mod.tool.ToolPayloads.PddState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * The PDD, the personal dialing device: the addresses kept on the PDD itself, dialed from the gate near its holder,
 * each with what the gate it reaches is doing and the world it is in, or that it is gone. Choosing an entry fills the boxes below the list,
 * which add, rename and remove entries; the gate's own address can be added with a click. The search box above the list
 * narrows it, and entries can't be moved up or down while it does.
 */
public final class PddScreen extends Screen {

    private static final int LIST_WIDTH = 320;
    private static final int ROW = 24;
    private static final int REFRESH_TICKS = 20;
    // The screen's bottom margin, the space the boxes and buttons take below the list, and the strip above the boxes
    // where the list's count is written
    private static final int BOTTOM = 100;
    private static final int COUNT_HEIGHT = 12;
    // Where the search box is, and the list below it
    private static final int SEARCH_TOP = 34;
    private static final int LIST_TOP = PddScreen.SEARCH_TOP + ListSearch.HEIGHT + 4;

    private PddState state;
    private final ListSearch search = new ListSearch();
    private @Nullable Entries list;
    private @Nullable EditBox name;
    private @Nullable EditBox address;
    private @Nullable Button up;
    private @Nullable Button down;
    private @Nullable Button dial;
    private @Nullable Button disconnect;
    private @Nullable Button addHere;
    private int ticks;
    private boolean filled;

    // What the server last told the player, kept until they do something else: the state sent each second has none,
    // and would otherwise clear a failed dial's reason before it could be read
    private String message;

    public PddScreen(final PddState state) {
        super(Component.translatableWithFallback("screen.sgcraft.pdd", "Personal Dialing Device"));
        this.state = state;
        this.message = state.message();
    }

    /** Shows a newer state from the server, keeping what the player has typed. */
    public void update(final PddState state) {
        this.state = state;
        if (!state.message().isEmpty()) {
            this.message = state.message();
        }
        this.refill();
        this.updateButtons();
    }

    // Shows the entries that match the search, keeping the chosen one chosen while it is shown
    private void refill() {
        if (this.list != null) {
            final String selected = this.list.getSelected() == null ? "" : this.list.getSelected().entry.address();
            this.list.fill(this.state.entries(), selected);
        }
    }

    @Override
    protected void init() {
        final int left = (this.width - PddScreen.LIST_WIDTH) / 2;
        final int bottom = this.height - PddScreen.BOTTOM;
        this.addRenderableWidget(this.search.box(this.font, left, PddScreen.SEARCH_TOP, PddScreen.LIST_WIDTH, () -> {
            this.refill();
            this.updateButtons();
        }));
        this.addRenderableWidget(this.search.clear(left, PddScreen.SEARCH_TOP, PddScreen.LIST_WIDTH));
        this.list = this.addRenderableWidget(new Entries(this.minecraft, PddScreen.LIST_WIDTH,
                bottom - PddScreen.LIST_TOP - PddScreen.COUNT_HEIGHT, PddScreen.LIST_TOP));
        this.list.setX(left);
        this.list.fill(this.state.entries(), "");
        this.name = this.addRenderableWidget(new EditBox(this.font, left, bottom + 6, 180, 20,
                Component.translatableWithFallback("screen.sgcraft.pdd.name", "Name")));
        this.name.setMaxLength(48);
        this.name.setHint(Component.translatableWithFallback("screen.sgcraft.pdd.name", "Name"));
        this.address = this.addRenderableWidget(new EditBox(this.font, left + 186, bottom + 6, 134, 20,
                Component.translatableWithFallback("screen.sgcraft.pdd.address", "Address")));
        this.address.setMaxLength(11);
        this.address.setHint(Component.translatableWithFallback("screen.sgcraft.pdd.address", "Address"));
        this.address.setResponder(text -> this.updateButtons());
        // Opened by sneaking and using the PDD on a gate: that gate's address, ready to add (once, not on a resize).
        // If the PDD already has it, its entry is chosen instead, and the player told so.
        if (this.state.fillAddress() && !this.filled) {
            this.filled = true;
            final String here = this.state.gate().map(GateInfo::address).orElse("");
            if (!here.isEmpty()) {
                // The server marks the entry that reaches this gate, whichever form of its address the PDD keeps (one
                // naming its world, as a rule, where the gate gives its own world's shorter form)
                final Optional<BookEntry> existing = this.state.entries().stream().filter(BookEntry::own).findFirst();
                if (existing.isPresent()) {
                    this.list.select(existing.get().address());
                    this.choose(existing.get());
                    // On the screen's message line: chat is hidden while the screen is open
                    this.message = Component.translatableWithFallback("screen.sgcraft.pdd.already_listed",
                            "%s is already in this PDD, as %s", existing.get().address(), existing.get().name())
                            .getString();
                } else {
                    this.address.setValue(here);
                }
            }
        }
        final int row1 = bottom + 32;
        final int w = 62;
        this.addRenderableWidget(PddScreen.button("screen.sgcraft.pdd.add", "Add", left, row1, w,
                () -> this.send(PddAction.Kind.ADD, 0)));
        this.addRenderableWidget(PddScreen.button("screen.sgcraft.pdd.rename", "Rename", left + 64, row1, w,
                () -> this.send(PddAction.Kind.RENAME, 0)));
        this.addRenderableWidget(PddScreen.button("screen.sgcraft.pdd.remove", "Remove", left + 128, row1, w,
                () -> this.send(PddAction.Kind.REMOVE, 0)));
        this.up = this.addRenderableWidget(PddScreen.button("screen.sgcraft.pdd.up", "Up", left + 192, row1, w,
                () -> this.move(-1)));
        this.down = this.addRenderableWidget(PddScreen.button("screen.sgcraft.pdd.down", "Down", left + 256, row1,
                64, () -> this.move(1)));
        final int row2 = bottom + 56;
        this.dial = this.addRenderableWidget(PddScreen.button("screen.sgcraft.pdd.dial", "Dial", left, row2, 78,
                this::dial));
        this.disconnect = this.addRenderableWidget(PddScreen.button("screen.sgcraft.pdd.disconnect", "Disconnect",
                left + 80, row2, 78, () -> this.send(PddAction.Kind.DISCONNECT, 0)));
        this.addHere = this.addRenderableWidget(PddScreen.button("screen.sgcraft.pdd.add_here", "Add this gate",
                left + 160, row2, 78, this::addHere));
        this.addRenderableWidget(PddScreen.button("screen.sgcraft.close", "Close", left + 240, row2, 80,
                this::onClose));
        this.updateButtons();
    }

    private static Button button(final String key, final String fallback, final int x, final int y, final int width,
            final Runnable action) {
        return Button.builder(Component.translatableWithFallback(key, fallback), b -> action.run())
                .bounds(x, y, width, 20).build();
    }

    private void updateButtons() {
        final Optional<GateInfo> gate = this.state.gate();
        final boolean idle = gate.map(g -> g.state().equals("idle")).orElse(false);
        if (this.dial != null && this.address != null) {
            // A gate can't dial itself, so the entry for the gate near the player doesn't dial
            final String typed = this.address.getValue();
            this.dial.active = idle && Address.parse(typed).isPresent() && this.state.entries().stream()
                    .noneMatch(entry -> entry.own() && entry.address().equals(typed));
        }
        if (this.disconnect != null) {
            this.disconnect.active = gate.isPresent() && !idle;
        }
        if (this.addHere != null) {
            this.addHere.active = gate.map(g -> !g.address().isEmpty()).orElse(false);
        }
        // Not while searching: an entry would swap places with one that isn't shown
        if (this.up != null && this.down != null) {
            this.up.active = !this.search.searching();
            this.down.active = !this.search.searching();
        }
    }

    private void addHere() {
        this.state.gate().ifPresent(gate -> {
            if (this.address != null && this.name != null) {
                this.address.setValue(gate.address());
                if (this.name.getValue().isBlank()) {
                    this.name.setValue(gate.address());
                }
                this.send(PddAction.Kind.ADD, 0);
            }
        });
    }

    // Dials and closes the screen at once, so the player sees the gate dial; why a dial fails shows over the hotbar
    private void dial() {
        this.send(PddAction.Kind.DIAL, 0);
        this.onClose();
    }

    private void move(final int by) {
        if (this.list == null || this.list.getSelected() == null || this.search.searching()) {
            return;
        }
        final int index = this.state.entries().indexOf(this.list.getSelected().entry) + by;
        if (index >= 0 && index < this.state.entries().size()) {
            this.send(PddAction.Kind.MOVE, index);
        }
    }

    private void send(final PddAction.Kind kind, final int index) {
        final String address = this.address == null ? "" : this.address.getValue();
        final String name = this.name == null ? "" : this.name.getValue();
        this.message = "";
        ClientPlatform.get().sendToServer(new PddAction(kind, address, name, index));
    }

    // Choosing an entry puts it in the boxes, ready to dial, rename or remove
    void choose(final BookEntry entry) {
        if (this.name != null && this.address != null) {
            this.name.setValue(entry.name());
            this.address.setValue(entry.address());
        }
        this.updateButtons();
    }

    @Override
    public void tick() {
        if (++this.ticks % PddScreen.REFRESH_TICKS == 0) {
            ClientPlatform.get().sendToServer(PddAction.of(PddAction.Kind.REFRESH));
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractRenderState(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY,
            final float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(this.font, this.title, this.width / 2, 8, 0xFFFFFFFF);
        final Component gate = this.state.gate().map(PddScreen::describe).orElse(
                Component.translatableWithFallback("screen.sgcraft.pdd.no_gate",
                        "No gate near you. You can still change its addresses"));
        graphics.centeredText(this.font, gate, this.width / 2, 22, 0xFFAAAAAA);
        if (!this.message.isEmpty()) {
            graphics.centeredText(this.font, this.message, this.width / 2, this.height - 16, 0xFFFF6060);
        }
        if (this.list != null) {
            final Component count = Component.translatableWithFallback("screen.sgcraft.pdd.addresses_count",
                    "Addresses: %s", this.state.entries().size());
            graphics.text(this.font, count, this.list.getX() + 2,
                    this.height - PddScreen.BOTTOM - PddScreen.COUNT_HEIGHT + 5, 0xFF808080); // clear of the list's edge
        }
    }

    private static Component describe(final GateInfo gate) {
        final Component address = Address.parse(gate.address())
                .<Component>map(a -> Component.literal(gate.address() + " ")
                        .append(GlyphText.of(a, PddScreen.style(gate))))
                .orElse(Component.translatableWithFallback("screen.sgcraft.pdd.hidden", "address hidden"));
        return Component.translatableWithFallback("screen.sgcraft.pdd.gate", "This gate: %s, %s", address,
                GateStatusText.of(gate.state()));
    }

    /** @return the style of glyphs a gate's address is drawn in */
    public static DialStyle style(final GateInfo gate) {
        if (gate.type().equals("sgcraft:pegasus")) {
            return DialStyle.PEGASUS;
        }
        return gate.type().equals("sgcraft:universe") ? DialStyle.UNIVERSE : DialStyle.MILKY_WAY;
    }

    /** The address book, one entry a row: its name, and its address in letters and glyphs. */
    final class Entries extends ObjectSelectionList<Entries.Row> {

        Entries(final Minecraft minecraft, final int width, final int height, final int y) {
            super(minecraft, width, height, y, PddScreen.ROW);
        }

        void fill(final List<BookEntry> entries, final String selected) {
            // Where it was scrolled to stays, rather than going back to the chosen row as choosing it would
            final double scrolled = this.scrollAmount();
            this.clearEntries();
            for (final BookEntry entry : entries) {
                if (!PddScreen.this.search.matches(entry.name(), entry.world(), entry.address())) {
                    continue;
                }
                final Row row = new Row(entry);
                this.addEntry(row);
                if (entry.address().equals(selected)) {
                    this.setSelected(row);
                }
            }
            this.setScrollAmount(scrolled);
        }

        // Its scroll bar is drawn just past its right edge, where a screen hands it no clicks; it takes them there too,
        // so the bar can be pressed and dragged
        @Override
        public boolean isMouseOver(final double x, final double y) {
            return super.isMouseOver(x, y) || this.scrollable() && this.isOverScrollbar(x, y);
        }

        // Chooses the shown entry with this address and scrolls to it
        void select(final String address) {
            for (final Row row : this.children()) {
                if (row.entry.address().equals(address)) {
                    this.setSelected(row);
                    this.scrollToEntry(row);
                    return;
                }
            }
        }

        @Override
        public int getRowWidth() {
            return PddScreen.LIST_WIDTH - 12;
        }

        final class Row extends ObjectSelectionList.Entry<Row> {

            private final BookEntry entry;

            Row(final BookEntry entry) {
                this.entry = entry;
            }

            @Override
            public Component getNarration() {
                return Component.literal(this.entry.name() + ", " + this.entry.address());
            }

            @Override
            public void extractContent(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY,
                    final boolean hovered, final float a) {
                final PddScreen screen = PddScreen.this;
                // The gate near the player, which it can't dial, is grayed; the world its gate is in follows the name
                graphics.text(screen.font, this.entry.name(), this.getContentX() + 2, this.getContentY() + 1,
                        this.entry.own() ? 0xFF808080 : 0xFFFFFFFF);
                if (!this.entry.world().isEmpty()) {
                    graphics.text(screen.font, ExplorerScreen.worldName(this.entry.world()),
                            this.getContentX() + 8 + screen.font.width(this.entry.name()), this.getContentY() + 1,
                            0xFF909090);
                }
                graphics.text(screen.font, this.entry.address(), this.getContentX() + 2, this.getContentY() + 11,
                        0xFF8FB8FF);
                // What the gate it reaches is doing, or that it is gone
                graphics.text(screen.font, GateStatusText.of(this.entry.status()),
                        this.getContentX() + 6 + screen.font.width(this.entry.address()), this.getContentY() + 11,
                        0xFFFFFFFF);
                final DialStyle style = screen.state.gate().map(PddScreen::style).orElse(DialStyle.MILKY_WAY);
                Address.parse(this.entry.address()).ifPresent(address -> {
                    final Component glyphs = GlyphText.of(address, style);
                    graphics.text(screen.font, glyphs, this.getContentRight() - screen.font.width(glyphs) - 2,
                            this.getContentY() + 5, 0xFFFFFFFF);
                });
            }

            @Override
            public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
                Entries.this.setSelected(this);
                PddScreen.this.choose(this.entry);
                if (doubleClick && PddScreen.this.dial != null && PddScreen.this.dial.active) {
                    PddScreen.this.dial();
                }
                return true;
            }
        }
    }
}
