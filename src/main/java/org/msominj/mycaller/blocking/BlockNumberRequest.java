package org.msominj.mycaller.blocking;

import jakarta.validation.constraints.NotBlank;

public interface BlockNumberRequest {
	String phoneNumber();
	default String reason() { return null; }
}

// Default implementation for legacy usage
record SimpleBlockNumberRequest(@NotBlank String phoneNumber) implements BlockNumberRequest {}
