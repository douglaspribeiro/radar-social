package com.radarsocial.models;

public record AuthUser(long id, String email, String displayName, String passwordHash) { }
