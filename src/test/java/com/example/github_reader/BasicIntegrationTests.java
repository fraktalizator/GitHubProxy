package com.example.github_reader;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.eclipse.jetty.http.HttpStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureRestTestClient
class BasicIntegrationTests {

    @RegisterExtension
    static WireMockExtension github = WireMockExtension.newInstance().options(
            WireMockConfiguration.wireMockConfig().dynamicPort()
    ).build();

    @DynamicPropertySource
    static void githubProperties(DynamicPropertyRegistry registry) {
        registry.add("github.api-base-url", github::baseUrl);
    }

    @Autowired
    private RestTestClient restClient;

    @Test
    @DisplayName("When GitHubUser HasRepositories Then NonForkedRepositoriesWithBranches")
    void whenGitHubUserHasRepositoriesThenReturnNonForkedRepositoriesWithBranches() {
        String[] repos = {
                "AAI", "com.springrts.Spring", "dev-game.sdd", "gentoo-overlay"
        };

        String[] branchResponses = {
                "[{\"name\":\"master\",\"commit\":{\"sha\":\"54059c2c60514450361fed17ff60cf60d483ccd9\"}}]",
                "[{\"name\":\"master\",\"commit\":{\"sha\":\"b236ea58d901f7511a4d084abb72bf22ce1c5311\"}}]",
                "[{\"name\":\"master\",\"commit\":{\"sha\":\"b4fd32020f63f1e0348a68a6a77696c22afb61fd\"}}]",
                "[{\"name\":\"master\",\"commit\":{\"sha\":\"3948a9ea6bce08207a1a69da8307fa6eb2b5f7c4\"}}]"
        };

        github.stubFor(get(urlEqualTo("/users/spring/repos"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                [
                                  {"name":"AAI","fork":false,"owner":{"login":"spring"}},
                                  {"name":"com.springrts.Spring","fork":false,"owner":{"login":"spring"}},
                                  {"name":"dev-game.sdd","fork":false,"owner":{"login":"spring"}},
                                  {"name":"gentoo-overlay","fork":false,"owner":{"login":"spring"}}
                                ]
                                """)));

        for (int i = 0; i < repos.length; i++) {
            github.stubFor(get(urlEqualTo("/repos/spring/" + repos[i] + "/branches"))
                    .willReturn(aResponse()
                            .withHeader("Content-Type", "application/json")
                            .withBody(branchResponses[i])));
        }

        restClient.get()
                .uri("/users/spring/repositories")
                .exchange()
                .expectStatus().isOk()
                .expectBody().json("""
                        [
                          {"repositoryName":"AAI","ownerLogin":"spring","branches":[{"name":"master","lastCommitSha":"54059c2c60514450361fed17ff60cf60d483ccd9"}]},
                          {"repositoryName":"com.springrts.Spring","ownerLogin":"spring","branches":[{"name":"master","lastCommitSha":"b236ea58d901f7511a4d084abb72bf22ce1c5311"}]},
                          {"repositoryName":"dev-game.sdd","ownerLogin":"spring","branches":[{"name":"master","lastCommitSha":"b4fd32020f63f1e0348a68a6a77696c22afb61fd"}]},
                          {"repositoryName":"gentoo-overlay","ownerLogin":"spring","branches":[{"name":"master","lastCommitSha":"3948a9ea6bce08207a1a69da8307fa6eb2b5f7c4"}]}
                        ]
                        """);

        github.verify(getRequestedFor(urlEqualTo("/users/spring/repos")));
        for (String repo : repos) {
            github.verify(getRequestedFor(urlEqualTo("/repos/spring/" + repo + "/branches")));
        }
    }

    @Test
    @DisplayName("When GitHubUser DoesNotExist Then NotFound")
    void whenGitHubUserDoesNotExistThenReturnNotFound() {
        github.stubFor(get(urlEqualTo("/users/RichardStallman/repos"))
                .willReturn(aResponse()
                        .withStatus(HttpStatus.NOT_FOUND_404)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {"message":"Not Found"}
                                """)));

        restClient.get()
                .uri("/users/RichardStallman/repositories")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody().json("""
                        {
                          "status": 404,
                          "message": "GitHub user 'RichardStallman' was not found"
                        }
                        """);

        github.verify(getRequestedFor(urlEqualTo("/users/RichardStallman/repos")));
    }
}