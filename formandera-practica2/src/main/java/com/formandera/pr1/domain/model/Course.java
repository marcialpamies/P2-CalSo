package com.formandera.pr1.domain.model;

import com.formandera.pr1.domain.valueobjects.Rating;

public record Course(String id, String subject, Level level, Rating rating, boolean active) {}
