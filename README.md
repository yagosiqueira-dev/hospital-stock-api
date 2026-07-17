# 🏥 Hospital Stock API

API REST desenvolvida em **Java + Spring Boot** para gerenciamento de estoque de medicamentos e materiais cirúrgicos de um hospital, com controle de entrada e saída de produtos, alertas de estoque mínimo, monitoramento de validade e relatórios gerenciais.

Projeto desenvolvido para fins de estudo e portfólio, aplicando arquitetura em camadas, boas práticas de código limpo e princípios SOLID.

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.4-brightgreen?logo=springboot)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue?logo=mysql)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker)
![Maven](https://img.shields.io/badge/Maven-Build-C71A36?logo=apachemaven)
![License](https://img.shields.io/badge/license-MIT-lightgrey)

---

## 📋 Índice

- [Sobre o projeto](#-sobre-o-projeto)
- [Funcionalidades](#-funcionalidades)
- [Tecnologias utilizadas](#-tecnologias-utilizadas)
- [Arquitetura](#-arquitetura)
- [Como executar o projeto](#-como-executar-o-projeto)
- [Endpoints da API](#-endpoints-da-api)
- [Exemplos de uso](#-exemplos-de-uso)
- [Testes](#-testes)
- [Coleção do Postman](#-coleção-do-postman)
- [Estrutura de pastas](#-estrutura-de-pastas)
- [Autor](#-autor)

---

## 📖 Sobre o projeto

A **Hospital Stock API** simula o backend de um sistema de controle de estoque hospitalar, permitindo cadastrar medicamentos e materiais, controlar entradas e saídas, identificar itens com estoque abaixo do mínimo e monitorar itens próximos da validade — cenários reais enfrentados por farmácias e almoxarifados hospitalares.

O foco do projeto é demonstrar domínio de:
- Construção de APIs REST com Spring Boot
- Persistência de dados com Spring Data JPA / Hibernate
- Modelagem de domínio orientada a objetos (Rich Domain Model)
- Validação de dados com Bean Validation
- Tratamento global de exceções
- Documentação de API com OpenAPI/Swagger
- Testes unitários com JUnit 5 e Mockito
- Containerização com Docker

---

## ✅ Funcionalidades

- [x] CRUD completo de medicamentos e materiais
- [x] Controle de entrada e saída de estoque
- [x] Busca por nome, categoria e lote (filtros combináveis)
- [x] Alerta de itens com estoque abaixo do mínimo
- [x] Busca de itens próximos da validade (configurável em dias)
- [x] Listagem de itens vencidos
- [x] Relatório consolidado do estoque (totais, agrupamento por categoria)
- [x] Validação de dados de entrada (Bean Validation)
- [x] Tratamento global de exceções com respostas padronizadas
- [x] Documentação interativa via Swagger UI
- [x] Dados de exemplo carregados automaticamente na inicialização
- [x] Testes unitários da camada de regras de negócio

---

## 🛠 Tecnologias utilizadas

| Tecnologia | Finalidade |
|---|---|
| **Java 21** | Linguagem principal |
| **Spring Boot 3** | Framework da aplicação |
| **Spring Data JPA / Hibernate** | Persistência e ORM |
| **MySQL 8** | Banco de dados relacional |
| **Maven** | Gerenciador de dependências e build |
| **Docker / Docker Compose** | Containerização do banco de dados |
| **Lombok** | Redução de boilerplate |
| **Bean Validation (Jakarta)** | Validação de dados de entrada |
| **springdoc-openapi (Swagger)** | Documentação interativa da API |
| **JUnit 5 + Mockito** | Testes unitários |

---

## 🏗 Arquitetura

O projeto segue uma **arquitetura em camadas**, separando claramente as responsabilidades:

```
Controller  →  Service (interface + impl)  →  Repository  →  Banco de Dados
    ↓                    ↓
  DTOs             Entity (domínio rico)
    ↓
GlobalExceptionHandler (tratamento centralizado de erros)
```

- **Controller**: expõe os endpoints HTTP, delega para o Service, não contém regra de negócio
- **Service**: contém toda a lógica de negócio (interface + implementação, seguindo o Dependency Inversion Principle)
- **Repository**: acesso a dados via Spring Data JPA (query methods e JPQL customizado)
- **Entity**: modelo de domínio com regras próprias (Rich Domain Model) — ex: `isEstoqueMinimo()`, `removerEstoque()`
- **DTO**: objetos de transporte de dados, separando o contrato da API do modelo interno de persistência
- **Exception**: exceções customizadas + handler global (`@RestControllerAdvice`) padronizando todas as respostas de erro

---

## 🚀 Como executar o projeto

### Pré-requisitos

- [Java JDK 21+](https://adoptium.net/)
- [Docker Desktop](https://www.docker.com/products/docker-desktop/)
- Maven (ou uma IDE com Maven embutido, como IntelliJ IDEA)

### 1. Clone o repositório

```bash
git clone https://github.com/yagosiqueira-dev/hospital-stock-api.git
cd hospital-stock-api
```

### 2. Suba o banco de dados MySQL com Docker

```bash
docker-compose up -d
```

Isso cria um container MySQL 8 já configurado com o banco `hospital_stock_db`, expondo a porta `3306`.

### 3. Rode a aplicação

Via Maven:
```bash
mvn spring-boot:run
```

Ou, se estiver usando o IntelliJ IDEA: abra o projeto e execute a classe `HospitalStockApiApplication`.

Na primeira inicialização, o `CommandLineRunner` popula automaticamente o banco com 10 itens de exemplo, cobrindo diferentes cenários (estoque normal, estoque baixo, itens vencidos, itens próximos da validade).

### 4. Acesse a documentação interativa (Swagger)

```
http://localhost:8080/swagger-ui.html
```

Por ali é possível testar todos os endpoints diretamente pelo navegador.

---

## 📡 Endpoints da API

Base URL: `http://localhost:8080/api/medicamentos`

| Método | Endpoint | Descrição |
|---|---|---|
| `POST` | `/` | Cadastra um novo medicamento |
| `GET` | `/` | Lista todos os medicamentos |
| `GET` | `/{id}` | Busca um medicamento por ID |
| `PUT` | `/{id}` | Atualiza um medicamento existente |
| `DELETE` | `/{id}` | Remove um medicamento |
| `POST` | `/{id}/movimentacao` | Registra entrada ou saída de estoque |
| `GET` | `/buscar?nome=&categoria=&lote=` | Busca combinada e opcional por nome, categoria e/ou lote |
| `GET` | `/alertas/estoque-minimo` | Lista itens com estoque em ou abaixo do mínimo |
| `GET` | `/alertas/validade?dias=30` | Lista itens que vencem nos próximos N dias |
| `GET` | `/vencidos` | Lista itens já vencidos |
| `GET` | `/relatorio` | Retorna relatório consolidado do estoque |

---

## 💡 Exemplos de uso

### Criar um medicamento — `POST /api/medicamentos`

**Request:**
```json
{
  "nome": "Dipirona Sódica 500mg",
  "categoria": "MEDICAMENTO",
  "lote": "LT-2026-001",
  "quantidadeEstoque": 150,
  "quantidadeMinima": 30,
  "unidadeMedida": "caixa",
  "dataValidade": "2027-12-31",
  "fabricante": "EMS",
  "descricao": "Analgésico e antitérmico de uso hospitalar"
}
```

**Response — `201 Created`:**
```json
{
  "id": 1,
  "nome": "Dipirona Sódica 500mg",
  "categoria": "MEDICAMENTO",
  "lote": "LT-2026-001",
  "quantidadeEstoque": 150,
  "quantidadeMinima": 30,
  "unidadeMedida": "caixa",
  "dataValidade": "2027-12-31",
  "fabricante": "EMS",
  "descricao": "Analgésico e antitérmico de uso hospitalar",
  "dataCadastro": "2026-07-17T10:00:00",
  "dataAtualizacao": "2026-07-17T10:00:00",
  "estoqueMinimo": false,
  "vencido": false
}
```

### Registrar saída de estoque — `POST /api/medicamentos/1/movimentacao`

**Request:**
```json
{
  "tipo": "SAIDA",
  "quantidade": 20
}
```

### Resposta de erro padronizada (estoque insuficiente) — `409 Conflict`

```json
{
  "timestamp": "2026-07-17T10:15:00",
  "status": 409,
  "erro": "Conflito de estoque",
  "mensagem": "Estoque insuficiente para 'Dipirona Sódica 500mg'. Disponível: 10, solicitado: 20",
  "caminho": "/api/medicamentos/1/movimentacao"
}
```

### Resposta de erro de validação — `400 Bad Request`

```json
{
  "timestamp": "2026-07-17T10:16:00",
  "status": 400,
  "erro": "Erro de validação",
  "mensagem": "Um ou mais campos são inválidos. Verifique 'camposInvalidos'.",
  "caminho": "/api/medicamentos",
  "camposInvalidos": {
    "nome": "O nome do medicamento é obrigatório",
    "quantidadeEstoque": "A quantidade em estoque não pode ser negativa"
  }
}
```

---

## 🧪 Testes

O projeto conta com testes unitários da camada de Service, usando **JUnit 5** e **Mockito**, cobrindo os principais cenários de regra de negócio (criação, busca, movimentação de estoque, exclusão e alertas).

Para rodar os testes:

```bash
mvn test
```

---

## 📮 Coleção do Postman

Uma coleção pronta com todos os endpoints está disponível em [`postman/HospitalStockAPI.postman_collection.json`](./postman/HospitalStockAPI.postman_collection.json).

Para usar:
1. Abra o Postman
2. `Import` → selecione o arquivo `.json`
3. A variável `{{baseUrl}}` já vem configurada como `http://localhost:8080`

---

## 📂 Estrutura de pastas

```
hospital-stock-api/
├── docker-compose.yml
├── pom.xml
├── README.md
├── postman/
│   └── HospitalStockAPI.postman_collection.json
└── src/
    ├── main/
    │   ├── java/com/hospitalstock/api/
    │   │   ├── HospitalStockApiApplication.java
    │   │   ├── config/          # Swagger e carga inicial de dados (CommandLineRunner)
    │   │   ├── controller/      # Endpoints REST
    │   │   ├── service/         # Regras de negócio (interface + impl)
    │   │   ├── repository/      # Acesso a dados (Spring Data JPA)
    │   │   ├── entity/          # Entidades JPA e enums de domínio
    │   │   ├── dto/             # Objetos de request/response
    │   │   └── exception/       # Exceções customizadas e handler global
    │   └── resources/
    │       └── application.yml
    └── test/
        └── java/com/hospitalstock/api/service/
            └── MedicamentoServiceImplTest.java
```

---

## 👤 Autor

**Yago Machado Siqueira**

- GitHub: [@yagosiqueira-dev](https://github.com/yagosiqueira-dev)

---

<p align="center">Desenvolvido como projeto de estudo e portfólio 💻</p>
