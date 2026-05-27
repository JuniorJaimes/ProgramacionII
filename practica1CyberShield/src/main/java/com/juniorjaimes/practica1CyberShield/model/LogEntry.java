package com.juniorjaimes.practica1CyberShield.model;

import java.io.Serializable;

public record LogEntry(
        String timestamp,
        String level,
        String errorCode,
        String message
) implements Serializable {
    private static final long serialVersionUID = 1L;
}
