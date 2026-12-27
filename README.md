# Camunda 8 Liquibase Custom Outbound Connector- Local(windows installation)

Camunda 8 Liquibase Outbound Connector (io.camunda:liquibase:1) is a custom-built connector (developed using the Camunda Connector SDK, in Java) that integrates Camunda 8 process automation with Liquibase and PostgreSQL. It allows Camunda workflows to execute Liquibase migrations (SQL/YAML with automatic format detection) as part of a service task. Developers can configure database connection details and change scripts directly within their BPMN models.




### Liquibase & PostgreSQL

1. Install PostgreSQL and Liquibase (5.0.5) on Windows

2. Set the path / environment variables

3. Add -Duser.timezone=UTC to VM options when running LocalConnectorRuntime (else you will face PSQLException: FATAL: invalid value for parameter "TimeZone": "Asia/Calcutta")

4. Run LocalConnectorRuntime in IntelliJ IDEA / terminal and verify the worker (io.camunda:liquibase:1) starts





A) Connecting to PostgreSQL (jdbc:postgresql://localhost:5432/mydb)

1.Ensure PostgreSQL is running locally on port 5432 with database mydb

2. Configure jdbcUrl, username, password, and changeScript in the BPMN service task / connector inputs

B) Run a Migration via BPMN Service Task

1. Select the bpmn:ServiceTask in Camunda Modeler with the Liquibase outbound connector template (io.camunda:liquibase:1)

2. Provide jdbcUrl, username, password, and changeScript (SQL or YAML—format is auto-detected)

3. Trigger the process instance so LocalConnectorRuntime receives the job and executes Liquibase via CommandScope

C) Verify Migration in PostgreSQL

Check databasechangelog and your created tables in mydb to confirm the changeset was applied.
