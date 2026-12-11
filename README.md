# Clínica Médica | TSIN34D

Aplicação Web em Java 21, Spring Boot, Thymeleaf, MongoDB e Apache Solr. O Trabalho 3 acrescenta a busca textual indexada à consulta de diagnósticos.

## Executar

1. Inicie o MongoDB em `localhost:27017`. Se estiver usando Docker, execute `docker run --name clinica-mongo -p 127.0.0.1:27017:27017 -d mongo:8.0`.
2. Configure e inicie o Apache Solr conforme a seção abaixo.
3. Execute o JAR da entrega com `java -jar clinica.medica-1.0.0.jar`. Para compilar o projeto, use `mvn clean package` e execute `java -jar target/clinica.medica-1.0.0.jar`. No IntelliJ, abra o `pom.xml` da raiz e execute a classe `Main`.
4. Abra [a página inicial](http://localhost:8080/clinica.medica/).

A configuração padrão usa o banco `clinica-medica`. Se seu MongoDB exige autenticação, defina `MONGODB_URI` na configuração de execução com a URI que inclui as credenciais e o `authSource`. Para selecionar outro banco, defina `MONGODB_DATABASE`.

### Configurar o Apache Solr no Windows

Baixe e extraia a [distribuição binária do Apache Solr 9.11.0](https://solr.apache.org/downloads.html), disponível também na variante Slim. No PowerShell, execute os comandos abaixo a partir da raiz do código-fonte compactado. Ajuste `$solr` para a pasta extraída.

```powershell
$solr = 'C:\ferramentas\solr-9.11.0-slim'
& "$solr\bin\solr.cmd" start --user-managed

# Criação do core na primeira execução
$core = Join-Path $solr 'server\solr\diagnosticos'
New-Item -ItemType Directory -Force $core | Out-Null
Copy-Item -LiteralPath 'solr\conf' -Destination $core -Recurse
Invoke-RestMethod 'http://localhost:8983/solr/admin/cores?action=CREATE&name=diagnosticos&instanceDir=diagnosticos'
```

Confirme que o core `diagnosticos` aparece no [painel local do Solr](http://localhost:8983/solr/). Em outra instalação, defina `SOLR_URL` com a URL completa do core. Use um core exclusivo para cada banco configurado na aplicação. O índice é recriado a partir desse banco na primeira busca textual após inicializar o aplicativo, inclusive para registros do Trabalho 2.

## Fluxos

- **Médicos** — cadastro, listagem, edição e remoção. Cada médico tem pelo menos uma especialidade.
- **Pacientes** — cadastro, listagem, edição e remoção. Inclui identificação, contato e endereço com CEP, logradouro, número, complemento opcional, bairro, cidade e UF. O formulário não solicita senha.
- **Diagnósticos** — registro, listagem, detalhes, edição e remoção. O atendimento exige médico, paciente, data e hora e um dos quatro tipos. O CID-10 é opcional. A busca por palavras consulta sintomas, descrição e medicamentos, ignora acentos e maiúsculas e pode ser combinada com os filtros por médico, paciente e tipo. Se houver várias palavras, todas devem aparecer entre os três campos indexados.

Para remover um médico ou paciente com diagnósticos vinculados, primeiro altere esses vínculos nos diagnósticos ou remova os registros correspondentes. A aplicação verifica essa regra no mesmo servidor que processa as gravações.

## Camadas

| Camada | Responsabilidade |
|---|---|
| `controle` e `templates` | Rotas Spring MVC, formulários e páginas Thymeleaf |
| `dominio` | Modelos, validações e regras de vínculo em `RegistroClinico` |
| `persistencia` | DAO de médicos, repositórios Spring Data, filtros MongoDB e integração com o core do Solr |

O banco utiliza as coleções `medico`, `paciente` e `diagnostico`. O endereço é um subdocumento de `paciente`. Os diagnósticos guardam os IDs do médico e do paciente para consultar os dados atuais de ambos. O CPF do paciente é normalizado e possui índice único.

Na busca textual, `IndiceDeDiagnosticos` solicita somente os IDs ao Solr. `ConsultaDeDiagnosticos` usa esses IDs e os filtros selecionados para ler os documentos completos do MongoDB. Os cadastros, as edições e as exclusões são confirmados primeiro no MongoDB e refletidos no índice. Se o Solr ficar indisponível, a busca textual exibe um aviso. O índice é restaurado na próxima busca textual bem-sucedida e a listagem com os filtros estruturados segue disponível durante a falha.
