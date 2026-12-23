---
paths:
  - "api/src/main/java/**"
---

# Architecture Convention

The codebase is organized into three **conceptual** layers — **presentation**, **application**, and **infrastructure** —
and five **concrete** roles — **controller**, **service**, **repository**, **client**, and **external service**. Concepts
describe _what_ is separated; concrete roles describe _how_ that split is usually implemented.

---

### Architecture

| Layer              | Role                 | Responsibility                                                                     |
|--------------------|----------------------|------------------------------------------------------------------------------------|
| **Presentation**   | **Controller**       | Boundary validation, invoke use cases, map results to response DTOs.               |
| **Application**    | **Service**          | Rules, orchestration, transaction boundaries where the app defines a unit of work. |
|                    | **Repository**       | Load and persist feature state behind a narrow surface.                            |
|                    | **Model**            | All model types for a feature                                                      |
| **Infrastructure** | **Client**           | Communicate with the systems outside of the application.                           |
|                    | **External Service** | Entry point for other bounded contexts, backed by its own repositories.            |

### Dependency Direction

- Presentation may call application (controller -> service).
- Application may call repository (service -> repository).
- Application may call infrastructure (service -> client, service -> external service of another context).
- Infrastructure must not depend on services (client -> outside system, external service -> its own repository).
- Application must not depend on presentation (no transport types inside services/repositories).
- Model types are shared across the layers within the same feature.
- Within the same bounded context, a service may call its own repository directly.
- Across bounded contexts, communication must go through the external service of the target context — never call another
  context's service or repository directly.

### External Service

An external service (`*ExternalService`) is the only entry point that a bounded context provides to the other contexts.

- The referenced context provides the external service, and the referencing context calls it.
- An external service depends only on the repositories of its own context — never on a service or another external
  service. The dependency always ends at the repository, so contexts can refer to each other without a circular
  dependency.
- Add only the methods that other contexts need. The own context uses its service, not its external service.
- A flow across multiple contexts is orchestrated by the calling service, not by the external service.
- `core/` follows the same rule when it refers to a bounded context.

```
ActionService -> MenuExternalService   -> MenuRepository
MenuService   -> ActionExternalService -> ActionRepository
```

### Package Layout

**`{root-package}`** — root package. **`{domain-name}`** — one bounded context; repeat the subtree per domain.

```
{root-package}/
├── {domain-name}/
│   ├── model/       # all model types for the feature
│   ├── *Controller   # presentation
│   ├── *Service      # application
│   ├── *Repository   # application
│   ├── *Client       # infrastructure, communication with outside systems
│   └── *ExternalService  # infrastructure, entry point for other domains
├── common/           # shared code not tied to a single domain
└── core/             # framework configuration and security
```
