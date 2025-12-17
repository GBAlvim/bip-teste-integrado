# 🏦 Desafio Fullstack Integrado – Gestão de Benefícios

Este projeto apresenta uma **solução completa para o gerenciamento de benefícios e transferências financeiras**.  
O foco principal foi a **correção de falhas críticas de concorrência** no módulo legado (**EJB**), a **modernização da API** com **Spring Boot** e a implementação de um **Frontend reativo** com **Angular**.

---

## 🚀 Tecnologias e Arquitetura

O projeto segue uma **arquitetura multi-módulo Maven**, garantindo separação de responsabilidades, manutenibilidade e escalabilidade.

### 📦 Estrutura dos Módulos

#### `ejb-module` (Core)
- **Tecnologias**
  - Jakarta EE (EJB Stateless)
  - JPA
  - JUnit 5
  - Mockito
- **Correção Crítica**
  - Implementação de `LockModeType.PESSIMISTIC_WRITE`
  - Garante transações atômicas
  - Evita **Lost Updates** e problemas de **concorrência**

---

#### `backend-module` (API)
- **Tecnologias**
  - Spring Boot 3
  - Spring Data JPA
  - H2 Database (em memória)
- **Recursos**
  - Swagger / OpenAPI
  - H2 Console habilitado para inspeção do banco

---

#### `frontend` (UI)
- **Tecnologias**
  - Angular 17+
  - Standalone Components
  - Bootstrap 5
  - TypeScript

---

🧠 Decisões Técnicas
A solução foi feita focando em três pilares: integridade absoluta, modernização inteligente e Developer Experience.

1. Concorrência: Segurança Primeiro
   Optei pelo LockModeType.PESSIMISTIC_WRITE. Onde que em transações finan. a consistência do saldo é inegociável. Ao invés de frustrar o usuário com os retries de um Lock Otimista, preferi travar o registro na leitura. Isso garante atomicidade (ACID) real e elimina qualquer chance de Lost Updates sem comprometer a UX.


2. Arquitetura: Padrão Strangler Fig
   Não tratei o projeto apenas como código legado, mas como uma estratégia de modernização. Usei Multi-módulos Maven para isolar fisicamente o núcleo antigo (ejb-module) da nova camada (backend-module). Isso me permitiu acoplar uma API Spring Boot 3 robusta ao legado sem a necessidade de uma reescrita total imediata.


3. Frontend e DX: Zero Fricção
   No Frontend, cortei a verbosidade adotando Angular 17 com Standalone Components — código mais limpo e sem a complexidade de NgModules. Além disso, automatizei a infraestrutura: o H2 em memória se auto-configura com schema e seed. O objetivo é simples: você clona, roda e funciona.


4. Qualidade e Testes:
   A qualidade foi assegurada com testes unitários utilizando **JUnit 5** e **Mockito**, focando nas regras de negócio críticas (EJB). A cobertura de código é monitorada via plugin **JaCoCo**, garantindo que cenários de sucesso e exceção (como saldo insuficiente) estejam validados.

## 🛠️ Pré-requisitos de Execução

Antes de iniciar, certifique-se de ter instalado:

- **Java 17 (JDK)**
- **Maven 3.8+**
- **Node.js 18+**
- **Angular CLI**
  ```bash
  npm install -g @angular/cli
🏃‍♂️ Passo a Passo para Executar
1️⃣ Build e Backend
Como o projeto possui módulos interdependentes, o build deve ser feito a partir da raiz:

bash
Copiar código
# Na raiz do projeto
mvn clean install
Em seguida, inicie o backend:

bash
Copiar código
cd backend-module
mvn spring-boot:run
📌 A aplicação estará disponível em:
http://localhost:8080

🔎 Acessos Úteis
Swagger UI (Documentação da API)
http://localhost:8080/swagger-ui.html

H2 Console (Banco de Dados)
http://localhost:8080/h2-console

Credenciais

text
Copiar código
JDBC URL: jdbc:h2:mem:testdb
User: sa
Password: password
ℹ️ Nota
O banco de dados é populado automaticamente com dados de teste (seed.sql) a cada reinicialização da aplicação.

2️⃣ Frontend
Abra um novo terminal e execute:

bash
Copiar código
cd frontend
npm install
npm start
📌 Acesse a aplicação em:
http://localhost:4200

✅ Testes Automatizados
Para validar a integridade das transações e garantir a correção do bug de saldo negativo, execute os testes do módulo EJB:

bash
Copiar código
# A partir da raiz do projeto ou dentro de 'ejb-module'
mvn test