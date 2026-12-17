package dev.testmaster7.crystals;
import com.terraformersmc.modmenu.api.*;
import net.minecraft.client.gui.screens.Screen;
public class Menu implements ModMenuApi {
 @Override public ConfigScreenFactory<?> getModConfigScreenFactory(){return Options::new;}
}
