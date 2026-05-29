package com.example.github_reader;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Component
class RepoReaderGitHubClient {
    private final RestTemplate restTemplate;
    private final String branchReadUri;
    private final String repoReadUri;

    RepoReaderGitHubClient(RestTemplate restTemplate, @Value("${github.api-base-url}") String apiBaseUrl) {
        this.restTemplate = restTemplate;
        this.repoReadUri = apiBaseUrl + "/users/{username}/repos";
        this.branchReadUri = apiBaseUrl + "/repos/{username}/{repositoryName}/branches";
    }

    List<GitHubDtoRepository> fetchRepositories(String username) {
        try {
            return Arrays.asList(
                    Objects.requireNonNull(
                            restTemplate.getForObject(
                                    repoReadUri,
                                    GitHubDtoRepository[].class,
                                    username
                            )
                    )
            );

        } catch (HttpClientErrorException.NotFound exception) {
            throw new UserNotFoundException("GitHub user '%s' was not found".formatted(username));
        }
    }

    List<GitHubDtoBranch> fetchBranches(String username, String repositoryName) {
        try {
            return Arrays.asList(
                    Objects.requireNonNull(
                            restTemplate.getForObject(
                                    branchReadUri,
                                    GitHubDtoBranch[].class,
                                    username,
                                    repositoryName
                            )
                    )
            );
        } catch (HttpClientErrorException exception) {
            if (exception.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new UserNotFoundException("GitHub user '%s' was not found".formatted(username));
            }
            throw exception;
        }
    }
}
