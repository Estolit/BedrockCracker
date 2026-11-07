package com.cracker.translation;

public enum MessageKey {

	PROGRAM_NAME("program.name"),

	INFO("gui.tab.info"),
	SETTINGS("gui.tab.settings"),
	REVERSAL("gui.tab.reversal"),

	WELCOME("gui.tab.info.welcome"),
	TUTORIAL("gui.tab.info.tutorial"),
	REPOSITORY("gui.tab.info.repository"),
	DARK_MODE("gui.tab.info.darkMode"),
	DEV_MODE("gui.tab.info.devMode"),
	BY("gui.tab.info.by"),
	
	CHANGELOG("gui.tab.info.changelog"),
	CHANGES("gui.tab.info.changelog.changes"),
	
	CREDITS("gui.tab.info.credits"),
	RESEARCH("gui.tab.info.credits.research"),
	TRANSLATIONS("gui.tab.info.credits.translations"),
	SETUPS("gui.tab.info.credits.setups"),
	LIBRARIES("gui.tab.info.credits.libraries"),

	MINECRAFT("gui.tab.settings.minecraft"),
	VERSION_RANGE("gui.tab.settings.versionRange"),
	VERSION_RANGE_TOOLTIP("gui.tab.settings.versionRange.tooltip"),
	MULTIPLAYER("gui.tab.settings.multiplayer"),
	MULTIPLAYER_TOOLTIP("gui.tab.settings.multiplayer.tooltip"),
	MULTIPLAYER_PLACEHOLDER("gui.tab.settings.multiplayer.placeholder"),
	RENDER_DISTANCE("gui.tab.settings.renderDistance"),
	RENDER_DISTANCE_TOOLTIP("gui.tab.settings.renderDistance.tooltip"),
	PILLAR("gui.tab.settings.pillar"),
	ENDSTONE_HEIGHT("gui.tab.settings.endstoneHeight"),
	ENDSTONE_HEIGHT_TOOLTIP("gui.tab.settings.endstoneHeight.tooltip"),
	PILLAR_WIDTH("gui.tab.settings.pillarWidth"),
	PILLAR_WIDTH_TOOLTIP("gui.tab.settings.pillarWidth.tooltip"),
	BEDROCK_POS("gui.tab.settings.bedrockPos"),
	BEDROCK_POS_TOOLTIP("gui.tab.settings.bedrockPos.tooltip"),
	DESIGN("gui.tab.settings.design"),
	PRESET("gui.tab.settings.preset"),
	PRESET_TOOLTIP("gui.tab.settings.preset.tooltip"),
	DEFAULT_DELAY("gui.tab.settings.defaultDelay"),
	DEFAULT_DELAY_TOOLTIP("gui.tab.settings.defaultDelay.tooltip"),
	INSTANT_LINE_CALLS("gui.tab.settings.instantLineCalls"),
	INSTANT_LINE_CALLS_TOOLTIP("gui.tab.settings.instantLineCalls.tooltip"),
	MOB_SPAWNING("gui.tab.settings.mobSpawning"),
	MOB_SWITCHES("gui.tab.settings.mobSwitches"),
	MOB_SWITCHES_TOOLTIP("gui.tab.settings.mobSwitches.tooltip"),
	CONTROL_CHUNK("gui.tab.settings.controlChunk"),
	CONTROL_CHUNK_TOOLTIP("gui.tab.settings.controlChunk.tooltip"),

	HOPPER_READINGS("gui.tab.reversal.hopperReadings"),
	HOPPER_READINGS_TOOLTIP("gui.tab.reversal.hopperReadings.tooltip"),
	USE_COORDINATES("gui.tab.reversal.useCoordinates"),
	TILE_ENTITIES("gui.tab.reversal.tileEntities"),

	RUN("gui.button.run"),
	CLEAR("gui.button.clear"),
	ACCEPT("gui.button.accept"),
	CANCEL("gui.button.cancel"),
	SAVE("gui.button.save"),
	SCHEMATIC("gui.button.schematic"),

	HOSTILE("gui.mob.hostile"),
	PASSIVE("gui.mob.passive"),
	AMBIENT("gui.mob.ambient"),
	WATER("gui.mob.water");

	private final String key;

	MessageKey(String key) {
	  this.key = key;
	}

	public String key() {
	  return key;
	}

	@Override
	public String toString() {
	  return key;
	}
}