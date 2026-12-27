package io.camunda.Liquibase.dto;

import io.camunda.connector.generator.java.annotation.TemplateProperty;
import io.camunda.connector.generator.java.annotation.TemplateProperty.PropertyType;

public record LiquibaseOutboundConnectorRequest(
        @TemplateProperty(group = "compose", type = PropertyType.Text)
        String jdbcUrl,
        @TemplateProperty(group = "compose", type = PropertyType.Text)
        String username,
        @TemplateProperty(group = "compose", type = PropertyType.Text)
        String password,
        @TemplateProperty(group = "compose", type = PropertyType.Text)
        String changeScript
) {}