package com.example.github_reader;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
class RepoReaderController {

    private final RepoReaderService repoReaderService;

    RepoReaderController(RepoReaderService repoReaderService) {
        this.repoReaderService = repoReaderService;
    }

    @GetMapping("/users/{username}/repositories")
    List<DtoRepository> repositories(@PathVariable String username) {
        return repoReaderService.findNotForkRepositories(username)
                .stream()
                .map(modelRepository -> new DtoRepository(
                        modelRepository.repositoryName(),
                        modelRepository.ownerLogin(),
                        modelRepository.branches().stream().map(e ->
                                new DtoBranch(e.name(), e.lastCommitSha())
                        ).toList()
                ))
                .toList();
    }
}
