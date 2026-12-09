# GitHub Copilot Instructions — Banking Platform (bank-demo)

## System Context
You are working on the **bank-demo** (Banking Platform) in the Cortex Bank system. Read the central [Cortex Bank README](https://github.com/lizersaizcabeza/cortex-bank-context#cortex-bank) for the architecture and [AGENTS.md](https://github.com/lizersaizcabeza/cortex-bank-context/blob/main/AGENTS.md) for cross-repository agent rules. These remote files are not automatically loaded, so follow the critical local constraints below even when they are unavailable.

## Local Rules (Specific to this repository)
- Keep Banking responsible for customer, account, payment, transfer, and ledger behavior; customer/account data is baseline data, and the ledger is internal.
- Persist every domain change and its event atomically with the Transactional Outbox, then publish asynchronously to Kafka.
- Consume the pinned `io.github.lizersaizcabeza:cortex-bank-contracts` release from Maven Central; do not copy schemas or fetch contracts from a mutable branch. Extract schemas during the build before Avro source generation.
- Expose payment and transfer operations through the agreed REST API. Never execute an AI Engine request through internal shortcuts or direct balance changes; the AI Engine must use this API.
- Keep monetary values exact and never use binary floating-point for financial amounts.
