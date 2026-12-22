package com.cycrilabs.quarkus.velocity.runtime;

import jakarta.annotation.Priority;
import jakarta.enterprise.inject.Produces;
import jakarta.enterprise.inject.Reserve;
import jakarta.inject.Singleton;

import org.apache.velocity.app.VelocityEngine;
import org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader;

/**
 * Provides the default {@link VelocityEngine}. An application replaces it by declaring its own bean of that type.
 */
@Singleton
public class VelocityEngineProducer {
    @Produces
    @Singleton
    @Reserve
    @Priority(1)
    VelocityEngine velocityEngine(final VelocityRuntimeConfig config) {
        final VelocityEngine engine = new VelocityEngine();
        engine.setProperty("resource.loaders", "class");
        engine.setProperty("resource.loader.class.class", ClasspathResourceLoader.class.getName());
        engine.setProperty("resource.loader.class.cache", "true");
        config.properties().forEach(engine::setProperty);
        engine.init();
        return engine;
    }
}
