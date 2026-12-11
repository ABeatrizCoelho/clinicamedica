package br.edu.utfpr.td.tsi.clinica.medica.persistencia;

public class BuscaTextualIndisponivelException extends RuntimeException {
  public BuscaTextualIndisponivelException(Throwable causa) {
    super("A busca por termos está indisponível. Verifique se o Apache Solr está em execução e tente novamente.", causa);
  }
}
