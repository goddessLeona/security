package com.example.ProjectSpringBoot;

import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;


@Component
public class StartUpLogger implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(StartUpLogger.class);

    @Override
    public void run(String... args) throws Exception {
        logger.info("The Plant Exchange platform has started successfully!");
        logger.warn("This is a warning message");
        logger.error("This is a error message ");
    }
}
