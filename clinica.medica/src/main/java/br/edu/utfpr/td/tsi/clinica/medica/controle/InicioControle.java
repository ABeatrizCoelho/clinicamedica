package br.edu.utfpr.td.tsi.clinica.medica.controle;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioControle {

  @GetMapping("/")
  public String exibirPaginaInicial() {
    return "index";
  }
}
