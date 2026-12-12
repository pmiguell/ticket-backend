# ticket-backend

API de venda de ingressos com Java, Spring Boot e PostgreSQL.

É um projeto de estudo que evolui em etapas, de um monolito em camadas até mensageria e um serviço separado. O foco está em concorrência, transações e testes.

> **Status:** em início de desenvolvimento. As regras abaixo descrevem o objetivo, e o roadmap mostra o que já foi feito.

## O problema

Vender ingressos parece simples até duas pessoas tentarem comprar o mesmo lugar ao mesmo tempo, um pagamento falhar ou uma confirmação chegar duas vezes. Este projeto trata esses casos.

## Regras de negócio

- Um evento tem lugares numerados.
- Uma reserva segura o lugar por 10 minutos e depois expira.
- Um lugar só pode ter uma venda confirmada.
- O pagamento é simulado e pode falhar, demorar ou chegar duplicado.

## Tecnologias

- Java 21
- Spring Boot (Web, Data JPA, Validation, Security)
- PostgreSQL e Flyway
- JUnit e Testcontainers
- Maven

## Como rodar

### 1. Instale os pré-requisitos

| Ferramenta | Para quê | Como conferir |
|---|---|---|
| [Git](https://git-scm.com/downloads) | Clonar o repositório | `git --version` |
| JDK 21 ou mais novo | Compilar e executar | `java -version` |
| [Docker](https://docs.docker.com/get-started/get-docker/) | Subir o PostgreSQL | `docker info` |

Não é preciso instalar o Maven nem o PostgreSQL. O projeto usa o Maven Wrapper (`mvnw`) e o banco roda em um container.

### 2. Clone o repositório

```bash
git clone https://github.com/pmiguell/ticket-backend.git
cd ticket-backend
```

### 3. Inicie a aplicação

Com o Docker em execução:

```bash
# Linux e macOS
./mvnw spring-boot:test-run

# Windows (PowerShell)
.\mvnw.cmd spring-boot:test-run
```

Na primeira vez, o download das dependências e da imagem do PostgreSQL pode demorar alguns minutos. A aplicação está pronta quando o log mostrar `Started`.

O banco é temporário: os dados são perdidos quando a aplicação é encerrada.

### 4. Acesse

A API fica em `http://localhost:8080` e exige autenticação. Enquanto o login próprio não existir, use o usuário `user` e a senha que o Spring Security mostra no log, na linha `Using generated security password`.

Para encerrar, pressione `Ctrl + C`.

### 5. Rode os testes

```bash
# Linux e macOS
./mvnw test

# Windows (PowerShell)
.\mvnw.cmd test
```

### Problemas comuns

| Sintoma | Solução |
|---|---|
| Erro de conexão com o Docker | Abra o Docker e confira com `docker info` |
| Porta 8080 já em uso | Encerre o processo que está usando a porta |
| `Permission denied` ao rodar `./mvnw` | Execute `chmod +x mvnw` |
| Erro de versão do Java | Confira se `JAVA_HOME` aponta para o JDK correto |

## Arquitetura

Monolito organizado por módulos, cada um dividido em camadas (controller, service e repository).

| Módulo | Responsabilidade |
|---|---|
| `catalogo` | Eventos e lugares |
| `reserva` | Reserva e expiração |
| `pagamento` | Pagamento simulado |
| `usuario` | Cadastro e autenticação |

As decisões técnicas serão registradas em `docs/decisoes`.

## Roadmap

- [ ] Base: API, segurança, concorrência e testes
- [ ] Docker e CI/CD com GitHub Actions
- [ ] Deploy na AWS
- [ ] Observabilidade e performance
- [ ] Mensageria
- [ ] Extração do serviço de notificações
