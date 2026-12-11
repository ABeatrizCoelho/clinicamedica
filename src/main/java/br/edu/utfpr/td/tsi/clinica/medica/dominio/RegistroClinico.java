package br.edu.utfpr.td.tsi.clinica.medica.dominio;

import br.edu.utfpr.td.tsi.clinica.medica.persistencia.ConsultaDeDiagnosticos;
import br.edu.utfpr.td.tsi.clinica.medica.persistencia.DiagnosticoRepository;
import br.edu.utfpr.td.tsi.clinica.medica.persistencia.IndiceDeDiagnosticos;
import br.edu.utfpr.td.tsi.clinica.medica.persistencia.MedicoDao;
import br.edu.utfpr.td.tsi.clinica.medica.persistencia.PacienteRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class RegistroClinico {
  private final MedicoDao medicos;
  private final PacienteRepository pacientes;
  private final DiagnosticoRepository diagnosticos;
  private final ConsultaDeDiagnosticos consulta;
  private final IndiceDeDiagnosticos indice;
  private final MongoTemplate mongo;
  private boolean indiceCpfCriado;

  public RegistroClinico(MedicoDao medicos, PacienteRepository pacientes,
      DiagnosticoRepository diagnosticos, MongoTemplate mongo, ConsultaDeDiagnosticos consulta,
      IndiceDeDiagnosticos indice) {
    this.medicos = medicos;
    this.pacientes = pacientes;
    this.diagnosticos = diagnosticos;
    this.mongo = mongo;
    this.consulta = consulta;
    this.indice = indice;
  }

  public List<Paciente> listarPacientes() {
    return pacientes.findAll(Sort.by("nome", "id"));
  }

  public Paciente buscarPaciente(String id) {
    return pacientes.findById(id).orElseThrow(
        () -> new RecursoNaoEncontradoException("Paciente não encontrado."));
  }

  public Diagnostico buscarDiagnostico(String id) {
    return diagnosticos.findById(id).orElseThrow(
        () -> new RecursoNaoEncontradoException("Diagnóstico não encontrado."));
  }

  public synchronized List<Diagnostico> listarDiagnosticos(String medicoId, String pacienteId,
      TipoAtendimento tipo, String termo) {
    List<String> ids = termo.isEmpty() ? null : indice.buscarIds(termo);
    return consulta.listar(medicoId, pacienteId, tipo, ids);
  }

  public synchronized void salvarPaciente(String id, Paciente paciente) {
    String cpf = CpfUtil.somenteDigitos(paciente.getCpf());
    if (!CpfUtil.valido(cpf)) {
      throw new ValidacaoException("CPF inválido.");
    }
    paciente.setCpf(cpf);
    paciente.setEmail(paciente.getEmail().toLowerCase(Locale.ROOT));
    Endereco endereco = paciente.getEndereco();
    endereco.setCep(endereco.getCep().replace("-", ""));

    if (!indiceCpfCriado) {
      mongo.indexOps(Paciente.class).createIndex(new Index().on("cpf", Sort.Direction.ASC).unique());
      indiceCpfCriado = true;
    }

    try {
      if (id == null) {
        paciente.setId(UUID.randomUUID().toString());
        pacientes.insert(paciente);
      } else {
        buscarPaciente(id);
        paciente.setId(id);
        pacientes.save(paciente);
      }
    } catch (DuplicateKeyException ex) {
      throw new ValidacaoException("Já existe um paciente com este CPF.");
    }
  }

  // A verificação dos vínculos e a gravação/exclusão usam o mesmo bloqueio no servidor.
  public synchronized void salvarDiagnostico(String id, Diagnostico diagnostico) {
    if (medicos.encontrar(diagnostico.getMedicoId()) == null) {
      throw new ValidacaoException("O médico selecionado não está mais cadastrado.");
    }
    if (!pacientes.existsById(diagnostico.getPacienteId())) {
      throw new ValidacaoException("O paciente selecionado não está mais cadastrado.");
    }
    if (diagnostico.getCid10() != null) {
      diagnostico.setCid10(diagnostico.getCid10().toUpperCase(Locale.ROOT));
    }

    if (id == null) {
      diagnostico.setId(UUID.randomUUID().toString());
      diagnosticos.insert(diagnostico);
    } else {
      buscarDiagnostico(id);
      diagnostico.setId(id);
      diagnosticos.save(diagnostico);
    }
    indice.atualizar(diagnostico);
  }

  public synchronized void removerDiagnostico(String id) {
    buscarDiagnostico(id);
    diagnosticos.deleteById(id);
    indice.remover(id);
  }

  public synchronized void removerPaciente(String id) {
    buscarPaciente(id);
    if (diagnosticos.existsByPacienteId(id)) {
      throw new ValidacaoException("O paciente possui diagnósticos vinculados. Altere ou remova esses registros antes de excluir o paciente.");
    }
    pacientes.deleteById(id);
  }

  public synchronized void removerMedico(String id) {
    if (diagnosticos.existsByMedicoId(id)) {
      throw new ValidacaoException("O médico possui diagnósticos vinculados. Altere ou remova esses registros antes de excluir o médico.");
    }
    if (!medicos.remover(id)) {
      throw new RecursoNaoEncontradoException("O médico já foi removido ou não existe.");
    }
  }
}
