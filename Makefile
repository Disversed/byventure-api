help:
	@echo "Доступные команды:"
	@echo "  make db-up   - запустить MySQL в фоне"
	@echo "  make db-down - остановить MySQL (данные в volume сохраняются)"
	@echo "  make db-logs - смотреть логи MySQL"
	@echo "  make run     - загрузить .env и запустить Spring Boot"

db-up:
	docker compose up -d

db-down:
	docker compose down

db-logs:
	docker compose logs -f mysql

run:
	@set -a && \
	eval "$$(grep -E '^[A-Za-z_][A-Za-z0-9_]*=' .env | sed 's/\r$$//')" && \
	set +a && \
	./mvnw spring-boot:run