package com.innovacorp.reliant.platform.notifications.infrastructure.scheduling.configuration;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Turns on Spring's scheduler for the alert escalation job. */
@Configuration
@EnableScheduling
public class SchedulingConfiguration {
}
