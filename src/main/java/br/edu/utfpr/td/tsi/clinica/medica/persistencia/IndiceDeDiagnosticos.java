package br.edu.utfpr.td.tsi.clinica.medica.persistencia;

import br.edu.utfpr.td.tsi.clinica.medica.dominio.Diagnostico;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

@Component
public class IndiceDeDiagnosticos {
  public static final int LIMITE_TERMO = 200;

  private static final Logger log = LoggerFactory.getLogger(IndiceDeDiagnosticos.class);
  private static final int TAMANHO_LOTE = 250;
  private static final String CONSULTA = "{!edismax qf='descricao sintomas medicamentos' q.op=AND uf='-*' v=$termos}";

  private final MongoTemplate mongo;
  private final RestClient solr;
  private boolean precisaReconstruir = true;

  public IndiceDeDiagnosticos(MongoTemplate mongo, @Value("${clinica.solr.url}") String url) {
    this.mongo = mongo;
    HttpClient http = HttpClient.newBuilder()
        .version(HttpClient.Version.HTTP_1_1)
        .connectTimeout(Duration.ofSeconds(2))
        .build();
    JdkClientHttpRequestFactory requisicoes = new JdkClientHttpRequestFactory(http);
    requisicoes.setReadTimeout(Duration.ofSeconds(3));
    this.solr = RestClient.builder().baseUrl(url).requestFactory(requisicoes).build();
  }

  public void atualizar(Diagnostico diagnostico) {
    refletirAlteracao(List.of(documento(diagnostico)));
  }

  public void remover(String id) {
    refletirAlteracao(Map.of("delete", id));
  }

  public List<String> buscarIds(String termo) {
    String termos = termo.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{M}\\p{N}]+", " ").strip();
    if (termos.isEmpty()) {
      return List.of();
    }

    try {
      garantirIndice();
      List<String> ids = new ArrayList<>();
      String cursor = "*";
      while (true) {
        String pagina = cursor;
        Resposta resposta = solr.get().uri(uri -> uri.pathSegment("select")
                .queryParam("q", "{consulta}")
                .queryParam("termos", "{termos}")
                .queryParam("fl", "id")
                .queryParam("sort", "id asc")
                .queryParam("rows", TAMANHO_LOTE)
                .queryParam("wt", "json")
                .queryParam("cursorMark", "{cursor}")
                .build(CONSULTA, termos, pagina))
            .retrieve().body(Resposta.class);
        if (resposta == null || resposta.response() == null || resposta.response().docs() == null
            || resposta.nextCursorMark() == null) {
          throw new RestClientException("Resposta incompleta do Solr.");
        }
        resposta.response().docs().forEach(item -> ids.add(item.id()));
        cursor = resposta.nextCursorMark();
        if (cursor.equals(pagina)) {
          return ids;
        }
      }
    } catch (RestClientException ex) {
      registrarFalha(ex);
      throw new BuscaTextualIndisponivelException(ex);
    }
  }

  private void refletirAlteracao(Object alteracao) {
    // O MongoDB já confirmou a gravação. A próxima busca recupera um índice pendente.
    try {
      enviar(alteracao, true);
    } catch (RestClientException ex) {
      registrarFalha(ex);
    }
  }

  private void garantirIndice() {
    if (!precisaReconstruir) {
      return;
    }

    // Este core é exclusivo do banco de diagnósticos configurado para a aplicação.
    enviar(Map.of("delete", Map.of("query", "*:*")), false);
    Query consulta = new Query().cursorBatchSize(TAMANHO_LOTE);
    consulta.fields().include("id", "descricao", "sintomas", "medicamentos");
    try (var diagnosticos = mongo.stream(consulta, Diagnostico.class)) {
      var registros = diagnosticos.iterator();
      List<Map<String, String>> lote = new ArrayList<>(TAMANHO_LOTE);
      while (registros.hasNext()) {
        lote.add(documento(registros.next()));
        if (lote.size() == TAMANHO_LOTE) {
          enviar(lote, false);
          lote.clear();
        }
      }
      if (!lote.isEmpty()) {
        enviar(lote, false);
      }
    }
    enviar(Map.of("commit", Map.of()), false);
    precisaReconstruir = false;
  }

  private void enviar(Object conteudo, boolean confirmar) {
    solr.post().uri(uri -> uri.pathSegment("update").queryParam("commit", confirmar).build())
        .contentType(MediaType.APPLICATION_JSON)
        .body(conteudo)
        .retrieve().toBodilessEntity();
  }

  private Map<String, String> documento(Diagnostico diagnostico) {
    Map<String, String> campos = new LinkedHashMap<>();
    campos.put("id", diagnostico.getId());
    campos.put("descricao", Objects.toString(diagnostico.getDescricao(), ""));
    campos.put("sintomas", Objects.toString(diagnostico.getSintomas(), ""));
    campos.put("medicamentos", Objects.toString(diagnostico.getMedicamentos(), ""));
    return campos;
  }

  private void registrarFalha(RestClientException ex) {
    precisaReconstruir = true;
    log.warn("Índice de diagnósticos pendente após falha no Solr ({}).", ex.getClass().getSimpleName());
  }

  private record Resposta(Resultados response, String nextCursorMark) {}

  private record Resultados(List<Resultado> docs) {}

  private record Resultado(String id) {}
}
