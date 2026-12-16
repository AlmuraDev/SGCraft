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

package com.almuradev.sgcraft.mod.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;

import java.util.function.Supplier;

/**
 * A CPU-side image backed by a GPU texture that can be re-uploaded after drawing into it.
 */
public final class UploadableTexture implements AutoCloseable {

    private final NativeImage pixels;
    private final TextureResources resources;

    public UploadableTexture(final Supplier<String> label, final int width, final int height, final boolean zero) {
        this.pixels = new NativeImage(width, height, zero);
        this.resources = TextureResources.from2dImage(label, this.pixels);
    }

    public NativeImage getPixels() {
        return this.pixels;
    }

    public void upload() {
        this.pixels.writeToGpuTexture(RenderSystem.getDevice().createCommandEncoder(), this.resources.texture());
    }

    public GpuTextureView getTextureView() {
        return this.resources.textureView();
    }

    public GpuSampler getSampler() {
        return this.resources.sampler();
    }

    /** Makes the texture available to render types and blits under {@code id}. */
    public void register(final Identifier id) {
        Minecraft.getInstance().getTextureManager().registerProvider(id, new ExternalTextureProvider(this.resources));
    }

    @Override
    public void close() {
        this.resources.close();
        this.pixels.close();
    }
}
