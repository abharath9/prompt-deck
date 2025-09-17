# Prompt Deck Architecture

## Overview

Prompt Deck is an IntelliJ plugin that exposes curated developer task "cards." Each card maps to a parameterized prompt template stored in Langfuse. When a user activates a card and supplies variable values, the plugin calls a backend API that resolves and compiles the template, then injects the resulting prompt into GitHub Copilot chat for execution.

## Workflow
1. User opens Prompt Deck tool window (right-side tool window).
2. User selects a task card.
3. Plugin renders a dynamic form (fields tied to template variables).
4. User submits values.
5. Plugin sends request: `{ cardId, variables{...} }` to backend.
6. Backend fetches template from Langfuse (by cardId / template key).
7. Backend interpolates variables, applies validation, returns `{ compiledPrompt, templateVersion, metadata }`.
8. Plugin delivers compiledPrompt to GitHub Copilot (paste/inject + submit).
9. Copilot processes and returns AI output to the user inside its chat UI.

## Primary Components (Plugin Side)
- Tool Window UI: Card grid + variable input dialogs.
- Card Model: Defines `id`, display name, description, expected variable keys, optional help text.
- API Client: Lightweight HTTP wrapper (async) to backend template compiler.
- Copilot Integration Service: Focus Copilot chat, paste, and submit prompt.
- Notification Layer: User feedback (errors, retries, version info).
- Settings (Configuration): Endpoint(s), optional auth token(s) if required later.

## External Dependencies
- Backend Prompt Service: Mediates access to Langfuse and enforces template governance.
- Langfuse: Stores versioned prompt templates with variable placeholders (e.g. `{{table_name}}`).
- GitHub Copilot Plugin: Receives compiled prompt and produces AI responses.

## Data Contracts (Conceptual)
Request:
```
POST /compile
{
  "cardId": "data_validation",
  "variables": {
    "table": "analytics.orders_daily",
    "focus": "nulls, duplicates"
  }
}
```
Response:
```
{
  "compiledPrompt": "Please perform data validation on analytics.orders_daily ...",
  "templateVersion": "2025-09-10-3",
  "metadata": { "required": ["table"], "optional": ["focus"] }
}
```
Error (example):
```
{
  "error": "MISSING_VARIABLE",
  "details": { "variable": "table" }
}
```

## Template Compilation Responsibilities
Backend (not plugin):
- Fetch template by stable key / cardId.
- Validate required variables present & non-empty.
- Apply safe substitution; escape where needed.
- Attach version identifier for reproducibility.
- Enforce any policy (length limits, banned tokens).

Plugin avoids embedding template text (keeps templates centrally managed and updateable without plugin redeploy).

## Error Handling (Plugin Perspective)
- Network failure: Show retry action (backoff or manual retry).
- 4xx (validation): Highlight missing fields; re-open form populated.
- 5xx (server): Offer retry; log details (IDE log). 
- Empty/blank compiledPrompt: Treat as terminal error; do not send to Copilot.

## Logging (Recommended)
- INFO: Card selected, request dispatched, latency, templateVersion.
- WARN: Partial variable set, fallback defaults used.
- ERROR: API failures, malformed response.

## Performance Notes
- Most latency: network + Langfuse retrieval; consider local cache of last N templateVersions (metadata only) to pre-build forms.
- Non-blocking UI: Launch API call on background coroutine/thread; disable submit button until completion.

## Security / Privacy
- Only user-entered variables + cardId transmitted.
- No automatic harvesting of source code unless user pastes it into a variable.
- Recommend future auth (e.g., PAT or signed request) to prevent unauthorized template usage.
- Log redaction: Avoid storing full compiledPrompt if it may include proprietary context.

## Extensibility
Add a new card:
1. Author template in Langfuse (assign `cardId`).
2. Register card metadata (id + variable schema) in plugin (or future dynamic schema endpoint).
3. (Optional) Provide inline help/tooltips for variables.

Potential future features:
- Dynamic schema fetch: Backend returns variable descriptors to render forms.
- Multi-step prompts (chained templates).
- In-place preview of compiled prompt before submission.
- Caching + optimistic submit (resend last good prompt if transient failure occurred post-compilation).

## State Diagram (Textual)
IDLE -> CARD_SELECTED -> FORM_FILLED -> COMPILING -> (SUCCESS -> SENT_TO_COPILOT -> IDLE) | (FAILURE -> FORM_FILLED)

## Sequence (Textual)
User -> Plugin(UI): select card
Plugin(UI) -> Plugin(API Client): build request
Plugin(API Client) -> Backend: POST compile
Backend -> Langfuse: fetch template
Langfuse -> Backend: template + version
Backend: interpolate
Backend -> Plugin(API Client): compiledPrompt
Plugin(API Client) -> CopilotIntegration: submit
CopilotIntegration -> Copilot: paste & execute
Copilot -> User: AI response

## Assumptions
- Copilot chat API surface allows programmatic focus & paste (stable in target IDE version).
- Backend SLA acceptable (<1s typical).
- Langfuse ensures template immutability per version.

## Risks & Mitigations
- Template drift: Version tagging surfaced to user (mitigate confusion). 
- Backend outage: Graceful degradation (card disabled or cached warning). 
- Variable mismatch: Early validation before network call (optional future). 
- Copilot UI changes: Encapsulate selectors / actions in integration service for easier updates.

## Testing Strategy (Suggested)
- Unit: Variable form assembly, request serialization, response parsing.
- Integration: Mock backend returning compiledPrompt variants.
- UI: Snapshot or robot tests for card grid + form submit.
- Resilience: Simulate network timeouts & 5xx.

## Future Enhancements
- Telemetry dashboard (cards usage, failure rate, avg latency).
- Inline diff mode (when prompt asks for refactor, show result vs original).
- Multi-environment endpoint configuration (dev/stage/prod).
- Local prompt draft editing pre-submit.

## Glossary
Card: Visual entry point for a developer task.
Template: Parameterized prompt stored in Langfuse.
Compilation: Server-side variable substitution + validation.
Compiled Prompt: Final text delivered to Copilot.
Template Version: Immutable identifier enabling reproducibility.

---
Document version: 1.0.0
