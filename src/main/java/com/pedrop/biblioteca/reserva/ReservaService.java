package com.pedrop.biblioteca.reserva;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pedrop.biblioteca.errors.RecursoNaoEncontradoException;
import com.pedrop.biblioteca.errors.RegraDeNegocioException;
import com.pedrop.biblioteca.exemplar.ExemplarRepository;
import com.pedrop.biblioteca.exemplar.StatusExemplar;
import com.pedrop.biblioteca.livro.Livro;
import com.pedrop.biblioteca.livro.LivroRepository;
import com.pedrop.biblioteca.usuario.Usuario;
import com.pedrop.biblioteca.usuario.UsuarioRepository;

@Service
@Transactional(readOnly = true)
public class ReservaService {
    private final ReservaRepository reservaRepository;
    private  final UsuarioRepository usuarioRepository;
    private final LivroRepository livroRepository;
    private final ExemplarRepository exemplarRepository;
    private static final List<StatusReserva> RESERVAS_ABERTAS = List.of(StatusReserva.NA_FILA, StatusReserva.PRONTA);

    ReservaService(ReservaRepository reservaRepository,  UsuarioRepository usuarioRepository, LivroRepository livroRepository, ExemplarRepository exemplarRepository){
        this.reservaRepository = reservaRepository;
        this.usuarioRepository = usuarioRepository;
        this.livroRepository = livroRepository;
        this.exemplarRepository = exemplarRepository;
    }

    @Transactional
    public ReservaResponse criar(ReservaRequest dados){
        Usuario usuario = usuarioRepository.findById(dados.usuarioId()).orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));

        if(!usuario.isAtivo()){
            throw new RegraDeNegocioException("Usuário inativo");
        }

        Livro livro = livroRepository.findById(dados.livroId()).orElseThrow(() -> new RecursoNaoEncontradoException("Livro não encontrado"));

        if(!exemplarRepository.existsByLivroId(dados.livroId())){
            throw new RegraDeNegocioException("Livro sem exemplares");
        }
        if(exemplarRepository.existsByLivroIdAndStatus(dados.livroId(), StatusExemplar.DISPONIVEL)){
            throw new RegraDeNegocioException("Há exemplar disponível, faça o empréstimo");
        }
        if(reservaRepository.existsByUsuarioIdAndLivroIdAndStatusIn(dados.usuarioId(), dados.livroId(), RESERVAS_ABERTAS)){
            throw new RegraDeNegocioException("Você já tem um reserva em andamento pra este livro");
        }

        Reserva reserva = new Reserva();
        reserva.setUsuario(usuario);
        reserva.setLivro(livro);
        reserva.setDataReserva(LocalDateTime.now());

        Reserva salva = reservaRepository.save(reserva);
        return ReservaResponse.de(salva);
    }

    public List<ReservaResponse> listar(){
        return reservaRepository.findAll().stream().map((ReservaResponse::de)).toList();
    }

    public ReservaResponse buscarPorId(Long id){
        Reserva reserva = reservaRepository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Reserva não encontrada"));
        return ReservaResponse.de(reserva);
    }
}
