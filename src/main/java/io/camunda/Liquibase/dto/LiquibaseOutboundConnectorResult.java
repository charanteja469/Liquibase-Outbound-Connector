package io.camunda.Liquibase.dto;

public record LiquibaseOutboundConnectorResult(
        String migrationStatus,
        String executedFile
) {}