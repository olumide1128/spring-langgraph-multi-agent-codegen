package com.agent.codegen.exception;

public class LlmGenerationException extends RuntimeException {
    public LlmGenerationException(String message, Throwable cause) {
        super(message, cause);
    }
}
