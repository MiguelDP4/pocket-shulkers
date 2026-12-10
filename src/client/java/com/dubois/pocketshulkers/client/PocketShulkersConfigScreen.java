package com.dubois.pocketshulkers.client;

import com.dubois.pocketshulkers.config.PocketShulkersConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

public class PocketShulkersConfigScreen extends Screen {
	private final Screen parent;
	private PocketShulkersConfig draft;
	private ConfigList list;
	private Component statusMessage = Component.empty();
	private int statusColor = 0xFFAAAAAA;

	public PocketShulkersConfigScreen(Screen parent) {
		super(Component.translatable("screen.pocket-shulkers.title"));
		this.parent = parent;
		this.draft = PocketShulkersConfig.get().copy();
	}

	@Override
	protected void init() {
		int listTop = 32;
		int listBottom = this.height - 42;
		this.list = new ConfigList(this.minecraft, this.width, Math.max(40, listBottom - listTop), listTop, 26);
		this.populateEntries();
		this.addRenderableWidget(this.list);

		int bottomY = this.height - 28;
		int btnGap = 6;
		int resetW = 84;
		int openW = 84;
		int cancelW = 76;
		int saveW = 114;
		int totalBottomW = resetW + openW + cancelW + saveW + btnGap * 3;
		int bx = (this.width - totalBottomW) / 2;

		this.addRenderableWidget(Button.builder(Component.translatable("screen.pocket-shulkers.button.reset"), btn -> {
			this.draft = PocketShulkersConfig.createDefault();
			this.statusMessage = Component.translatable("screen.pocket-shulkers.status.reset");
			this.statusColor = 0xFFFFDD66;
			this.rebuildWidgets();
		}).bounds(bx, bottomY, resetW, 20).build());
		bx += resetW + btnGap;

		this.addRenderableWidget(Button.builder(Component.translatable("screen.pocket-shulkers.button.open_json"), btn -> {
			if (!Files.exists(PocketShulkersConfig.getConfigPath())) {
				PocketShulkersConfig.save(PocketShulkersConfig.get());
			}
			openConfigFile(PocketShulkersConfig.getConfigPath());
		}).bounds(bx, bottomY, openW, 20).build());
		bx += openW + btnGap;

		this.addRenderableWidget(Button.builder(Component.translatable("screen.pocket-shulkers.button.cancel"), btn -> this.onClose())
				.bounds(bx, bottomY, cancelW, 20).build());
		bx += cancelW + btnGap;

		this.addRenderableWidget(Button.builder(
						Component.translatable("screen.pocket-shulkers.button.save").withStyle(ChatFormatting.GREEN),
						btn -> {
							PocketShulkersConfig.applyAndSave(this.draft.copy());
							this.onClose();
						})
				.bounds(bx, bottomY, saveW, 20).build());
	}

	private void populateEntries() {
		this.list.clearAllEntries();
		this.list.addConfigEntry(new SectionHeaderEntry(Component.translatable("screen.pocket-shulkers.section.features")));
		this.list.addConfigEntry(new ToggleEntry(Component.translatable("screen.pocket-shulkers.option.right_click_open"),
				() -> draft.allowRightClickOpen, v -> draft.allowRightClickOpen = v));
		this.list.addConfigEntry(new ToggleEntry(Component.translatable("screen.pocket-shulkers.option.enable_vacuum"),
				() -> draft.enableVacuumUpgrade, v -> draft.enableVacuumUpgrade = v));
		this.list.addConfigEntry(new ToggleEntry(Component.translatable("screen.pocket-shulkers.option.enable_filtered_vacuum"),
				() -> draft.enableFilteredVacuumUpgrade, v -> draft.enableFilteredVacuumUpgrade = v));
		this.list.addConfigEntry(new ToggleEntry(Component.translatable("screen.pocket-shulkers.option.enable_dispenser"),
				() -> draft.enableDispenserUpgrade, v -> draft.enableDispenserUpgrade = v));

		this.list.addConfigEntry(new SectionHeaderEntry(Component.translatable("screen.pocket-shulkers.section.loot")));
		this.list.addConfigEntry(new NumberEntry(Component.translatable("screen.pocket-shulkers.option.end_city_chance"),
				() -> Math.round(draft.endCityTemplateChance * 100.0f),
				pct -> draft.endCityTemplateChance = Math.clamp(pct, 0, 100) / 100.0f,
				0, 100));
		this.list.addConfigEntry(new NumberEntry(Component.translatable("screen.pocket-shulkers.option.vacuum_weight"),
				() -> draft.vacuumWeight,
				v -> draft.vacuumWeight = Math.clamp(v, 0, 1000),
				0, 1000));
		this.list.addConfigEntry(new NumberEntry(Component.translatable("screen.pocket-shulkers.option.filtered_vacuum_weight"),
				() -> draft.filteredVacuumWeight,
				v -> draft.filteredVacuumWeight = Math.clamp(v, 0, 1000),
				0, 1000));
		this.list.addConfigEntry(new NumberEntry(Component.translatable("screen.pocket-shulkers.option.dispenser_weight"),
				() -> draft.dispenserWeight,
				v -> draft.dispenserWeight = Math.clamp(v, 0, 1000),
				0, 1000));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		graphics.centeredText(this.font, this.title, this.width / 2, 12, 0xFFFFFFFF);
		if (!this.statusMessage.getString().isEmpty()) {
			graphics.centeredText(this.font, this.statusMessage, this.width / 2, this.height - 39, this.statusColor);
		}
	}

	@Override
	public void onClose() {
		if (this.minecraft != null) {
			this.minecraft.gui.setScreen(this.parent);
		}
	}

	private static void openConfigFile(Path path) {
		try {
			Util.OS os = Util.getPlatform();
			if (os == Util.OS.WINDOWS) {
				new ProcessBuilder("cmd", "/c", "start", "", path.toAbsolutePath().toString()).start();
			} else if (os == Util.OS.OSX) {
				new ProcessBuilder("open", path.toAbsolutePath().toString()).start();
			} else {
				new ProcessBuilder("xdg-open", path.toAbsolutePath().toString()).start();
			}
		} catch (Exception ignored) {
		}
	}

	private static int parseIntOrFallback(String text, int fallback) {
		if (text == null || text.isBlank()) {
			return fallback;
		}
		try {
			return Integer.parseInt(text.trim());
		} catch (NumberFormatException ignored) {
			return fallback;
		}
	}

	private final class ConfigList extends ContainerObjectSelectionList<ConfigEntry> {
		public ConfigList(Minecraft mc, int width, int height, int y, int itemHeight) {
			super(mc, width, height, y, itemHeight);
		}

		public void clearAllEntries() {
			this.clearEntries();
		}

		public void addConfigEntry(ConfigEntry entry) {
			this.addEntry(entry);
		}

		@Override
		public int getRowWidth() {
			return Math.min(340, this.width - 36);
		}
	}

	private abstract static class ConfigEntry extends ContainerObjectSelectionList.Entry<ConfigEntry> {
	}

	private final class SectionHeaderEntry extends ConfigEntry {
		private final Component text;

		SectionHeaderEntry(Component text) {
			this.text = text.copy().withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
		}

		@Override
		public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {
			int y = this.getContentY() + (this.getContentHeight() - font.lineHeight) / 2 + 2;
			graphics.text(font, this.text, this.getContentX() + 2, y, 0xFFFFFFFF);
		}

		@Override
		public List<? extends GuiEventListener> children() {
			return List.of();
		}

		@Override
		public List<? extends NarratableEntry> narratables() {
			return List.of();
		}
	}

	private final class ToggleEntry extends ConfigEntry {
		private final Component label;
		private final Button toggleButton;

		ToggleEntry(Component label, BooleanSupplier getter, Consumer<Boolean> setter) {
			this.label = label;
			this.toggleButton = Button.builder(toggleText(getter.getAsBoolean()), btn -> {
				boolean next = !getter.getAsBoolean();
				setter.accept(next);
				btn.setMessage(toggleText(next));
			}).bounds(0, 0, 76, 20).build();
		}

		private Component toggleText(boolean value) {
			return Component.translatable(value ? "screen.pocket-shulkers.button.on" : "screen.pocket-shulkers.button.off")
					.withStyle(value ? ChatFormatting.GREEN : ChatFormatting.RED);
		}

		@Override
		public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {
			int textY = this.getContentY() + (this.getContentHeight() - font.lineHeight) / 2;
			graphics.text(font, this.label, this.getContentX() + 4, textY, 0xFFFFFFFF);
			this.toggleButton.setPosition(this.getContentRight() - 80, this.getContentY() + 1);
			this.toggleButton.extractRenderState(graphics);
		}

		@Override
		public List<? extends GuiEventListener> children() {
			return List.of(this.toggleButton);
		}

		@Override
		public List<? extends NarratableEntry> narratables() {
			return List.of(this.toggleButton);
		}
	}

	private final class NumberEntry extends ConfigEntry {
		private final Component label;
		private final EditBox input;

		NumberEntry(Component label, IntSupplier getter, IntConsumer setter, int min, int max) {
			this.label = label;
			this.input = new EditBox(font, 0, 0, 76, 18, label);
			this.input.setMaxLength(4);
			this.input.setValue(Integer.toString(getter.getAsInt()));
			this.input.setResponder(text -> {
				if (text.isEmpty()) {
					return;
				}
				String digits = text.replaceAll("[^0-9]", "");
				if (!digits.equals(text)) {
					this.input.setValue(digits);
					return;
				}
				int parsed = parseIntOrFallback(digits, min);
				setter.accept(Math.clamp(parsed, min, max));
			});
		}

		@Override
		public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {
			int textY = this.getContentY() + (this.getContentHeight() - font.lineHeight) / 2;
			graphics.text(font, this.label, this.getContentX() + 4, textY, 0xFFFFFFFF);
			this.input.setPosition(this.getContentRight() - 80, this.getContentY() + 2);
			this.input.extractRenderState(graphics);
		}

		@Override
		public List<? extends GuiEventListener> children() {
			return List.of(this.input);
		}

		@Override
		public List<? extends NarratableEntry> narratables() {
			return List.of(this.input);
		}
	}
}
