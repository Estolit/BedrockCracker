package com.cracker.exception;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import com.cracker.gui.dialog.InfoDialog;
import com.cracker.translation.Translations;

public final class ExceptionHandler {

	public static void handle(AppException exception) {

	    InfoDialog.display(
	    		Translations.INSTANCE.get(exception.getOperationKey()),
	    		Translations.INSTANCE.get(exception.getOperationKey().getGenericErrorKey()),
	    		Translations.INSTANCE.get(exception.getErrorKey(), exception.getArguments()),
	            InfoDialog.Type.ERROR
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