package com.cracker.exception;

import com.cracker.translation.DialogKey;
import com.cracker.translation.OperationKey;

@SuppressWarnings("serial")
public class AppException extends Exception {
	
    private final OperationKey operationKey;
    private final DialogKey errorKey;
    private final Object[] arguments;

    public AppException(OperationKey operationKey, DialogKey errorKey, Object... arguments) {

        this.operationKey = operationKey;
        this.errorKey = errorKey;
        this.arguments = arguments;
    }
    
    public AppException(OperationKey operationKey, DialogKey errorKey, Throwable cause, Object... arguments) {

        super(cause);
        this.operationKey = operationKey;
        this.errorKey = errorKey;
        this.arguments = arguments;
    }

    public OperationKey getOperationKey() {
        return operationKey;
    }

    public DialogKey getErrorKey() {
    	return errorKey;
    }
    
    public Object[] getArguments() {
    	return arguments;
    }
}
