package com.cracker.exception;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import com.cracker.gui.dialog.InfoDialog;
import com.cracker.translation.ErrorKey;
import com.cracker.translation.OperationKey;
import com.cracker.translation.Translations;

public final class ExceptionHandler {

	public static void handle(AppException exception) {
		
		OperationKey operationKey = exception.getOperationKey();
		ErrorKey errorKey = exception.getErrorKey();
		
		Object[] arguments = exception.getArguments();
		
	    InfoDialog.display(
	    		Translations.INSTANCE.get(operationKey),
	    		Translations.INSTANCE.get(operationKey.errorKey()),
	    		Translations.INSTANCE.get(operationKey.errorMessageKey(errorKey), arguments),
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