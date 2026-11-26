
package com.example.loadtest;

import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;

import java.time.Duration;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

public class CatalogLoadSimulation extends Simulation {

    // Configuration
    private final String baseUrl =
            System.getProperty("baseUrl", "http://localhost:8080");

    private final String booksPath =
            System.getProperty("booksPath", "/books");

    private final String searchParameter =
            System.getProperty("searchParameter", "query");

    private final String searchTerm =
            System.getProperty("searchTerm", "");

    // HTTP protocol
    HttpProtocolBuilder httpProtocol = http
            .baseUrl(baseUrl)
            .acceptHeader("application/json");

    // Search scenario
    ScenarioBuilder searchScenario =
            scenario("Catalog Book Search")
                    .exec(
                            http("GET Book Search")
                                    .get(booksPath)
                                    .queryParam(searchParameter, searchTerm)
                                    .check(status().is(200))
                    );

    // Load test setup
    {
        setUp(
                searchScenario.injectOpen(
                        rampUsers(100)
                                .during(Duration.ofSeconds(20))
                )
        )
                .protocols(httpProtocol)
                .assertions(
                        global().allRequests().count().is(100L),
                        global().failedRequests().count().is(0L)
                );
    }
}
