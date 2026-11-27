package br.edu.utfpr.td.tsi.clinica.medica.dominio;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.MongoId;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Document("paciente")
public class Paciente {
  @MongoId
  private String id;

  @NotBlank(message = "Informe o nome.")
  @Size(min = 3, max = 120, message = "Informe um nome de 3 a 120 caracteres.")
  private String nome;

  @NotBlank(message = "Informe o e-mail.")
  @Email(message = "Informe um e-mail válido.")
  @Size(max = 254, message = "Use até 254 caracteres.")
  private String email;

  @NotBlank(message = "Informe o CPF.")
  @Pattern(regexp = "[0-9]{11}|[0-9]{3}\\.[0-9]{3}\\.[0-9]{3}-[0-9]{2}", message = "Informe um CPF válido.")
  private String cpf;

  @NotNull(message = "Informe a data de nascimento.")
  @PastOrPresent(message = "A data de nascimento não pode ser futura.")
  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
  private LocalDate dataNascimento;

  @NotBlank(message = "Informe o telefone.")
  @Pattern(regexp = "\\+?(?:[ .()-]*[0-9]){10,13}[ .()-]*",
      message = "Informe um telefone com DDD.")
  @Size(max = 20, message = "Use até 20 caracteres.")
  private String telefone;

  @Valid
  @NotNull(message = "Informe o endereço.")
  private Endereco endereco = new Endereco();

  public String getId() { return id; }
  public void setId(String id) { this.id = id; }
  public String getNome() { return nome; }
  public void setNome(String nome) { this.nome = nome; }
  public String getEmail() { return email; }
  public void setEmail(String email) { this.email = email; }
  public String getCpf() { return cpf; }
  public void setCpf(String cpf) { this.cpf = cpf; }
  public LocalDate getDataNascimento() { return dataNascimento; }
  public void setDataNascimento(LocalDate dataNascimento) { this.dataNascimento = dataNascimento; }
  public String getTelefone() { return telefone; }
  public void setTelefone(String telefone) { this.telefone = telefone; }
  public Endereco getEndereco() { return endereco; }
  public void setEndereco(Endereco endereco) { this.endereco = endereco; }
}
