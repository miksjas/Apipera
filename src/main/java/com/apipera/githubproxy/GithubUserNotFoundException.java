package com.apipera.githubproxy;

class GithubUserNotFoundException extends RuntimeException {

    GithubUserNotFoundException(String username) {
        super("GitHub user '%s' was not found.".formatted(username));
    }
}
