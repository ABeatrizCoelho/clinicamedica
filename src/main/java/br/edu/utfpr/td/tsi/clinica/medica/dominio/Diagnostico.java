package br.edu.utfpr.td.tsi.clinica.medica.dominio;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.MongoId;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Document("diagnostico")
public class Diagnostico {
  @MongoId
  private String id;

  @NotBlank(message = "Selecione um médico.")
  private String medicoId;

  @NotBlank(message = "Selecione um paciente.")
  private String pacienteId;

  @NotNull(message = "Informe a data e a hora do atendimento.")
  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
  private LocalDateTime dataHora;

  @NotNull(message = "Selecione o tipo de atendimento.")
  private TipoAtendimento tipoAtendimento;

  @Pattern(regexp = "(?i)[A-Z][0-9]{2}(\\.[0-9])?", message = "Use o formato de um código CID-10, como J06.9.")
  private String cid10;

  @NotBlank(message = "Informe a descrição do diagnóstico.")
  @Size(max = 4000, message = "Use até 4.000 caracteres.")
  private String descricao;

  @NotBlank(message = "Informe os sintomas.")
  @Size(max = 4000, message = "Use até 4.000 caracteres.")
  private String sintomas;

  @NotBlank(message = "Informe os medicamentos ou indique que não houve prescrição.")
  @Size(max = 4000, message = "Use até 4.000 caracteres.")
  private String medicamentos;

  @NotBlank(message = "Informe as observações ou indique que não há observações.")
  @Size(max = 4000, message = "Use até 4.000 caracteres.")
  private String observacoes;

  public String getId() { return id; }
  public void setId(String id) { this.id = id; }
  public String getMedicoId() { return medicoId; }
  public void setMedicoId(String medicoId) { this.medicoId = medicoId; }
  public String getPacienteId() { return pacienteId; }
  public void setPacienteId(String pacienteId) { this.pacienteId = pacienteId; }
  public LocalDateTime getDataHora() { return dataHora; }
  public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }
  public TipoAtendimento getTipoAtendimento() { return tipoAtendimento; }
  public void setTipoAtendimento(TipoAtendimento tipoAtendimento) { this.tipoAtendimento = tipoAtendimento; }
  public String getCid10() { return cid10; }
  public void setCid10(String cid10) { this.cid10 = cid10; }
  public String getDescricao() { return descricao; }
  public void setDescricao(String descricao) { this.descricao = descricao; }
  public String getSintomas() { return sintomas; }
  public void setSintomas(String sintomas) { this.sintomas = sintomas; }
  public String getMedicamentos() { return medicamentos; }
  public void setMedicamentos(String medicamentos) { this.medicamentos = medicamentos; }
  public String getObservacoes() { return observacoes; }
  public void setObservacoes(String observacoes) { this.observacoes = observacoes; }
}
