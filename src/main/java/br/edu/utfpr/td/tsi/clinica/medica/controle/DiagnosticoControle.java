package br.edu.utfpr.td.tsi.clinica.medica.controle;

import br.edu.utfpr.td.tsi.clinica.medica.dominio.Diagnostico;
import br.edu.utfpr.td.tsi.clinica.medica.dominio.Medico;
import br.edu.utfpr.td.tsi.clinica.medica.dominio.Paciente;
import br.edu.utfpr.td.tsi.clinica.medica.dominio.RegistroClinico;
import br.edu.utfpr.td.tsi.clinica.medica.dominio.TipoAtendimento;
import br.edu.utfpr.td.tsi.clinica.medica.dominio.ValidacaoException;
import br.edu.utfpr.td.tsi.clinica.medica.persistencia.BuscaTextualIndisponivelException;
import br.edu.utfpr.td.tsi.clinica.medica.persistencia.IndiceDeDiagnosticos;
import br.edu.utfpr.td.tsi.clinica.medica.persistencia.MedicoDao;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.http.HttpStatus;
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

import java.util.List;
import java.util.stream.Collectors;

@Controller
public class DiagnosticoControle {
  private final RegistroClinico registro;
  private final MedicoDao medicos;

  public DiagnosticoControle(RegistroClinico registro, MedicoDao medicos) {
    this.registro = registro;
    this.medicos = medicos;
  }

  @InitBinder("diagnostico")
  void configurarFormulario(WebDataBinder binder) {
    binder.setAllowedFields("medicoId", "pacienteId", "dataHora", "tipoAtendimento", "cid10",
        "descricao", "sintomas", "medicamentos", "observacoes");
    binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
  }

  @GetMapping("/cadastrarDiagnostico")
  public String exibirCadastro(Model model) {
    model.addAttribute("diagnostico", new Diagnostico());
    return formulario(model, null);
  }

  @PostMapping("/cadastrarDiagnostico")
  public String cadastrar(@Valid @ModelAttribute Diagnostico diagnostico, BindingResult erros,
      Model model, RedirectAttributes redirect) {
    return salvar(null, diagnostico, erros, model, redirect);
  }

  @GetMapping("/listarTodosDiagnosticos")
  public String listar(@RequestParam(required = false) String medicoId,
      @RequestParam(required = false) String pacienteId,
      @RequestParam(required = false) TipoAtendimento tipo,
      @RequestParam(defaultValue = "") String termo, Model model, HttpServletResponse resposta) {
    termo = termo.strip();
    List<Medico> listaMedicos = medicos.listarTodos();
    List<Paciente> listaPacientes = registro.listarPacientes();
    model.addAttribute("medicos", listaMedicos);
    model.addAttribute("pacientes", listaPacientes);
    model.addAttribute("tipos", TipoAtendimento.values());
    model.addAttribute("nomesMedicos", listaMedicos.stream()
        .collect(Collectors.toMap(Medico::getId, Medico::getNome)));
    model.addAttribute("nomesPacientes", listaPacientes.stream()
        .collect(Collectors.toMap(Paciente::getId, Paciente::getNome)));
    model.addAttribute("diagnosticos", List.of());
    int limite = IndiceDeDiagnosticos.LIMITE_TERMO;
    if (termo.length() > limite) {
      resposta.setStatus(HttpStatus.BAD_REQUEST.value());
      model.addAttribute("erroBusca", "Use até " + limite + " caracteres na busca por termos.");
    } else {
      try {
        model.addAttribute("diagnosticos", registro.listarDiagnosticos(medicoId, pacienteId, tipo, termo));
      } catch (BuscaTextualIndisponivelException ex) {
        resposta.setStatus(HttpStatus.SERVICE_UNAVAILABLE.value());
        model.addAttribute("erroBusca", ex.getMessage());
      }
    }
    model.addAttribute("termo", termo);
    model.addAttribute("limiteTermo", limite);
    model.addAttribute("medicoId", medicoId);
    model.addAttribute("pacienteId", pacienteId);
    model.addAttribute("tipo", tipo);
    model.addAttribute("filtrado", (medicoId != null && !medicoId.isBlank())
        || (pacienteId != null && !pacienteId.isBlank()) || tipo != null || !termo.isEmpty());
    return "listagemTodosDiagnosticos";
  }

  @GetMapping("/detalharDiagnostico")
  public String detalhar(@RequestParam String id, Model model) {
    Diagnostico diagnostico = registro.buscarDiagnostico(id);
    model.addAttribute("diagnostico", diagnostico);
    model.addAttribute("medico", medicos.encontrar(diagnostico.getMedicoId()));
    model.addAttribute("paciente", registro.buscarPaciente(diagnostico.getPacienteId()));
    return "detalheDiagnostico";
  }

  @GetMapping("/editarDiagnostico")
  public String exibirEdicao(@RequestParam String id, Model model) {
    model.addAttribute("diagnostico", registro.buscarDiagnostico(id));
    return formulario(model, id);
  }

  @PostMapping("/editarDiagnostico")
  public String editar(@RequestParam String id, @Valid @ModelAttribute Diagnostico diagnostico,
      BindingResult erros, Model model, RedirectAttributes redirect) {
    return salvar(id, diagnostico, erros, model, redirect);
  }

  @PostMapping("/removerDiagnostico")
  public String remover(@RequestParam String id, RedirectAttributes redirect) {
    registro.removerDiagnostico(id);
    redirect.addFlashAttribute("sucesso", "Diagnóstico removido.");
    return "redirect:/listarTodosDiagnosticos";
  }

  private String salvar(String id, Diagnostico diagnostico, BindingResult erros, Model model,
      RedirectAttributes redirect) {
    if (erros.hasErrors()) {
      return formulario(model, id);
    }
    try {
      registro.salvarDiagnostico(id, diagnostico);
    } catch (ValidacaoException ex) {
      erros.reject("vinculo.invalido", ex.getMessage());
      return formulario(model, id);
    }
    redirect.addFlashAttribute("sucesso", id == null ? "Diagnóstico registrado." : "Diagnóstico atualizado.");
    return "redirect:/listarTodosDiagnosticos";
  }

  private String formulario(Model model, String id) {
    model.addAttribute("idEdicao", id);
    model.addAttribute("medicos", medicos.listarTodos());
    model.addAttribute("pacientes", registro.listarPacientes());
    model.addAttribute("tipos", TipoAtendimento.values());
    return "formularioDiagnostico";
  }
}
