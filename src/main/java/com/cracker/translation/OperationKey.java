package com.cracker.translation;

public enum OperationKey {

	SIMULATION("operation.simulation"),
	REVERSAL("operation.reversal"),
	RENDER_GUI("operation.renderGui"),
	PARSE_GUI("operation.parseGui"),
	SAVE_PROFILE("operation.saveProfile"),
	LOAD_PROFILE("operation.loadProfile"),
	DELETE_PROFILE("operation.deleteProfile"),
	SAVE_DESIGN("operation.saveDesign"),
	LOAD_DESIGN("operation.loadDesign"),
	DELETE_DESIGN("operation.deleteDesign"),
	READ_SCHEMATIC("operation.readSchematic"),
	OPEN_URL("operation.openUrl"),
	CLEAR_FIELDS("operation.clearFields");

	private final String key;

	OperationKey(String key) {
	  this.key = key;
	}

	public String key() {
	  return key;
	}

	public String successKey() {
		return key + ".success";
	}
	
	public String successMessageKey() {
		return successKey() + ".message";
	}

	public String confirmationKey() {
		return key + ".confirmation";
	}
	
	public String confirmationMessageKey() {
		return confirmationKey() + ".message";
	}

	public String errorKey() {
		return key + ".error";
	}
	
	public String errorMessageKey(ErrorKey errorKey) {
		return errorKey() + errorKey.key();
	}

	@Override
	public String toString() {
	  return key;
	}
}