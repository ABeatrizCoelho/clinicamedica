package br.edu.utfpr.td.tsi.clinica.medica.controle;

import br.edu.utfpr.td.tsi.clinica.medica.dominio.RecursoNaoEncontradoException;
import br.edu.utfpr.td.tsi.clinica.medica.dominio.ValidacaoException;
import com.mongodb.MongoException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;


@ControllerAdvice
public class TratadorDeExcecoes {

  private static final Logger log = LoggerFactory.getLogger(TratadorDeExcecoes.class);

  @ExceptionHandler(RecursoNaoEncontradoException.class)
  @ResponseStatus(HttpStatus.NOT_FOUND)
  public ModelAndView naoEncontrado(RecursoNaoEncontradoException ex) {
    return erro("Registro não encontrado", ex.getMessage());
  }

  @ExceptionHandler(NoResourceFoundException.class)
  @ResponseStatus(HttpStatus.NOT_FOUND)
  public ModelAndView paginaInexistente(NoResourceFoundException ex) {
    return erro("Página não encontrada", "O endereço acessado não existe.");
  }

  @ExceptionHandler(MissingServletRequestParameterException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ModelAndView requisicaoInvalida(MissingServletRequestParameterException ex) {
    return erro("Requisição inválida", "Faltou informar o parâmetro '" + ex.getParameterName() + "'.");
  }

  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ModelAndView parametroInvalido(MethodArgumentTypeMismatchException ex) {
    return erro("Requisição inválida", "O valor informado para " + ex.getName() + " é inválido.");
  }

  @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
  @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
  public ModelAndView metodoInvalido() {
    return erro("Método não permitido", "Use os botões da listagem para realizar essa operação.");
  }

  @ExceptionHandler(ValidacaoException.class)
  @ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
  public ModelAndView validacao(ValidacaoException ex) {
    return erro("Operação não permitida", ex.getMessage());
  }

  @ExceptionHandler({MongoException.class, DataAccessException.class})
  @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
  public ModelAndView bancoDeDados(RuntimeException ex) {
    log.error("Falha de acesso ao MongoDB", ex);
    return erro("Banco de dados indisponível",
        "Não foi possível acessar o MongoDB. Verifique se o serviço está em execução e tente novamente.");
  }

  @ExceptionHandler(Exception.class)
  @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
  public ModelAndView generico(Exception ex) {
    log.error("Erro inesperado", ex);
    return erro("Erro inesperado", "Ocorreu um erro inesperado. Tente novamente em instantes.");
  }

  private ModelAndView erro(String titulo, String mensagem) {
    ModelAndView mv = new ModelAndView("erro");
    mv.addObject("titulo", titulo);
    mv.addObject("mensagem", mensagem);
    return mv;
  }
}
