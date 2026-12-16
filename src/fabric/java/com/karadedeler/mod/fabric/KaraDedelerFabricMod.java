package com.karadedeler.mod.fabric;

import com.karadedeler.mod.KaraDedelerModCore;

public final class KaraDedelerFabricMod {
    public KaraDedelerFabricMod() {
        onInitialize();
    }

    public void onInitialize() {
        KaraDedelerModCore.init();
    }
}
