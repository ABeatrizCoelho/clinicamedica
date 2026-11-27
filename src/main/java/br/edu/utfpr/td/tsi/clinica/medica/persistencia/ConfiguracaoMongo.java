package br.edu.utfpr.td.tsi.clinica.medica.persistencia;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;

@Configuration
public class ConfiguracaoMongo {
  @Bean
  MongoCustomConversions datasClinicas() {
    return MongoCustomConversions.create(conversoes -> conversoes.useNativeDriverJavaTimeCodecs());
  }
}
