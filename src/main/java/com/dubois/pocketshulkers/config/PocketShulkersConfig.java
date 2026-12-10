package com.dubois.pocketshulkers.config;

import com.dubois.pocketshulkers.PocketShulkersMod;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class PocketShulkersConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
	private static final Path CONFIG_PATH = FabricLoader.getInstance()
			.getConfigDir()
			.resolve("pocket-shulkers.json");

	private static volatile PocketShulkersConfig instance = createDefault();

	public boolean allowRightClickOpen = true;
	public boolean enableVacuumUpgrade = true;
	public boolean enableFilteredVacuumUpgrade = true;
	public boolean enableDispenserUpgrade = true;

	/**
	 * Probability (0.0 to 1.0) per End City Treasure chest to generate one Smithing Template.
	 * Set to 0.0 to disable built-in End City loot injection (e.g. if using a custom datapack).
	 */
	public float endCityTemplateChance = 0.22f;

	public int vacuumWeight = 1;
	public int filteredVacuumWeight = 1;
	public int dispenserWeight = 1;

	public static PocketShulkersConfig createDefault() {
		return new PocketShulkersConfig();
	}

	public static PocketShulkersConfig get() {
		return instance;
	}

	public static Path getConfigPath() {
		return CONFIG_PATH;
	}

	public static synchronized PocketShulkersConfig load() {
		if (!Files.exists(CONFIG_PATH)) {
			PocketShulkersConfig defaults = createDefault();
			save(defaults);
			instance = defaults;
			PocketShulkersMod.LOGGER.info("Created default Pocket Shulkers config at {}", CONFIG_PATH);
			return defaults;
		}
		try (Reader reader = Files.newBufferedReader(CONFIG_PATH, StandardCharsets.UTF_8)) {
			PocketShulkersConfig loaded = GSON.fromJson(reader, PocketShulkersConfig.class);
			if (loaded == null) {
				loaded = createDefault();
			}
			loaded.sanitize();
			instance = loaded;
			PocketShulkersMod.LOGGER.info("Loaded Pocket Shulkers config (endCityChance={}%)",
					Math.round(loaded.endCityTemplateChance * 100));
			return loaded;
		} catch (IOException | JsonParseException e) {
			PocketShulkersMod.LOGGER.error("Failed to read Pocket Shulkers config at {}, using defaults", CONFIG_PATH, e);
			PocketShulkersConfig defaults = createDefault();
			instance = defaults;
			return defaults;
		}
	}

	public static synchronized void save(PocketShulkersConfig config) {
		try {
			Files.createDirectories(CONFIG_PATH.getParent());
			try (Writer writer = Files.newBufferedWriter(CONFIG_PATH, StandardCharsets.UTF_8)) {
				GSON.toJson(config, writer);
			}
		} catch (IOException e) {
			PocketShulkersMod.LOGGER.error("Failed to save Pocket Shulkers config to {}", CONFIG_PATH, e);
		}
	}

	public static synchronized void applyAndSave(PocketShulkersConfig updated) {
		updated.sanitize();
		instance = updated;
		save(updated);
	}

	public PocketShulkersConfig copy() {
		PocketShulkersConfig clone = new PocketShulkersConfig();
		clone.allowRightClickOpen = this.allowRightClickOpen;
		clone.enableVacuumUpgrade = this.enableVacuumUpgrade;
		clone.enableFilteredVacuumUpgrade = this.enableFilteredVacuumUpgrade;
		clone.enableDispenserUpgrade = this.enableDispenserUpgrade;
		clone.endCityTemplateChance = this.endCityTemplateChance;
		clone.vacuumWeight = this.vacuumWeight;
		clone.filteredVacuumWeight = this.filteredVacuumWeight;
		clone.dispenserWeight = this.dispenserWeight;
		return clone;
	}

	private void sanitize() {
		this.endCityTemplateChance = Math.clamp(this.endCityTemplateChance, 0.0f, 1.0f);
		this.vacuumWeight = Math.clamp(this.vacuumWeight, 0, 1000);
		this.filteredVacuumWeight = Math.clamp(this.filteredVacuumWeight, 0, 1000);
		this.dispenserWeight = Math.clamp(this.dispenserWeight, 0, 1000);
	}
}
