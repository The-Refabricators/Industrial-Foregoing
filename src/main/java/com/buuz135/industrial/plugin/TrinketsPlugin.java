/*
 * This file is part of Industrial Foregoing.
 *
 * Copyright 2021, Buuz135
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of
 * this software and associated documentation files (the "Software"), to deal in the
 * Software without restriction, including without limitation the rights to use, copy,
 * modify, merge, publish, distribute, sublicense, and/or sell copies of the Software,
 * and to permit persons to whom the Software is furnished to do so, subject to the
 * following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all copies
 * or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED,
 * INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR
 * PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE
 * FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE,
 * ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package com.buuz135.industrial.plugin;

import com.buuz135.industrial.plugin.trinkets.TrinketsIntegration;
import com.hrznstudio.titanium.annotation.plugin.FeaturePlugin;
import com.hrznstudio.titanium.plugin.FeaturePluginInstance;
import com.hrznstudio.titanium.plugin.PluginPhase;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Replaces the NeoForge Curios integration with Trinkets on Fabric.
 * The Infinity Backpack lives in the chest/back slot and the Meat Feeder in the head/hat slot.
 * All Trinkets classes are kept in {@link TrinketsIntegration} so this annotated class can be
 * scanned without Trinkets installed.
 */
@FeaturePlugin(value = "trinkets", type = FeaturePlugin.FeaturePluginType.MOD)
public class TrinketsPlugin implements FeaturePluginInstance {

    public static final String TRINKETS = "trinkets";

    @Override
    public void execute(PluginPhase phase) {
        if (phase == PluginPhase.INIT) {
            TrinketsIntegration.registerFinder();
        }
        if (phase == PluginPhase.COMMON_SETUP) {
            TrinketsIntegration.registerTrinkets();
        }
        if (phase == PluginPhase.CLIENT_SETUP) {
            ClientInit.register();
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class ClientInit {
        static void register() {
            TrinketsIntegration.registerRenderers();
        }
    }
}
