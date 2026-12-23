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
|                    | **Model**            | All model types for a feature                                                      |
| **Infrastructure** | **Repository**       | Load and persist feature state behind a narrow surface.                            |
|                    | **Client**           | Communicate with the systems outside of the application.                           |
|                    | **External Service** | Entry point for other bounded contexts, backed by its own repositories.            |

### Dependency Direction

- Presentation may call application (controller -> service).
- Application may call infrastructure (service -> repository, client, external service).
- Application must not depend on presentation (no transport types inside services).
- Infrastructure must not depend on controllers or services. It may use only the model types.
- Model types are shared across the layers within the same feature.
- Within the same bounded context, a service calls its own repository directly, not its own external service.
- Across bounded contexts, a service must call the external service of the target context — never another context's
  service or repository directly. `core/` follows the same rule.
- An external service is provided by the referenced context and depends only on its own repositories — never on another
  external service. A flow across multiple contexts is orchestrated by the calling service.

```
ActionService -> MenuExternalService   -> MenuRepository
MenuService   -> ActionExternalService -> ActionRepository
```

### Package Layout

**`{root-package}`** — root package. **`{domain-name}`** — one bounded context; repeat the subtree per domain.

```
{root-package}/
├── {domain-name}/
│   ├── model/              # all model types for the feature
│   ├── *Controller         # presentation
│   ├── *Service            # application
│   ├── *Repository         # infrastructure, persistence
│   ├── *Client             # infrastructure, communication with outside systems
│   └── *ExternalService    # infrastructure, entry point for other domains
├── common/                 # shared code not tied to a single domain
└── core/                   # framework configuration and security
```
