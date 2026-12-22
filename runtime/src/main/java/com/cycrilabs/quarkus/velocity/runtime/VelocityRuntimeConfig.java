package com.cycrilabs.quarkus.velocity.runtime;

import java.util.Map;

import io.quarkus.runtime.annotations.ConfigDocMapKey;
import io.quarkus.runtime.annotations.ConfigPhase;
import io.quarkus.runtime.annotations.ConfigRoot;
import io.smallrye.config.ConfigMapping;

@ConfigRoot(phase = ConfigPhase.RUN_TIME)
@ConfigMapping(prefix = "quarkus.velocity")
public interface VelocityRuntimeConfig {
    /**
     * Native Apache Velocity properties that are passed to the engine, for example
     * {@code quarkus.velocity.properties."runtime.strict_mode.enable"=true}. They take precedence over the defaults of
     * this extension.
     */
    @ConfigDocMapKey("velocity-property")
    Map<String, String> properties();
}
