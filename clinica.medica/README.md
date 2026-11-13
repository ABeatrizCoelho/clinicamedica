# clinica.medica – Cadastro de médicos (TSIN34D)

Spring Boot + Spring Web + Thymeleaf · MongoDB (driver nativo) · Maven · padrão DAO · Java 21.
Estrutura e nomenclatura seguem o livro (capítulos 1 e 2).

## Executar
1. MongoDB em `localhost:27017`:
   `docker run --name some-mongo -p 27017:27017 -d mongo`
   (o `-p 27017:27017` expõe a porta para a aplicação)
2. `mvn clean package`
3. `java -jar target/clinica.medica-1.0.0.jar`
4. Acesse http://localhost:8080/clinica.medica

Banco `clinica-medica`, coleção `medico` (configurável em `application.properties`).

## Camadas (`br.edu.utfpr.td.tsi.clinica.medica`)
| Pacote | Conteúdo |
|---|---|
| `controle` | `MedicoControle`, `InicioControle`, `TratadorDeExcecoes` |
| `dominio` | `Medico`, `Especialidade`, `ValidadorDeMedico` (regras), `CpfUtil`, exceções |
| `persistencia` | `MedicoDao` (interface) e `MongoDbMedicoDao` (driver MongoDB) |
| `templates` | `index`, `cadastroMedico`, `cadastroMedicoSucesso`, `listagemTodosMedicos`, `editarMedico`, `erro` |

## URLs
`/` · `/cadastrarMedico` · `/listarTodosMedicos` · `/editarMedico?id=` · `/removerMedico?id=`

## Validação e exceções
- `ValidadorDeMedico`: nome, e-mail, CPF (dígitos verificadores), CRM, ≥ 1 especialidade e unicidade de CPF/CRM/e-mail. Erros aparecem junto de cada campo.
- Índices únicos no MongoDB como segunda proteção (chave duplicada vira `ValidacaoException`).
- Médico inexistente → página de erro 404. MongoDB indisponível → página de erro 503.
