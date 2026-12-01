# ViniBarber

Sistema de barbearia em Java 21, HTML e CSS, sem JavaScript e sem frameworks. O servidor HTTP usa `jdk.httpserver`; os dados são persistidos em arquivos TSV locais.

## Executar

### No NetBeans

1. Extraia o ZIP para uma pasta.
2. No NetBeans, escolha **File > Open Project** e selecione a pasta `vinibarber` extraída (a que contém `pom.xml`).
3. Configure o projeto para usar **JDK 21**. Aguarde o NetBeans carregar o projeto Maven.
4. Clique com o botão direito no projeto e escolha **Run**. O servidor iniciará em http://localhost:8080.

O projeto Maven já declara `br.com.vinibarber.Main` como classe principal. Não é necessário adicionar bibliotecas para executar a aplicação. A primeira abertura do projeto Maven requer conexão para o NetBeans baixar os plugins de compilação.

No Windows, abra PowerShell nesta pasta e rode:

```powershell
.\run.ps1
```

Ou compile e execute manualmente:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac --add-modules jdk.httpserver -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
Copy-Item -Force src/main/resources/* out/
java --add-modules jdk.httpserver -cp out br.com.vinibarber.Main
```

Abra http://localhost:8080. A porta pode ser alterada com `PORT=9090` no ambiente antes da execução. O banco local fica em `data/`.

Se a porta padrão estiver ocupada, o programa tenta automaticamente as próximas 19 portas e informa no console o endereço correto para abrir.

As páginas do sistema ficam como HTML em `src/main/resources/`: `index.html`, `clientes.html`, `cliente-form.html`, `agendamentos.html`, `agendamento-form.html` e `erro.html`. O Java preenche nesses templates os dados vindos do cadastro e da agenda. A aparência compartilhada fica em `src/main/resources/style.css`.

## Funcionalidades

- Painel inicial com resumo de clientes e agendamentos.
- Cadastro de clientes com nome, telefone e e-mail.
- Criação, listagem, edição e cancelamento de agendamentos.
- Validação dos campos e prevenção de conflito de horário para o mesmo barbeiro.
- API REST JSON em `/api/clientes` e `/api/agendamentos`.
- Interface responsiva em vermelho, azul e branco, renderizada no servidor; formulários HTML tradicionais.

## Padrões e princípios

- **MVC:** `controller`, `model` e `view` separam fluxo HTTP, regras/dados e apresentação.
- **DAO:** interfaces e implementações isolam persistência TSV.
- **Command:** comandos de criação, edição e cancelamento encapsulam ações.
- **Factory:** `CommandFactory` cria comandos a partir da intenção do formulário.
- **Builder:** `Agendamento.Builder` constrói agendamentos validados.
- **Decorator (sem framework):** `HtmlDecorator` implementa `Pagina`, com `BarberPoleDecorator` e `FooterDecorator` compondo o layout das páginas.
- **SOLID/coesão:** dependências são fornecidas ao controlador; validação, renderização e armazenamento ficam em unidades próprias.

## Testes

Os testes unitários usam JUnit 5 e podem ser executados em qualquer ambiente com Maven:

```bash
mvn test
```

O aplicativo em si não exige Maven nem bibliotecas de terceiros. Testes cobrem regras de construção e composição Decorator.

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| GET | `/api/clientes` | Lista clientes |
| POST | `/api/clientes` | Cria cliente (`nome`, `telefone`, `email`) |
| GET | `/api/agendamentos` | Lista agendamentos |
| POST | `/api/agendamentos` | Cria agendamento (`clienteId`, `servico`, `barbeiro`, `dataHora`) |
| PUT | `/api/agendamentos/{id}` | Edita agendamento |
| DELETE | `/api/agendamentos/{id}` | Cancela agendamento |

Datas usam `yyyy-MM-dd'T'HH:mm`, por exemplo `2026-12-01T14:30`. Respostas são JSON; erros retornam status HTTP adequado.

## Diagramas UML

- `Diagrama-Decorator-ViniBarber.drawio`: diagrama de classes do padrão Decorator aplicado às páginas.
- `Diagrama-Sequencia-ViniBarber.drawio`: sequência de criação do agendamento, com validação, Builder, Factory, Command e DAO.

Os dois arquivos são editáveis no diagrams.net (draw.io).

## Diagramas

```mermaid
classDiagram
    class Main
    class BarberServer
    class BarberController
    class ClienteDAO
    class AgendamentoDAO
    class ClienteTSVDAO
    class AgendamentoTSVDAO
    class CommandFactory
    class CriarAgendamentoCommand
    class EditarAgendamentoCommand
    class CancelarAgendamentoCommand
    class Agendamento
    class Pagina
    class HtmlDecorator
    class BarberPoleDecorator
    class FooterDecorator
    Main --> BarberServer
    BarberServer --> BarberController
    BarberController --> ClienteDAO
    BarberController --> AgendamentoDAO
    ClienteTSVDAO ..|> ClienteDAO
    AgendamentoTSVDAO ..|> AgendamentoDAO
    CommandFactory ..> CriarAgendamentoCommand
    CommandFactory ..> EditarAgendamentoCommand
    CommandFactory ..> CancelarAgendamentoCommand
    BarberController --> CommandFactory
    CriarAgendamentoCommand --> Agendamento
    EditarAgendamentoCommand --> Agendamento
    Pagina <|.. HtmlDecorator
    HtmlDecorator <|-- BarberPoleDecorator
    HtmlDecorator <|-- FooterDecorator
```

```mermaid
sequenceDiagram
    actor Cliente
    participant Browser
    participant Controller
    participant Factory
    participant Command
    participant DAO
    Cliente->>Browser: Envia formulário de agendamento
    Browser->>Controller: POST /agendamentos
    Controller->>Controller: Valida dados e disponibilidade
    Controller->>Factory: cria("criar", dados)
    Factory-->>Controller: CriarAgendamentoCommand
    Controller->>Command: executar()
    Command->>DAO: salvar(agendamento)
    DAO-->>Command: agendamento persistido
    Command-->>Controller: resultado
    Controller-->>Browser: redireciona para agenda
```
