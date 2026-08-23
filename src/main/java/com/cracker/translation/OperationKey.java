package com.cracker.translation;

public enum OperationKey {

	RENDER_GUI("operation.renderGui"),
	PARSE_GUI("operation.parseGui"),
	SIMULATION("operation.simulation"),
	REVERSAL("operation.reversal"),
	SAVE_PROFILE("operation.saveProfile"),
	LOAD_PROFILE("operation.loadProfile"),
	DELETE_PROFILE("operation.deleteProfile"),
	SAVE_DESIGN("operation.saveDesign"),
	LOAD_DESIGN("operation.loadDesign"),
	DELETE_DESIGN("operation.deleteDesign"),
	READ_SCHEMATIC("operation.readSchematic"),
	OPEN_URL("operation.openUrl");

	private final String key;

	OperationKey(String key) {
	  this.key = key;
	}

	public String key() {
	  return key;
	}

	@Override
	public String toString() {
	  return key;
	}
	
	public ErrorKey getGenericErrorKey() {
		return switch(this) {
			case RENDER_GUI -> ErrorKey.GENERIC_RENDER_GUI;
			case PARSE_GUI -> ErrorKey.GENERIC_PARSE_GUI;
			case SIMULATION -> ErrorKey.GENERIC_SIMULATION;
			case REVERSAL -> ErrorKey.GENERIC_REVERSAL;
			case SAVE_PROFILE -> ErrorKey.GENERIC_SAVE_PROFILE;
			case LOAD_PROFILE -> ErrorKey.GENERIC_LOAD_PROFILE;
			case DELETE_PROFILE -> ErrorKey.GENERIC_DELETE_DESIGN;
			case SAVE_DESIGN -> ErrorKey.GENERIC_SAVE_DESIGN;
			case LOAD_DESIGN -> ErrorKey.GENERIC_LOAD_DESIGN;
			case DELETE_DESIGN -> ErrorKey.GENERIC_DELETE_DESIGN;
			case READ_SCHEMATIC -> ErrorKey.GENERIC_READ_SCHEMATIC;
			case OPEN_URL -> ErrorKey.GENERIC_OPEN_URL;	
		};
	}
}