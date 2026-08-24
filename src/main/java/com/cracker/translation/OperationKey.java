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
	
	public DialogKey getGenericErrorKey() {
		return switch(this) {
			case RENDER_GUI -> DialogKey.ERROR_RENDER_GUI;
			case PARSE_GUI -> DialogKey.ERROR_PARSE_GUI;
			case SIMULATION -> DialogKey.ERROR_SIMULATION;
			case REVERSAL -> DialogKey.ERROR_REVERSAL;
			case SAVE_PROFILE -> DialogKey.ERROR_SAVE_PROFILE;
			case LOAD_PROFILE -> DialogKey.ERROR_LOAD_PROFILE;
			case DELETE_PROFILE -> DialogKey.ERROR_DELETE_DESIGN;
			case SAVE_DESIGN -> DialogKey.ERROR_SAVE_DESIGN;
			case LOAD_DESIGN -> DialogKey.ERROR_LOAD_DESIGN;
			case DELETE_DESIGN -> DialogKey.ERROR_DELETE_DESIGN;
			case READ_SCHEMATIC -> DialogKey.ERROR_READ_SCHEMATIC;
			case OPEN_URL -> DialogKey.ERROR_OPEN_URL;	
		};
	}
}