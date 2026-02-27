package br.com.cotiinformatica.api_usuarios.controllers;

import br.com.cotiinformatica.api_usuarios.dtos.CriarUsuarioRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import br.com.cotiinformatica.api_usuarios.services.UsuarioService;

@RestController
@RequestMapping("/api/v1/usuario")
public class UsuarioController {

    //Injeção de dependencia
    @Autowired
    private UsuarioService usuarioService;


    @PostMapping("criar")
    public ResponseEntity<?> criar(@RequestBody CriarUsuarioRequest request) {
        //Enviando os dados para a camada de serviço
        var response = usuarioService.criar(request);
        //Retornar reposta de sucesso (HHTP 200 OK)
        return ResponseEntity.status(201).body(response);
    }

    @PostMapping("autenticar")
    public void autenticar() {
        //TODO implementar
    }

}
