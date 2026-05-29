package com.example.github_reader;

class UserNotFoundException extends RuntimeException {

    UserNotFoundException(String message) {
        super(message);
    }
}
