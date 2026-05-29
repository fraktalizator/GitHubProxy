package com.example.github_reader;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
class RepoReaderService {

    private final RepoReaderGitHubClient repoReaderGitHubClient;

    RepoReaderService(RepoReaderGitHubClient repoReaderGitHubClient) {
        this.repoReaderGitHubClient = repoReaderGitHubClient;
    }

    List<ModelRepository> findNotForkRepositories(String username) {
        return repoReaderGitHubClient.fetchRepositories(username)
                .stream()
                .filter(repository -> !repository.fork())
                .map(repository -> new ModelRepository(
                        repository.name(),
                        repository.owner().login(),
                        repoReaderGitHubClient.fetchBranches(username, repository.name())
                                .stream()
                                .map(branch -> new ModelBranch(branch.name(), branch.commit().sha()))
                                .toList()))
                .toList();
    }
}
