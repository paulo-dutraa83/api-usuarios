package br.com.cotiinformatica.api_usuarios.dtos;

import java.time.LocalDateTime;
import java.util.UUID;

/*DTO para saida de dados do
serviço de cadastro de usuarios
 */

public record CriarUsuarioResponse(UUID id, String nome, String email, String perfil, LocalDateTime dataHoraCadastro) {



}
