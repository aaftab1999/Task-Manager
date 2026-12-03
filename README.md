# Task Manager Service

A plain-Java (no frameworks, no test libraries) task manager that turns plain English
into structured tasks using an LLM, with subtasks, idempotent creation, validation,
filtering, sorting, pagination, and event notifications.

## Package Structure

| Package | Purpose |
|---|---|
| `model` | `Task`, `TaskRequest`, `TaskQuery`, `Priority`, `ParsedTask` |
| `service` | `TaskService`, filters, sort strategies, breakdown strategies |
| `repository` | `TaskRepository`, `InMemoryTaskRepository`, `IdempotencyStore` |
| `parser` | `TaskParser`, `LlmTaskParser`, `RuleBasedTaskParser`, `ParserFactory`, `LlmClient`, `SimpleJson` |
| `event` | `TaskEventListener`, `ConsoleLogListener`, `AuditTrailListener` |
| `exception` | `ApiException` hierarchy, `FieldIssue` |
| `api` | `TaskApi`, `ApiResponse`, `ErrorResponseFactory` |
| `app` | `Main`, `TestRunner` |

## Setup

1. **JDK 17 or newer** required.
2. Compile: `javac -d out $(find src -name "*.java")`
3. Run: `java -cp out app.Main`
4. Set `LLM_API_KEY` environment variable for real LLM calls:
   - Linux/macOS: `export LLM_API_KEY=your-key`
   - Windows PowerShell: `$env:LLM_API_KEY="your-key"`
5. Optional: `LLM_PROVIDER` (anthropic\|openai\|gemini, default anthropic), `LLM_MODEL`

## TaskApi Operations

| Method | Success | Errors |
|---|---|---|
| `createTask(request, idempotencyKey)` | 201 | 400, 422, 500 |
| `getTask(id)` | 200 | 404, 500 |
| `listTasks(query)` | 200 | 500 |
| `updateTask(id, request)` | 200 | 400, 404, 500 |
| `deleteTask(id)` | 200 | 404, 500 |
| `createTaskFromText(text, idempotencyKey)` | 201 | 400, 422, 502, 503 |
| `createSubtask(parentId, request)` | 201 | 400, 404, 500 |
| `listSubtasks(parentId)` | 200 | 404, 500 |
| `breakDownTask(id, idempotencyKey)` | 201 | 400, 404, 502 |
| `listByPriority(level)` | 200 | 400, 500 |

### Error Shape

```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Validation failed",
    "details": [{ "field": "title", "issue": "must not be empty" }]
  }
}
```

| Status | Code | When |
|---|---|---|
| 400 | VALIDATION_ERROR | Input broke a rule |
| 404 | NOT_FOUND | Task or parent id not found |
| 422 | CONFLICT | Idempotency key reused with different request |
| 502 | BAD_GATEWAY | LLM call failed or output invalid |
| 503 | SERVICE_UNAVAILABLE | LLM_API_KEY not set |
| 500 | INTERNAL_ERROR | Unexpected failure |

## Design Patterns

- **Builder** — `Task.Builder`, `TaskQuery.Builder` (immutable objects)
- **Singleton** — `InMemoryTaskRepository`, `IdempotencyStore`
- **Factory** — `ParserFactory` (chooses LLM vs rule-based parser)
- **Strategy** — `TaskFilter`, `SortStrategy`, `BreakdownStrategy`, `TaskParser`
- **Observer** — `TaskEventListener` with `ConsoleLogListener` and `AuditTrailListener`

## AI Prompts

### Task Creation Prompt
```
Today's date is {today} (format YYYY-MM-DD).
Turn the user's text into ONE task.
Reply with ONLY a JSON object, no explanation, no code fences, with exactly these fields:
  "title": short string, required
  "description": string, required
  "dueDate": YYYY-MM-DD or null
  "recurrence": string such as "monthly", or null
User text: {text}
```
Giving today's date lets the model resolve relative dates ("next Friday"). Requiring only JSON with named fields and types makes parsing deterministic. Code fences are stripped by `SimpleJson`.

### Breakdown Prompt
```
Today's date is {today} (format YYYY-MM-DD).
Break the following task into subtasks.
Parent task: {title} - {description}
Reply with ONLY subtask lines, one per line, format: title|description
No explanation, no code fences, no empty lines.
```

## AI Test Critique

The AI-generated `TestRunner` covered the happy path and basic validation but missed:
- Impossible dates (`2026-02-30`) — added
- Same idempotency key with different request → 422 — added
- Model output failing validation → 502 — added
- Network failure → 502 — added
- Subtask of a subtask → 400 — added
- Pagination beyond last page → empty list — added
- Invalid priority in `listByPriority` → 400 — added

All tests run offline with `FakeLlmClient` / `FaultyLlmClient` — no API key or internet required.