package br.edu.utfpr.td.tsi.clinica.medica.persistencia;

import br.edu.utfpr.td.tsi.clinica.medica.dominio.Diagnostico;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface DiagnosticoRepository extends MongoRepository<Diagnostico, String> {
  boolean existsByMedicoId(String medicoId);
  boolean existsByPacienteId(String pacienteId);
}
