package com.cycrilabs.quarkus.velocity.deployment;

import static org.hamcrest.Matchers.is;

import java.io.StringWriter;

import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;

import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.jboss.shrinkwrap.api.asset.StringAsset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import io.quarkus.test.QuarkusDevModeTest;
import io.restassured.RestAssured;
import io.vertx.ext.web.Router;

/**
 * Also covers a custom template root.
 */
class TemplateReloadTest {
    // not 8080, which is often taken by a locally running application
    private static final int PORT = 18437;
    private static final String URL = "http://localhost:" + PORT + "/hello";

    @RegisterExtension
    static final QuarkusDevModeTest TEST = new QuarkusDevModeTest()
            .withApplicationRoot(jar -> jar
                    .addClass(Routes.class)
                    .addAsResource(new StringAsset("""
                            quarkus.velocity.template-root=/mails/
                            quarkus.http.port=%d
                            """.formatted(PORT)), "application.properties")
                    .addAsResource(new StringAsset("before"), "mails/hello.vm"));

    @Test
    void picksUpChangedTemplate() {
        RestAssured.get(URL).then().statusCode(200).body(is("before"));
        TEST.modifyResourceFile("mails/hello.vm", content -> "after");
        RestAssured.get(URL).then().statusCode(200).body(is("after"));
    }

    public static class Routes {
        @Inject
        VelocityEngine engine;

        void register(@Observes final Router router) {
            router.get("/hello").handler(context -> {
                final StringWriter writer = new StringWriter();
                engine.getTemplate("mails/hello.vm").merge(new VelocityContext(), writer);
                context.response().end(writer.toString());
            });
        }
    }
}
