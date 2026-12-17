package com.pedrop.biblioteca.usuario;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pedrop.biblioteca.emprestimo.EmprestimoRepository;
import com.pedrop.biblioteca.errors.RecursoNaoEncontradoException;
import com.pedrop.biblioteca.errors.RegraDeNegocioException;
import com.pedrop.biblioteca.emprestimo.StatusEmprestimo;

@Service
@Transactional(readOnly = true)
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final EmprestimoRepository emprestimoRepository;
    UsuarioService(UsuarioRepository usuarioRepository, EmprestimoRepository emprestimoRepository){
        this.usuarioRepository = usuarioRepository;
        this.emprestimoRepository = emprestimoRepository;
    }

    @Transactional
    public UsuarioResponse criar(UsuarioRequest dados){
        String email = dados.email().trim().toLowerCase();

        if(usuarioRepository.existsByEmail(email)){
            throw new RegraDeNegocioException("E-mail já cadastrado");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(dados.nome());
        usuario.setEmail(email);
        usuario.setTipo(dados.tipo());

        Usuario salvo = usuarioRepository.save(usuario);
        return UsuarioResponse.de(salvo);
    }

    @Transactional
    public UsuarioResponse atualizar(Long id, UsuarioRequest dados){
        Usuario usuario = buscarEntidade(id);
        String email = dados.email().trim().toLowerCase();

        if(usuarioRepository.existsByEmailAndIdNot(email, id)){
            throw new RegraDeNegocioException("E-mail já cadastrado");
        }

        usuario.setNome(dados.nome());
        usuario.setEmail(email);
        usuario.setTipo(dados.tipo());

        return UsuarioResponse.de(usuario);
    }

    public List<UsuarioResponse> listar(){
        return usuarioRepository.findAll().stream().map(UsuarioResponse::de).toList();
    }

    public UsuarioResponse buscarPorId(Long id){
        Usuario usuario = buscarEntidade(id);
        return UsuarioResponse.de(usuario);
    }

    @Transactional
    public void desativar(Long id){
        Usuario usuario = buscarEntidade(id);

        if(emprestimoRepository.countByUsuarioIdAndStatusNot(id, StatusEmprestimo.DEVOLVIDO) > 0){
            throw new RegraDeNegocioException("Este usuário não pode ser desativado, pois possui empréstimos");
        }
        usuario.setAtivo(false);
    }

    public void ativar(Long id){
        Usuario usuario = buscarEntidade(id);
        usuario.setAtivo(true);
    }
    private Usuario buscarEntidade(Long id){
        return usuarioRepository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));
    }
}
