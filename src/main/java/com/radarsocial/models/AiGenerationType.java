package com.radarsocial.models;

public enum AiGenerationType {
    DIAGNOSIS(8), IDEA(2), SCRIPT(3), CAPTION(2), CTA(1), HASHTAGS(1), COMPLETE_PACKAGE(8), VARIATION(1);
    private final int credits;
    AiGenerationType(int credits) { this.credits = credits; }
    public int credits() { return credits; }
}
