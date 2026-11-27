package br.edu.utfpr.td.tsi.clinica.medica.persistencia;

import br.edu.utfpr.td.tsi.clinica.medica.dominio.Diagnostico;
import br.edu.utfpr.td.tsi.clinica.medica.dominio.TipoAtendimento;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ConsultaDeDiagnosticos {
  private final MongoTemplate mongo;

  public ConsultaDeDiagnosticos(MongoTemplate mongo) {
    this.mongo = mongo;
  }

  public List<Diagnostico> listar(String medicoId, String pacienteId, TipoAtendimento tipo) {
    Query consulta = new Query().with(Sort.by(Sort.Direction.DESC, "dataHora", "id"));
    if (medicoId != null && !medicoId.isBlank()) {
      consulta.addCriteria(Criteria.where("medicoId").is(medicoId));
    }
    if (pacienteId != null && !pacienteId.isBlank()) {
      consulta.addCriteria(Criteria.where("pacienteId").is(pacienteId));
    }
    if (tipo != null) {
      consulta.addCriteria(Criteria.where("tipoAtendimento").is(tipo));
    }
    return mongo.find(consulta, Diagnostico.class);
  }
}
