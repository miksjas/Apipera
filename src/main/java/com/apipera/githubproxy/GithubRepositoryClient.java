package com.apipera.githubproxy;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Component
class GithubRepositoryClient {

    private static final String ACCEPT_HEADER = "application/vnd.github+json";

    private final RestClient restClient;

    GithubRepositoryClient(@Value("${github.api.base-url}") String githubApiBaseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(githubApiBaseUrl)
                .defaultHeader("Accept", ACCEPT_HEADER)
                .build();
    }

    List<GithubRepositoryDto> findRepositories(String username) {
        try {
            var response = restClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/users/{username}/repos").build(username))
                    .retrieve()
                    .body(GithubRepositoryDto[].class);

            return response == null ? List.of() : Arrays.asList(response);
        }
        catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 404) {
                throw new GithubUserNotFoundException(username);
            }
            throw exception;
        }
    }

    List<GithubBranchDto> findBranches(String owner, String repositoryName) {
        var response = restClient.get()
                .uri(uriBuilder -> uriBuilder.path("/repos/{owner}/{repo}/branches").build(owner, repositoryName))
                .retrieve()
                .body(GithubBranchDto[].class);

        return response == null ? List.of() : Arrays.asList(response);
    }
}
