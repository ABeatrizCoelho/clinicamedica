package br.edu.utfpr.td.tsi.clinica.medica.controle;

import br.edu.utfpr.td.tsi.clinica.medica.dominio.Especialidade;
import br.edu.utfpr.td.tsi.clinica.medica.dominio.Medico;
import br.edu.utfpr.td.tsi.clinica.medica.dominio.RegistroClinico;
import br.edu.utfpr.td.tsi.clinica.medica.dominio.RecursoNaoEncontradoException;
import br.edu.utfpr.td.tsi.clinica.medica.dominio.ValidadorDeMedico;
import br.edu.utfpr.td.tsi.clinica.medica.persistencia.MedicoDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Controller
public class MedicoControle {

  @Autowired
  private MedicoDao medicoDao;

  @Autowired
  private ValidadorDeMedico validador;

  @Autowired
  private RegistroClinico registro;


  @GetMapping("/cadastrarMedico")
  public String exibirPaginaCadastroMedico(Model model) {
    prepararFormulario(model, new Medico(), new LinkedHashMap<>());
    return "cadastroMedico";
  }

  @PostMapping("/cadastrarMedico")
  public String receberCadastroMedico(Medico medico, BindingResult binding, Model model) {
    validador.normalizar(medico);
    Map<String, String> erros = validador.validar(medico, null);
    if (binding.hasErrors()) {
      erros.put("especialidades", "Especialidade inválida.");
    }
    if (!erros.isEmpty()) {
      prepararFormulario(model, medico, erros);
      return "cadastroMedico";
    }
    medico.setId(UUID.randomUUID().toString());
    medicoDao.gravar(medico);
    return "cadastroMedicoSucesso";
  }

  @GetMapping("/listarTodosMedicos")
  public String listarTodosMedicos(Model model) {
    model.addAttribute("medicos", medicoDao.listarTodos());
    return "listagemTodosMedicos";
  }


  @GetMapping("/editarMedico")
  public String exibirPaginaEdicaoMedico(@RequestParam String id, Model model) {
    prepararFormulario(model, buscarOuFalhar(id), new LinkedHashMap<>());
    return "editarMedico";
  }

  @PostMapping("/editarMedico")
  public String editarMedico(@RequestParam String id, Medico medico, BindingResult binding,
      Model model, RedirectAttributes redirect) {
    buscarOuFalhar(id);
    medico.setId(id);
    validador.normalizar(medico);
    Map<String, String> erros = validador.validar(medico, id);
    if (binding.hasErrors()) {
      erros.put("especialidades", "Especialidade inválida.");
    }
    if (!erros.isEmpty()) {
      prepararFormulario(model, medico, erros);
      return "editarMedico";
    }
    medicoDao.atualizar(medico);
    redirect.addFlashAttribute("sucesso", "Dados do médico atualizados.");
    return "redirect:/listarTodosMedicos";
  }


  @PostMapping("/removerMedico")
  public String removerMedico(@RequestParam String id, RedirectAttributes redirect) {
    registro.removerMedico(id);
    redirect.addFlashAttribute("sucesso", "Médico removido.");
    return "redirect:/listarTodosMedicos";
  }


  private Medico buscarOuFalhar(String id) {
    Medico medico = medicoDao.encontrar(id);
    if (medico == null) {
      throw new RecursoNaoEncontradoException("Nenhum médico encontrado com o id informado.");
    }
    return medico;
  }

  private void prepararFormulario(Model model, Medico medico, Map<String, String> erros) {
    model.addAttribute("medico", medico);
    model.addAttribute("erros", erros);
    model.addAttribute("especialidades", Especialidade.values());
  }
}
