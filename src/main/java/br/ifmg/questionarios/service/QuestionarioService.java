package br.ifmg.questionarios.service;

import br.ifmg.questionarios.dto.AlunoResponseDTO;
import br.ifmg.questionarios.dto.AlternativaRequestDTO;
import br.ifmg.questionarios.dto.EnvioQuestionarioResponseDTO;
import br.ifmg.questionarios.dto.EstatisticaPerguntaResponseDTO;
import br.ifmg.questionarios.dto.EstatisticaQuestionarioResponseDTO;
import br.ifmg.questionarios.dto.PerguntaRequestDTO;
import br.ifmg.questionarios.dto.QuestionarioAcessoResponseDTO;
import br.ifmg.questionarios.dto.QuestionarioRequestDTO;
import br.ifmg.questionarios.dto.QuestionarioResponseDTO;
import br.ifmg.questionarios.dto.ResponderQuestionarioRequestDTO;
import br.ifmg.questionarios.dto.RespostaAlunoResponseDTO;
import br.ifmg.questionarios.dto.RespostasResponseDTO;
import br.ifmg.questionarios.dto.ResultadoResponseDTO;
import br.ifmg.questionarios.entity.Alternativa;
import br.ifmg.questionarios.entity.Aluno;
import br.ifmg.questionarios.entity.Pergunta;
import br.ifmg.questionarios.entity.Professor;
import br.ifmg.questionarios.entity.Questionario;
import br.ifmg.questionarios.entity.RespostaAluno;
import br.ifmg.questionarios.entity.TokenAcesso;
import br.ifmg.questionarios.exception.BusinessException;
import br.ifmg.questionarios.exception.ResourceNotFoundException;
import br.ifmg.questionarios.exception.TokenAcessoException;
import br.ifmg.questionarios.repository.QuestionarioRepository;
import br.ifmg.questionarios.repository.RespostaAlunoRepository;
import br.ifmg.questionarios.repository.TokenAcessoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class QuestionarioService {

    private final QuestionarioRepository questionarioRepository;
    private final TokenAcessoRepository tokenAcessoRepository;
    private final RespostaAlunoRepository respostaAlunoRepository;
    private final ProfessorService professorService;
    private final AlunoService alunoService;
    private final EmailQuestionarioService emailQuestionarioService;

    @Value("${app.frontend-base-url}")
    private String frontendBaseUrl;

    public QuestionarioService(QuestionarioRepository questionarioRepository,
                               TokenAcessoRepository tokenAcessoRepository,
                               RespostaAlunoRepository respostaAlunoRepository,
                               ProfessorService professorService,
                               AlunoService alunoService,
                               EmailQuestionarioService emailQuestionarioService) {
        this.questionarioRepository = questionarioRepository;
        this.tokenAcessoRepository = tokenAcessoRepository;
        this.respostaAlunoRepository = respostaAlunoRepository;
        this.professorService = professorService;
        this.alunoService = alunoService;
        this.emailQuestionarioService = emailQuestionarioService;
    }

    @Transactional
    public QuestionarioResponseDTO criar(QuestionarioRequestDTO request, String professorEmail) {
        Professor professor = professorService.buscarPorEmail(professorEmail);

        Questionario questionario = new Questionario();
        questionario.setTitulo(request.titulo());
        questionario.setDescricao(request.descricao());
        questionario.setTempoValidadeTokenEmMinutos(request.tempoValidadeTokenEmMinutos());
        questionario.setProfessor(professor);

        request.perguntasSeguras().forEach(perguntaRequest ->
                questionario.addPergunta(criarPergunta(perguntaRequest))
        );

        return new QuestionarioResponseDTO(questionarioRepository.save(questionario));
    }

    @Transactional(readOnly = true)
    public List<QuestionarioResponseDTO> listar(String professorEmail) {
        Professor professor = professorService.buscarPorEmail(professorEmail);
        return questionarioRepository.findByProfessorIdOrderByDataCriacaoDesc(professor.getId())
                .stream()
                .map(QuestionarioResponseDTO::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public QuestionarioResponseDTO buscarPorId(Long id, String professorEmail) {
        Questionario questionario = buscarQuestionarioDoProfessor(id, professorEmail);
        return new QuestionarioResponseDTO(questionario);
    }

    @Transactional
    public QuestionarioResponseDTO adicionarPergunta(Long questionarioId, PerguntaRequestDTO request, String professorEmail) {
        Questionario questionario = buscarQuestionarioDoProfessor(questionarioId, professorEmail);
        questionario.addPergunta(criarPergunta(request));
        return new QuestionarioResponseDTO(questionarioRepository.save(questionario));
    }

    @Transactional
    public EnvioQuestionarioResponseDTO enviarParaAluno(Long questionarioId, Long alunoId, String professorEmail) {
        Questionario questionario = buscarQuestionarioDoProfessor(questionarioId, professorEmail);
        if (questionario.getPerguntas().isEmpty()) {
            throw new BusinessException("Questionario precisa possuir ao menos uma pergunta antes do envio");
        }

        Aluno aluno = alunoService.buscarEntidadePorId(alunoId);
        TokenAcesso tokenAcesso = new TokenAcesso();
        tokenAcesso.setToken(gerarTokenUnico());
        tokenAcesso.setAluno(aluno);
        tokenAcesso.setQuestionario(questionario);
        tokenAcesso.setDataExpiracao(LocalDateTime.now().plusMinutes(questionario.getTempoValidadeTokenEmMinutos()));
        tokenAcesso.setUsado(false);

        TokenAcesso salvo = tokenAcessoRepository.save(tokenAcesso);
        String link = montarLink(salvo.getToken());
        emailQuestionarioService.enviarLink(salvo, link);

        return new EnvioQuestionarioResponseDTO(salvo, link);
    }

    @Transactional(readOnly = true)
    public QuestionarioAcessoResponseDTO acessarPorToken(String token) {
        TokenAcesso tokenAcesso = validarTokenParaUso(token);
        return new QuestionarioAcessoResponseDTO(tokenAcesso);
    }

    @Transactional
    public ResultadoResponseDTO responder(String token, ResponderQuestionarioRequestDTO request) {
        TokenAcesso tokenAcesso = validarTokenParaUso(token);
        Questionario questionario = tokenAcesso.getQuestionario();

        Map<Long, Long> respostasRecebidas = indexarRespostas(request);
        validarQuantidadeDeRespostas(questionario, respostasRecebidas);

        List<RespostaAluno> respostas = questionario.getPerguntas().stream()
                .map(pergunta -> criarResposta(tokenAcesso, pergunta, respostasRecebidas.get(pergunta.getId())))
                .toList();

        respostaAlunoRepository.saveAll(respostas);
        tokenAcesso.setUsado(true);

        return montarResultado(tokenAcesso, respostas);
    }

    @Transactional(readOnly = true)
    public ResultadoResponseDTO resultado(String token) {
        TokenAcesso tokenAcesso = buscarToken(token);
        List<RespostaAluno> respostas = respostasDoToken(tokenAcesso);
        return montarResultado(tokenAcesso, respostas);
    }

    @Transactional(readOnly = true)
    public RespostasResponseDTO respostas(String token) {
        TokenAcesso tokenAcesso = buscarToken(token);
        List<RespostaAlunoResponseDTO> respostas = respostasDoToken(tokenAcesso).stream()
                .map(RespostaAlunoResponseDTO::new)
                .toList();

        return new RespostasResponseDTO(
                tokenAcesso.getToken(),
                new AlunoResponseDTO(tokenAcesso.getAluno()),
                tokenAcesso.getQuestionario().getId(),
                tokenAcesso.getQuestionario().getTitulo(),
                respostas
        );
    }

    @Transactional(readOnly = true)
    public EstatisticaQuestionarioResponseDTO estatisticas(Long questionarioId, String professorEmail) {
        Questionario questionario = buscarQuestionarioDoProfessor(questionarioId, professorEmail);
        return montarEstatisticas(questionario);
    }

    @Transactional(readOnly = true)
    public EstatisticaQuestionarioResponseDTO estatisticasPorToken(String token) {
        TokenAcesso tokenAcesso = buscarToken(token);
        respostasDoToken(tokenAcesso);
        return montarEstatisticas(tokenAcesso.getQuestionario());
    }

    private EstatisticaQuestionarioResponseDTO montarEstatisticas(Questionario questionario) {
        List<RespostaAluno> respostas = respostaAlunoRepository.findByQuestionarioId(questionario.getId());

        long totalRespondidos = respostas.stream()
                .map(resposta -> resposta.getTokenAcesso().getId())
                .distinct()
                .count();

        List<EstatisticaPerguntaResponseDTO> perguntas = questionario.getPerguntas().stream()
                .map(pergunta -> estatisticaDaPergunta(pergunta, respostas))
                .toList();

        return new EstatisticaQuestionarioResponseDTO(
                questionario.getId(),
                questionario.getTitulo(),
                totalRespondidos,
                perguntas
        );
    }

    private Questionario buscarQuestionarioDoProfessor(Long id, String professorEmail) {
        Questionario questionario = questionarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Questionario nao encontrado"));

        if (!questionario.getProfessor().getEmail().equals(professorEmail)) {
            throw new BusinessException("Questionario nao pertence ao professor autenticado");
        }
        return questionario;
    }

    private Pergunta criarPergunta(PerguntaRequestDTO request) {
        Pergunta pergunta = new Pergunta();
        pergunta.setEnunciado(request.enunciado());
        pergunta.setTipo(request.tipo());
        pergunta.setPontuacao(request.pontuacao());

        request.alternativas().forEach(alternativaRequest ->
                pergunta.addAlternativa(criarAlternativa(alternativaRequest))
        );

        if (!pergunta.possuiAlternativaCorreta()) {
            throw new BusinessException("Cada pergunta deve possuir pelo menos uma alternativa correta");
        }

        return pergunta;
    }

    private Alternativa criarAlternativa(AlternativaRequestDTO request) {
        Alternativa alternativa = new Alternativa();
        alternativa.setTexto(request.texto());
        alternativa.setCorreta(Boolean.TRUE.equals(request.correta()));
        return alternativa;
    }

    private TokenAcesso buscarToken(String token) {
        return tokenAcessoRepository.findByToken(token)
                .orElseThrow(() -> new TokenAcessoException("Token inexistente ou invalido"));
    }

    private TokenAcesso validarTokenParaUso(String token) {
        TokenAcesso tokenAcesso = buscarToken(token);
        if (tokenAcesso.estaExpirado()) {
            throw new TokenAcessoException("Token expirado");
        }
        if (tokenAcesso.isUsado()) {
            throw new TokenAcessoException("Token ja utilizado");
        }
        return tokenAcesso;
    }

    private Map<Long, Long> indexarRespostas(ResponderQuestionarioRequestDTO request) {
        Map<Long, Long> respostas = new HashMap<>();
        Set<Long> perguntasRepetidas = new HashSet<>();

        request.respostas().forEach(resposta -> {
            if (respostas.containsKey(resposta.perguntaId())) {
                perguntasRepetidas.add(resposta.perguntaId());
            }
            respostas.put(resposta.perguntaId(), resposta.alternativaId());
        });

        if (!perguntasRepetidas.isEmpty()) {
            throw new BusinessException("Nao envie mais de uma resposta para a mesma pergunta");
        }

        return respostas;
    }

    private void validarQuantidadeDeRespostas(Questionario questionario, Map<Long, Long> respostasRecebidas) {
        Set<Long> idsPerguntas = questionario.getPerguntas().stream()
                .map(Pergunta::getId)
                .collect(HashSet::new, HashSet::add, HashSet::addAll);

        if (!idsPerguntas.equals(respostasRecebidas.keySet())) {
            throw new BusinessException("Todas as perguntas do questionario devem ser respondidas, sem perguntas extras");
        }
    }

    private RespostaAluno criarResposta(TokenAcesso tokenAcesso, Pergunta pergunta, Long alternativaId) {
        Alternativa alternativa = pergunta.getAlternativas().stream()
                .filter(item -> item.getId().equals(alternativaId))
                .findFirst()
                .orElseThrow(() -> new BusinessException("Alternativa nao pertence a pergunta informada"));

        RespostaAluno resposta = new RespostaAluno();
        resposta.setAluno(tokenAcesso.getAluno());
        resposta.setQuestionario(tokenAcesso.getQuestionario());
        resposta.setPergunta(pergunta);
        resposta.setAlternativaEscolhida(alternativa);
        resposta.setTokenAcesso(tokenAcesso);
        resposta.setCorreta(alternativa.isCorreta());
        return resposta;
    }

    private ResultadoResponseDTO montarResultado(TokenAcesso tokenAcesso, List<RespostaAluno> respostas) {
        BigDecimal notaFinal = respostas.stream()
                .filter(RespostaAluno::isCorreta)
                .map(resposta -> resposta.getPergunta().getPontuacao())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal pontuacaoMaxima = tokenAcesso.getQuestionario().getPerguntas().stream()
                .map(Pergunta::getPontuacao)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long acertos = respostas.stream().filter(RespostaAluno::isCorreta).count();
        long erros = respostas.stream().filter(resposta -> !resposta.isCorreta()).count();

        return new ResultadoResponseDTO(
                tokenAcesso.getToken(),
                new AlunoResponseDTO(tokenAcesso.getAluno()),
                tokenAcesso.getQuestionario().getId(),
                tokenAcesso.getQuestionario().getTitulo(),
                notaFinal,
                pontuacaoMaxima,
                acertos,
                erros
        );
    }

    private List<RespostaAluno> respostasDoToken(TokenAcesso tokenAcesso) {
        List<RespostaAluno> respostas = respostaAlunoRepository.findByTokenAcesso(tokenAcesso);
        if (respostas.isEmpty()) {
            throw new TokenAcessoException("Questionario ainda nao foi respondido por este token");
        }
        return respostas;
    }

    private EstatisticaPerguntaResponseDTO estatisticaDaPergunta(Pergunta pergunta, List<RespostaAluno> respostas) {
        long corretas = respostas.stream()
                .filter(resposta -> resposta.getPergunta().getId().equals(pergunta.getId()))
                .filter(RespostaAluno::isCorreta)
                .count();

        long incorretas = respostas.stream()
                .filter(resposta -> resposta.getPergunta().getId().equals(pergunta.getId()))
                .filter(resposta -> !resposta.isCorreta())
                .count();

        long total = corretas + incorretas;
        BigDecimal percentualAcertos = percentual(corretas, total);
        BigDecimal percentualErros = percentual(incorretas, total);

        return new EstatisticaPerguntaResponseDTO(
                pergunta.getId(),
                pergunta.getEnunciado(),
                corretas,
                incorretas,
                percentualAcertos,
                percentualErros
        );
    }

    private BigDecimal percentual(long valor, long total) {
        if (total == 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.valueOf(valor)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
    }

    private String gerarTokenUnico() {
        String token;
        do {
            token = UUID.randomUUID().toString();
        } while (tokenAcessoRepository.existsByToken(token));
        return token;
    }

    private String montarLink(String token) {
        return frontendBaseUrl.endsWith("/") ? frontendBaseUrl + token : frontendBaseUrl + "/" + token;
    }
}
