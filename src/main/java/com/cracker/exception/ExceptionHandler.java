package com.cracker.exception;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import com.cracker.gui.dialog.ErrorDialog;
import com.cracker.translation.Translations;

public final class ExceptionHandler {

	public static void handle(AppException exception) {

	    String operation = Translations.INSTANCE.get(exception.getOperationKey());
		String title = Translations.INSTANCE.get(exception.getOperationKey().getGenericErrorKey());
	    String message = Translations.INSTANCE.get(exception.getErrorKey(), exception.getArguments());

	    ErrorDialog.show(
	    		operation,
	            title,
	            message
	    );
	}

	public static void handle(Throwable exception) {

		SwingUtilities.invokeLater(() -> {
			JOptionPane.showMessageDialog(
					null,
					exception.getMessage(),
					exception.getClass().getSimpleName(),
					JOptionPane.ERROR_MESSAGE
			);
		});
	}
}