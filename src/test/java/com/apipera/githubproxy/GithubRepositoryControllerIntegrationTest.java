package com.apipera.githubproxy;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThat;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class GithubRepositoryControllerIntegrationTest {

    @RegisterExtension
    static final WireMockExtension WIRE_MOCK = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("github.api.base-url", WIRE_MOCK::baseUrl);
    }

    @LocalServerPort
    private int port;

    @Test
    void shouldReturnNonForkRepositoriesWithBranches() {
        WIRE_MOCK.stubFor(get(urlEqualTo("/users/octocat/repos"))
                .withHeader("Accept", equalTo("application/vnd.github+json"))
                .willReturn(okJson("""
                        [
                          {
                            "name": "hello-world",
                            "fork": false,
                            "owner": {
                              "login": "octocat"
                            }
                          },
                          {
                            "name": "forked-repository",
                            "fork": true,
                            "owner": {
                              "login": "octocat"
                            }
                          }
                        ]
                        """)));

        WIRE_MOCK.stubFor(get(urlEqualTo("/repos/octocat/hello-world/branches"))
                .withHeader("Accept", equalTo("application/vnd.github+json"))
                .willReturn(okJson("""
                        [
                          {
                            "name": "main",
                            "commit": {
                              "sha": "abc123"
                            }
                          },
                          {
                            "name": "develop",
                            "commit": {
                              "sha": "def456"
                            }
                          }
                        ]
                        """)));

        var body = RestClient.create("http://localhost:" + port)
                .get()
                .uri("/users/octocat/repositories")
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(String.class);

        assertThat(body).isEqualToIgnoringWhitespace("""
                [
                  {
                    "repositoryName": "hello-world",
                    "ownerLogin": "octocat",
                    "branches": [
                      {
                        "name": "main",
                        "lastCommitSha": "abc123"
                      },
                      {
                        "name": "develop",
                        "lastCommitSha": "def456"
                      }
                    ]
                  }
                ]
                """);

        WIRE_MOCK.verify(getRequestedFor(urlEqualTo("/repos/octocat/hello-world/branches")));
        WIRE_MOCK.verify(0, getRequestedFor(urlEqualTo("/repos/octocat/forked-repository/branches")));
    }

    @Test
    void shouldReturn404WhenGithubUserDoesNotExist() {
        WIRE_MOCK.stubFor(get(urlEqualTo("/users/unknown-user/repos"))
                .withHeader("Accept", equalTo("application/vnd.github+json"))
                .willReturn(aResponse()
                        .withStatus(HttpStatus.NOT_FOUND.value())
                        .withHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                                {
                                  "message": "Not Found"
                                }
                                """)));

        HttpClientErrorException exception = org.assertj.core.api.Assertions.catchThrowableOfType(
                () -> RestClient.create("http://localhost:" + port)
                        .get()
                        .uri("/users/unknown-user/repositories")
                        .accept(MediaType.APPLICATION_JSON)
                        .retrieve()
                        .toBodilessEntity(),
                HttpClientErrorException.class
        );

        assertThat(exception).isNotNull();
        assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(exception.getResponseBodyAsString()).isEqualToIgnoringWhitespace("""
                {
                  "status": 404,
                  "message": "GitHub user 'unknown-user' was not found."
                }
                """);
    }
}
