package com.pedrop.biblioteca.usuario;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pedrop.biblioteca.errors.RecursoNaoEncontradoException;
import com.pedrop.biblioteca.errors.RegraDeNegocioException;

@Service
@Transactional(readOnly = true)
public class UsuarioService {
    private final UsuarioRepository repository;

    UsuarioService(UsuarioRepository repository){
        this.repository = repository;
    }

    @Transactional
    public UsuarioResponse criar(UsuarioRequest dados){
        String email = dados.email().trim().toLowerCase();

        if(repository.existsByEmail(email)){
            throw new RegraDeNegocioException("E-mail já cadastrado");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(dados.nome());
        usuario.setEmail(email);
        usuario.setTipo(dados.tipo());

        Usuario salvo = repository.save(usuario);
        return UsuarioResponse.de(salvo);
    }

    @Transactional
    public UsuarioResponse atualizar(Long id, UsuarioRequest dados){
        Usuario usuario = buscarEntidade(id);
        String email = dados.email().trim().toLowerCase();

        if(repository.existsByEmailAndIdNot(email, id)){
            throw new RegraDeNegocioException("E-mail já cadastrado");
        }

        usuario.setNome(dados.nome());
        usuario.setEmail(email);
        usuario.setTipo(dados.tipo());

        return UsuarioResponse.de(usuario);
    }

    public List<UsuarioResponse> listar(){
        return repository.findAll().stream().map(UsuarioResponse::de).toList();
    }

    public UsuarioResponse buscarPorId(Long id){
        Usuario usuario = buscarEntidade(id);
        return UsuarioResponse.de(usuario);
    }

    @Transactional
    public void desativar(Long id){
        Usuario usuario = buscarEntidade(id);

        usuario.setAtivo(false);
    }

    private Usuario buscarEntidade(Long id){
        return repository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));
    }
}
