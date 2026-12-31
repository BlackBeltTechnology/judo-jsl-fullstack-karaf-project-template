## ADDED Requirements

### Requirement: Karaf 4.5 runtime

The generated application SHALL use Karaf 4.5. The Spring 5.3 features SHALL come from the feature file of `judo-platform-karaf-features` with the classifier `features-spring-legacy`, because Karaf 4.5 does not contain them.

#### Scenario: Offline distribution
- **WHEN** the generated `karaf-offline` module is built
- **THEN** the distribution SHALL be based on the Karaf version of the property `karaf-version`
- **AND** the module SHALL NOT depend on `org.apache.karaf.features:spring-legacy`

#### Scenario: Library with the old JAXB
- **WHEN** the generated `karaf-offline` module is built
- **THEN** `etc/jre.properties` of the distribution SHALL NOT list `javax.xml.bind` packages

### Requirement: Jakarta REST module

The generated `rest/` module SHALL use `jakarta.ws.rs`, and SHALL provide the capability for services of the type `jakarta.ws.rs.ext.ExceptionMapper`. No generated module SHALL use `javax.ws.rs`, `javax.servlet` or `javax.xml.bind`.

#### Scenario: OpenAPI generation
- **GIVEN** `generateOpenApiAnnotations` is `"true"`
- **WHEN** the REST module template is processed
- **THEN** the module SHALL use the Jakarta variants `swagger-jaxrs2-jakarta` and `swagger-maven-plugin-jakarta`
