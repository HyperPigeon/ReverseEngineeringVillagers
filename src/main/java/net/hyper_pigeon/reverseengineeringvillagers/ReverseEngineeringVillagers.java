package net.hyper_pigeon.reverseengineeringvillagers;

import net.fabricmc.api.ModInitializer;
import net.hyper_pigeon.reverseengineeringvillagers.register.ReverseEngineeringMemories;

public class ReverseEngineeringVillagers implements ModInitializer {

    @Override
    public void onInitialize() {
        ReverseEngineeringMemories.init();
    }
}
