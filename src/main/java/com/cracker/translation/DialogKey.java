package com.cracker.translation;

public enum DialogKey {
	
	SUCCESS_SIMULATION("operation.simulation.success"),
	SUCCESS_SAVE_PROFILE("operation.saveProfile.success"),
	SUCCESS_SAVE_DESIGN("operation.saveDesign.success"),
	
	SIMULATION_SUCCEDED("operation.simulation.success.message"),
	PROFILE_SAVED("operation.saveProfile.success.message"),
	DESIGN_SAVED("operation.saveDesign.success.message"),
	
	CONFIRMATION_REPLACE_PROFILE("operation.saveProfile.confirmation"),
	CONFIRMATION_REPLACE_DESIGN("operation.saveDesign.confirmation"),
	CONFIRMATION_DELETE_PROFILE("operation.deleteProfile.confirmation"),
	CONFIRMATION_DELETE_DESIGN("operation.deleteDesign.confirmation"),
	
	PROFILE_WILL_BE_REPLACED("operation.saveProfile.confirmation.message"),
	DESIGN_WILL_BE_REPLACED("operation.saveDesign.confirmation.message"),
	PROFILE_WILL_BE_DELETED("operation.deleteProfile.confirmation.message"),
	DESIGN_WILL_BE_DELETED("operation.deleteDesign.confirmation.message"),
	
	ERROR_RENDER_GUI("operation.renderGui.error"),
	ERROR_PARSE_GUI("operation.parseGui.error"),
	ERROR_SIMULATION("operation.simulation.error"),
	ERROR_REVERSAL("operation.reversal.error"),
	ERROR_SAVE_PROFILE("operation.saveProfile.error"),
	ERROR_LOAD_PROFILE("operation.loadProfile.error"),
	ERROR_DELETE_PROFILE("operation.deleteProfile.error"),
	ERROR_SAVE_DESIGN("operation.saveDesign.error"),
	ERROR_LOAD_DESIGN("operation.loadDesign.error"),
	ERROR_DELETE_DESIGN("operation.deleteDesign.error"),
	ERROR_READ_SCHEMATIC("operation.readSchematic.error"),
	ERROR_OPEN_URL("operation.openUrl.error"),

	INVALID_TEXTURE("operation.renderGui.error.invalidTexture"),

	INVALID_NUMBER_FORMAT("operation.parseGui.error.invalidNumberFormat"),

	NO_SEED_FOUND("operation.simulation.error.noSeedFound"),
	PILLAR_TOO_SHORT("operation.simulation.error.pillarTooShort"),
	PILLAR_TOO_TALL("operation.simulation.error.pillarTooTall"),

	REVERSAL_FAILURE("operation.reversal.error.failure"),
	READING_TOO_BIG("operation.reversal.error.readingTooBig"),

	PROFILE_INVALID_NAME("operation.loadProfile.error.invalidName"),
	PROFILES_FILE_NOT_FOUND("operation.loadProfile.error.fileNotFound"),
	PROFILE_SAVE_IO_ERROR("operation.saveProfile.error.ioError"),
	PROFILE_LOAD_IO_ERROR("operation.loadProfile.error.ioError"),
	PROFILE_DELETE_IO_ERROR("operation.deleteProfile.error.ioError"),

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

	DialogKey(String key) {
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
