package com.montadorpc.conta;

import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.core.convert.support.GenericConversionService;
import org.springframework.core.serializer.support.DeserializingConverter;
import org.springframework.core.serializer.support.SerializationFailedException;
import org.springframework.core.serializer.support.SerializingConverter;
import org.springframework.session.config.SessionRepositoryCustomizer;
import org.springframework.session.jdbc.JdbcIndexedSessionRepository;

/** A sessão vai para o banco como um objeto Java guardado em bytes. */
@Configuration
class SessaoNoBanco {

    /**
     * Depois de uma atualização do site, uma sessão antiga pode não abrir mais. Ela passa a valer
     * como visitante, e a pessoa entra de novo, em vez de ver erro em todas as telas.
     */
    @Bean
    SessionRepositoryCustomizer<JdbcIndexedSessionRepository> sessaoQueNaoAbreViraVisitante() {
        Converter<byte[], Object> abrir = new DeserializingConverter(getClass().getClassLoader());
        GenericConversionService conversor = new GenericConversionService();
        conversor.addConverter(Object.class, byte[].class, new SerializingConverter());
        conversor.addConverter(byte[].class, Object.class, bytes -> {
            try {
                return abrir.convert(bytes);
            } catch (SerializationFailedException e) {
                LoggerFactory.getLogger(SessaoNoBanco.class).warn("Uma sessão antiga não abriu: {}", e.getMessage());
                return null;
            }
        });
        return sessoes -> sessoes.setConversionService(conversor);
    }
}
