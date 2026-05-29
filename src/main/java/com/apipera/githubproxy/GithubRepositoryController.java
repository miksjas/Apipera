package com.apipera.githubproxy;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
class GithubRepositoryController {

    private final GithubRepositoryService githubRepositoryService;

    GithubRepositoryController(GithubRepositoryService githubRepositoryService) {
        this.githubRepositoryService = githubRepositoryService;
    }

    @GetMapping("/users/{username}/repositories")
    List<RepositoryDetails> listRepositories(@PathVariable String username) {
        return githubRepositoryService.listRepositories(username);
    }
}
