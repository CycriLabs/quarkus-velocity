package com.cycrilabs.quarkus.velocity.deployment;

import static org.junit.jupiter.api.Assertions.assertEquals;

import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import org.apache.velocity.app.VelocityEngine;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import io.quarkus.test.QuarkusExtensionTest;

class VelocityEngineOverrideTest {
    @RegisterExtension
    static final QuarkusExtensionTest TEST = new QuarkusExtensionTest()
            .withApplicationRoot(jar -> jar.addClass(CustomEngine.class));

    @Inject
    VelocityEngine engine;

    @Test
    void applicationBeanReplacesDefault() {
        assertEquals("custom", engine.getProperty("test.marker"));
    }

    static class CustomEngine {
        @Produces
        @Singleton
        VelocityEngine engine() {
            final VelocityEngine engine = new VelocityEngine();
            engine.setProperty("test.marker", "custom");
            return engine;
        }
    }
}
