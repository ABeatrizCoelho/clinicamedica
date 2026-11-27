package br.edu.utfpr.td.tsi.clinica.medica.controle;

import br.edu.utfpr.td.tsi.clinica.medica.dominio.Endereco;
import br.edu.utfpr.td.tsi.clinica.medica.dominio.Paciente;
import br.edu.utfpr.td.tsi.clinica.medica.dominio.RegistroClinico;
import br.edu.utfpr.td.tsi.clinica.medica.dominio.ValidacaoException;
import jakarta.validation.Valid;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PacienteControle {
  private final RegistroClinico registro;

  public PacienteControle(RegistroClinico registro) {
    this.registro = registro;
  }

  @InitBinder("paciente")
  void configurarFormulario(WebDataBinder binder) {
    binder.setAllowedFields("nome", "email", "cpf", "dataNascimento", "telefone", "endereco.cep",
        "endereco.logradouro", "endereco.numero", "endereco.complemento", "endereco.bairro",
        "endereco.cidade", "endereco.uf");
    binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
  }

  @GetMapping("/cadastrarPaciente")
  public String exibirCadastro(Model model) {
    model.addAttribute("paciente", new Paciente());
    return formulario(model, null);
  }

  @PostMapping("/cadastrarPaciente")
  public String cadastrar(@Valid @ModelAttribute Paciente paciente, BindingResult erros,
      Model model, RedirectAttributes redirect) {
    return salvar(null, paciente, erros, model, redirect);
  }

  @GetMapping("/listarTodosPacientes")
  public String listar(Model model) {
    model.addAttribute("pacientes", registro.listarPacientes());
    return "listagemTodosPacientes";
  }

  @GetMapping("/editarPaciente")
  public String exibirEdicao(@RequestParam String id, Model model) {
    model.addAttribute("paciente", registro.buscarPaciente(id));
    return formulario(model, id);
  }

  @PostMapping("/editarPaciente")
  public String editar(@RequestParam String id, @Valid @ModelAttribute Paciente paciente,
      BindingResult erros, Model model, RedirectAttributes redirect) {
    return salvar(id, paciente, erros, model, redirect);
  }

  @PostMapping("/removerPaciente")
  public String remover(@RequestParam String id, RedirectAttributes redirect) {
    registro.removerPaciente(id);
    redirect.addFlashAttribute("sucesso", "Paciente removido.");
    return "redirect:/listarTodosPacientes";
  }

  private String salvar(String id, Paciente paciente, BindingResult erros, Model model,
      RedirectAttributes redirect) {
    if (erros.hasErrors()) {
      return formulario(model, id);
    }
    try {
      registro.salvarPaciente(id, paciente);
    } catch (ValidacaoException ex) {
      erros.rejectValue("cpf", "cpf.invalido", ex.getMessage());
      return formulario(model, id);
    }
    redirect.addFlashAttribute("sucesso", id == null ? "Paciente cadastrado." : "Dados do paciente atualizados.");
    return "redirect:/listarTodosPacientes";
  }

  private String formulario(Model model, String id) {
    model.addAttribute("idEdicao", id);
    model.addAttribute("ufs", Endereco.Uf.values());
    return "formularioPaciente";
  }
}
