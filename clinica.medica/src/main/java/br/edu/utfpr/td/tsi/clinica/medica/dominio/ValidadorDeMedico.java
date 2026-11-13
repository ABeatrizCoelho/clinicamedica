package br.edu.utfpr.td.tsi.clinica.medica.dominio;

import br.edu.utfpr.td.tsi.clinica.medica.persistencia.MedicoDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.regex.Pattern;


@Component
public class ValidadorDeMedico {

  private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
  private static final Pattern CRM = Pattern.compile("^\\d{4,7}$");

  @Autowired
  private MedicoDao dao;

  public void normalizar(Medico medico) {
    medico.setNome(medico.getNome() == null ? "" : medico.getNome().trim());
    medico.setEmail(medico.getEmail() == null ? "" : medico.getEmail().trim().toLowerCase());
    medico.setCpf(CpfUtil.somenteDigitos(medico.getCpf()));
    medico.setCrm(medico.getCrm() == null ? "" : medico.getCrm().trim());
    if (medico.getEspecialidades() == null) {
      medico.setEspecialidades(new ArrayList<>());
    } else {
      medico.setEspecialidades(new ArrayList<>(new LinkedHashSet<>(medico.getEspecialidades())));
    }
  }

  /**
   * @param idAtual id do médico em edição (ignorado nas verificações de unicidade); null no cadastro
   * @return mapa campo -> mensagem de erro; vazio quando o médico é válido
   */
  public Map<String, String> validar(Medico medico, String idAtual) {
    Map<String, String> erros = new LinkedHashMap<>();

    if (medico.getNome().isEmpty()) {
      erros.put("nome", "Informe o nome.");
    } else if (medico.getNome().length() < 3 || medico.getNome().length() > 120) {
      erros.put("nome", "O nome deve ter entre 3 e 120 caracteres.");
    }

    if (medico.getEmail().isEmpty()) {
      erros.put("email", "Informe o e-mail.");
    } else if (!EMAIL.matcher(medico.getEmail()).matches()) {
      erros.put("email", "E-mail inválido.");
    } else if (dao.existeEmail(medico.getEmail(), idAtual)) {
      erros.put("email", "Já existe um médico com este e-mail.");
    }

    if (medico.getCpf().isEmpty()) {
      erros.put("cpf", "Informe o CPF.");
    } else if (!CpfUtil.valido(medico.getCpf())) {
      erros.put("cpf", "CPF inválido.");
    } else if (dao.existeCpf(medico.getCpf(), idAtual)) {
      erros.put("cpf", "Já existe um médico com este CPF.");
    }

    if (medico.getCrm().isEmpty()) {
      erros.put("crm", "Informe o CRM.");
    } else if (!CRM.matcher(medico.getCrm()).matches()) {
      erros.put("crm", "O CRM deve ter de 4 a 7 dígitos.");
    } else if (dao.existeCrm(medico.getCrm(), idAtual)) {
      erros.put("crm", "Já existe um médico com este CRM.");
    }

    if (medico.getEspecialidades().isEmpty()) {
      erros.put("especialidades", "Selecione ao menos uma especialidade.");
    }

    return erros;
  }
}
