package com.apipera.githubproxy;

import java.util.List;

record RepositoryDetails(String repositoryName, String ownerLogin, List<BranchDetails> branches) {
}
