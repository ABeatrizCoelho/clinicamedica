package br.edu.utfpr.td.tsi.clinica.medica.persistencia;

import br.edu.utfpr.td.tsi.clinica.medica.dominio.Paciente;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PacienteRepository extends MongoRepository<Paciente, String> {
}
