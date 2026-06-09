package com.example.api.tests;

import com.example.api.core.config.Configuration;
import com.example.api.domain.services.CommentService;
import com.example.api.domain.services.PostService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.BeforeSuite;

/**
 * Common parent for all test classes. Provides ready-to-use domain services and logs
 * the target environment once per suite. The services share a single pooled HTTP client
 * (see {@code ApiClient}), so creating them per class is cheap.
 */
public abstract class BaseTest {

    private static final Logger log = LoggerFactory.getLogger(BaseTest.class);

    protected final PostService postService = new PostService();
    protected final CommentService commentService = new CommentService();

    @BeforeSuite(alwaysRun = true)
    public void logEnvironment() {
        log.info("Running JSONPlaceholder API suite against {}", Configuration.baseUri());
    }
}
