package com.apipera.githubproxy;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
class GithubRepositoryService {

    private final GithubRepositoryClient githubRepositoryClient;

    GithubRepositoryService(GithubRepositoryClient githubRepositoryClient) {
        this.githubRepositoryClient = githubRepositoryClient;
    }

    List<RepositoryDetails> listRepositories(String username) {
        return githubRepositoryClient.findRepositories(username).stream()
                .filter(repository -> !repository.fork())
                .map(this::toRepositoryDetails)
                .toList();
    }

    private RepositoryDetails toRepositoryDetails(GithubRepositoryDto repository) {
        var branches = githubRepositoryClient.findBranches(repository.owner().login(), repository.name()).stream()
                .map(branch -> new BranchDetails(branch.name(), branch.commit().sha()))
                .toList();

        return new RepositoryDetails(repository.name(), repository.owner().login(), branches);
    }
}
