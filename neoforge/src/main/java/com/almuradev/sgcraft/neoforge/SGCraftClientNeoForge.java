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

package com.almuradev.sgcraft.neoforge;

import com.almuradev.sgcraft.mod.SGCraft;
import com.almuradev.sgcraft.mod.block.entity.SGBlockEntityTypes;
import com.almuradev.sgcraft.mod.client.SGClient;
import com.almuradev.sgcraft.mod.client.StrataScreens;
import com.almuradev.sgcraft.mod.client.computer.DialingComputerRenderer;
import com.almuradev.sgcraft.mod.client.dhd.DhdFuelScreen;
import com.almuradev.sgcraft.mod.client.dhd.DhdItemRenderer;
import com.almuradev.sgcraft.mod.client.dhd.DhdRenderer;
import com.almuradev.sgcraft.mod.client.gate.GateBaseScreen;
import com.almuradev.sgcraft.mod.client.gate.GateFeatureRenderer;
import com.almuradev.sgcraft.mod.client.gate.StargateBaseRenderer;
import com.almuradev.sgcraft.mod.client.generator.GeneratorItemRenderer;
import com.almuradev.sgcraft.mod.client.generator.GeneratorRenderer;
import com.almuradev.sgcraft.mod.client.generator.GeneratorScreen;
import com.almuradev.sgcraft.mod.client.malp.MalpConsoleRenderer;
import com.almuradev.sgcraft.mod.client.jumper.JumperHud;
import com.almuradev.sgcraft.mod.client.jumper.JumperKeys;
import com.almuradev.sgcraft.mod.client.jumper.JumperModel;
import com.almuradev.sgcraft.mod.client.jumper.DroneRenderer;
import com.almuradev.sgcraft.mod.client.jumper.JumperRenderer;
import com.almuradev.sgcraft.mod.client.malp.MalpModel;
import com.almuradev.sgcraft.mod.client.malp.MalpRenderer;
import com.almuradev.sgcraft.mod.client.malp.MalpScreen;
import com.almuradev.sgcraft.mod.client.obelisk.ObeliskItemRenderer;
import com.almuradev.sgcraft.mod.client.obelisk.ObeliskRenderer;
import com.almuradev.sgcraft.mod.client.rings.RingPlatformRenderer;
import com.almuradev.sgcraft.mod.client.rings.RingPlatformScreen;
import com.almuradev.sgcraft.mod.client.power.BatteryChargerScreen;
import com.almuradev.sgcraft.mod.client.power.PowerUnitScreen;
import com.almuradev.sgcraft.mod.client.shield.CityShieldDomes;
import com.almuradev.sgcraft.mod.client.shield.CityShieldRenderer;
import com.almuradev.sgcraft.mod.client.shield.CityShieldScreen;
import com.almuradev.sgcraft.mod.client.strata.StrataViews;
import com.almuradev.sgcraft.mod.client.view.RemoteViewPicture;
import com.almuradev.sgcraft.mod.client.zpm.ZpmScreen;
import com.almuradev.sgcraft.mod.dhd.DhdFuelMenu;
import com.almuradev.sgcraft.mod.entity.SGEntityTypes;
import com.almuradev.sgcraft.mod.gate.GateBaseMenu;
import com.almuradev.sgcraft.mod.generator.NaquadahGeneratorMenu;
import com.almuradev.sgcraft.mod.malp.MalpMenu;
import com.almuradev.sgcraft.mod.power.BatteryChargerMenu;
import com.almuradev.sgcraft.mod.power.PowerUnitMenu;
import com.almuradev.sgcraft.mod.rings.RingPlatformMenu;
import com.almuradev.sgcraft.mod.shield.CityShieldMenu;
import com.almuradev.sgcraft.mod.zpm.ZpmMenu;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterFeatureRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.Objects;

/**
 * Sets up the client: the gate renderer, and the renderer that draws gates' parts.
 */
@EventBusSubscriber(modid = SGCraft.MOD_ID, value = Dist.CLIENT)
public final class SGCraftClientNeoForge {

    private SGCraftClientNeoForge() {
    }

    /**
     * Renderers, menu screens and item renderers are client registries, each entry named as the block entity type,
     * entity type or menu type it is for; NeoForge fills them after the common registries, so the types are known.
     */
    @SubscribeEvent
    public static void registerClientRegistries(final RegisterEvent event) {
        event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, helper -> {
            SGCraftClientNeoForge.renderer(helper, SGBlockEntityTypes.STARGATE_BASE, StargateBaseRenderer::new);
            SGCraftClientNeoForge.renderer(helper, SGBlockEntityTypes.DHD, DhdRenderer::new);
            SGCraftClientNeoForge.renderer(helper, SGBlockEntityTypes.NAQUADAH_GENERATOR, GeneratorRenderer::new);
            SGCraftClientNeoForge.renderer(helper, SGBlockEntityTypes.ASGARD_OBELISK, ObeliskRenderer::new);
            SGCraftClientNeoForge.renderer(helper, SGBlockEntityTypes.RING_PLATFORM, RingPlatformRenderer::new);
            SGCraftClientNeoForge.renderer(helper, SGBlockEntityTypes.MALP_CONSOLE, MalpConsoleRenderer::new);
            SGCraftClientNeoForge.renderer(helper, SGBlockEntityTypes.DIALING_COMPUTER, DialingComputerRenderer::new);
            SGCraftClientNeoForge.renderer(helper, SGBlockEntityTypes.CITY_SHIELD, CityShieldRenderer::new);
        });
        event.register(ClientRegistries.ENTITY_RENDERER, helper -> {
            // The iris's plates are unseen; the iris itself is drawn with its gate
            SGCraftClientNeoForge.entity(helper, SGEntityTypes.IRIS_PLATE, NoopRenderer::new);
            SGCraftClientNeoForge.entity(helper, SGEntityTypes.SEAT, NoopRenderer::new);
            SGCraftClientNeoForge.entity(helper, SGEntityTypes.MALP, MalpRenderer::new);
            SGCraftClientNeoForge.entity(helper, SGEntityTypes.PUDDLE_JUMPER, JumperRenderer::new);
            SGCraftClientNeoForge.entity(helper, SGEntityTypes.DRONE, DroneRenderer::new);
        });
        event.register(ClientRegistries.MENU_SCREEN, SGCraftClientNeoForge::registerScreens);
        event.register(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, helper -> {
            helper.register(DhdItemRenderer.TYPE, DhdItemRenderer.Unbaked.CODEC);
            helper.register(GeneratorItemRenderer.TYPE, GeneratorItemRenderer.Unbaked.CODEC);
            helper.register(ObeliskItemRenderer.TYPE, ObeliskItemRenderer.Unbaked.CODEC);
        });
    }

    private static <T extends BlockEntity, S extends BlockEntityRenderState> void renderer(
            final RegisterEvent.RegisterHelper<BlockEntityRendererProvider<?, ?>> helper,
            final BlockEntityType<? extends T> type, final BlockEntityRendererProvider<T, S> provider) {
        helper.register(Objects.requireNonNull(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type)), provider);
    }

    private static <T extends Entity> void entity(final RegisterEvent.RegisterHelper<EntityRendererProvider<?>> helper,
            final EntityType<? extends T> type, final EntityRendererProvider<T> provider) {
        helper.register(Objects.requireNonNull(BuiltInRegistries.ENTITY_TYPE.getKey(type)), provider);
    }

    private static <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void screen(
            final RegisterEvent.RegisterHelper<MenuScreens.ScreenConstructor<?, ?>> helper,
            final MenuType<? extends M> type, final MenuScreens.ScreenConstructor<M, U> constructor) {
        helper.register(Objects.requireNonNull(BuiltInRegistries.MENU.getKey(type)), constructor);
    }

    @SubscribeEvent
    public static void registerHud(final RegisterHudLayersEvent event) {
        event.registerAbove(VanillaHudLayers.BOSS_OVERLAY, JumperHud.ID,
                JumperHud::extract);
        // Aboard a jumper, the hotbar is drawn as its panels are
        event.wrapLayer(VanillaHudLayers.HOTBAR, hotbar -> graphics -> {
            if (!JumperHud.extractHotbar(graphics)) {
                hotbar.render(graphics);
            }
        });
        // and the player's own bars on its console, in place of the game's
        for (final Identifier bar : new Identifier[] {VanillaHudLayers.PLAYER_HEALTH, VanillaHudLayers.ARMOR_LEVEL,
                VanillaHudLayers.FOOD_LEVEL, VanillaHudLayers.AIR_LEVEL, VanillaHudLayers.CONTEXTUAL_INFO_BAR_BACKGROUND,
                VanillaHudLayers.CONTEXTUAL_INFO_BAR, VanillaHudLayers.EXPERIENCE_LEVEL}) {
            event.wrapLayer(bar, layer -> graphics -> {
                if (!JumperHud.vitalsShown()) {
                    layer.render(graphics);
                }
            });
        }
    }

    @SubscribeEvent
    public static void registerKeys(final RegisterKeyMappingsEvent event) {
        event.registerCategory(JumperKeys.CATEGORY);
        event.register(JumperKeys.DESCEND);
        event.register(JumperKeys.HEADLIGHTS);
        event.register(JumperKeys.POWER);
        event.register(JumperKeys.PODS);
        event.register(JumperKeys.DOOR);
        event.register(JumperKeys.COMPUTER);
        event.register(JumperKeys.SHIELD);
        event.register(JumperKeys.CLOAK);
        event.register(JumperKeys.ARM);
        event.register(JumperKeys.TARGET);
        event.register(JumperKeys.FIRE);
        event.register(JumperKeys.FRIENDLY_FIRE);
    }

    @SubscribeEvent
    public static void registerLayers(final EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(MalpModel.LAYER, MalpModel::createLayer);
        event.registerLayerDefinition(MalpModel.GLOW_LAYER, MalpModel::createGlowLayer);
        event.registerLayerDefinition(JumperModel.LAYER, JumperModel::createLayer);
        event.registerLayerDefinition(JumperModel.GLASS_LAYER, JumperModel::createGlassLayer);
        event.registerLayerDefinition(JumperModel.GLOW_LAYER, JumperModel::createGlowLayer);
    }

    @SubscribeEvent
    public static void setUp(final FMLClientSetupEvent event) {
        SGClient.init();
        // A remote view, and the settings the server sent, go when the client leaves the server
        NeoForge.EVENT_BUS.addListener((final ClientPlayerNetworkEvent.LoggingOut loggingOut) ->
                SGClient.disconnected());
        // City shields whose generators are too far off to be loaded here
        NeoForge.EVENT_BUS.addListener((final SubmitCustomGeometryEvent submit) -> CityShieldDomes.submit(
                submit.getPoseStack(), submit.getSubmitNodeCollector(), submit.getLevelRenderState()));
    }

    private static void registerScreens(
            final RegisterEvent.RegisterHelper<MenuScreens.ScreenConstructor<?, ?>> event) {
        SGCraftClientNeoForge.screen(event, DhdFuelMenu.TYPE, DhdFuelScreen::new);
        SGCraftClientNeoForge.screen(event, GateBaseMenu.TYPE, GateBaseScreen::new);
        SGCraftClientNeoForge.screen(event, PowerUnitMenu.TYPE, PowerUnitScreen::new);
        SGCraftClientNeoForge.<NaquadahGeneratorMenu, AbstractContainerScreen<NaquadahGeneratorMenu>>screen(event,
                NaquadahGeneratorMenu.TYPE, (menu, inventory, title) -> StrataScreens.enabled()
                        ? StrataViews.generator(menu, inventory, title) : new GeneratorScreen(menu, inventory, title));
        SGCraftClientNeoForge.<RingPlatformMenu, AbstractContainerScreen<RingPlatformMenu>>screen(event,
                RingPlatformMenu.TYPE, (menu, inventory, title) -> StrataScreens.enabled()
                        ? StrataViews.ringPlatform(menu, inventory, title)
                                : new RingPlatformScreen(menu, inventory, title));
        SGCraftClientNeoForge.screen(event, BatteryChargerMenu.TYPE, BatteryChargerScreen::new);
        SGCraftClientNeoForge.screen(event, MalpMenu.TYPE, MalpScreen::new);
        SGCraftClientNeoForge.<ZpmMenu, AbstractContainerScreen<ZpmMenu>>screen(event,
                ZpmMenu.SINGLE, (menu, inventory, title) -> StrataScreens.enabled()
                        ? StrataViews.zpm(menu, inventory, title) : new ZpmScreen(menu, inventory, title));
        SGCraftClientNeoForge.<ZpmMenu, AbstractContainerScreen<ZpmMenu>>screen(event,
                ZpmMenu.HUB, (menu, inventory, title) -> StrataScreens.enabled()
                        ? StrataViews.zpm(menu, inventory, title) : new ZpmScreen(menu, inventory, title));
        SGCraftClientNeoForge.<CityShieldMenu, AbstractContainerScreen<CityShieldMenu>>screen(event,
                CityShieldMenu.TYPE, (menu, inventory, title) -> StrataScreens.enabled()
                        ? StrataViews.cityShield(menu, inventory, title)
                                : new CityShieldScreen(menu, inventory, title));
    }

    @SubscribeEvent
    public static void registerFeatureRenderers(final RegisterFeatureRenderersEvent event) {
        event.register(GateFeatureRenderer.TYPE, new GateFeatureRenderer());
    }

    // Remote views, drawn into screens as pictures in pictures
    @SubscribeEvent
    public static void registerPictureInPicture(final RegisterPictureInPictureRenderersEvent event) {
        event.register(RemoteViewPicture.State.class, RemoteViewPicture::new);
    }
}
