# Sistema de Gestão Financeira

Aplicação web full-stack para controle financeiro pessoal, permitindo o registro de entradas e saídas, categorização de lançamentos, consulta de histórico mensal e análise visual por meio de dashboards interativos.

---

## Sumário

1. [Visão Geral e Arquitetura](#1-visão-geral-e-arquitetura)
2. [Decisões Técnicas e Arquiteturais](#2-decisões-técnicas-e-arquiteturais)
3. [Estrutura do Projeto](#3-estrutura-do-projeto)
4. [Como Executar o Projeto](#4-como-executar-o-projeto)
5. [Guia de Uso da Interface](#5-guia-de-uso-da-interface)
6. [Referência da API REST](#6-referência-da-api-rest)
7. [Modelo de Dados e Regras de Negócio](#7-modelo-de-dados-e-regras-de-negócio)
8. [Limitações Atuais e Roadmap de Evolução](#8-limitações-atuais-e-roadmap-de-evolução)

---

## 1. Visão Geral e Arquitetura

O sistema foi estruturado em **três camadas independentes**, separando responsabilidades entre apresentação, regras de negócio e persistência:

| Camada | Tecnologias | Responsabilidade |
| :--- | :--- | :--- |
| **Frontend** | HTML5, CSS3, JavaScript (Vanilla), Chart.js 4.4.1 | Interface do usuário, formulários, listagem de transações e renderização de gráficos |
| **Backend** | Java 17, Spring Boot 3.3.5, Spring Web, Spring Data JPA | Regras de negócio, validação de entrada, tratamento de exceções e exposição da API REST |
| **Armazenamento** | H2 Database (modo arquivo) via Hibernate | Persistência relacional de transações e categorias |

### Fluxo de Execução de uma Operação

1. O usuário preenche o formulário na interface web (`index.html`).
2. O JavaScript (`script.js`) intercepta o evento e envia uma requisição HTTP assíncrona (`fetch` com `async/await`) contendo um payload JSON para a API REST.
3. O **Controller** recebe a requisição, aplica as validações declarativas (`Bean Validation`) e aciona a camada de **Service**.
4. O **Service** executa as regras de negócio (cálculos financeiros, verificação de integridade) e delega a persistência ao **Repository**.
5. O **Repository** grava ou consulta os dados no banco **H2** e retorna ao backend, que devolve uma resposta JSON padronizada ao frontend para atualização dinâmica dos cards, da lista e dos gráficos.

---

## 2. Decisões Técnicas e Arquiteturais

Cada escolha tecnológica foi definida para resolver problemas específicos de precisão, desempenho e segurança:

- **Java 17 & Spring Boot 3.3.5:** Ecossistema robusto e tipado, oferecendo injeção de dependências, autoconfiguração via Maven (`pom.xml`) e produtividade na criação de APIs RESTful.
- **`BigDecimal` para Valores Monetários:** Tipos de ponto flutuante (`float` ou `double`) geram imprecisões binárias em cálculos financeiros. O uso de `BigDecimal` com escala fixa de 2 casas decimais (`DECIMAL(15,2)`) garante exatidão matemática absoluta.
- **Separação entre Entidades e DTOs (Data Transfer Objects):** Evita o acoplamento direto entre o contrato público da API e o modelo do banco de dados, prevenindo vazamento de atributos internos e falhas de serialização cíclica.
- **Consultas JPQL com Agregação no Banco e `JOIN FETCH`:** Os somatórios mensais e por categoria são processados diretamente no motor SQL, reduzindo tráfego de rede e consumo de memória na JVM. O uso de `JOIN FETCH` na listagem de transações elimina o problema de **N+1 consultas**.
- **H2 em Modo Arquivo (`jdbc:h2:file:./data/financeiro`):** Diferente do modo em memória, o modo arquivo mantém os dados salvos em disco mesmo após reiniciar a aplicação, dispensando a instalação externa de um SGBD durante o desenvolvimento.
- **Evolução do `localStorage` para Banco Relacional:** Na primeira versão do projeto, os dados ficavam restritos ao `localStorage` do navegador (voláteis e isolados por dispositivo). A migração para uma API com banco relacional garantiu integridade referencial, consistência e acesso centralizado.
- **Vanilla JS + Chart.js 4.4.1 (sem frameworks pesados):** Reduz a complexidade de build no frontend, mantendo o carregamento leve e direto, enquanto o Chart.js oferece visualização gráfica responsiva (gráfico de rosca e gráfico de barras).
- **Sanitização de HTML e Gerenciamento de Instâncias Gráficas:** Todos os textos retornados pela API passam por uma função de escape antes de serem inseridos no DOM, mitigando vulnerabilidades de **XSS (Cross-Site Scripting)**. Além disso, os gráficos são destruídos (`destroy()`) antes de serem recarregados a cada filtro mensal, evitando vazamento de memória e sobreposição de canvas.

---

## 3. Estrutura do Projeto

### Backend (`com.financeiro`)

```text
src/main/java/com/financeiro/
├── config/
│   ├── CorsConfig.java              # Liberação de CORS (/api/**) para desenvolvimento local
│   └── DataLoader.java              # Carga inicial das categorias padrão na primeira execução
├── controller/
│   ├── CategoriaController.java     # Rotas HTTP para gerenciamento de categorias
│   ├── ResumoController.java        # Rota HTTP para consolidação financeira mensal
│   └── TransacaoController.java     # Rotas HTTP para CRUD de transações
├── dto/                             # Objetos de requisição (Request) e resposta (Response)
├── exception/
│   ├── ErroResponse.java            # Estrutura padronizada de erro JSON
│   └── GlobalExceptionHandler.java  # Interceptador central (@RestControllerAdvice)
├── model/
│   ├── Categoria.java               # Entidade JPA da tabela categorias
│   ├── TipoTransacao.java           # Enum (ENTRADA, SAIDA)
│   └── Transacao.java               # Entidade JPA da tabela transacoes
├── repository/
│   ├── CategoriaRepository.java     # Acesso a dados de categorias
│   ├── TotalPorCategoria.java       # Projeção para agregação de gastos por categoria
│   └── TransacaoRepository.java     # Consultas JPQL otimizadas e acesso a transações
└── service/
    ├── CategoriaService.java        # Regras de negócio de categorias
    ├── PeriodoUtil.java             # Utilitário para manipulação de intervalos mensais (yyyy-MM)
    ├── ResumoService.java           # Cálculo de saldo, entradas, saídas e investimentos
    └── TransacaoService.java        # Regras de negócio e transações de lançamentos
```

### Frontend

```text
frontend/
├── imagens/      # Ícones locais utilizados na interface
├── index.html    # Estrutura semântica: cards de resumo, filtro de mês, gráficos, lista e formulário
├── style.css     # Estilização em tema escuro (dark mode) e layout Flexbox
├── media.css     # Media queries para responsividade mobile (telas de até 675px)
└── script.js     # Gerenciamento de estado, centralizador api(), eventos e Chart.js
```

---

## 4. Como Executar o Projeto

### Pré-requisitos

- **Java JDK 17** ou superior instalado
- **Apache Maven** (ou uso do wrapper `./mvnw` incluído no projeto)
- Navegador web moderno (Chrome, Edge, Firefox)

### Passo 1: Subir o Backend

1. Clone o repositório e acesse a pasta do backend:
   ```bash
   git clone https://github.com/seu-usuario/seu-repositorio.git
   cd seu-repositorio/backend
   ```

2. Execute a aplicação via Maven:
   ```bash
   mvn spring-boot:run
   ```

3. Aguarde a inicialização na porta **`8080`**. Na primeira execução, o `DataLoader` criará automaticamente as categorias padrão (`Salário`, `Mercado`, `Lazer`, `Moradia`, `Transporte`, `Saúde` e `Investimentos`) caso a tabela esteja vazia.

> **Nota de Ambiente:** Utilize sempre o protocolo **`http://`** (`http://localhost:8080`). Requisições locais usando `https://` resultarão em `SSL connect error`, pois o servidor embutido não possui certificado TLS configurado em ambiente de desenvolvimento.

### Passo 2: Acessar o Console do Banco de Dados (Opcional)

Com o backend em execução, você pode inspecionar as tabelas diretamente pelo navegador:

- **URL:** `http://localhost:8080/h2-console`
- **JDBC URL:** `jdbc:h2:file:./data/financeiro`
- **User Name:** `sa`
- **Password:** *(deixe em branco)*

### Passo 3: Executar o Frontend

1. Abra o arquivo `frontend/index.html` diretamente no navegador ou utilize uma extensão de servidor local (como o **Live Server** no VS Code na porta `5500`).
2. Certifique-se de que a constante de URL base no `script.js` aponta para `http://localhost:8080/api`.

---

## 5. Guia de Uso da Interface

- **Filtro Mensal:** Utilize o seletor de mês (`type="month"`) no topo da tela para alternar o período analisado. Ao mudar o mês, os cards, os gráficos e a lista de transações são recarregados automaticamente.
- **Cards de Resumo:**
  - **Saldo do mês:** Diferença entre o total de entradas e o total de saídas.
  - **Entradas:** Soma de todas as receitas registradas no período.
  - **Saídas:** Soma de todas as despesas (incluindo aportes em investimentos).
  - **Investido:** Destaque separado para saídas vinculadas à categoria `Investimentos`.
- **Cadastrar Transação:** Preencha nome, valor (aceita vírgula decimal), data, tipo (`ENTRADA` ou `SAIDA`) e categoria. Caso ocorra erro de validação, a mensagem retornada pelo backend será exibida em texto legível logo abaixo do formulário.
- **Editar Transação:** Clique no ícone de **lápis** ao lado de um lançamento para carregar seus dados no formulário; ao salvar, o sistema enviará uma requisição `PUT` atualizando o registro.
- **Excluir Transação:** Clique no ícone de **exclusão** e confirme a caixa de diálogo para remover o item (`DELETE`).
- **Gráficos Interativos:** Acompanhe a distribuição percentual de despesas no gráfico de rosca (*Gastos por categoria*) e o comparativo direto no gráfico de barras (*Entradas × Gastos × Investimentos*).

---

## 6. Referência da API REST

**Base URL:** `http://localhost:8080/api`

### Endpoints Disponíveis

| Método | Rota | Descrição | Status Sucesso |
| :--- | :--- | :--- | :---: |
| `GET` | `/transacoes?mes=yyyy-MM` | Lista transações (parâmetro `mes` é opcional) | `200 OK` |
| `GET` | `/transacoes/{id}` | Busca uma transação específica pelo ID | `200 OK` |
| `POST` | `/transacoes` | Cria uma nova transação | `201 Created` |
| `PUT` | `/transacoes/{id}` | Atualiza uma transação existente | `200 OK` |
| `DELETE` | `/transacoes/{id}` | Remove uma transação | `204 No Content` |
| `GET` | `/categorias` | Lista todas as categorias cadastradas | `200 OK` |
| `POST` | `/categorias` | Cadastra uma nova categoria | `201 Created` |
| `DELETE` | `/categorias/{id}` | Exclui uma categoria (apenas se não estiver em uso) | `204 No Content` |
| `GET` | `/resumo?mes=yyyy-MM` | Retorna saldo, entradas, saídas, investido e totais por categoria | `200 OK` |

### Exemplo de Requisição (`POST /api/transacoes`)

```json
{
  "nome": "Conta de luz",
  "valor": 250.00,
  "tipo": "SAIDA",
  "data": "2026-11-02",
  "categoriaId": 4
}
```

> **Atenção:** Requisições `GET` e `DELETE` não devem conter corpo (`body`), e o campo `id` nunca deve ser enviado no `POST`.

### Tratamento Padronizado de Erros (`@RestControllerAdvice`)

Todas as falhas retornam um JSON uniforme contendo `status`, `erro`, `mensagem`, `campos` (quando houver erro de validação) e `timestamp`:

| Código HTTP | Situação |
| :--- | :--- |
| **`400 Bad Request`** | Campo inválido (valor ≤ 0, nome vazio), JSON malformado, tipo inválido ou parâmetro `mes` ausente/fora do formato `yyyy-MM`. |
| **`404 Not Found`** | Transação ou categoria inexistente no banco de dados. |
| **`409 Conflict`** | Violação de integridade (tentativa de cadastrar categoria duplicada ou excluir categoria vinculada a transações). |

---

## 7. Modelo de Dados e Regras de Negócio

### Estrutura Relacional

O esquema é gerenciado via `spring.jpa.hibernate.ddl-auto=update` com relacionamento **N:1** (`FetchType.LAZY`) entre transações e categorias:

#### Tabela `categorias`

| Coluna | Tipo | Restrições |
| :--- | :--- | :--- |
| `id` | `BIGINT` | Chave primária, autoincremento |
| `nome` | `VARCHAR(60)` | Obrigatório, único |

#### Tabela `transacoes`

| Coluna | Tipo | Restrições |
| :--- | :--- | :--- |
| `id` | `BIGINT` | Chave primária, autoincremento |
| `nome` | `VARCHAR(120)` | Obrigatório |
| `valor` | `DECIMAL(15,2)` | Obrigatório |
| `tipo` | `VARCHAR(10)` | Obrigatório (`ENTRADA` ou `SAIDA`) |
| `data` | `DATE` | Obrigatória (`yyyy-MM-dd`) |
| `categoria_id` | `BIGINT` | Chave estrangeira para `categorias.id`, obrigatória |

### Regras de Negócio Principais

1. O valor de qualquer transação deve ser estritamente maior que zero (`> 0.00`) com no máximo duas casas decimais.
2. O nome da transação é obrigatório e limitado a 120 caracteres.
3. Toda transação deve estar associada a uma categoria previamente existente.
4. Lançamentos do tipo `SAIDA` vinculados à categoria `Investimentos` são abatidos no cálculo do saldo mensal (`entradas - saídas`), mas também são contabilizados separadamente no indicador `totalInvestido`.
5. Não são permitidas duas categorias com o mesmo nome, e uma categoria só pode ser removida se não possuir nenhuma transação associada.

---

## 8. Limitações Atuais e Roadmap de Evolução

O projeto encontra-se funcional como MVP e base de estudos. Para implantação em ambiente de produção multiusuário, estão mapeadas as seguintes evoluções:

- [ ] **Segurança e Autenticação:** Implementar **Spring Security com JWT**, vinculando categorias e transações a usuários autenticados.
- [ ] **Restrição de CORS e HTTPS:** Substituir `allowedOriginPatterns("*")` pelo domínio oficial do frontend e habilitar TLS/HTTPS.
- [ ] **Banco de Dados e Versionamento de Esquema:** Migrar do H2 para **PostgreSQL** ou **MySQL**, substituindo `ddl-auto=update` por migrações versionadas com **Flyway** ou **Liquibase**.
- [ ] **Identificação de Investimentos por Atributo:** Adicionar um campo booleano (`investimento = true`) na entidade `Categoria` para evitar dependência do nome textual `"Investimentos"`.
- [ ] **Paginação e Precisão no Frontend:** Implementar paginação com `Pageable` na listagem de transações e enviar valores monetários como string formatada antes da conversão no backend para evitar imprecisões de `parseFloat`.
- [ ] **Cobertura de Testes Automatizados:** Adicionar testes unitários e de integração utilizando **JUnit 5** e **MockMvc**.
- [ ] **Novas Funcionalidades:** Comparativo financeiro entre meses, definição de metas de gastos por categoria e exportação de relatórios em **CSV** e **PDF**.
