package org.example.giftapi.controller;

import org.example.giftapi.model.Gift;
import org.example.giftapi.model.Kid;
import org.example.giftapi.repository.GiftRepository;
import org.example.giftapi.repository.KidRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class KidControllerIntegrationTest {

    private static final String BASE_URL = "/api/v1/kids";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KidRepository kidRepository;

    @Autowired
    private GiftRepository giftRepository;

    @AfterEach
    void tearDown() {
        giftRepository.deleteAll();
        kidRepository.deleteAll();
    }


    }