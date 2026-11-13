package br.edu.utfpr.td.tsi.clinica.medica.persistencia;

import br.edu.utfpr.td.tsi.clinica.medica.dominio.Especialidade;
import br.edu.utfpr.td.tsi.clinica.medica.dominio.Medico;
import br.edu.utfpr.td.tsi.clinica.medica.dominio.ValidacaoException;
import com.mongodb.ErrorCategory;
import com.mongodb.MongoException;
import com.mongodb.MongoWriteException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.CountOptions;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.Sorts;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class MongoDbMedicoDao implements MedicoDao {

  private static final Logger log = LoggerFactory.getLogger(MongoDbMedicoDao.class);

  private final MongoClient mongoClient;
  private final MongoCollection<Document> collection;

  public MongoDbMedicoDao(
      @Value("${mongodb.uri:mongodb://localhost:27017/?serverSelectionTimeoutMS=3000}") String uri,
      @Value("${mongodb.database:clinica-medica}") String banco) {
    this.mongoClient = MongoClients.create(uri);
    this.collection = mongoClient.getDatabase(banco).getCollection("medico");
  }


  @PostConstruct
  void criarIndices() {
    try {
      IndexOptions unico = new IndexOptions().unique(true);
      collection.createIndex(Indexes.ascending("cpf"), unico);
      collection.createIndex(Indexes.ascending("crm"), unico);
      collection.createIndex(Indexes.ascending("email"), unico);
    } catch (MongoException e) {
      log.warn("Não foi possível criar os índices únicos agora: {}", e.getMessage());
    }
  }

  @PreDestroy
  void fechar() {
    mongoClient.close();
  }

  @Override
  public void gravar(Medico medico) {
    try {
      Document doc = toDocument(medico).append("_id", medico.getId());
      collection.insertOne(doc);
    } catch (MongoWriteException e) {
      throw traduzir(e);
    }
  }

  @Override
  public void atualizar(Medico medicoAtualizado) {
    try {
      Bson filtro = Filters.eq("_id", medicoAtualizado.getId());
      Document novo = new Document("$set", toDocument(medicoAtualizado));
      collection.updateOne(filtro, novo);
    } catch (MongoWriteException e) {
      throw traduzir(e);
    }
  }

  @Override
  public boolean remover(String id) {
    return collection.deleteOne(Filters.eq("_id", id)).getDeletedCount() > 0;
  }

  @Override
  public Medico encontrar(String id) {
    Document doc = collection.find(Filters.eq("_id", id)).first();
    return doc != null ? fromDocument(doc) : null;
  }

  @Override
  public List<Medico> listarTodos() {
    List<Medico> lista = new ArrayList<>();
    for (Document doc : collection.find().sort(Sorts.ascending("nome"))) {
      lista.add(fromDocument(doc));
    }
    return lista;
  }

  @Override
  public boolean existeCpf(String cpf, String ignorarId) {
    return existe("cpf", cpf, ignorarId);
  }

  @Override
  public boolean existeCrm(String crm, String ignorarId) {
    return existe("crm", crm, ignorarId);
  }

  @Override
  public boolean existeEmail(String email, String ignorarId) {
    return existe("email", email, ignorarId);
  }

  private boolean existe(String campo, String valor, String ignorarId) {
    Bson filtro = Filters.eq(campo, valor);
    if (ignorarId != null) {
      filtro = Filters.and(filtro, Filters.ne("_id", ignorarId));
    }
    return collection.countDocuments(filtro, new CountOptions().limit(1)) > 0;
  }

  private RuntimeException traduzir(MongoWriteException e) {
    if (e.getError().getCategory() == ErrorCategory.DUPLICATE_KEY) {
      return new ValidacaoException("Já existe um médico com este CPF, CRM ou e-mail.");
    }
    return e;
  }

  private Document toDocument(Medico medico) {
    return new Document()
        .append("nome", medico.getNome())
        .append("email", medico.getEmail())
        .append("cpf", medico.getCpf())
        .append("crm", medico.getCrm())
        .append("especialidades",
            medico.getEspecialidades() != null
                ? medico.getEspecialidades().stream().map(Enum::name).toList()
                : new ArrayList<>());
  }

  private Medico fromDocument(Document doc) {
    Medico medico = new Medico();
    medico.setId(doc.getString("_id"));
    medico.setNome(doc.getString("nome"));
    medico.setEmail(doc.getString("email"));
    medico.setCpf(doc.getString("cpf"));
    medico.setCrm(doc.getString("crm"));

    @SuppressWarnings("unchecked")
    List<String> esp = (List<String>) doc.get("especialidades");
    if (esp != null) {
      medico.setEspecialidades(
          new ArrayList<>(esp.stream().map(Especialidade::valueOf).toList()));
    }
    return medico;
  }
}
