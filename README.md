# Quarkus Service with Red Hat Data Grid

This project is a Quarkus service that integrates with Red Hat Data Grid (Infinispan) for cache operations.

## Requirements

- Java 17+
- Maven 3.8+
- Podman (or Docker)
- Podman Compose (or Docker Compose)

## Project Structure

```
quarkus-datagrid/
├── src/
│   └── main/
│       ├── java/com/example/
│       │   └── CacheResource.java
│       └── resources/
│           └── application.properties
├── pom.xml
├── Dockerfile
├── podman-compose.yml
└── README.md
```

## Features

- REST service for cache operations:
  - `GET /cache/{key}` - Get a value by key
  - `POST /cache/{key}` - Store a value
  - `DELETE /cache/{key}` - Delete a value
  - `GET /cache/keys` - List all keys
  - `GET /cache/stats` - Get cache statistics

## Configuration

Credentials and connection configuration are in `src/main/resources/application.properties`:

- Username: `admin`
- Password: `admin`
- Host: `localhost:11222`

## Local Development

### Run with Podman Compose

The Dockerfile automatically compiles the project inside the container, so no prior compilation is needed.

```bash
podman-compose up -d
```

This will start:
- Red Hat Data Grid on port 11222
- The Quarkus application on port 8081 (will be compiled automatically)

**Note:** The first time you run `podman-compose up`, compilation may take several minutes while Maven dependencies are downloaded.

### Test the Service

```bash
# Store a value
curl -X POST http://localhost:8081/cache/test-key \
  -H "Content-Type: application/json" \
  -d '{"value": "test-value"}'

# Get a value
curl http://localhost:8081/cache/test-key

# List all keys
curl http://localhost:8081/cache/keys

# Get statistics
curl http://localhost:8081/cache/stats

# Delete a value
curl -X DELETE http://localhost:8081/cache/test-key
```

## Development with Quarkus Dev Mode

For local development without containers:

1. Start Data Grid manually:
```bash
podman run -d --name datagrid \
  -p 11222:11222 \
  -e USER=admin \
  -e PASS=admin \
  quay.io/infinispan/server:15.0
```

2. Run Quarkus in dev mode:
```bash
mvn quarkus:dev
```

## Stop Services

```bash
podman-compose down
```

To also remove volumes:
```bash
podman-compose down -v
```

## Notes

- The default cache is named "default"
- Default credentials are admin/admin (change in production)
- The Quarkus service exposes port 8081 when running with podman-compose
