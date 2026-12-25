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
	MULTIPLAYER("gui.tab.settings.multiplayer"),
	MULTIPLAYER_PLACEHOLDER("gui.tab.settings.multiplayer.placeholder"),
	RENDER_DISTANCE("gui.tab.settings.renderDistance"),
	PILLAR("gui.tab.settings.pillar"),
	ENDSTONE_HEIGHT("gui.tab.settings.endstoneHeight"),
	PILLAR_WIDTH("gui.tab.settings.pillarWidth"),
	BEDROCK_POS("gui.tab.settings.bedrockPos"),
	DESIGN("gui.tab.settings.design"),
	PRESET("gui.tab.settings.preset"),
	DEFAULT_DELAY("gui.tab.settings.defaultDelay"),
	INSTANT_LINE_CALLS("gui.tab.settings.instantLineCalls"),
	MOB_SPAWNING("gui.tab.settings.mobSpawning"),
	MOB_SWITCHES("gui.tab.settings.mobSwitches"),
	CONTROL_CHUNK("gui.tab.settings.controlChunk"),

	HOPPER_READINGS("gui.tab.reversal.hopperReadings"),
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
	WATER("gui.mob.water"),
	
	DESIGN_NAME("operation.saveDesign.dialog.name"),
	COMPATIBLE_VERSIONS("operation.saveDesign.dialog.compatibility"),
	REFERENTIAL_DEFAULT_DELAY("operation.saveDesign.dialog.defaultDelay"),
	REFERENTIAL_INSTANT_LINE_CALLS("operation.saveDesign.dialog.instantLineCalls"),
	
	PROFILE_NAME("operation.saveProfile.dialog.name"),
	PROFILE_EXPLANATION("operation.saveProfile.dialog.explanation"),
	
	RESEARCH_MONKEYS("credit.research.monkeys"),
	RESEARCH_PINEAPPLECAKE("credit.research.pineAppleCake"),
	
	SETUP_ESTOLIT("credit.setup.estolit"),
	SETUP_MXI10("credit.setup.mxi10"),
	SETUP_MONKEYS("credit.setup.monkeys"),
	
	LIBRARY_LATTICG("credit.library.lattiCG"),
	LIBRARY_JACKSON("credit.library.jackson"),
	LIBRARY_FLATLAF("credit.library.flatLaf");

	private final String key;

	MessageKey(String key) {
	  this.key = key;
	}

	public String key() {
	  return key;
	}
	
	public String tooltipKey() {
		return key + ".tooltip";
	}

	@Override
	public String toString() {
	  return key;
	}
}