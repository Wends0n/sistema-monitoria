package com.lab_programacao.sistema_monitoria.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Sistema de Monitoria API",
                version = "v1",
                description = "API stateless autenticada por JWT. Faça login e informe o access token em Authorize como Bearer.",
                contact = @Contact(name = "Equipe do Sistema de Monitoria")),
        tags = {
                @Tag(name = "Autenticação e perfil", description = "Cadastro, login, perfil e recuperação de senha."),
                @Tag(name = "Usuários", description = "Consulta de usuários e habilitação de professores."),
                @Tag(name = "Disciplinas", description = "Consulta e gerenciamento de disciplinas."),
                @Tag(name = "Turmas", description = "Criação, consulta e gerenciamento de turmas."),
                @Tag(name = "Encontros", description = "Agendamento e gerenciamento de encontros das turmas."),
                @Tag(name = "Participações", description = "Vínculos de alunos e monitores às turmas.")
        })
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP,
        scheme = "bearer", bearerFormat = "JWT",
        description = "Informe somente o JWT retornado por POST /api/auth/login.")
public class OpenApiConfig {
}
