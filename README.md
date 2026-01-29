# Temporal vs Restate Workflow Management Systems

This project provides a comparative analysis and implementation examples of two prominent workflow management systems: [Temporal.io](https://temporal.io/) and [Restate](https://restate.dev/).

## Project Overview

The goal of this project is to demonstrate how similar business processes can be implemented using both Temporal and Restate, highlighting their respective strengths, programming models, and operational characteristics.

Currently, the project focuses on an **Account Lifecycle Management** use case, which includes:
- Account creation and trial period management.
- Asynchronous signaling (e.g., starting a trial, receiving verification results).
- Time-based waits and reminders.
- Conditional logic for account verification and status updates.

## Key Components

### Temporal Implementation
The Temporal implementation is located in `src/main/kotlin/kgi/articles/temporal_vs_restate/temporal/`.
- **Workflow Interface**: `AccountLifecycleWF` defines the workflow methods, signals, and queries.
- **Workflow Implementation**: `AccountLifecycleWFImpl` contains the core orchestration logic using Temporal's `Workflow.await` and activity stubs.
- **Activities**: `AccountActivities` and `AccountPaymentActivities` represent side-effecting operations like sending reminders or disabling accounts.

### Testing
- `AccountLifecycleWFImplTest` demonstrates how to test Temporal workflows using `TestWorkflowEnvironment`, allowing for virtual time advancement to test long-running processes quickly.

## Requirements
- Java 24
- Kotlin 2.3.0
- Maven

## How to Run Tests
To run the unit workflow tests, use the following command:
```bash
mvn test
```
