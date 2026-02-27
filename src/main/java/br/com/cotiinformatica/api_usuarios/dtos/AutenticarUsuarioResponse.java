package br.com.cotiinformatica.api_usuarios.dtos;

/*DTO para saida de dados do
serviço de autenticação de usuarios
 */

import java.time.LocalDateTime;
import java.util.UUID;

public record AutenticarUsuarioResponse(UUID id, String nome, String email, String perfil, LocalDateTime dataHoraAcesso, String acessToken) {



}
