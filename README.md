# Quarkus Velocity Extension

This Quarkus extension allows you to use the Apache Velocity template engine in your
Quarkus application. It provides an injectable `VelocityEngine` and registers the classes
and templates that are required for native builds.

## Usage

Add the following dependency to your `pom.xml`:

```xml

<dependency>
    <groupId>com.cycrilabs</groupId>
    <artifactId>quarkus-velocity</artifactId>
</dependency>
```

Currently, the extension is not available in Maven Central. You can build it from source
and install it to your local Maven repository. Alternatively, you can add the Github
Registry in your local Maven `settings.xml`.

Put your templates into `src/main/resources/velocity` and inject the engine. Template names
are full classpath paths:

```java
@Inject
VelocityEngine engine;

String render() {
    VelocityContext context = new VelocityContext();
    context.put("name", "World");
    StringWriter writer = new StringWriter();
    engine.getTemplate("velocity/hello.vm").merge(context, writer);
    return writer.toString();
}
```

To configure the engine entirely yourself, declare your own `VelocityEngine` bean. It
replaces the one provided by the extension.

### Configuration

| Property                                | Default    | Description                                                                                                                 |
|-----------------------------------------|------------|-----------------------------------------------------------------------------------------------------------------------------|
| `quarkus.velocity.template-root`        | `velocity` | Classpath directory with the templates. Included in native images and watched in dev mode. Fixed at build time.             |
| `quarkus.velocity.properties."<name>"`  |            | Any Apache Velocity property, e.g. `quarkus.velocity.properties."runtime.strict_mode.enable"=true`. Can be set at runtime. |

### Native images

Velocity calls methods by reflection. The extension registers common JDK types such as
collections, strings, numbers and dates. Annotate your own classes that are used in
templates with `@RegisterForReflection`.

## Upgrading to 2.0.0

- Quarkus 4.0 or later is required. Native builds need GraalVM or Mandrel 25.
- A `VelocityEngine` bean is now provided. Existing beans of that type take precedence, so
  no change is needed if you already produce one.
- The feature is now called `velocity` instead of `quarkus-velocity`.

## Development

```shell
mvn verify            # JVM tests
mvn verify -Dnative   # additionally tests the native executable
```

Without a local GraalVM, add `-Dquarkus.native.container-build=true`.

## Versions

The extension is available for the following Quarkus versions:

| Extension Version | Quarkus Version | Apache Velocity |
|-------------------|-----------------|-----------------|
| 1.0.0             | 3.6.3           | 2.3             |
| 1.1.0             | 3.7.1           | 2.3             |
| 1.2.0             | 3.8.1           | 2.3             |
| 1.3.0             | 3.9.2           | 2.3             |
| 1.4.0             | 3.14.2          | 2.3             |
| 1.5.0             | 3.15.1          | 2.3             |
| 1.6.0             | 3.16.1          | 2.3             |
| 1.7.0             | 3.17.3          | 2.3             |
| 1.8.0             | 3.18.1          | 2.3             |
| 1.9.0             | 3.19.1          | 2.3             |
| 1.10.0            | 3.21.4          | 2.4.1           |
| 1.11.0            | 3.22.1          | 2.4.1           |
| 1.12.0            | 3.23.0          | 2.4.1           |
| 1.13.0            | 3.24.5          | 2.4.1           |
| 1.14.0            | 3.28.5          | 2.4.1           |
| 1.15.0            | 3.29.4          | 2.4.1           |
| 1.16.0            | 3.34.1          | 2.4.1           |
| 2.0.0             | 4.0.2.1         | 2.4.1           |
