package com.classattendance;

import com.vaadin.browserless.BrowserlessApplicationContext;
import com.vaadin.browserless.SpringBrowserlessApplicationContext;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Defines the browserless application context that all UI tests share (from the Vaadin starter). Limbs use it
 * for server-side view tests without a real browser. Spine-owned; limbs do not change it.
 */
@Configuration
class BrowserlessContextConfiguration {

    @Bean
    BrowserlessApplicationContext browserlessApplicationContext(ApplicationContext applicationContext) {
        // Scans the package of Application and its sub-packages for routes
        return SpringBrowserlessApplicationContext.create(applicationContext, Application.class);
    }
}
