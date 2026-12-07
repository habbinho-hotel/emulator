COMPOSE = docker compose -f compose.dev.yaml

.PHONY: up logs down test

up:
	$(COMPOSE) up -d --build --wait --wait-timeout 360

logs:
	$(COMPOSE) logs -f emulator

down:
	$(COMPOSE) down

test:
	./Emulator/mvnw -f Emulator/pom.xml test
