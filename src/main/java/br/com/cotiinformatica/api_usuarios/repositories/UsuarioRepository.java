package br.com.cotiinformatica.api_usuarios.repositories;

import br.com.cotiinformatica.api_usuarios.entities.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {

    /*Metodo para consultar os dados de um
     usuario atraves do email para verificar
     se o usuario ja existe*/
    @Query("""
            SELECT u FROM Usuario u
            WHERE u.email = :email
            """)
    Usuario findByEmail(@Param("email") String email);

    /*
        Método para consultar 1 usuario no banco de dados
        atraves do email e da senha informados
    */
    @Query("""
            SELECT u FROM Usuario u
            WHERE u.email = :email
            AND u.senha = :senha
            """)
    Usuario findByEmailAndSenha(@Param("email") String email, @Param("senha") String senha);


}
