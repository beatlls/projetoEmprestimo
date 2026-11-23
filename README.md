# Sistema de Empréstimo de Equipamentos

<a href=“http://exemplo.com/“>Flex Grid</a>

**LINK DO VÍDEO DO PROJETO:** https://youtu.be/OJJ9CK9F5ls

[![CI](https://github.com/beatlls/projetoEmprestimo/actions/workflows/ci.yml/badge.svg)](https://github.com/beatlls/projetoEmprestimo/actions/workflows/ci.yml)

Aplicação web e API REST em Spring Boot para controle de empréstimo de equipamentos corporativos (notebooks, monitores e headsets) para pessoas colaboradoras, substituindo planilhas manuais por um sistema com validação de regras de negócio, histórico de movimentações, detecção automática de atrasos e interface web integrada.

## Acesso à Aplicação (Deploy no Render)

* **Interface Web (Frontend):** `https://projetoemprestimo-wo8q.onrender.com/`
* **Documentação Interativa (Swagger UI):** `https://projetoemprestimo-wo8q.onrender.com/swagger-ui/index.html`
* **Health Check (Actuator):** `https://projetoemprestimo-wo8q.onrender.com/actuator/health`

> **Nota:** Por rodar no plano gratuito do Render, o serviço entra em hibernação após 15 minutos sem uso — a primeira requisição pode levar até 1 minuto para responder. O banco H2 em memória é reiniciado a cada novo deploy ou reinicialização do servidor.

---

## Interface Web Integrada

O frontend foi desenvolvido em HTML5, CSS3 e JavaScript puro (Fetch API) e servido diretamente pelo Spring Boot em `src/main/resources/static/index.html`, permitindo usar todo o sistema pelo navegador sem necessidade de deploy separado ou configuração de CORS.

### Funcionalidades disponíveis na tela
* **Painel de indicadores (KPIs):** exibe em tempo real o total de equipamentos, quantos estão disponíveis, empréstimos ativos e empréstimos em atraso.
* **Aba Equipamentos:** cadastro, edição de nome e tipo (preservando patrimônio e disponibilidade), remoção e filtros dinâmicos por tipo e disponibilidade.
* **Aba Colaboradores:** cadastro, listagem e consulta do histórico individual de empréstimos.
* **Aba Empréstimos:** registro de novos empréstimos selecionando equipamento e colaborador, filtro para exibir apenas atrasados e botão de devolução rápida.
* **Feedback e monitoramento:** exibição direta das mensagens de erro retornadas pela API (`400`, `404` e `409`), indicador de status conectado ao `/actuator/health` e atalho rápido para o Swagger UI.

---

## Tecnologias Utilizadas

* **Backend:** Java 25, Spring Boot 4, Spring Web MVC, Spring Data JPA e Jakarta Bean Validation
* **Frontend:** HTML5, CSS3 e JavaScript (Fetch API)
* **Banco de Dados:** H2 Database (em memória)
* **Testes:** JUnit 5
* **Documentação e Monitoramento:** Springdoc OpenAPI (Swagger UI) e Spring Boot Actuator
* **DevOps e Deploy:** Docker, GitHub Actions e Render

---

## Como Rodar o Projeto Localmente

### Pré-requisitos
* Java 25 (JDK 25)
* Maven 3.9+ (ou o Maven Wrapper incluso no projeto)

### Passo a passo

1. Clone o repositório:
   ```bash
   git clone [https://github.com/beatlls/projetoEmprestimo.git](https://github.com/beatlls/projetoEmprestimo.git)
   cd projetoEmprestimo
   ```

2. Execute a aplicação:
   ```bash
   mvn spring-boot:run
   ```
   *(Ou execute a classe principal `ProjetoApplication` diretamente pela IDE.)*

3. Acesse no navegador (`http://localhost:8080`, ou na porta definida pela variável de ambiente `PORT`):
   * **Interface Web:** `http://localhost:8080/`
   * **Swagger UI:** `http://localhost:8080/swagger-ui/index.html`
   * **Actuator Health:** `http://localhost:8080/actuator/health`

### Executando os Testes Unitários

```bash
mvn test
```

Os testes cobrem os 10 cenários obrigatórios das regras de negócio nas entidades (`EquipamentoTest` com 3 casos e `EmprestimoTest` com 7 casos), utilizando JUnit 5 puro, sem dependência de banco de dados ou contexto Spring.

---

## Rotas da API

### Equipamentos
| Método | Rota | Descrição | Status de Sucesso |
| :--- | :--- | :--- | :---: |
| `POST` | `/equipamentos` | Cadastra um novo equipamento (nasce sempre disponível) | `201 Created` |
| `GET` | `/equipamentos` | Lista todos os equipamentos (filtros opcionais: `?tipo=` e `?disponivel=`) | `200 OK` |
| `GET` | `/equipamentos/{id}` | Busca um equipamento por ID | `200 OK` |
| `PUT` | `/equipamentos/{id}` | Atualiza nome e tipo do equipamento (preserva patrimônio e disponibilidade) | `200 OK` |
| `DELETE` | `/equipamentos/{id}` | Remove um equipamento sem histórico de empréstimos | `204 No Content` |

### Colaboradores
| Método | Rota | Descrição | Status de Sucesso |
| :--- | :--- | :--- | :---: |
| `POST` | `/colaboradores` | Cadastra uma nova pessoa colaboradora | `201 Created` |
| `GET` | `/colaboradores` | Lista todas as pessoas colaboradoras | `200 OK` |
| `GET` | `/colaboradores/{id}` | Busca uma pessoa colaboradora por ID | `200 OK` |
| `GET` | `/colaboradores/{id}/emprestimos` | Lista o histórico de empréstimos da pessoa colaboradora | `200 OK` |

### Empréstimos
| Método | Rota | Descrição | Status de Sucesso |
| :--- | :--- | :--- | :---: |
| `POST` | `/emprestimos` | Registra um empréstimo enviando JSON no corpo (`EmprestimoRequest`) | `201 Created` |
| `GET` | `/emprestimos` | Lista empréstimos (filtro opcional: `?atrasados=true`) | `200 OK` |
| `GET` | `/emprestimos/{id}` | Busca um empréstimo por ID | `200 OK` |
| `PUT` | `/emprestimos/{id}/devolucao` | Registra a devolução na data atual e libera o equipamento | `200 OK` |

#### Exemplo de corpo JSON para `POST /emprestimos`
```json
{
  "equipamentoId": 1,
  "colaboradorId": 1
}
```
A resposta é retornada via DTO (`EmprestimoResponse`) com os IDs, nomes do equipamento e do colaborador, data do empréstimo, data prevista de devolução (14 dias), data de devolução e indicador calculado `atrasado`.

### Interface, Documentação e Monitoramento
| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `GET` | `/` | Interface web integrada (`index.html`) |
| `GET` | `/swagger-ui/index.html` | Documentação interativa OpenAPI / Swagger |
| `GET` | `/actuator/health` | Endpoint de verificação de saúde da API |

---

## Regras de Negócio Implementadas (R1 a R10)

* **R1:** Patrimônio único por equipamento.
* **R2:** Todo equipamento cadastrado inicia como disponível (`disponivel: true`).
* **R3:** E-mail único por colaborador.
* **R4:** Apenas equipamentos disponíveis podem ser emprestados.
* **R5:** Ao emprestar, o equipamento fica indisponível, a data do empréstimo é hoje e o prazo previsto é de 14 dias.
* **R6:** Não é permitido registrar devolução de um empréstimo já devolvido.
* **R7:** Ao devolver, grava-se a data de hoje e o equipamento volta a ficar disponível.
* **R8:** O atraso é calculado dinamicamente (empréstimo em aberto com data prevista anterior à data consultada).
* **R9:** Equipamentos que já possuem histórico de empréstimo não podem ser removidos.
* **R10:** Colaboradores com empréstimo em atraso ficam bloqueados para novos empréstimos.

---

## Bônus e Extras Implementados

* **Nível 1 — Swagger (OpenAPI):** documentação automática e interativa com `springdoc-openapi-starter-webmvc-ui` e `SwaggerConfig`.
* **Nível 1 — Actuator:** monitoramento de saúde em `/actuator/health`, integrado ao Health Check do Render.
* **Nível 2 — Validação de Dados:** validação automática nos cadastros e DTOs com `@NotBlank`, `@Email`, `@NotNull` e `@Valid`.
* **Nível 2 — Tratamento Global de Erros:** exceções customizadas (`NaoEncontradoException` e `ConflitoException`) mapeadas via `@RestControllerAdvice` (`TratadorDeErros`), retornando `404 Not Found`, `409 Conflict` e `400 Bad Request` (com lista de campos inválidos).
* **Nível 3 — GitHub Actions (CI):** pipeline em `.github/workflows/ci.yml` executando `mvn -B test` automaticamente a cada push e pull request.
* **Extra — DTOs em Empréstimos:** uso de `EmprestimoRequest` e `EmprestimoResponse` para desacoplar a entrada e enriquecer as respostas da API.
* **Extra — Interface Web Integrada:** frontend completo em `src/main/resources/static/index.html` consumindo todas as rotas da API.
