# API_CONTRACT.md

Every `TaskApi` method returns an `ApiResponse`: a numeric **status** and a JSON-style **body**.
Success bodies are a task object, a list of task objects, or a small confirmation object.
Every failure body uses the single error shape in **Errors** below. `code` and `message` are always strings.
`idempotencyKey` is optional (may be `null`).

## Operations

### createTask

| | |
|---|---|
| **Java method** | `ApiResponse createTask(TaskRequest request, String idempotencyKey)` |
| **Purpose** | Create one task from structured input |
| **Success** | `201` — the created task |
| **Errors** | `400` VALIDATION_ERROR · `422` CONFLICT · `500` INTERNAL_ERROR |

**Parameters**

| Name | Type | Required | Rules |
|---|---|---|---|
| `title` | String | yes | not empty or blank |
| `description` | String | yes | not empty or blank |
| `completed` | String | yes | exactly `"true"` or `"false"` |
| `dueDate` | String | no | a real calendar date, `YYYY-MM-DD` |
| `priority` | String | no | `LOW`, `MEDIUM` or `HIGH`; defaults to `MEDIUM` |
| `idempotencyKey` | String | no | same key + same request returns the original response |

**Example success response**
```json
{"status":201,"body":{"task":{"id":1,"title":"Pay rent","description":"Monthly rent","completed":false,"dueDate":"2026-12-01","priority":"HIGH","parentId":null,"createdAt":1788000000000}}}
```

**Example error response** (`title = ""`)
```json
{"status":400,"body":{"error":{"code":"VALIDATION_ERROR","message":"Validation failed","details":[{"field":"title","issue":"must not be empty"}]}}}
```

### getTask

| | |
|---|---|
| **Java method** | `ApiResponse getTask(int id)` |
| **Purpose** | Get one task by id |
| **Success** | `200` — the task |
| **Errors** | `404` NOT_FOUND · `500` INTERNAL_ERROR |

**Example success response**
```json
{"status":200,"body":{"task":{"id":1,"title":"Pay rent","description":"Monthly rent","completed":false,"dueDate":"2026-12-01","priority":"HIGH","parentId":null,"createdAt":1788000000000}}}
```

**Example error response**
```json
{"status":404,"body":{"error":{"code":"NOT_FOUND","message":"Task 999 not found","details":[]}}}
```

### listTasks

| | |
|---|---|
| **Java method** | `ApiResponse listTasks(TaskQuery query)` |
| **Purpose** | List tasks with filtering, sorting, and pagination |
| **Success** | `200` — list of tasks |
| **Errors** | `500` INTERNAL_ERROR |

**Example success response**
```json
{"status":200,"body":{"tasks":[{"id":1,"title":"Pay rent","description":"Monthly rent","completed":false,"dueDate":"2026-12-01","priority":"HIGH","parentId":null,"createdAt":1788000000000}]}}
```

### updateTask

| | |
|---|---|
| **Java method** | `ApiResponse updateTask(int id, TaskRequest request)` |
| **Purpose** | Update an existing task |
| **Success** | `200` — the updated task |
| **Errors** | `400` VALIDATION_ERROR · `404` NOT_FOUND · `500` INTERNAL_ERROR |

**Example success response**
```json
{"status":200,"body":{"task":{"id":1,"title":"Pay rent updated","description":"Monthly rent","completed":true,"dueDate":"2026-12-01","priority":"MEDIUM","parentId":null,"createdAt":1788000000000}}}
```

### deleteTask

| | |
|---|---|
| **Java method** | `ApiResponse deleteTask(int id)` |
| **Purpose** | Delete a task and its subtasks |
| **Success** | `200` — confirmation |
| **Errors** | `404` NOT_FOUND · `500` INTERNAL_ERROR |

**Example success response**
```json
{"status":200,"body":{"message":"deleted"}}
```

### createTaskFromText

| | |
|---|---|
| **Java method** | `ApiResponse createTaskFromText(String text, String idempotencyKey)` |
| **Purpose** | Create a task from plain English via an LLM |
| **Success** | `201` — the created task |
| **Errors** | `400` VALIDATION_ERROR · `422` CONFLICT · `502` BAD_GATEWAY · `503` SERVICE_UNAVAILABLE |

**Example success response**
```json
{"status":201,"body":{"task":{"id":1,"title":"Pay rent","description":"Monthly rent","dueDate":"2026-12-01","priority":"MEDIUM","parentId":null,"createdAt":1788000000000}}}
```

**Example error response** (missing key)
```json
{"status":503,"body":{"error":{"code":"SERVICE_UNAVAILABLE","message":"LLM_API_KEY is not set","details":[]}}}
```

### createSubtask

| | |
|---|---|
| **Java method** | `ApiResponse createSubtask(int parentId, TaskRequest request)` |
| **Purpose** | Create a subtask under a parent |
| **Success** | `201` — the created subtask |
| **Errors** | `400` VALIDATION_ERROR · `404` NOT_FOUND · `500` INTERNAL_ERROR |

**Example success response**
```json
{"status":201,"body":{"task":{"id":2,"title":"Buy groceries","description":"Subtask of: Plan vacation","completed":false,"dueDate":null,"priority":"MEDIUM","parentId":1,"createdAt":1788000000001}}}
```

### listSubtasks

| | |
|---|---|
| **Java method** | `ApiResponse listSubtasks(int parentId)` |
| **Purpose** | List subtasks of a parent task |
| **Success** | `200` — list of subtasks |
| **Errors** | `404` NOT_FOUND · `500` INTERNAL_ERROR |

**Example success response**
```json
{"status":200,"body":{"subtasks":[{"id":2,"title":"Buy groceries","description":"Subtask of: Plan vacation","completed":false,"dueDate":null,"priority":"MEDIUM","parentId":1,"createdAt":1788000000001}]}}
```

### breakDownTask

| | |
|---|---|
| **Java method** | `ApiResponse breakDownTask(int id, String idempotencyKey)` |
| **Purpose** | Break a task into subtasks via an LLM |
| **Success** | `201` — list of created subtasks |
| **Errors** | `400` VALIDATION_ERROR · `404` NOT_FOUND · `422` CONFLICT · `502` BAD_GATEWAY |

**Example success response**
```json
{"status":201,"body":{"subtasks":[{"id":2,"title":"Buy groceries","description":"Milk and eggs","completed":false,"dueDate":null,"priority":"MEDIUM","parentId":1,"createdAt":1788000000001}]}}
```

### listByPriority

| | |
|---|---|
| **Java method** | `ApiResponse listByPriority(String level)` |
| **Purpose** | List tasks of one priority level |
| **Success** | `200` — list of tasks |
| **Errors** | `400` VALIDATION_ERROR · `500` INTERNAL_ERROR |

**Example success response**
```json
{"status":200,"body":{"tasks":[{"id":1,"title":"Pay rent","description":"Monthly rent","completed":false,"dueDate":"2026-12-01","priority":"HIGH","parentId":null,"createdAt":1788000000000}]}}
```

**Example error response** (invalid level)
```json
{"status":400,"body":{"error":{"code":"VALIDATION_ERROR","message":"Validation failed","details":[{"field":"priority","issue":"must be LOW, MEDIUM or HIGH"}]}}}
```

## Errors

### Error shape

```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Validation failed",
    "details": [{ "field": "title", "issue": "must not be empty" }]
  }
}
```

| Field | Type | Meaning |
|---|---|---|
| `error.code` | string | Stable machine-readable identifier |
| `error.message` | string | Short human-readable summary |
| `error.details` | array | Zero or more `{ "field", "issue" }` entries |

### Error codes

| Status | `code` | When it happens |
|---|---|---|
| 400 | `VALIDATION_ERROR` | Input broke a rule; subtask of subtask; invalid priority level |
| 404 | `NOT_FOUND` | Task id or parent id does not exist |
| 422 | `CONFLICT` | Idempotency key reused with a different request |
| 502 | `BAD_GATEWAY` | LLM call failed or output failed validation. Nothing saved |
| 503 | `SERVICE_UNAVAILABLE` | `LLM_API_KEY` is not set |
| 500 | `INTERNAL_ERROR` | Unexpected failure. No stack trace in body |