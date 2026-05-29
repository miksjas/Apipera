# GitHub Repositories Proxy

Simple Spring Boot proxy that exposes GitHub repositories for a given user together with branch names and the last commit SHA for each branch.

## Stack

- Java 25
- Spring Boot 4
- Gradle (Kotlin DSL)

## Requirements

- JDK 25

## Run

```bash
./gradlew bootRun
```

On Windows:

```bash
gradlew.bat bootRun
```

The application starts on `http://localhost:8080`.

## Endpoint

### List repositories

`GET /users/{username}/repositories`

Example response:

```json
[
  {
    "repositoryName": "hello-world",
    "ownerLogin": "octocat",
    "branches": [
      {
        "name": "main",
        "lastCommitSha": "abc123"
      }
    ]
  }
]
```

Only repositories that are not forks are returned.

### User not found

For a non-existing GitHub user the application returns:

```json
{
  "status": 404,
  "message": "GitHub user 'unknown-user' was not found."
}
```

## Tests

The project contains integration tests only. External GitHub API calls are emulated with WireMock.

```bash
./gradlew test
```

On Windows:

```bash
gradlew.bat test
```

## Notes

- Backing API: `https://api.github.com`
- GitHub repositories endpoint used: `GET /users/{username}/repos`
- GitHub branches endpoint used: `GET /repos/{owner}/{repo}/branches`
- Pagination is intentionally not supported
