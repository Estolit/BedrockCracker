package com.cracker.translation;

public enum ErrorKey {

	NO_SEED_FOUND(".noSeedFound"),
	
	PILLAR_TOO_SHORT(".pillarTooShort"),
	PILLAR_TOO_TALL(".pillarTooTall"),
	
	READING_TOO_BIG(".readingTooBig"),
	
	INVALID_TEXTURE(".invalidTexture"),
	INVALID_NUMBER_FORMAT(".invalidNumberFormat"),
	
	IO_ERROR(".ioError"),
	
	NOT_FOUND(".notFound"),
	FILE_NOT_FOUND(".fileNotFound"),
	DIRECTORY_NOT_FOUND(".directoryNotFound"),
	
	INVALID_DIMENSIONS(".invalidDimensions"),
	NO_BLOCK_DATA(".noBlockData"),
	INVALID_NBT_FORMAT(".invalidNbtFormat"),
	
	BROWSING_NOT_SUPPORTED(".browsingNotSupported"),
	INVALID_URL_SYNTAX(".invalidUrlSyntax"),
	CLIPBOARD_FAILED(".clipboardFailed");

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