package com.epam.gymcrm.model;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Available training type", enumeration = {"YOGA", "CROSSFIT", "BOXING", "PILATES"})
public enum TrainingType {
    YOGA, CROSSFIT, BOXING, PILATES
}
