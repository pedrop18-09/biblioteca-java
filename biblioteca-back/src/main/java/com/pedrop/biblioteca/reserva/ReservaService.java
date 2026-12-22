package com.pedrop.biblioteca.reserva;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;

import com.pedrop.biblioteca.config.UsuarioAtual;
import com.pedrop.biblioteca.emprestimo.Emprestimo;
import com.pedrop.biblioteca.emprestimo.EmprestimoResponse;
import com.pedrop.biblioteca.emprestimo.EmprestimoService;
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
    private final EmprestimoService emprestimoService;
    private final FilaDeReservas fila;
    private final UsuarioAtual usuarioAtual;
    private static final List<StatusReserva> RESERVAS_ABERTAS = List.of(StatusReserva.NA_FILA, StatusReserva.PRONTA);

    ReservaService(ReservaRepository reservaRepository,  UsuarioRepository usuarioRepository, LivroRepository livroRepository, ExemplarRepository exemplarRepository, EmprestimoService emprestimoService, FilaDeReservas fila, UsuarioAtual usuarioAtual){
        this.reservaRepository = reservaRepository;
        this.usuarioRepository = usuarioRepository;
        this.livroRepository = livroRepository;
        this.exemplarRepository = exemplarRepository;
        this.emprestimoService = emprestimoService;
        this.usuarioAtual = usuarioAtual;
        this.fila = fila;
    }

    @Transactional
    public ReservaResponse criar(ReservaRequest dados){
        Usuario usuario = usuarioRepository.findById(usuarioAtual.id()).orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));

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
        if(reservaRepository.existsByUsuarioIdAndLivroIdAndStatusIn(usuarioAtual.id(), dados.livroId(), RESERVAS_ABERTAS)){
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
        
        verificarDono(reserva);
        return ReservaResponse.de(reserva);
    }

    @Transactional
    public EmprestimoResponse retirar(Long id){
        Reserva reserva = reservaRepository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Reserva não encontrada"));

        if(reserva.getStatus() != StatusReserva.PRONTA){
            throw new RegraDeNegocioException("Só reservas prontas podem ser retiradas");
        }

        if(LocalDate.now().isAfter(reserva.getDataLimiteRetirada())){
            throw new RegraDeNegocioException("Prazo de retirada vencido");
        }

        Usuario usuario = reserva.getUsuario();
        if(!usuario.isAtivo()){
            throw new RegraDeNegocioException("Usuário inativo");
        }

        Emprestimo emprestimo = emprestimoService.registrarEmprestimo(usuario, reserva.getExemplar());
        reserva.setStatus(StatusReserva.ATENDIDA);
        return EmprestimoResponse.de(emprestimo);
    }

    @Transactional
    public void cancelar(Long id){
        Reserva reserva = reservaRepository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Reserva não encontrada"));

        verificarDono(reserva);
        
        if(!RESERVAS_ABERTAS.contains(reserva.getStatus())){
            throw new RegraDeNegocioException("Esta reserva não pode ser cancelada");
        }

        boolean estavaPronta = (reserva.getStatus() == StatusReserva.PRONTA);
        reserva.setStatus(StatusReserva.CANCELADA);
        if(estavaPronta){
            fila.liberar(reserva.getExemplar(), LocalDate.now());
        }
    }

    @Transactional
    public int expirarVencidas(){
        List<Reserva> vencidas = reservaRepository.findByStatusAndDataLimiteRetiradaBefore(StatusReserva.PRONTA, LocalDate.now());

        for (Reserva reserva : vencidas) {
            reserva.setStatus(StatusReserva.EXPIRADA);
            fila.liberar(reserva.getExemplar(), LocalDate.now());
        }

        return vencidas.size();
    }

    public List<ReservaResponse> listarMinhas(){
        return reservaRepository.findByUsuarioId(usuarioAtual.id()).stream().map(ReservaResponse::de).toList();
    }

    private void verificarDono(Reserva reserva){
        if(!usuarioAtual.ehBibliotecario() && !reserva.getUsuario().getId().equals(usuarioAtual.id())){
            throw new AccessDeniedException("Acesso negado");
        }
    }
}
