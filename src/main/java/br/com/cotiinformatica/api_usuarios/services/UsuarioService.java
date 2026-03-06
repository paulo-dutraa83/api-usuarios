package br.com.cotiinformatica.api_usuarios.services;

import br.com.cotiinformatica.api_usuarios.dtos.AutenticarUsuarioRequest;
import br.com.cotiinformatica.api_usuarios.dtos.AutenticarUsuarioResponse;
import br.com.cotiinformatica.api_usuarios.dtos.CriarUsuarioRequest;
import br.com.cotiinformatica.api_usuarios.dtos.CriarUsuarioResponse;
import br.com.cotiinformatica.api_usuarios.entities.Usuario;
import br.com.cotiinformatica.api_usuarios.enums.Perfil;
import br.com.cotiinformatica.api_usuarios.repositories.UsuarioRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.apache.commons.lang3.time.CalendarUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.regex.Pattern;

@Service
public class UsuarioService {

    //Injeção de dependencia
    @Autowired
    private UsuarioRepository usuarioRepository;

    //pegando a chave que mapiei la no application.properties
    @Value("${jwt.secret}")
    private String jwtSecret;

    //Metodo para realizar o serviço de autentificação de usuario
    public AutenticarUsuarioResponse autenticar(AutenticarUsuarioRequest request){

        //Validando os campos para logar
        validarSenha(request.senha());

        //Consultando o usuario no banco de dados
        var usuario = usuarioRepository.findByEmailAndSenha(request.email(), criptografar(request.senha()));

        if(usuario == null) { //Nenhum usuario encontrado
            throw new IllegalArgumentException("Acesso negado. Usuario nao encontrado");
        }

        return new AutenticarUsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPerfil().toString(),
                LocalDateTime.now(),
                gerarToken(usuario.getEmail())
        );

    }

    //Metodo para realizar o serviço de cadstro do usuario
    public CriarUsuarioResponse criar(CriarUsuarioRequest request) {

        //Validando os campos
        validarNome(request.nome());
        validarEmail(request.email());
        validarSenha(request.senha());

        //Criando um objeto da classe Usuario
        var usuario = new Usuario();

        usuario.setNome(request.nome());
        usuario.setEmail(request.email());
        usuario.setSenha(criptografar(request.senha()));
        usuario.setPerfil(Perfil.USUARIO_COMUM);
        usuario.setDataHoraCadastro(LocalDateTime.now());

        //Salvar no banco de dados
        usuarioRepository.save(usuario);

        //Retornar os dados do usuario
        return new CriarUsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPerfil().toString(),
                usuario.getDataHoraCadastro()
        );
    }

    //Metodo privado para validar nome do usuario
    private void validarNome(String nome) {
        //Verificar se o nome esta vazio ou tem menos de 6 caracteres
        if(nome == null || nome.trim().length() < 6) {
            throw new IllegalArgumentException("O nome do usuario é obrigatorio e deve conter pelo menos 6 caracteres.");
        }
    }

    //Metodo privado para validar email do usuario
    private void validarEmail(String email){
        //Verificando se o email não esta vazio
        if(email == null || email.trim().isEmpty()){
            throw new IllegalArgumentException("O email do usuario é obrigatorio.");
        }
        //Verificando se o email ja esta cadastrado no banco de dados
        if(usuarioRepository.findByEmail(email) != null) {
            throw new IllegalArgumentException("O email informado ja esta cadastrado. Tente outro");
        }
    }

    //Metodo privado para validar senha do usuario
    private void validarSenha(String senha){
        //Verificando se a senha não esta vazia
        if(senha == null || senha.trim().isEmpty()) {
            throw new IllegalArgumentException("A senha do usuario é obrigatoria.");
        }

        //Aplicando uma expressão regular (REGEX) para verificar se a senha é forte
        String regex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
        boolean senhaValida = Pattern.matches(regex, senha);

        if (!senhaValida) {
            throw  new IllegalArgumentException("A senha deve ter no mínimo 8 caracteres, incluindo letra maiúscula, minúscula, número e caractere especial.");
        }
    }

    //Metodo utilizado para criptografar a senha
    private String criptografar(String senha) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");

            byte[] hashBytes = md.digest(senha.getBytes());

            // Converter para hexadecimal
            StringBuilder hexString = new StringBuilder();

            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }

            return hexString.toString();

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Erro ao gerar hash SHA-256", e);
        }
    }

    //Metodo para gerar o TOKEN JWT do usuario
    private String gerarToken(String usuario) {

        //Gerando o token jwt
        return Jwts.builder()
                .setSubject(usuario) //identificação do usuário
                .setIssuedAt(new Date()) //data de geração do token
                .signWith(SignatureAlgorithm.HS256, jwtSecret) //Chave para assinatura
                .compact(); //Gerando o token
    }
}