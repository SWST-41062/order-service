# Order Service

Creates orders by retrieving Product Service data, calculating the total, storing the order, and publishing a RabbitMQ event.

## API

`POST /orders`

Swagger UI: `http://localhost:18082/swagger-ui.html`

## Test

```bash
./mvnw verify
```

JaCoCo report: `target/site/jacoco/index.html`

The complete system is started by `compose.yaml` in the sibling Product Service repository.

Pull requests and merges to `main` are validated by GitHub Actions with Maven tests, a build, and SonarCloud analysis.
