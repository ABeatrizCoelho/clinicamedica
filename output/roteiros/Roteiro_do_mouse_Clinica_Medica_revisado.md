# Clínica Médica · Roteiro do mouse para a gravação
**Ana Beatriz e Leandra | 13 minutos previstos**  
A coluna da esquerda traz a deixa do roteiro falado. Façam a ação da direita assim que chegarem à expressão entre aspas. Quando a mesma tela servir para a frase seguinte, mantenham a seleção visível até a próxima deixa.

## Antes de gravar
- Abram o **pom.xml da raiz de clinicamedica** no IntelliJ. Usem **clinicamedica/src/main/** para todas as linhas abaixo. A subpasta **clinica.medica** contém outra versão, sem o fluxo de pacientes e diagnósticos. Os arquivos Java ficam em src/main/java/br/edu/utfpr/td/tsi/clinica/medica, e os HTML em src/main/resources/templates.
- Executem Main e deixem a página inicial aberta. No ambiente descrito no roteiro original, o endereço é **http://localhost:8080/clinica.medica/**. Abram previamente os arquivos citados em cada parte. No IntelliJ, **Ctrl+G** leva à linha desejada.
- Usem dados fictícios. Deixem dois médicos, um paciente com Consulta e Retorno já registrados e outro paciente sem diagnóstico para a exclusão da Bia. Reservem um CPF de teste válido e ainda não cadastrado para a nova paciente. Para que o filtro por médico também mostre pessoas diferentes, usem na consulta ao vivo um médico que já atendeu o paciente de exemplo.
- Se gravarem em computadores diferentes, a Leandra precisa ter no banco dela a paciente que a Bia mostra, com o mesmo nome usado no vídeo. Combinem também o médico e os dados de exemplo.
- Na parte da Leandra, a ação associada à fala sobre IA mostra o funcionamento do trecho. Confirmem a atribuição antes de gravar.

## Ana Beatriz · 0:00–6:30

### 0:00–0:35 · O que mudou no Trabalho 2

| Quando você disser… | O que fazer |
|---|---|
| “Oi, professor. Eu sou a Ana Beatriz…” | Comece no IntelliJ, com a árvore do projeto da raiz visível. |
| “No primeiro trabalho, a clínica já conseguia gerenciar o cadastro de médicos” | Aponte brevemente para **MedicoControle**. Quando mencionar as novidades, aponte para **PacienteControle** e **DiagnosticoControle**. Deixe **PacienteControle** selecionado para a sua próxima fala. |

### 0:35–3:05 · Do formulário ao MongoDB

| Quando você disser… | O que mostrar |
|---|---|
| “O que acontece quando eu clico em Salvar?” | Abra **PacienteControle.java, 42–46**. Aponte para `@PostMapping` na linha **42** e depois para `@ModelAttribute`, `@Valid` e `BindingResult` na **43**. |
| “Repara que tem outro @Valid aqui no endereço” | Abra **Paciente.java, 45–47**. Mostre o `@Valid` acima de `Endereco endereco`. |
| “No caso do CEP” | Abra **Endereco.java, 13–15**. Aponte para `@NotBlank` e `@Pattern`. Se couber na tela, mostre cidade e UF nas linhas **32–37**. |
| “Então, se eu deixar o CEP em branco, o que acontece?” | Volte a **PacienteControle.java, 73–79**. Mostre `hasErrors()` e o retorno ao formulário nas linhas **75–76**. |
| “Na página, o th:field” | Abra **formularioPaciente.html, 46–48**. Aponte para `th:field` na linha **47** e para `th:errors` na **48**. |
| “Quando os campos passam na validação” | Abra **RegistroClinico.java, 46–58**. Aponte para **47–51** na conferência do CPF e para **56–58** ao mencionar o índice único. |
| “Olha a diferença entre cadastrar e editar” | No mesmo arquivo, mostre **62–68**. Aponte para a geração do ID e o `insert` nas linhas **63–64**. Depois, mostre a busca e o `save` nas **66–68**. |
| “Os dois métodos vêm do PacienteRepository” | Abra **PacienteRepository.java, 6**. Deixe visível `extends MongoRepository<Paciente, String>` até ir para o navegador. |

### 3:05–3:40 · Retomada rápida de médicos

| Quando você disser… | O que fazer |
|---|---|
| “Aqui na listagem de médicos” | Vá ao navegador e clique em **Consultar médicos**. Mostre CRM, especialidades e os botões **Editar** e **Remover** em uma única linha. |
| “Vou voltar ao menu e abrir o cadastro de pacientes” | Clique em **← Voltar** e deixe o cursor sobre **Cadastrar paciente**. |

### 3:40–6:30 · Teste do CEP, edição e passagem para Leandra

| Quando você disser… | O que fazer |
|---|---|
| “Vou cadastrar a paciente que a Leandra vai usar” | Clique em **Cadastrar paciente** e preencha os dados fictícios. No endereço, preencha os campos obrigatórios, deixando só o CEP em branco. |
| “Vou preencher o endereço deixando só o CEP em branco e tentar salvar” | Mostre o CEP vazio e clique em **Salvar**. |
| “Aqui aparece ‘Informe o CEP’” | Aponte para a mensagem junto ao campo e para algum valor que permaneceu preenchido. Depois digite o CEP de teste e clique em **Salvar**. |
| “Agora ela apareceu na lista” | Localize a nova paciente. Clique em **Editar**, mude o telefone e salve. Na lista, aponte para o número atualizado. |
| “Este outro paciente de teste, que está sem diagnóstico” | Identifique pelo nome o paciente reservado para a exclusão, clique em **Remover** e confirme. Mostre a listagem atualizada. |
| “Leandra, agora você já pode usar o cadastro dela” | Deixe o nome da nova paciente visível para a passagem. |

## Leandra · 6:30–13:00
### 6:30–8:15 · Vínculos e consulta no código
| Quando você disser… | O que abrir, selecionar ou apontar |
|---|---|
| “Bom, eu sou a Leandra… registrar o que aconteceu” | Comece com **Diagnostico.java** aberto, com o nome da classe e os primeiros campos visíveis. |
| “O medicoId identifica quem fez… e o pacienteId identifica quem foi atendido” | Selecione **18–19** para o médico e **21–22** para a paciente. Deixe os dois campos visíveis enquanto explica o retorno em outra data. |
| “Antes de salvar, o RegistroClinico confere se… existem” | Abra **RegistroClinico.java, 76–82**. Aponte para o primeiro if em **77–79** (médico) e o segundo em **80–82** (paciente). |
| “Data, hora e um tipo obrigatório… Consulta, Retorno, Emergência ou Exame” | Volte a **Diagnostico.java, 24–29**. Mostre dataHora e tipoAtendimento. Ao enumerar os tipos, selecione **TipoAtendimento.java, 3–7**. |
| “Aqui em ConsultaDeDiagnosticos, no método listar” | Abra **ConsultaDeDiagnosticos.java, 21–32**. Em “sem escolher nada”, aponte para a criação da Query na **22**. |
| “Só o médico… médico, paciente e tipo… uma condição pra cada opção” | Acompanhe cada palavra: **23–25** para médico, **26–28** para paciente, **29–31** para tipo. Pare em **32**, onde mongo.find executa a consulta montada. Deixe esse trecho visível durante a fala sobre IA. |

### 8:15–10:00 · Registrar a consulta
| Quando você disser… | O que fazer |
|---|---|
| “Vou registrar um atendimento” | Vá ao navegador. Na página inicial, clique em **Registrar diagnóstico**. |
| “Escolho o médico responsável… a paciente que a Bia acabou de cadastrar” | Selecione o médico combinado e a nova paciente nos dois menus. Pause no nome dela para ligar esta cena à da Bia. |
| “Vou informar a data e a hora e escolher Consulta” | Preencha data e hora e selecione **Consulta**. Passe pelo campo CID-10 deixando-o vazio. |
| “Dor de cabeça… na descrição” | Em **Sintomas**, digite “Dor de cabeça”. Na descrição, escreva “Paciente procurou atendimento por dor de cabeça.” |
| “Não houve prescrição… deixar uma observação” | Em medicamentos, digite “Nenhum”. Em observações, digite “Primeiro atendimento nesta clínica.” Ambos os campos pedem texto. |
| “O CID-10 é opcional… vou salvar” | Mostre o CID-10 vazio e clique em **Salvar**. Na lista, localize a consulta pelo nome da paciente e pela data e hora. |
| “Entrando em Detalhes…” | Clique em **Detalhes** na linha da nova consulta. Aponte para médico, paciente e, ao mencioná-los, descrição, sintomas e observação. Use **← Voltar à lista** antes de iniciar os filtros. |

### 10:00–11:45 · Demonstrar os filtros
| Quando você disser… | O que fazer |
|---|---|
| “Quais atendimentos ficaram registrados pra um determinado médico” | Em **Médico responsável**, selecione o médico da demonstração. Deixe os outros dois menus em “Todos”. Clique em **Filtrar**. Mostre o mesmo médico em linhas de pacientes diferentes. |
| “Vou limpar essa seleção e buscar só por paciente” | Clique em **Limpar filtros**. Em **Paciente**, escolha o paciente preparado com Consulta e Retorno. Clique em **Filtrar**. Aponte para o nome repetido e os tipos diferentes. |
| “Também dá pra consultar só pelo tipo” | Clique em **Limpar filtros**, escolha **Retorno** em **Tipo de atendimento** e clique em **Filtrar**. Mostre a coluna **Tipo** no resultado. |
| “Encontrar aquela consulta que a gente acabou de registrar” | Clique em **Limpar filtros**. Selecione o médico da consulta ao vivo, a paciente nova da Bia e **Consulta**. Clique em **Filtrar**. |
| “Precisou atender às três condições ao mesmo tempo” | Na linha encontrada, aponte para os valores de **Médico**, **Paciente** e **Tipo**, acompanhando a fala. Mantenha a linha na tela para a edição. |

### 11:45–13:00 · Editar, remover e encerrar
| Quando você disser… | O que fazer |
|---|---|
| “Vou abrir a edição dessa consulta” | Clique em **Editar** na linha encontrada. Em observações, preserve o texto anterior e acrescente “Paciente trouxe exames anteriores.” Clique em **Salvar**. |
| “Abrir os detalhes de novo… observação atualizada” | Localize o atendimento pela paciente e pelo horário. Clique em **Detalhes** e aponte exatamente para a frase acrescentada. |
| “Vou voltar pra lista e remover o diagnóstico” | Clique em **← Voltar à lista**. Na linha da consulta de teste, clique em **Remover**. Confirme a remoção e mostre o resultado na listagem. |
| “O cadastro da paciente continua disponível” | Clique em **← Voltar ao início → Consultar pacientes**. Aponte para o nome da paciente cadastrada pela Bia. |
| “Aqui no MongoDB… aparecem as coleções” | Troque para o terminal preparado. No ambiente Docker do roteiro, execute o comando abaixo. Aponte no resultado para **medico**, **paciente** e **diagnostico** conforme disser os nomes, independentemente da ordem de saída. |
| “Na primeira parte, a Bia cadastrou a paciente… Obrigada, professor!” | Mantenha o resultado do MongoDB visível até o fim da fala. Encerre a gravação. |

**Comando para deixar pronto no terminal da Leandra**
```powershell
docker exec clinica-mongo mongosh clinica-medica --quiet --eval 'db.getCollectionNames()'
```
