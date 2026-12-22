package com.cycrilabs.quarkus.velocity.deployment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.StringWriter;

import jakarta.inject.Inject;

import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.apache.velocity.exception.MethodInvocationException;
import org.jboss.shrinkwrap.api.asset.StringAsset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import io.quarkus.test.QuarkusExtensionTest;

class VelocityEngineInjectionTest {
    @RegisterExtension
    static final QuarkusExtensionTest TEST = new QuarkusExtensionTest()
            .withApplicationRoot(jar -> jar.addAsResource(new StringAsset("Hello $name!"), "velocity/hello.vm"))
            .overrideConfigKey("quarkus.velocity.properties.\"runtime.strict_mode.enable\"", "true");

    @Inject
    VelocityEngine engine;

    @Test
    void rendersTemplateFromClasspath() {
        final VelocityContext context = new VelocityContext();
        context.put("name", "World");
        final StringWriter writer = new StringWriter();
        engine.getTemplate("velocity/hello.vm").merge(context, writer);
        assertEquals("Hello World!", writer.toString());
    }

    @Test
    void passesPropertiesToEngine() {
        // an undefined reference only fails in strict mode
        assertThrows(MethodInvocationException.class,
                () -> engine.evaluate(new VelocityContext(), new StringWriter(), "test", "$undefined"));
    }
}
