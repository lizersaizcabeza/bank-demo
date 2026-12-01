# GitHub Copilot Instructions — Banking Platform (bank-demo)

## System Context
You are working on the **bank-demo** (Banking Platform) in the Cortex Bank system. 
For the complete system architecture, communication matrix, Kafka topics, and global development rules, you MUST read the `AGENTS.md` file located in the central [cortex-bank-context](https://github.com/lizersca/cortex-bank-context) repository. Always apply those global rules in addition to the local ones below.

## Local Rules (Specific to this repository)
- Implement the Transactional Outbox pattern for all domain events.
- Simulate realistic banking logic (Customer, Account, Payment, Transfer, Ledger).
- Publish events to Kafka using the Avro schemas from the central contracts folder.
- Do NOT execute synchronous operations requested by the AI Engine unless they go through the proper REST API.
