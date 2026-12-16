package com.esportify.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Enables the scheduler that auto-updates tournament status (UPCOMING -> LIVE -> COMPLETED). */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
