package io.camunda.Liquibase;

import io.camunda.Liquibase.dto.LiquibaseOutboundConnectorRequest;
import io.camunda.Liquibase.dto.LiquibaseOutboundConnectorResult;
import io.camunda.connector.api.annotation.OutboundConnector;
import io.camunda.connector.api.error.ConnectorException;
import io.camunda.connector.api.outbound.OutboundConnectorContext;
import io.camunda.connector.api.outbound.OutboundConnectorFunction;
import io.camunda.connector.generator.java.annotation.ElementTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

@OutboundConnector(
        name = "Liquibase Outbound Connector",
        inputVariables = {"jdbcUrl", "username", "password", "changeScript"},
        type = "io.camunda:liquibase:1"
)
@ElementTemplate(
        id = "liquibaseoutboundtemplate",
        name = "Liquibase Outbound Connector",
        version = 1,
        description = "Executes dynamic Liquibase YAML or SQL change scripts against a database.",
        inputDataClass = LiquibaseOutboundConnectorRequest.class
)
public class LiquibaseOutBoundConnectorFunction implements OutboundConnectorFunction {

  private static final Logger LOGGER = LoggerFactory.getLogger(LiquibaseOutBoundConnectorFunction.class);

  @Override
  public Object execute(OutboundConnectorContext context) {
    final var connectorRequest = context.bindVariables(LiquibaseOutboundConnectorRequest.class);
    final String jobId = UUID.randomUUID().toString();
    return executeConnector(connectorRequest, jobId);
  }

  private LiquibaseOutboundConnectorResult executeConnector(
          final LiquibaseOutboundConnectorRequest connectorRequest,
          final String jobId) {
    try {
      io.camunda.Liquibase.Liquibase liquibase = new io.camunda.Liquibase.Liquibase();
      String executedFile = liquibase.runChangeScript(
              connectorRequest.jdbcUrl(),
              connectorRequest.username(),
              connectorRequest.password(),
              connectorRequest.changeScript(),
              jobId
      );

      LOGGER.info("Liquibase migration completed using temporary changelog {}", executedFile);
      return new LiquibaseOutboundConnectorResult("COMPLETED", executedFile);
    } catch (Exception e) {
      LOGGER.error("Liquibase migration failed", e);
      throw new ConnectorException("LIQUIBASE_MIGRATION_FAILED", e.getMessage(), e);
    }
  }
}