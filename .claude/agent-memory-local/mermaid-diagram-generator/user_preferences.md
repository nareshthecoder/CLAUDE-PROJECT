---
name: user_diagram_preferences
description: User's preferred diagram style and level of detail for Mermaid flowcharts
type: user
---

User requests detailed, well-structured flowcharts with subgraph groupings for logical phases, custom node styling (colored terminals, phase-colored subgraphs), and decision diamonds with labeled edges. Prefers top-down (TD) orientation for sequential process flows.

Recurring domain: HR/Employee REST API CRUD workflows (Create Employee, Update Employee confirmed). Consistent styling contract across diagrams:
- classDef startNode fill:#4A5568,stroke:#2D3748,color:#FFFFFF
- classDef errorNode fill:#C53030,stroke:#9B2C2C,color:#FFFFFF
- classDef successNode fill:#276749,stroke:#1C4532,color:#FFFFFF
- Subgraph palette: GW=#1A365D, CTRL=#322659, SVC=#1A3A2A, REPO=#3D2A00, DB=#2D1B1B

Established pattern: invisible pass-through nodes (classDef passThru fill:none,stroke:none) used to cleanly exit subgraphs onto the happy-path spine without visible intermediate nodes. Error nodes are terminal (no outgoing edges). Stadium shapes ([ ]) used for START/ERROR/SUCCESS terminals to achieve rounding since Mermaid flowchart ignores rx in classDef.
