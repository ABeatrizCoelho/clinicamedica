package br.edu.utfpr.td.tsi.clinica.medica.persistencia;

import br.edu.utfpr.td.tsi.clinica.medica.dominio.Medico;

import java.util.List;


public interface MedicoDao {

  void gravar(Medico medico);

  void atualizar(Medico medico);

  /* @return true se um médico foi removido */
  boolean remover(String id);

  /* @return o médico ou null se não existir */
  Medico encontrar(String id);

  List<Medico> listarTodos();

  /* @param ignorarId id a desconsiderar (usado na edição); pode ser null */
  boolean existeCpf(String cpf, String ignorarId);

  boolean existeCrm(String crm, String ignorarId);

  boolean existeEmail(String email, String ignorarId);
}
