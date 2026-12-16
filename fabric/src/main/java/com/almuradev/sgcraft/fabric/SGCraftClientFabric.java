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

package com.almuradev.sgcraft.fabric;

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
import com.almuradev.sgcraft.mod.network.SGNetwork;
import com.almuradev.sgcraft.mod.power.BatteryChargerMenu;
import com.almuradev.sgcraft.mod.power.PowerUnitMenu;
import com.almuradev.sgcraft.mod.rings.RingPlatformMenu;
import com.almuradev.sgcraft.mod.shield.CityShieldMenu;
import com.almuradev.sgcraft.mod.zpm.ZpmMenu;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.FeatureRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import java.util.Objects;


/**
 * Sets up the client: the gate renderer, and the renderer that draws gates' parts.
 */
public final class SGCraftClientFabric implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        SGCraftClientFabric.renderer(SGBlockEntityTypes.STARGATE_BASE, StargateBaseRenderer::new);
        FeatureRendererRegistry.register(GateFeatureRenderer.TYPE, GateFeatureRenderer::new);
        SGCraftClientFabric.renderer(SGBlockEntityTypes.DHD, DhdRenderer::new);
        SGCraftClientFabric.renderer(SGBlockEntityTypes.NAQUADAH_GENERATOR, GeneratorRenderer::new);
        SGCraftClientFabric.renderer(SGBlockEntityTypes.ASGARD_OBELISK, ObeliskRenderer::new);
        SGCraftClientFabric.renderer(SGBlockEntityTypes.RING_PLATFORM, RingPlatformRenderer::new);
        SGCraftClientFabric.renderer(SGBlockEntityTypes.MALP_CONSOLE, MalpConsoleRenderer::new);
        SGCraftClientFabric.renderer(SGBlockEntityTypes.DIALING_COMPUTER, DialingComputerRenderer::new);
        SGCraftClientFabric.renderer(SGBlockEntityTypes.CITY_SHIELD, CityShieldRenderer::new);
        // The iris's plates are unseen; the iris itself is drawn with its gate
        SGCraftClientFabric.entity(SGEntityTypes.IRIS_PLATE, NoopRenderer::new);
        SGCraftClientFabric.entity(SGEntityTypes.SEAT, NoopRenderer::new);
        ModelLayerRegistry.registerModelLayer(MalpModel.LAYER, MalpModel::createLayer);
        ModelLayerRegistry.registerModelLayer(MalpModel.GLOW_LAYER, MalpModel::createGlowLayer);
        SGCraftClientFabric.entity(SGEntityTypes.MALP, MalpRenderer::new);
        ModelLayerRegistry.registerModelLayer(JumperModel.LAYER, JumperModel::createLayer);
        ModelLayerRegistry.registerModelLayer(JumperModel.GLASS_LAYER, JumperModel::createGlassLayer);
        ModelLayerRegistry.registerModelLayer(JumperModel.GLOW_LAYER, JumperModel::createGlowLayer);
        SGCraftClientFabric.entity(SGEntityTypes.PUDDLE_JUMPER, JumperRenderer::new);
        SGCraftClientFabric.entity(SGEntityTypes.DRONE, DroneRenderer::new);
        KeyMapping.Category.register(JumperKeys.CATEGORY.id());
        KeyMappingHelper.registerKeyMapping(JumperKeys.DESCEND);
        KeyMappingHelper.registerKeyMapping(JumperKeys.HEADLIGHTS);
        KeyMappingHelper.registerKeyMapping(JumperKeys.POWER);
        KeyMappingHelper.registerKeyMapping(JumperKeys.PODS);
        KeyMappingHelper.registerKeyMapping(JumperKeys.DOOR);
        KeyMappingHelper.registerKeyMapping(JumperKeys.COMPUTER);
        KeyMappingHelper.registerKeyMapping(JumperKeys.SHIELD);
        KeyMappingHelper.registerKeyMapping(JumperKeys.CLOAK);
        KeyMappingHelper.registerKeyMapping(JumperKeys.ARM);
        KeyMappingHelper.registerKeyMapping(JumperKeys.TARGET);
        KeyMappingHelper.registerKeyMapping(JumperKeys.FIRE);
        KeyMappingHelper.registerKeyMapping(JumperKeys.FRIENDLY_FIRE);
        HudElementRegistry.attachElementAfter(VanillaHudElements.BOSS_BAR, JumperHud.ID,
                JumperHud::extract);
        // Aboard a jumper, the hotbar is drawn as its panels are
        HudElementRegistry.replaceElement(VanillaHudElements.HOTBAR, hotbar -> graphics -> {
            if (!JumperHud.extractHotbar(graphics)) {
                hotbar.extractRenderState(graphics);
            }
        });
        // and the player's own bars on its console, in place of the game's
        for (final Identifier bar : new Identifier[] {VanillaHudElements.HEALTH_BAR, VanillaHudElements.ARMOR_BAR,
                VanillaHudElements.FOOD_BAR, VanillaHudElements.AIR_BAR, VanillaHudElements.INFO_BAR,
                VanillaHudElements.EXPERIENCE_LEVEL}) {
            HudElementRegistry.replaceElement(bar, element -> graphics -> {
                if (!JumperHud.vitalsShown()) {
                    element.extractRenderState(graphics);
                }
            });
        }
        // Item renderers, renderers and menu screens are client registries, each entry named as what it is for
        Registry.register(BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, DhdItemRenderer.TYPE,
                DhdItemRenderer.Unbaked.CODEC);
        Registry.register(BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, GeneratorItemRenderer.TYPE,
                GeneratorItemRenderer.Unbaked.CODEC);
        Registry.register(BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, ObeliskItemRenderer.TYPE,
                ObeliskItemRenderer.Unbaked.CODEC);
        SGClient.init();
        SGCraftClientFabric.screen(DhdFuelMenu.TYPE, DhdFuelScreen::new);
        SGCraftClientFabric.screen(GateBaseMenu.TYPE, GateBaseScreen::new);
        SGCraftClientFabric.screen(PowerUnitMenu.TYPE, PowerUnitScreen::new);
        SGCraftClientFabric.<NaquadahGeneratorMenu, AbstractContainerScreen<NaquadahGeneratorMenu>>screen(
                NaquadahGeneratorMenu.TYPE, (menu, inventory, title) -> StrataScreens.enabled()
                        ? StrataViews.generator(menu, inventory, title) : new GeneratorScreen(menu, inventory, title));
        SGCraftClientFabric.<RingPlatformMenu, AbstractContainerScreen<RingPlatformMenu>>screen(
                RingPlatformMenu.TYPE, (menu, inventory, title) -> StrataScreens.enabled()
                        ? StrataViews.ringPlatform(menu, inventory, title)
                                : new RingPlatformScreen(menu, inventory, title));
        SGCraftClientFabric.screen(BatteryChargerMenu.TYPE, BatteryChargerScreen::new);
        SGCraftClientFabric.screen(MalpMenu.TYPE, MalpScreen::new);
        SGCraftClientFabric.<ZpmMenu, AbstractContainerScreen<ZpmMenu>>screen(
                ZpmMenu.SINGLE, (menu, inventory, title) -> StrataScreens.enabled()
                        ? StrataViews.zpm(menu, inventory, title) : new ZpmScreen(menu, inventory, title));
        SGCraftClientFabric.<ZpmMenu, AbstractContainerScreen<ZpmMenu>>screen(
                ZpmMenu.HUB, (menu, inventory, title) -> StrataScreens.enabled()
                        ? StrataViews.zpm(menu, inventory, title) : new ZpmScreen(menu, inventory, title));
        SGCraftClientFabric.<CityShieldMenu, AbstractContainerScreen<CityShieldMenu>>screen(
                CityShieldMenu.TYPE, (menu, inventory, title) -> StrataScreens.enabled()
                        ? StrataViews.cityShield(menu, inventory, title)
                                : new CityShieldScreen(menu, inventory, title));
        SGNetwork.clientbound().forEach(SGCraftClientFabric::receive);
        // Remote views, drawn into screens as pictures in pictures; they, and the settings the server sent, go when
        // the client leaves the server
        PictureInPictureRendererRegistry.register(context -> new RemoteViewPicture());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> SGClient.disconnected());
        // City shields whose generators are too far off to be loaded here
        LevelRenderEvents.COLLECT_SUBMITS.register(context -> CityShieldDomes.submit(context.poseStack(),
                context.submitNodeCollector(), context.levelState()));
    }

    // Fabric runs these receivers on the client's main thread
    private static <T extends CustomPacketPayload> void receive(final SGNetwork.Clientbound<T> spec) {
        ClientPlayNetworking.registerGlobalReceiver(spec.type(),
                (payload, context) -> SGNetwork.handleOnClient(payload));
    }

    private static <T extends BlockEntity, S extends BlockEntityRenderState> void renderer(
            final BlockEntityType<? extends T> type, final BlockEntityRendererProvider<T, S> provider) {
        Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER,
                Objects.requireNonNull(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type)), provider);
    }

    private static <T extends Entity> void entity(final EntityType<? extends T> type,
            final EntityRendererProvider<T> provider) {
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER,
                Objects.requireNonNull(BuiltInRegistries.ENTITY_TYPE.getKey(type)), provider);
    }

    private static <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void screen(
            final MenuType<? extends M> type, final MenuScreens.ScreenConstructor<M, U> constructor) {
        Registry.register(BuiltInClientRegistries.MENU_SCREEN,
                Objects.requireNonNull(BuiltInRegistries.MENU.getKey(type)), constructor);
    }
}
