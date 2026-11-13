package br.edu.utfpr.td.tsi.clinica.medica.dominio;


public class ValidacaoException extends RuntimeException {
  public ValidacaoException(String mensagem) {
    super(mensagem);
  }
}
