# Unit Converter Microservice

A stateless Spring Boot API for converting common length, mass, and temperature units. It stores no data and requires no database.

## Run locally

Requires Docker:

```powershell
docker compose up --build
```

The API listens on `http://localhost:8080`.

## API

Convert a value:

```powershell
curl -X POST http://localhost:8080/api/convert `
  -H "Content-Type: application/json" `
  -d '{\"category\":\"length\",\"value\":1,\"from\":\"km\",\"to\":\"m\"}'
```

Example response:

```json
{
  "category": "length",
  "value": 1,
  "from": "km",
  "result": 1000,
  "to": "m"
}
```

List supported units:

```powershell
curl http://localhost:8080/api/units
```

Health check:

```powershell
curl http://localhost:8080/api/health
```

Categories and units:

- `length`: `m`, `km`, `cm`, `mm`, `mi`, `yd`, `ft`, `in`
- `mass`: `kg`, `g`, `mg`, `lb`, `oz`
- `temperature`: `c`, `f`, `k`

Unit and category names are case-insensitive.

## GitHub Actions

The workflow [.github/workflows/build-and-publish.yml](.github/workflows/build-and-publish.yml) runs tests on pushes and pull requests and publishes the container image to GHCR on pushes to `main`. Manually starting it from **Actions → Build, test, and publish → Run workflow** asks for a target environment (`DEV`, `Sandbox`, `SIT`, `Staging`, or `Prod`). The current workflow builds and publishes the image; Azure deployment still needs to be connected.
