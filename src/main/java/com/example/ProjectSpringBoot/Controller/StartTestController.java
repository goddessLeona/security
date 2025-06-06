package com.example.ProjectSpringBoot.Controller;

import com.example.ProjectSpringBoot.Repository.PlantRepository;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import org.slf4j.Logger;

import java.util.HashMap;
import java.util.Map;

@RestController
public class StartTestController {

    private static final Logger logger = LoggerFactory.getLogger(StartTestController.class);

    @Autowired
    private PlantRepository plantRepository;

    @GetMapping("/test")
    public String testConection(){
        logger.info("GET/test endpoint was called");
        return "Congratulation, You are upp and running! ";
    }

    @GetMapping("/test/database")
    public Map<String, Object> testDatabase() {
        Map<String, Object> result = new HashMap<>();
        result.put("message", "Database connection successful!");
        result.put("plants_count", plantRepository.count());
        return result;
    }


}
