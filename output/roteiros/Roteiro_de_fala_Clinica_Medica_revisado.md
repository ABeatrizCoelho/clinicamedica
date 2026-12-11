# Roteiro de fala — Clínica Médica
**Trabalho 2 de Banco de Dados NoSQL · Ana Beatriz e Leandra**

Previsão de 13 minutos, contando o tempo de preencher os formulários e mostrar os resultados. Os títulos e os horários servem para ensaiar. A fala em itálico sobre o ChatGPT na parte da Leandra é uma sugestão de atribuição para avaliação da dupla. Confirmem a atribuição antes de gravar.

## Parte 1 — Ana Beatriz

### 0:00–0:35 · O que mudou no Trabalho 2

Oi, professor. Eu sou a Ana Beatriz e fiz esse trabalho com a Leandra. No primeiro trabalho, a clínica já conseguia gerenciar o cadastro de médicos. Agora, a gente acrescentou o cadastro de pacientes e o registro de diagnósticos. Cada diagnóstico fica ligado a um médico e a um paciente, e dá pra consultar os atendimentos por médico, paciente ou tipo.

Na minha parte, vou mostrar como funciona o cadastro de pacientes, do formulário até o MongoDB. Depois, a Leandra vai usar a paciente que eu cadastrar pra registrar e consultar um atendimento.

### 0:35–3:05 · Do formulário ao MongoDB

O que acontece quando eu clico em Salvar? O formulário envia um POST pra rota `/cadastrarPaciente`. Aqui no `PacienteControle`, o Spring pega os dados do formulário e preenche um objeto `Paciente`. Esse `@Valid` pede que o Spring valide o objeto, e o `BindingResult` guarda os erros que aparecerem.

Repara que tem outro `@Valid` aqui no endereço. É ele que faz o Spring validar também os campos de dentro desse objeto. No caso do CEP, esse `@NotBlank` exige que eu preencha o campo. O `@Pattern` confere se são oito dígitos, com ou sem hífen. A cidade e a UF ficam separadas, e o endereço inteiro é guardado dentro do documento do paciente no MongoDB.

Então, se eu deixar o CEP em branco, o que acontece? Aqui no controlador, o `hasErrors()` indica que houve um erro e o método volta pro formulário antes de gravar. Na página, o `th:field` liga cada campo aos dados do paciente. Já o `th:errors` coloca o aviso junto do CEP. Assim, eu corrijo só aquele campo e os outros dados continuam preenchidos.

Quando os campos passam na validação, o `RegistroClinico` tira a máscara do CPF e confere os dígitos verificadores. Aqui também tem um índice único no MongoDB. É ele que impede dois pacientes de terem o mesmo CPF.

Pra gravar, olha a diferença entre cadastrar e editar. No cadastro, o serviço gera um ID e chama `insert`. Na edição, ele busca o paciente pelo ID que já existe e usa `save` pra gravar as alterações com esse mesmo ID. Os dois métodos vêm do `PacienteRepository`, que estende `MongoRepository`.

### 3:05–3:40 · Retomada rápida de médicos

Aqui na listagem de médicos continuam aparecendo o CRM, as especialidades e as opções de editar e remover. Cada médico ainda precisa ter pelo menos uma especialidade, como no Trabalho 1. Vou voltar ao menu e abrir o cadastro de pacientes.

### 3:40–6:30 · Teste do CEP, edição e passagem para Leandra

Vou cadastrar a paciente que a Leandra vai usar. Aqui entram os dados de identificação e contato, além do endereço. O formulário não pede senha.

Vou preencher o endereço deixando só o CEP em branco e tentar salvar. Aqui aparece “Informe o CEP”. É o caminho de erro que vimos no controlador. O cadastro ainda não foi salvo, mas os outros dados continuam no formulário. Vou completar o CEP e salvar de novo.

Agora ela apareceu na lista. Vou editar o telefone e voltar à listagem para conferir o número novo. É o mesmo cadastro, com o telefone atualizado.

Para mostrar a remoção, vou usar este outro paciente de teste, que está sem diagnóstico. Depois que eu confirmo, ele sai da lista. A paciente que eu acabei de cadastrar continua aqui. Leandra, agora você já pode usar o cadastro dela para registrar a consulta.

## Parte 2 — Leandra

### 6:30–8:15 · O que o sistema guarda em cada diagnóstico

Bom, eu sou a Leandra. A Bia acabou de mostrar quem a clínica tem cadastrado. Agora eu vou registrar o que aconteceu em um atendimento e depois mostrar como a gente encontra esse registro de novo.

Aqui na classe Diagnostico tem dois campos que são importantes pra entender essa ligação. O medicoId identifica quem fez o atendimento e o pacienteId identifica quem foi atendido. Então, se essa paciente voltar outro dia, ela continua com o mesmo cadastro, e a clínica consegue registrar outro atendimento pra ela, com outra data e até com outro médico. Antes de salvar, o RegistroClinico confere se o médico e o paciente que a gente informou existem.

Além desses vínculos, cada atendimento tem data, hora e um tipo obrigatório. Ele pode ser Consulta, Retorno, Emergência ou Exame. Esse tipo que eu vou escolher no cadastro também vai servir pra filtrar a lista depois.

Aqui em ConsultaDeDiagnosticos, no método listar, dá pra ver como essa busca funciona. Se eu abrir a lista sem escolher nada, consigo ver todos os diagnósticos. Conforme eu escolho os filtros, o sistema acrescenta as condições que o MongoDB precisa considerar na busca.

*Essa foi outra parte em que a gente usou o ChatGPT. Ele ajudou a montar a consulta pra combinar os filtros. A gente precisava que o mesmo método funcionasse se a pessoa escolhesse só o médico, por exemplo, e também se ela escolhesse o médico, o paciente e o tipo. Então a consulta vai ganhando uma condição pra cada opção que foi preenchida.*

### 8:15–10:00 · Registro da consulta

Vou registrar um atendimento pra mostrar isso funcionando. Aqui eu escolho o médico responsável e, no campo de paciente, seleciono a paciente que a Bia acabou de cadastrar. Vou informar a data e a hora e escolher Consulta como tipo de atendimento.

Pra esse exemplo, vou colocar “dor de cabeça” nos sintomas. Na descrição, vou registrar que a paciente veio à consulta por causa dessa queixa. Tem também um campo pra informar os medicamentos receitados e outro pra observações gerais. Vou registrar que não houve prescrição nesse exemplo e deixar uma observação que eu consigo consultar depois. O CID-10 é opcional, então eu vou deixar em branco.

Vou salvar. A consulta já apareceu na lista e, entrando em Detalhes, eu consigo conferir se ficou vinculada ao médico e à paciente certos. Aqui também estão a descrição, os sintomas e a observação que eu acabei de preencher.

### 10:00–11:45 · Busca por médico, paciente e tipo

Agora imagina que eu queira saber quais atendimentos ficaram registrados pra um determinado médico. Vou selecionar só o nome dele. A lista passa a mostrar os atendimentos desse profissional, inclusive quando ele atendeu pacientes diferentes.

Vou limpar essa seleção e buscar só por paciente. Aqui eu vou usar o paciente que já tinha atendimentos cadastrados antes da gravação. Dá pra acompanhar os registros dessa pessoa e ver que ela pode aparecer mais de uma vez, porque cada linha corresponde a um atendimento.

Também dá pra consultar só pelo tipo. Vou limpar o paciente e escolher Retorno. Agora aparecem os retornos, independentemente de quem atendeu ou de quem foi atendido.

E agora eu quero encontrar aquela consulta que a gente acabou de registrar. Vou selecionar o médico que eu usei no cadastro, a paciente da Bia e o tipo Consulta. Aqui aparece o nosso registro. Pra entrar nesse resultado, ele precisou atender às três condições ao mesmo tempo. É essa combinação que a gente viu no método listar.

### 11:45–13:00 · Edição, remoção e MongoDB

Pra concluir, vou abrir a edição dessa consulta e complementar a observação. Vou acrescentar “Paciente trouxe exames anteriores”, salvar e abrir os detalhes de novo. Aqui aparece a observação atualizada, no mesmo atendimento.

Como essa consulta foi criada só pra demonstração, vou voltar pra lista e remover o diagnóstico. O que eu estou excluindo aqui é o registro dessa consulta. O cadastro da paciente continua disponível pra outro atendimento.

E aqui no MongoDB dá pra ver como o sistema organiza os dados que a gente mostrou. No banco clinica-medica aparecem as coleções medico, paciente e diagnostico. Na primeira parte, a Bia cadastrou a paciente. Na segunda, eu usei o identificador desse cadastro pra vincular a consulta a ela e depois encontrar o atendimento pelos filtros. Era isso que a gente queria mostrar. Obrigada, professor!
