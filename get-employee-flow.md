# Get Employee API Flow

```mermaid
flowchart TD
    START(["`**Client**
    GET /api/v1/employees/{id}
    Authorization: Bearer token`"]):::startNode

    subgraph GW["API Gateway"]
        GW1{JWT valid?}
        GW2{Rate limit OK?}
    end

    subgraph CTRL["Controller"]
        C1{Path param
        id format valid?}
    end

    subgraph SVC["Service Layer"]
        S1{Access control
        check passed?}
    end

    subgraph REPO["Repository"]
        R1["Build query:
        SELECT * FROM employees
        WHERE id = :id
        AND deleted_at IS NULL"]
        R2{DB connection
        successful?}
        R3{Row
        returned?}
    end

    subgraph DB["Database"]
        D1[("employees
        table")]
    end

    E401(["`**401 Unauthorized**
    Invalid / expired token`"]):::errorNode
    E429(["`**429 Too Many Requests**
    Rate limit exceeded`"]):::errorNode
    E400(["`**400 Bad Request**
    Invalid id format`"]):::errorNode
    E403(["`**403 Forbidden**
    Insufficient permissions`"]):::errorNode
    E503(["`**503 Service Unavailable**
    DB connection error`"]):::errorNode
    E404(["`**404 Not Found**
    Employee does not exist`"]):::errorNode
    E200(["`**200 OK**
    EmployeeDTO`"]):::successNode

    START --> GW1

    GW1 -- "No" --> E401
    GW1 -- "Yes" --> GW2
    GW2 -- "No" --> E429
    GW2 -- "Yes" --> C1

    C1 -- "No" --> E400
    C1 -- "Yes" --> S1

    S1 -- "No" --> E403
    S1 -- "Yes" --> R1

    R1 --> R2
    R2 -- "No" --> E503
    R2 -- "Yes" --> D1
    D1 --> R3

    R3 -- "No row" --> E404
    R3 -- "Row found" --> E200

    classDef startNode fill:#4A5568,stroke:#2D3748,color:#FFFFFF,rx:20
    classDef errorNode fill:#C53030,stroke:#9B2C2C,color:#FFFFFF,rx:8
    classDef successNode fill:#276749,stroke:#1C4532,color:#FFFFFF,rx:8

    style GW fill:#1A365D,stroke:#2A4A7F,color:#BEE3F8
    style CTRL fill:#322659,stroke:#44337A,color:#E9D8FD
    style SVC fill:#1A3A2A,stroke:#276749,color:#C6F6D5
    style REPO fill:#3D2A00,stroke:#744210,color:#FEFCBF
    style DB fill:#2D1B1B,stroke:#742A2A,color:#FED7D7
```
