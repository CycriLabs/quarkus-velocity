package com.cycrilabs.quarkus.velocity.runtime;

import io.quarkus.runtime.annotations.ConfigPhase;
import io.quarkus.runtime.annotations.ConfigRoot;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;

@ConfigRoot(phase = ConfigPhase.BUILD_TIME)
@ConfigMapping(prefix = "quarkus.velocity")
public interface VelocityBuildTimeConfig {
    /**
     * The classpath directory that contains the templates. All files below it are included in the native image and
     * watched for changes in dev mode.
     */
    @WithDefault("velocity")
    String templateRoot();
}
