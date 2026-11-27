# Clínica Médica | TSIN34D

Aplicação Web em Java 21, Spring Boot, Thymeleaf e MongoDB. O Trabalho 2 amplia o cadastro de médicos com a gestão de pacientes e diagnósticos.

## Executar

1. Inicie o MongoDB em `localhost:27017`. Se estiver usando Docker, execute `docker run --name clinica-mongo -p 27017:27017 -d mongo:8.0`.
2. Abra o `pom.xml` da raiz no IntelliJ e execute a classe `Main`. Pelo terminal, use `mvn clean package` e `java -jar target/clinica.medica-1.0.0.jar`.
3. Abra [a página inicial](http://localhost:8080/clinica.medica/).

A configuração padrão usa o banco `clinica-medica`. Se seu MongoDB exige autenticação, defina `MONGODB_URI` na configuração de execução com a URI que inclui as credenciais e o `authSource`. Para selecionar outro banco, defina `MONGODB_DATABASE`.

## Fluxos

- **Médicos** — cadastro, listagem, edição e remoção. Cada médico tem pelo menos uma especialidade.
- **Pacientes** — cadastro, listagem, edição e remoção. Inclui identificação, contato e endereço com CEP, logradouro, número, complemento opcional, bairro, cidade e UF. O formulário não solicita senha.
- **Diagnósticos** — registro, listagem, detalhes, edição e remoção. O atendimento exige médico, paciente, data e hora e um dos quatro tipos. O CID-10 é opcional. Os filtros por médico, paciente e tipo podem ser combinados.

Para remover um médico ou paciente com diagnósticos vinculados, primeiro altere esses vínculos nos diagnósticos ou remova os registros correspondentes. A aplicação verifica essa regra no mesmo servidor que processa as gravações.

## Camadas

| Camada | Responsabilidade |
|---|---|
| `controle` e `templates` | Rotas Spring MVC, formulários e páginas Thymeleaf |
| `dominio` | Modelos, validações e regras de vínculo em `RegistroClinico` |
| `persistencia` | DAO de médicos, repositórios Spring Data e filtros MongoDB da consulta de diagnósticos |

O banco utiliza as coleções `medico`, `paciente` e `diagnostico`. O endereço é um subdocumento de `paciente`. Os diagnósticos guardam os IDs do médico e do paciente para consultar os dados atuais de ambos. O CPF do paciente é normalizado e possui índice único.
