package com.crypto.user.exception;

public class ProfileNotFoundException
        extends RuntimeException {

    public ProfileNotFoundException() {
        super("User profile has not been initialized");
    }
}