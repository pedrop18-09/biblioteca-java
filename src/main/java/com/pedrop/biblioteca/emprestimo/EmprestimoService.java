package com.pedrop.biblioteca.emprestimo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pedrop.biblioteca.errors.RecursoNaoEncontradoException;
import com.pedrop.biblioteca.errors.RegraDeNegocioException;
import com.pedrop.biblioteca.exemplar.Exemplar;
import com.pedrop.biblioteca.exemplar.ExemplarRepository;
import com.pedrop.biblioteca.exemplar.StatusExemplar;
import com.pedrop.biblioteca.reserva.Reserva;
import com.pedrop.biblioteca.reserva.ReservaRepository;
import com.pedrop.biblioteca.reserva.StatusReserva;
import com.pedrop.biblioteca.usuario.Usuario;
import com.pedrop.biblioteca.usuario.UsuarioRepository;
import java.math.BigDecimal;

@Service
@Transactional(readOnly = true)
public class EmprestimoService {
    private final EmprestimoRepository emprestimoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ExemplarRepository exemplarRepository;
    private final ReservaRepository reservaRepository;
    private static final int PRAZO_DIAS = 14;
    private static final int LIMITE_EMPRESTIMOS = 3;
    private static final BigDecimal MULTA_POR_DIA = new BigDecimal("1.00");
    private static final int PRAZO_RETIRADA_DIAS = 3;

    EmprestimoService(EmprestimoRepository emprestimoRepository, UsuarioRepository usuarioRepository, ExemplarRepository exemplarRepository, ReservaRepository reservaRepository){
        this.emprestimoRepository = emprestimoRepository;
        this.usuarioRepository = usuarioRepository;
        this.exemplarRepository = exemplarRepository;
        this.reservaRepository = reservaRepository;
    }

    @Transactional
    public EmprestimoResponse criar(EmprestimoRequest dados){
        Usuario usuario = usuarioRepository.findById(dados.usuarioId()).orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));

        if(!usuario.isAtivo()){
            throw new RegraDeNegocioException("O usuário não está ativo pra fazer um empréstimo");
        }

        Exemplar exemplar = exemplarRepository.findById(dados.exemplarId()).orElseThrow(() -> new RecursoNaoEncontradoException("Exemplar não encontrado"));

        if(exemplar.getStatus() != StatusExemplar.DISPONIVEL){
            throw new RegraDeNegocioException("Não se pode fazer empréstimo com um exemplar sendo usado");
        }

        if(emprestimoRepository.countByUsuarioIdAndStatusNot(dados.usuarioId(), StatusEmprestimo.DEVOLVIDO) >= LIMITE_EMPRESTIMOS){
            throw new RegraDeNegocioException("Você não pode fazer outro empréstimo, pois o limite é 3");
        }

        exemplar.setStatus(StatusExemplar.EMPRESTADO);

        LocalDate hoje = LocalDate.now();

        Emprestimo emprestimo = new Emprestimo();
        emprestimo.setUsuario(usuario);
        emprestimo.setExemplar(exemplar);
        emprestimo.setDataEmprestimo(hoje);
        emprestimo.setDataPrevistaDevolucao(hoje.plusDays(PRAZO_DIAS));

        Emprestimo salvo = emprestimoRepository.save(emprestimo);
        return EmprestimoResponse.de(salvo);
    }

    public EmprestimoResponse buscarPorId(Long id){
        Emprestimo emprestimo = emprestimoRepository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Empréstimo não encontrado"));
        return EmprestimoResponse.de(emprestimo);
    }

    public List<EmprestimoResponse> listar(){
        return emprestimoRepository.findAll().stream().map(EmprestimoResponse::de).toList();
    }

    @Transactional
    public EmprestimoResponse devolver(Long id){
        Emprestimo emprestimo = emprestimoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Empréstimo não encontrado"));

        if(emprestimo.getStatus() == StatusEmprestimo.DEVOLVIDO){
            throw new RegraDeNegocioException("Empréstimo já devolvido");
        }

        LocalDate hoje = LocalDate.now();
        emprestimo.setDataDevolucao(hoje);
        emprestimo.setStatus(StatusEmprestimo.DEVOLVIDO);

        long diasAtraso = ChronoUnit.DAYS.between(emprestimo.getDataPrevistaDevolucao(), hoje);
        if(diasAtraso > 0){
            BigDecimal multa = MULTA_POR_DIA.multiply(BigDecimal.valueOf(diasAtraso));
            emprestimo.setMulta(multa);
        }

        Exemplar exemplar = emprestimo.getExemplar();
        Optional<Reserva> proxima = reservaRepository
                .findFirstByLivroIdAndStatusOrderByDataReservaAsc(exemplar.getLivro().getId(), StatusReserva.NA_FILA);

        if(proxima.isPresent()){
            Reserva reserva = proxima.get();
            reserva.setStatus(StatusReserva.PRONTA);
            reserva.setExemplar(exemplar);
            reserva.setDataLimiteRetirada(hoje.plusDays(PRAZO_RETIRADA_DIAS));
            exemplar.setStatus(StatusExemplar.RESERVADO);
        } else {
            exemplar.setStatus(StatusExemplar.DISPONIVEL);
        }

        return EmprestimoResponse.de(emprestimo);
    }

    @Transactional
    public int marcarAtrasados(){
        List<Emprestimo> atrasados = emprestimoRepository.findByStatusAndDataPrevistaDevolucaoBefore(StatusEmprestimo.ATIVO, LocalDate.now());
        for (Emprestimo emprestimo : atrasados) {
            emprestimo.setStatus(StatusEmprestimo.ATRASADO);
        }
        return atrasados.size();
    }

    public List<EmprestimoResponse> listarAtrasados(){
        return emprestimoRepository.findByStatus(StatusEmprestimo.ATRASADO).stream().map(EmprestimoResponse::de).toList();
    }
}
