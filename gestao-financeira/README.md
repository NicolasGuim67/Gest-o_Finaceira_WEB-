# 💰 Controle Financeiro

Aplicação de finanças pessoais: **frontend** (HTML/CSS/JS) + **API REST** (Java 17 + Spring Boot 3).

## Funcionalidades
- Cadastrar, listar, editar e excluir transações (`/api/transacoes`)
- Categorias (Mercado, Lazer, Salário, Investimentos...) ligadas a cada transação
- Validação com mensagens claras (400) e recurso inexistente (404)
- Resumo mensal: saldo, entradas, saídas e investido (`/api/resumo?mes=2026-10`)
- Gráficos: gastos por categoria e entradas × gastos × investimentos
- CORS liberado para o frontend

## Como executar
### Backend
```bash
cd backend
mvn spring-boot:run        # ou: ./mvnw spring-boot:run, ou rode a classe GestaoFinanceiraApplication na IDE
```
Sobe em http://localhost:8080 — console do banco em http://localhost:8080/h2-console
(JDBC URL: `jdbc:h2:file:./data/financeiro`, user `sa`, senha vazia).

### Frontend
Copie sua pasta `imagens/` para dentro de `frontend/` e sirva a pasta (ex.: extensão *Live Server* do VS Code,
ou `cd frontend && python3 -m http.server 5500`) e abra http://localhost:5500.

## Endpoints
| Método | Rota | Descrição |
|---|---|---|
| GET | `/api/transacoes?mes=2026-10` | Lista (o `mes` é opcional) |
| GET | `/api/transacoes/{id}` | Busca uma |
| POST | `/api/transacoes` | Cria (201) |
| PUT | `/api/transacoes/{id}` | Edita |
| DELETE | `/api/transacoes/{id}` | Exclui (204) |
| GET / POST / DELETE | `/api/categorias` | Gerencia categorias |
| GET | `/api/resumo?mes=2026-10` | Saldo, entradas, saídas, investido, saídas por categoria |

### Exemplo (Insomnia) – POST /api/transacoes
```json
{
  "nome": "Supermercado",
  "valor": 250.90,
  "tipo": "SAIDA",
  "data": "2026-10-05",
  "categoriaId": 2
}
```
`tipo`: `ENTRADA` ou `SAIDA` · `data`: `yyyy-MM-dd`.

### Erros
```json
{ "status": 400, "erro": "Bad Request",
  "mensagem": "Dados inválidos. Corrija os campos indicados.",
  "campos": { "valor": "O valor deve ser maior que zero" } }
```
```json
{ "status": 404, "erro": "Not Found", "mensagem": "Transação com id 999 não encontrada." }
```

## Regras de negócio
- Saldo = total de entradas − total de saídas do mês.
- Saídas na categoria **Investimentos** contam como saída no saldo e aparecem separadas no gráfico.
- Valores em `BigDecimal` (2 casas decimais).
