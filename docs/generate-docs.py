#!/usr/bin/env python3
"""
Generate DOCUMENTATION.md from the running application's OpenAPI spec and Flyway migrations.

Usage:
    # Start the app first, then run:
    python3 docs/generate-docs.py [--base-url http://localhost:8080]

Output: DOCUMENTATION.md in the project root.
"""

import argparse
import json
import re
import sys
from pathlib import Path

try:
    import urllib.request as urllib_req
except ImportError:
    print("Python 3 required", file=sys.stderr)
    sys.exit(1)


def fetch_json(url: str) -> dict:
    try:
        with urllib_req.urlopen(url, timeout=10) as resp:
            return json.loads(resp.read().decode())
    except Exception as exc:
        print(f"ERROR: Could not fetch {url} — {exc}", file=sys.stderr)
        sys.exit(1)


def parse_flyway_migrations(migration_dir: Path) -> str:
    """Extract CREATE TABLE statements and render them as Markdown tables."""
    lines = ["## Data Model\n"]
    sql_files = sorted(migration_dir.glob("V*.sql"))

    for sql_file in sql_files:
        content = sql_file.read_text()
        tables = re.findall(r"CREATE TABLE (\w+)\s*\((.*?)\);", content, re.DOTALL | re.IGNORECASE)
        for table_name, columns_block in tables:
            lines.append(f"### `{table_name}`\n")
            lines.append("| Column | Type | Constraints |")
            lines.append("|--------|------|-------------|")
            for col_line in columns_block.strip().splitlines():
                col_line = col_line.strip().rstrip(",")
                if not col_line or col_line.upper().startswith(("PRIMARY", "FOREIGN", "UNIQUE", "INDEX", "CREATE")):
                    continue
                parts = col_line.split(None, 2)
                if len(parts) >= 2:
                    col_name = parts[0]
                    col_type = parts[1]
                    constraints = parts[2] if len(parts) > 2 else ""
                    lines.append(f"| `{col_name}` | `{col_type}` | {constraints} |")
            lines.append("")

    return "\n".join(lines)


def render_endpoints(openapi: dict) -> str:
    """Render all OpenAPI paths as Markdown with curl examples."""
    lines = ["## API Endpoints\n"]
    base_url = "http://localhost:8080"

    for path, methods in openapi.get("paths", {}).items():
        for method, operation in methods.items():
            if method in ("parameters", "summary"):
                continue
            summary = operation.get("summary", "")
            lines.append(f"### `{method.upper()} {path}`")
            if summary:
                lines.append(f"> {summary}\n")

            # Tags / security
            tags = operation.get("tags", [])
            if tags:
                lines.append(f"**Tags:** {', '.join(tags)}")
            security = operation.get("security", [])
            if security:
                lines.append("**Auth:** Bearer JWT required")
            lines.append("")

            # Request body example
            req_body = operation.get("requestBody", {})
            if req_body:
                content = req_body.get("content", {}).get("application/json", {})
                schema = content.get("schema", {})
                example = _schema_example(schema, openapi)
                if example:
                    lines.append("**Request body example:**")
                    lines.append(f"```json\n{json.dumps(example, indent=2)}\n```")

            # curl snippet
            curl = _curl_example(method, base_url, path, req_body, openapi)
            lines.append("**curl:**")
            lines.append(f"```bash\n{curl}\n```\n")

    return "\n".join(lines)


def _schema_example(schema: dict, openapi: dict) -> dict | None:
    if "$ref" in schema:
        ref = schema["$ref"].split("/")[-1]
        schema = openapi.get("components", {}).get("schemas", {}).get(ref, {})
    props = schema.get("properties", {})
    if not props:
        return None
    return {k: v.get("example", f"<{k}>") for k, v in props.items()}


def _curl_example(method: str, base_url: str, path: str, req_body: dict, openapi: dict) -> str:
    url = base_url + path
    headers = '-H "Authorization: Bearer <access_token>"'
    if req_body:
        content = req_body.get("content", {}).get("application/json", {})
        schema = content.get("schema", {})
        example = _schema_example(schema, openapi) or {}
        body = json.dumps(example)
        return f'curl -X {method.upper()} "{url}" \\\n  {headers} \\\n  -H "Content-Type: application/json" \\\n  -d \'{body}\''
    return f'curl -X {method.upper()} "{url}" \\\n  {headers}'


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--base-url", default="http://localhost:8080")
    args = parser.parse_args()

    project_root = Path(__file__).parent.parent
    migration_dir = project_root / "src/main/resources/db/migration"

    print("Fetching OpenAPI spec...")
    openapi = fetch_json(f"{args.base_url}/v3/api-docs")

    data_model_md = parse_flyway_migrations(migration_dir)
    endpoints_md = render_endpoints(openapi)

    info = openapi.get("info", {})
    doc = f"""# {info.get('title', 'API Documentation')}

> Version: {info.get('version', 'N/A')}
> Generated automatically from OpenAPI spec and Flyway migrations.

{data_model_md}

{endpoints_md}
"""

    output = project_root / "DOCUMENTATION.md"
    output.write_text(doc)
    print(f"Generated: {output}")


if __name__ == "__main__":
    main()
