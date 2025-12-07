# Spring Boot + RabbitMQ (Text & JSON)

This service publishes text and JSON messages to RabbitMQ and logs anything consumed from the queues. It uses separate templates for plain text and JSON payloads, enables publisher confirms/returns, and validates both configuration and inbound requests.

## Features
- Topic exchange with durable queues for text and JSON payloads.
- Split RabbitTemplates: plain text uses the default converter; JSON uses `Jackson2JsonMessageConverter`.
- Publisher confirms/returns are enabled and logged.
- Bean-validated configuration and request payloads with simple error responses.
- Consumers log any received message for quick verification.

## Configuration
Update `src/main/resources/application.properties` as needed:

```properties
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest
spring.rabbitmq.publisher-confirm-type=correlated
spring.rabbitmq.publisher-returns=true

rabbitmq.queue-name=queue_demo
rabbitmq.exchange-name=exchange_demo
rabbitmq.routing-key=routing_key_demo
rabbitmq.json-queue-name=jsonQueue_demo
rabbitmq.routing-json-key=routingJson_key_demo
```

All `rabbitmq.*` settings are required at startup.

## API
- `GET /api/messages/publish?message=hello` — publish a plain text message.
- `POST /api/messages/publish/json` — publish a JSON message.

Example body:
```json
{
  "id": 1,
  "firstName": "Jane",
  "lastName": "Doe"
}
```

Validation errors are returned as `400 Bad Request` with a small JSON object describing the fields.

## Running
- Start RabbitMQ (example: `docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3-management`).
- Run the app: `./mvnw spring-boot:run`.

## Tests
Unit and MVC slice tests cover producer delegation and API validation without requiring a broker:
```
./mvnw test
```
