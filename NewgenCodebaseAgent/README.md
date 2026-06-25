# Newgen Knowledge Base — Java / Spring Boot MCP

A local, Maven-based Spring Boot MCP server that searches past Newgen issue records from Excel (`.xlsx` / `.xlsm`) files. It never sends workbook data to an external API. GitHub Copilot receives only the top retrieved, redacted matches.

## Stack

- Java 21
- Maven
- Spring Boot 3.5.8
- Spring AI 1.1.8 MCP STDIO server
- Apache POI for Excel
- Local TF-IDF + cosine similarity index

## Layout

```text
knowledge/                    Put Excel workbooks here
data/index/                   Generated local index
src/main/java/                Java source
.vscode/mcp.json              VS Code GitHub Copilot MCP config
.github/copilot-instructions.md
```

## Prerequisites

Install JDK 21 and Maven 3.9+.

```powershell
java -version
mvn -version
```

## Build and index

Put your `.xlsx` or `.xlsm` exports in `knowledge/`, then:

```powershell
mvn clean package
java -jar target/newgen-knowledge-base-0.0.1-SNAPSHOT.jar build
```

This creates:

```text
data/index/records.jsonl
data/index/search_index.json
data/index/manifest.json
```

## Test locally

```powershell
java -jar target/newgen-knowledge-base-0.0.1-SNAPSHOT.jar search "LDAP login issue after sync" --top-k 5
```

For JSON:

```powershell
java -jar target/newgen-knowledge-base-0.0.1-SNAPSHOT.jar search "LDAP login issue after sync" --top-k 5 --json
```

## Connect GitHub Copilot in VS Code

1. Open this project folder in VS Code.
2. Build the jar and build the local index first.
3. Open `.vscode/mcp.json` and start `newgen-kb`, or run **MCP: List Servers** from the Command Palette.
4. In Copilot Chat Agent mode, enable `search_newgen_kb`.
5. Ask a Newgen issue question.

The MCP tool is:

```text
search_newgen_kb(issue_description, top_k=5)
```

## Data handling and behavior

- Reads every worksheet in each `.xlsx` and `.xlsm` workbook.
- Detects common issue, resolution, status, ticket, and CQRN headers.
- Skips rows without a meaningful issue description.
- Stores masked text and redacts obvious secrets before returning results.
- Each result contains source workbook, worksheet, and Excel row number.
- If no result has a score of at least `0.10`, it returns: `No reliable historical match was found.`

## Supported headers

| Field | Example headers |
|---|---|
| Issue | Description, Issue, Issue Description, Problem |
| Resolution | Newgen Comments, Product Comments, Remarks, Solution, Resolution, Fix |
| Status | Status, Dev UAT Status |
| Ticket | Ticket, Ticket No, Ticket Number |
| CQRN | CQRN, CQR, CQR No, CQR Number |


## Fix included: ObjectMapper bean

The MCP server starter intentionally creates a qualified mapper for MCP protocol messages.
This application also needs an unqualified `ObjectMapper` for the local JSONL index and CLI JSON output.
`KbConfiguration` now registers that application mapper, resolving startup errors such as:

```text
No qualifying bean of type 'com.fasterxml.jackson.databind.ObjectMapper' available
```
