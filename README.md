# Mini Autorizador VR

API REST para autorização de transações com cartões VR Benefícios.

## Tecnologias

- Java 21
- Spring Boot 4.2.0
- Spring Data JPA
- MySQL 5.7
- H2 (testes)
- Gradle
- Docker
- SpringDoc OpenAPI (Swagger)

## Arquitetura

O projeto segue **Clean Architecture** com **Domain-Driven Design (DDD)**:

```
src/main/java/com/vr/miniautorizador/
├── domain/                    # Entidades e regras de negócio
│   ├── card/
│   └── transaction/
├── application/               # Casos de uso e portas
│   ├── usecase/
│   └── port/
├── infrastructure/            # Implementações externas
│   ├── persistence/
│   └── config/
└── presentation/              # Controllers e DTOs
    ├── controller/
    └── dto/
```

## Funcionalidades

### Cartões
- **Criar cartão**: Saldo inicial de R$ 500,00
- **Consultar saldo**: Retorna saldo atual

### Transações
- **Autorizar transação**: Validações de cartão, senha e saldo
- **Idempotência**: Garantida via `idempotencyKey`

## API

### Criar Cartão
```http
POST /cartoes
Content-Type: application/json

{
    "numeroCartao": "6549873025634501",
    "senha": "1234"
}
```

**Respostas:**
- `201 Created`: Cartão criado
- `422 Unprocessable Entity`: Cartão já existe

### Consultar Saldo
```http
GET /cartoes/{numeroCartao}
```

**Respostas:**
- `200 OK`: Retorna saldo (ex: `500.00`)
- `404 Not Found`: Cartão não encontrado

### Autorizar Transação
```http
POST /transacoes
Content-Type: application/json

{
    "idempotencyKey": "550e8400-e29b-41d4-a716-446655440000",
    "numeroCartao": "6549873025634501",
    "senhaCartao": "1234",
    "valor": 10.00
}
```

**Respostas:**
- `201 Created`: `OK`
- `422 Unprocessable Entity`: `SALDO_INSUFICIENTE`, `SENHA_INVALIDA` ou `CARTAO_INEXISTENTE`

## Concorrência

A API implementa estratégias para garantir consistência:

- **Lock Pessimista**: Serializa transações do mesmo cartão
- **Lock Otimista**: Campo `@Version` para detecção de conflitos
- **Idempotência**: Previne processamento duplicado

## Documentação da API (Swagger)

Acesse a documentação interativa:

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs
- **OpenAPI YAML**: http://localhost:8080/v3/api-docs.yaml

## Executando

### Pré-requisitos
- Java 21
- MySQL 5.7 rodando em `localhost:3306`
- Database `miniautorizador` criada

### Configuração do Banco
```sql
CREATE DATABASE miniautorizador;
```

### Local (Gradle)
```bash
./gradlew bootRun
```

### Docker
```bash
docker-compose up --build
```

A aplicação estará disponível em `http://localhost:8080`.

## Testes

```bash
./gradlew test
```

### Cobertura de Testes

| Categoria | Testes |
|-----------|--------|
| Domain | 5 |
| Card Integration | 4 |
| Transaction Integration | 7 |
| Concurrency Integration | 5 |
| Context | 1 |
| **Total** | **22** |

Os testes de concorrência validam:
- Transações simultâneas com saldo limitado
- Idempotência com múltiplas threads
- Alta carga (20+ threads simultâneas)
- Prevenção de débito duplicado

## Configuração

### application.yaml
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/miniautorizador
    username: root
    password:
  jpa:
    hibernate:
      ddl-auto: update
```

### Variáveis de Ambiente (Docker)
- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
