package com.classattendance;

import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Push;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the School Activity Attendance System (Spine, Step 0).
 *
 * <p>Spring scans this package and all sub-packages, so the limb folders under {@code ui/} are
 * picked up automatically once they exist.
 */
@SpringBootApplication
@Push
public class Application implements AppShellConfigurator {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
