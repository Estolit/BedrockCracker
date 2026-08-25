package com.cracker.exception;

import com.cracker.translation.ErrorKey;
import com.cracker.translation.OperationKey;

@SuppressWarnings("serial")
public class AppException extends Exception {
	
    private final OperationKey operationKey;
    private final ErrorKey errorKey;
    private final Object[] arguments;

    public AppException(OperationKey operationKey, ErrorKey errorKey, Object... arguments) {

        this.operationKey = operationKey;
        this.errorKey = errorKey;
        this.arguments = arguments;
    }
    
    public AppException(OperationKey operationKey, ErrorKey errorKey, Throwable cause, Object... arguments) {

        super(cause);
        this.operationKey = operationKey;
        this.errorKey = errorKey;
        this.arguments = arguments;
    }

    public OperationKey getOperationKey() {
        return operationKey;
    }

    public ErrorKey getErrorKey() {
    	return errorKey;
    }
    
    public Object[] getArguments() {
    	return arguments;
    }
}
