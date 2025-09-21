package com.formandera.pr1.domain.model;

public enum Level {
	BEGINNER, INTERMEDIATE, ADVANCED;
    @Override
    public String toString() {
        if (this == ADVANCED) return "avanzada";
        return name().toLowerCase();
    }
}
