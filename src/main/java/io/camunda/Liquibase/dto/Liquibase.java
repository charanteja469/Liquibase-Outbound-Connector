package io.camunda.Liquibase;

import liquibase.Scope;
import liquibase.command.CommandScope;
import liquibase.command.core.UpdateCommandStep;
import liquibase.command.core.helpers.DbUrlConnectionArgumentsCommandStep;
import liquibase.resource.DirectoryResourceAccessor;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class Liquibase {

    public String runChangeScript(
            String jdbcUrl,
            String username,
            String password,
            String changeScript,
            String jobKey) throws Exception {

        if (jdbcUrl == null || jdbcUrl.isBlank()) {
            throw new IllegalArgumentException("Missing required input: jdbcUrl");
        }
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Missing required input: username");
        }
        if (changeScript == null || changeScript.isBlank()) {
            throw new IllegalArgumentException("Missing required input: changeScript");
        }

        String extension = resolveExtension(changeScript);
        Path tempDir = Files.createTempDirectory("liquibase-connector-");
        String fileName = "change-" + jobKey + extension;
        Path tempFile = tempDir.resolve(fileName);
        Files.writeString(tempFile, changeScript);

        try {
            Map<String, Object> scopeMap = Map.of(
                    Scope.Attr.resourceAccessor.name(),
                    new DirectoryResourceAccessor(tempDir)
            );

            Scope.child(scopeMap, () -> {
                new CommandScope(UpdateCommandStep.COMMAND_NAME)
                        .addArgumentValue(DbUrlConnectionArgumentsCommandStep.URL_ARG, jdbcUrl)
                        .addArgumentValue(DbUrlConnectionArgumentsCommandStep.USERNAME_ARG, username)
                        .addArgumentValue(DbUrlConnectionArgumentsCommandStep.PASSWORD_ARG, password == null ? "" : password)
                        .addArgumentValue(UpdateCommandStep.CHANGELOG_FILE_ARG, fileName)
                        .execute();
            });

            return fileName;
        } finally {
            Files.deleteIfExists(tempFile);
            Files.deleteIfExists(tempDir);
        }
    }

    private String resolveExtension(String changeScript) {
        String normalized = changeScript.trim().toLowerCase();
        if (normalized.contains("--liquibase formatted sql") || normalized.contains("--changeset ")) {
            return ".sql";
        }
        return ".yaml";
    }
}