package com.evidence_pack.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class ClockConfig {

    /** UTC system clock; tests replace it with Clock.fixed(...) for deterministic timestamps. */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
