# AI usage

## Agent setup

Two Claude agents in a Claude project, with me reviewing and steering:

- **Coordinator agent:** received the brief, split the work and relayed my questions and decisions
  (language choice, which GitHub account to use, a safety audit of the starter repository before running it).
- **Implementation agent (Claude Code):** one agent in a sandboxed Linux container with JDK 21, Maven and
  Docker. It read the brief and the starter code, ran the original calculator to capture expected values,
  wrote the characterisation tests first, then the refactoring, the Spring Boot application, the
  Testcontainers tests and these documents, committing in small steps. It used no sub-agents.

I made the decisions (language, endpoint shape, assumptions to accept) and reviewed the commits before
publishing.

## Models

- Claude Opus 5.5 (`claude-opus-5-5`) for both agents.

## Cost

- Claude Pro subscription: $20/month (list price). No separate API spend.
- Tokens: not metered on a subscription, so not known; the work took about one afternoon.
