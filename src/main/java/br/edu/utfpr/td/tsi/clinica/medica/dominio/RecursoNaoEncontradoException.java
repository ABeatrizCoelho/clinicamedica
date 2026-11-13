package br.edu.utfpr.td.tsi.clinica.medica.dominio;

public class RecursoNaoEncontradoException extends RuntimeException {
  public RecursoNaoEncontradoException(String mensagem) {
    super(mensagem);
  }
}
