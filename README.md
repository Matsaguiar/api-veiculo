# API de Gerenciamento Veículos

API REST para gerenciamento de veículos com autenticação JWT, controle de acesso por perfil, conversão de preços para USD, cache de cotação em Redis e documentação OpenAPI.

## Requisitos

- Java 25
- Spring Boot 4.1.0
- Redis (porta 6379) para cache da cotação USD/BRL
- Docker
- Docker Compose

### Subir o Redis

Na raiz do projeto, execute:

```bash
docker-compose up -d

## Execução da Aplicação

Isso irá iniciar o **Redis**, necessário para o cache de cotações de moeda.

--- 

### Executar a aplicação

Com o Redis rodando, execute os comandos abaixo na raiz do projeto:

```

## Executando a aplicação

```bash
mvn clean install
mvn spring-boot:run
```

A API sobe em `http://localhost:8080`.

### Usuários iniciais (Liquibase)

| Login | Senha    | Perfil |
|-------|----------|--------|
| admin | admin123 | ADMIN  |
| user  | user123  | USER   |

### Autenticação

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"login":"admin","senha":"admin123"}'
```

Use o token retornado no header `Authorization: Bearer {token}`.

## Endpoints principais

| Método | Endpoint | Perfil | Descrição |
|--------|----------|--------|-----------|
| GET | `/veiculos` | USER, ADMIN | Lista com filtros, paginação e ordenação |
| GET | `/veiculos/{id}` | USER, ADMIN | Detalhe do veículo |
| GET | `/veiculos/relatorios/por-marca` | USER, ADMIN | Quantidade por marca |
| POST | `/veiculos` | ADMIN | Cadastro |
| PUT | `/veiculos/{id}` | ADMIN | Atualização completa |
| PATCH | `/veiculos/{id}` | ADMIN | Atualização parcial |
| DELETE | `/veiculos/{id}` | ADMIN | Soft delete (`ativo = false`) |
| GET | `/veiculos/relatorios/PDF` | USER, ADMIN | PDF com todos os veículos e Quantidade por marca |

### Filtros em `GET /veiculos`

- `marca`, `ano`, `cor`
- `minPreco`, `maxPreco` (valores em **USD**, conforme armazenado no banco)
- Paginação: `page`, `size`
- Ordenação: `sort=marca,asc` (padrão: `marca` ascendente)

### Preço em dólar

- O preço informado no body (`preco`) é em **BRL** e convertido para **USD** antes de persistir.
- A cotação é obtida via [AwesomeAPI](https://economia.awesomeapi.com.br/json/last/USD-BRL) com fallback para [Frankfurter](https://api.frankfurter.app/latest?from=USD&to=BRL).
- A cotação fica em cache no Redis por 60 minutos (configurável em `cambio.cache-ttl-minutes`).

## Documentação OpenAPI

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## H2 Console (desenvolvimento)

- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:veiculo-db`
- Usuário/senha: `admin` / `admin`

## Testes

```bash
mvn test
```

Cobertura inclui:

- **Service**: duplicidade de placa, filtros combinados, PUT/PATCH inválido
- **Controller**: payload de erro padronizado (400/409)
- **Repository**: filtros e constraint de placa única
- **Integração**: fluxo token → criar veículo → listar/filtrar → relatório; cenários 401/403

## Spring Boot 4 — dependências modulares

Este projeto usa Spring Boot 4.1, que exige módulos explícitos para algumas auto-configurações:

- `spring-boot-h2console` — console H2
- `spring-boot-liquibase` — migrations Liquibase

## Estrutura

```
src/main/java/br/com/veiculo/
├── config/          # Redis, OpenAPI, propriedades de câmbio
├── controller/      # Auth e Veículos
├── service/         # Auth, Veículos, Câmbio
├── repository/      # JPA + Specifications
├── security/        # JWT e regras de acesso
├── dto/             # Request/Response
└── exception/       # Tratamento global de erros
```

## Relatório PDF
```
Endpoint responsável pela geração do relatório consolidado de veículos.

`GET /veiculos/relatorios/PDF`

### Exemplo do relatório gerado
```
![Relatório PDF](img/relatorio.png)
