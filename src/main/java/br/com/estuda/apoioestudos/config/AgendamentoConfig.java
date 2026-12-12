package br.com.estuda.apoioestudos.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Rotinas agendadas só na instância administrativa (exclusão dos documentos vencidos, R7). */
@Configuration
@Profile("admin & !test")
@EnableScheduling
public class AgendamentoConfig {}
