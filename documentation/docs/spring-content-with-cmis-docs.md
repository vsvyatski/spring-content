# CMIS (upstream only)

The CMIS module is **not** part of [vsvyatski/spring-content](https://github.com/vsvyatski/spring-content). This site does
not ship sample projects or snippet copies for CMIS.

For CMIS documentation and getting-started code, use Paul Warren’s upstream tree:

- [spring-content-gettingstarted / spring-content-with-cmis](https://github.com/paulcwarren/spring-content-gettingstarted/tree/main/spring-content-with-cmis)
- [Paul Warren spring-content](https://github.com/paulcwarren/spring-content) (CMIS module and older reference docs)

When adapting those samples to modern Spring Boot, prefer **Jakarta** APIs and current Spring Security (`SecurityFilterChain`,
`authorizeHttpRequests`). Artifacts and coordinates remain on `com.github.paulcwarren`, not `io.github.vsvyatski`.