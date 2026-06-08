# Translation Export — Per-Virtual-Instance Customisation Workspace

## Solution Architecture

```
┌─────────────────────────────────────────────────────────┐
│              translation-export-api                     │
│  Defines: TranslationExportHandler interface            │
└──────────────────────┬──────────────────────────────────┘
                       │ implements
            ┌──────────┴──────────┐
            ▼                     ▼
┌───────────────────┐   ┌───────────────────┐
│ translation-      │   │ translation-      │
│ export-A          │   │ export-B          │
│                   │   │                   │
└───────────────────┘   └───────────────────┘

┌─────────────────────────────────────────────────────────┐
│         translation-export-dispatcher                   │
│  The ONLY MVCRenderCommand override on the server       │
│  Routes to correct handler by companyId at runtime      │
└─────────────────────────────────────────────────────────┘
```

---

## Module Summary

| Module                          | Owner      | Purpose                                                                              |
|---------------------------------|------------|--------------------------------------------------------------------------------------|
| `translation-export-api`        | Core team  | Shared `TranslationExportHandler` interface. Both teams compile against this only.   |
| `translation-export-dispatcher` | Core team  | The single `MVCRenderCommand` override. Routes by companyId via `ServiceTrackerMap`. |
| `translation-export-A`          | Team A     | Team A's implementation. Registered for `company.id=37328916970888`.                 |
| `translation-export-B`          | Team B     | Team B's implementation. Registered for `company.id=45171477196753`.                 |
| `translation-web-override`      | Team A & B | Team A and B's implementation. For JSP Override.                                     |

## Setup Steps

###  Set real companyIds

**Team A** — edit `TeamAExportTranslationHandler.java`:
```java
// Replace 10001 with Team A's real companyId
TranslationExportHandler.COMPANY_ID_PROPERTY + "=37328916970888"
```

**Team B** — edit `TeamBExportTranslationHandler.java`:
```java
// Replace 20001 with  Team B's real companyId
TranslationExportHandler.COMPANY_ID_PROPERTY + "=45171477196753"
```
---

## What Happens at Runtime

| Virtual Instance   | companyId | Handler invoked |
|--------------------|-----------|-----------------|
| Team A's instance  | 37328916970888 | `TeamAExportTranslationHandler` |
| Team B's           | 45171477196753 | `TeamBExportTranslationHandler` |

---
