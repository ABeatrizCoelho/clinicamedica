package br.edu.utfpr.td.tsi.clinica.medica.dominio;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class Endereco {
  public enum Uf {
    AC, AL, AP, AM, BA, CE, DF, ES, GO, MA, MT, MS, MG, PA, PB, PR, PE, PI, RJ, RN, RS, RO, RR, SC, SP, SE, TO
  }

  @NotBlank(message = "Informe o CEP.")
  @Pattern(regexp = "[0-9]{5}-?[0-9]{3}", message = "Informe um CEP com 8 dígitos.")
  private String cep;

  @NotBlank(message = "Informe o logradouro.")
  @Size(max = 150, message = "Use até 150 caracteres.")
  private String logradouro;

  @NotBlank(message = "Informe o número ou S/N.")
  @Size(max = 20, message = "Use até 20 caracteres.")
  private String numero;

  @Size(max = 100, message = "Use até 100 caracteres.")
  private String complemento;

  @NotBlank(message = "Informe o bairro.")
  @Size(max = 100, message = "Use até 100 caracteres.")
  private String bairro;

  @NotBlank(message = "Informe a cidade.")
  @Size(max = 100, message = "Use até 100 caracteres.")
  private String cidade;

  @NotNull(message = "Selecione a UF.")
  private Uf uf;

  public String getCep() { return cep; }
  public void setCep(String cep) { this.cep = cep; }
  public String getLogradouro() { return logradouro; }
  public void setLogradouro(String logradouro) { this.logradouro = logradouro; }
  public String getNumero() { return numero; }
  public void setNumero(String numero) { this.numero = numero; }
  public String getComplemento() { return complemento; }
  public void setComplemento(String complemento) { this.complemento = complemento; }
  public String getBairro() { return bairro; }
  public void setBairro(String bairro) { this.bairro = bairro; }
  public String getCidade() { return cidade; }
  public void setCidade(String cidade) { this.cidade = cidade; }
  public Uf getUf() { return uf; }
  public void setUf(Uf uf) { this.uf = uf; }
}
