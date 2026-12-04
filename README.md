# Career Agent MCP

[![Build and Test](https://github.com/udhayanidhi-Java/career-agent-mcp/actions/workflows/build.yml/badge.svg)](https://github.com/udhayanidhi-Java/career-agent-mcp/actions/workflows/build.yml)

An **MCP (Model Context Protocol) server** built with Java and Spring Boot. It lets AI assistants call career tools: compare resume skills with job skills, and run resume/job matches on my live app, **Fitly**.

## Demo

I asked Claude Desktop in plain English to match my resume with a job. Claude chose the right tool by itself, my deployed server called the live Fitly REST API, and Claude explained the result.

![Claude Desktop calling the career-agent-mcp tool](docs/demo.png)

## Why this project

AI assistants cannot use my apps by themselves. MCP is the standard "side door" that lets an AI discover and call my backend tools safely.

## Tools

| Tool | What it does |
|------|--------------|
| `match_skills` | Compares resume skills with job skills. Returns match %, matched and missing skills. |
| `list_fitly_resumes` | Lists the resumes saved in the Fitly app. |
| `match_with_fitly` | Matches a saved resume with a saved job using the Fitly REST API. |
| `match_resume_with_job_text` | Saves a job from text in Fitly, then matches it with a saved resume. Returns score, skills and a detailed report. |

## Architecture

```
Claude (AI client) --MCP over HTTPS + API key--> career-agent-mcp (Railway) --REST + JWT--> Fitly API (Railway)
```

1. The AI client connects to the MCP endpoint (`/mcp`) with a secret key.
2. It discovers the tools and calls one.
3. The server logs in to Fitly, sends the token, and returns the result.

## Tech stack

- Java 25, Spring Boot 4, Spring AI (MCP Server), Spring Web (`RestClient`)
- MCP over Streamable HTTP
- REST API integration with JWT login
- API key protection (servlet filter) for the public endpoint
- Docker, deployed on Railway
- Maven, GitHub Actions (CI: build and test on every push)

## Run locally

1. Set two environment variables (use a demo Fitly account, never real credentials):
   - `FITLY_EMAIL`
   - `FITLY_PASSWORD`
2. Run:

```
mvnw spring-boot:run
```

3. Test the tools with [MCP Inspector](https://github.com/modelcontextprotocol/inspector):

```
npx @modelcontextprotocol/inspector
```

Choose **Streamable HTTP** and use `http://localhost:8080/mcp`.

## Deployment

The server runs in Docker on Railway. Set these environment variables in Railway:

- `FITLY_EMAIL` and `FITLY_PASSWORD` (demo account)
- `MCP_API_KEY` (secret key; clients must send `Authorization: Bearer <key>`)

Without the key, the endpoint returns `401 Unauthorized`.

## Connect Claude Desktop

Add this to `claude_desktop_config.json`, then fully restart Claude Desktop.

Local server:

```json
{
  "mcpServers": {
    "career-agent-mcp": {
      "command": "npx",
      "args": ["-y", "mcp-remote", "http://localhost:8080/mcp"]
    }
  }
}
```

Deployed server (use your own link and key):

```json
{
  "mcpServers": {
    "career-agent-mcp": {
      "command": "npx",
      "args": ["-y", "mcp-remote", "https://YOUR-LINK/mcp", "--header", "Authorization:${AUTH_HEADER}"],
      "env": { "AUTH_HEADER": "Bearer YOUR-KEY" }
    }
  }
}
```

## Security

- No credentials are stored in the code or the repository.
- Fitly login and the API key come from environment variables only.
- The public endpoint rejects requests without the key.

## Status

- [x] MCP server with 4 tools
- [x] Live REST API integration
- [x] CI with GitHub Actions
- [x] Tested with a real AI client (Claude Desktop)
- [x] Deployed on Railway with API key protection

## Author

Udhayanidhi D, Java Full Stack Developer. GitHub: [udhayanidhi-Java](https://github.com/udhayanidhi-Java) 
