# Update Employee API Flow

```mermaid
flowchart TD
    START([" PUT /api/v1/employees/{id}\n Bearer Token + JSON Body "]):::startNode

    subgraph GW["  API Gateway  "]
        GW1{"Validate JWT"}
        GW2{"Check Rate Limit"}
    end

    subgraph CTRL["  Controller  "]
        CTRL1{"Validate Path\nParam {id} Format"}
        CTRL2{"Validate Request\nBody"}
    end

    subgraph SVC["  Service Layer  "]
        SVC1{"Access Control\nCheck"}
        SVC2{"Business Rule\nValidation"}
    end

    subgraph REPO["  Repository  "]
        REPO1{"Employee\nExists?"}
        REPO2{"DB Connection\nCheck"}
        REPO3[/"Execute UPDATE\nQuery"/]
    end

    subgraph DB["  Database  "]
        DB1[("UPDATE employees SET ...\nWHERE id = :id\nAND deleted_at IS NULL")]
    end

    SUCCESS([" 200 OK\n EmployeeDTO Returned "]):::successNode

    E401([" 401 Unauthorized\n Invalid or Expired Token "]):::errorNode
    E429([" 429 Too Many Requests\n Rate Limit Exceeded "]):::errorNode
    E400A([" 400 Bad Request\n Invalid ID Format "]):::errorNode
    E400B([" 400 Bad Request\n Validation Failed "]):::errorNode
    E403([" 403 Forbidden\n Insufficient Permissions "]):::errorNode
    E422([" 422 Unprocessable Entity\n Business Rule Violation "]):::errorNode
    E404([" 404 Not Found\n Employee Does Not Exist "]):::errorNode
    E503([" 503 Service Unavailable\n Database Connection Error "]):::errorNode

    MAP["Map Updated Entity\nto EmployeeDTO"]

    START --> GW1
    GW1 -- "Invalid" --> E401
    GW1 -- "Valid" --> GW2
    GW2 -- "Exceeded" --> E429
    GW2 -- "Within Limit" --> CTRL1
    CTRL1 -- "Invalid Format" --> E400A
    CTRL1 -- "Valid" --> CTRL2
    CTRL2 -- "Fails Validation" --> E400B
    CTRL2 -- "Valid" --> SVC1
    SVC1 -- "No Permission" --> E403
    SVC1 -- "Permitted" --> SVC2
    SVC2 -- "Rule Violation" --> E422
    SVC2 -- "Rules Pass" --> REPO1
    REPO1 -- "Not Found" --> E404
    REPO1 -- "Exists" --> REPO2
    REPO2 -- "Connection Error" --> E503
    REPO2 -- "Connected" --> REPO3
    REPO3 --> DB1
    DB1 --> MAP
    MAP --> SUCCESS

    classDef startNode fill:#4A5568,stroke:#2D3748,color:#FFFFFF,rx:20
    classDef errorNode fill:#C53030,stroke:#9B2C2C,color:#FFFFFF,rx:8
    classDef successNode fill:#276749,stroke:#1C4532,color:#FFFFFF,rx:8

    style GW fill:#1A365D,stroke:#2A4A7F,color:#BEE3F8
    style CTRL fill:#322659,stroke:#44337A,color:#E9D8FD
    style SVC fill:#1A3A2A,stroke:#276749,color:#C6F6D5
    style REPO fill:#3D2A00,stroke:#744210,color:#FEFCBF
    style DB fill:#2D1B1B,stroke:#742A2A,color:#FED7D7
```
