package gg.zr0x8.nightvision;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path config_dir = FabricLoader.getInstance().getConfigDir();
    private static final Path config_file = config_dir.resolve("night-vision.json");
    private static ConfigData config_data;

    public static ConfigData getConfigData() {
        if (config_data != null) return config_data;

        if (Files.exists(config_file)) {
            try (BufferedReader reader = Files.newBufferedReader(config_file)) {
                config_data = GSON.fromJson(reader, ConfigData.class);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (config_data == null) {
            config_data = ConfigData.getDefault();
            config_data.save();
        }

        return config_data;
    }

    public static Screen createConfigScreen(Screen parent) {
        ConfigData data = getConfigData();
        ConfigBuilder builder = ConfigBuilder.create().setParentScreen(parent).setTitle(Text.of("night vision"));

        ConfigCategory general = builder.getOrCreateCategory(Text.of("general configuration"));

        ConfigEntryBuilder entryBuilder = builder.entryBuilder();

        general.addEntry(entryBuilder.startBooleanToggle(Text.of("u want no blind?"), data.no_blindness)
                .setDefaultValue(false)
                .setYesNoTextSupplier(value->value
                        ? Text.literal("yh bro").formatted(Formatting.GREEN)
                        : Text.literal("hell na").formatted(Formatting.RED))
                .setSaveConsumer(newValue -> data.no_blindness = newValue).build());

        builder.setSavingRunnable(data::save);

        return builder.build();
    }

    public static class ConfigData {
        public boolean no_blindness;

        public ConfigData(boolean no_blindness) {
            this.no_blindness = no_blindness;
        }

        public static ConfigData getDefault() {
            return new ConfigData(false);
        }

        public void save() {
            try {
                Files.createDirectories(config_dir);
                try (BufferedWriter writer = Files.newBufferedWriter(config_file)) {
                    GSON.toJson(this, writer);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
