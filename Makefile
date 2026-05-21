.PHONY: up down logs local check-parser

up:
	./scripts/dev/run-docker.sh

down:
	docker compose down

logs:
	docker compose logs -f app

local:
	./scripts/dev/run-local.sh

check-parser:
	./scripts/dev/check-parser.sh
