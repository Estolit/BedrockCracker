package com.cracker.translation;

public enum ErrorKey {
	
	GENERIC_RENDER_GUI("operation.renderGui.error"),
	GENERIC_PARSE_GUI("operation.parseGui.error"),
	GENERIC_SIMULATION("operation.simulation.error"),
	GENERIC_REVERSAL("operation.reversal.error"),
	GENERIC_SAVE_PROFILE("operation.saveProfile.error"),
	GENERIC_LOAD_PROFILE("operation.loadProfile.error"),
	GENERIC_DELETE_PROFILE("operation.deleteProfile.error"),
	GENERIC_SAVE_DESIGN("operation.saveDesign.error"),
	GENERIC_LOAD_DESIGN("operation.loadDesign.error"),
	GENERIC_DELETE_DESIGN("operation.deleteDesign.error"),
	GENERIC_READ_SCHEMATIC("operation.readSchematic.error"),
	GENERIC_OPEN_URL("operation.openUrl.error"),

	INVALID_TEXTURE("operation.renderGui.error.invalidTexture"),

	INVALID_NUMBER_FORMAT("operation.parseGui.error.invalidNumberFormat"),

	NO_SEED_FOUND("operation.simulation.error.noSeedFound"),
	PILLAR_TOO_SHORT("operation.simulation.error.pillarTooShort"),
	PILLAR_TOO_TALL("operation.simulation.error.pillarTooTall"),

	REVERSAL_FAILURE("operation.reversal.error.failure"),
	READING_TOO_BIG("operation.reversal.error.readingTooBig"),

	PROFILE_ALREADY_EXISTS("operation.saveProfile.error.alreadyExists"),
	PROFILE_INVALID_NAME("operation.loadProfile.error.invalidName"),
	PROFILES_FILE_NOT_FOUND("operation.loadProfile.error.fileNotFound"),
	PROFILE_SAVE_IO_ERROR("operation.saveProfile.error.ioError"),
	PROFILE_LOAD_IO_ERROR("operation.loadProfile.error.ioError"),
	PROFILE_DELETE_IO_ERROR("operation.deleteProfile.error.ioError"),

	DESIGN_ALREADY_EXISTS("operation.saveDesign.error.alreadyExists"),
	DESIGN_INVALID_NAME("operation.loadDesign.error.invalidName"),
	DESIGNS_DIRECTORY_NOT_FOUND("operation.loadDesign.error.directoryNotFound"),
	DESIGN_FILE_NOT_FOUND("operation.loadDesign.error.fileNotFound"),
	DESIGN_SAVE_IO_ERROR("operation.saveDesign.error.ioError"),
	DESIGN_LOAD_IO_ERROR("operation.loadDesign.error.ioError"),
	DESIGN_DELETE_IO_ERROR("operation.deleteDesign.error.ioError"),

	SCHEMATIC_FILE_NOT_FOUND("operation.readSchematic.error.fileNotFound"),
	SCHEMATIC_INVALID_DIMENSIONS("operation.readSchematic.error.invalidDimensions"),
	SCHEMATIC_NO_BLOCK_DATA("operation.readSchematic.error.noBlockData"),
	SCHEMATIC_INVALID_NBT_FORMAT("operation.readSchematic.error.invalidNbtFormat"),
	SCHEMATIC_IO_ERROR("operation.readSchematic.error.ioError"),

	INVALID_URL("operation.openUrl.error.invalidInput"),
	URL_OPEN_FAILED("operation.openUrl.error.operationFailed");
	
	private final String key;

	ErrorKey(String key) {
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
