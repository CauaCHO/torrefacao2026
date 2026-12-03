package com.curso.torrefacao.seguranca;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AutenticacaoService {
    private final JdbcClient banco;
    private final BCryptPasswordEncoder senhas;
    private final JwtEncoder emissor;
    private final SecureRandom aleatorio = new SecureRandom();
    private final String hashDummy;

    public AutenticacaoService(JdbcClient banco, BCryptPasswordEncoder senhas, JwtEncoder emissor) {
        this.banco = banco;
        this.senhas = senhas;
        this.emissor = emissor;
        this.hashDummy = senhas.encode(UUID.randomUUID().toString());
    }

    @Bean
    ApplicationRunner administradorInicial(@Value("${INITIAL_ADMIN_LOGIN:}") String login,
                                          @Value("${INITIAL_ADMIN_PASSWORD:}") String senha) {
        return args -> {
            if (!login.isBlank() && !senha.isBlank()) {
                criarConta(login, senha, "ADMIN", true);
            }
        };
    }

    @Transactional
    public void cadastrarOperador(String login, String senha) {
        criarConta(login, senha, "OPERADOR", false);
    }

    private void criarConta(String login, String senha, String perfil, boolean inicial) {
        verificarSenha(senha);
        if (senha.length() < 12 || login.strip().isBlank() || login.strip().length() > 100) {
            throw new IllegalArgumentException("Login inválido ou senha com menos de 12 caracteres");
        }
        String sql = """
                insert into conta_acesso (login, senha_hash, perfil) values (:login, :senha, :perfil)
                """;
        if (inicial) {
            sql += " on conflict (login) do nothing";
        }
        banco.sql(sql).param("login", normalizar(login)).param("senha", senhas.encode(senha))
                .param("perfil", perfil).update();
    }

    @Transactional(noRollbackFor = CredenciaisInvalidas.class)
    public Tokens login(String login, String senha) {
        verificarSenha(senha);
        var conta = banco.sql("""
                select * from conta_acesso where login = :login for update
                """).param("login", normalizar(login)).query(this::lerConta).optional();
        var agora = OffsetDateTime.now(ZoneOffset.UTC);
        boolean valida = senhas.matches(senha, conta.map(Conta::hash).orElse(hashDummy));
        if (conta.isEmpty()) {
            auditar("LOGIN_RECUSADO", null);
            throw new CredenciaisInvalidas();
        }
        var c = conta.get();
        if (c.bloqueadaAte() != null && c.bloqueadaAte().isAfter(agora)) {
            auditar("LOGIN_BLOQUEADO", c.id());
            throw new CredenciaisInvalidas();
        }
        if (!valida) {
            int falhas = c.bloqueadaAte() == null ? c.falhas() + 1 : 1;
            atualizarFalhas(c.id(), falhas, falhas >= 5 ? agora.plusMinutes(5) : null);
            auditar("LOGIN_RECUSADO", c.id());
            throw new CredenciaisInvalidas();
        }
        atualizarFalhas(c.id(), 0, null);
        auditar("LOGIN_ACEITO", c.id());
        return emitir(c, UUID.randomUUID(), agora, agora.plusDays(7));
    }

    @Transactional(noRollbackFor = CredenciaisInvalidas.class)
    public Tokens renovar(String token) {
        var sessao = sessaoBloqueada(token);
        if (sessao.consumida()) {
            revogarFamilia(sessao.familia());
            auditar("REFRESH_REUTILIZADO", sessao.contaId());
            throw new CredenciaisInvalidas();
        }
        var agora = OffsetDateTime.now(ZoneOffset.UTC);
        if (sessao.revogada() || !sessao.expiraEm().isAfter(agora)) {
            throw new CredenciaisInvalidas();
        }
        banco.sql("update sessao_refresh set consumida = true where token_hash = :hash")
                .param("hash", digest(token)).update();
        var conta = banco.sql("select * from conta_acesso where id = :id").param("id", sessao.contaId())
                .query(this::lerConta).single();
        auditar("REFRESH_ROTACIONADO", conta.id());
        return emitir(conta, sessao.familia(), agora, sessao.limiteEm());
    }

    @Transactional
    public void sair(String token) {
        var sessao = sessaoBloqueada(token);
        revogarFamilia(sessao.familia());
        auditar("SESSAO_REVOGADA", sessao.contaId());
    }

    public List<Evento> auditoria() {
        return banco.sql("""
                select id, ocorrido_em, evento, conta_id from auditoria_autenticacao
                order by id desc limit 100
                """).query((rs, n) -> new Evento(rs.getLong("id"),
                rs.getObject("ocorrido_em", OffsetDateTime.class), rs.getString("evento"),
                rs.getObject("conta_id", Long.class))).list();
    }

    private Sessao sessaoBloqueada(String token) {
        String hash = digest(token);
        var contaId = banco.sql("select conta_id from sessao_refresh where token_hash = :hash")
                .param("hash", hash).query(Long.class).optional().orElseThrow(CredenciaisInvalidas::new);
        // Serializa operações da mesma conta antes de ler o estado atualizado da sessão.
        banco.sql("select id from conta_acesso where id = :id for update")
                .param("id", contaId).query(Long.class).single();
        return banco.sql("select * from sessao_refresh where token_hash = :hash").param("hash", hash)
                .query((rs, n) -> new Sessao(rs.getObject("familia", UUID.class), contaId,
                        rs.getObject("expira_em", OffsetDateTime.class),
                        rs.getObject("limite_em", OffsetDateTime.class),
                        rs.getBoolean("consumida"), rs.getBoolean("revogada"))).single();
    }

    private Tokens emitir(Conta conta, UUID familia, OffsetDateTime agora, OffsetDateTime limite) {
        byte[] bytes = new byte[32];
        aleatorio.nextBytes(bytes);
        String refresh = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        OffsetDateTime inatividade = agora.plusDays(1);
        banco.sql("""
                insert into sessao_refresh (token_hash, familia, conta_id, expira_em, limite_em)
                values (:hash, :familia, :conta, :expira, :limite)
                """).param("hash", digest(refresh)).param("familia", familia).param("conta", conta.id())
                .param("expira", inatividade.isBefore(limite) ? inatividade : limite)
                .param("limite", limite).update();

        var claims = JwtClaimsSet.builder().issuer("torrefacao2026").subject(conta.id().toString())
                .issuedAt(agora.toInstant()).expiresAt(agora.plusMinutes(5).toInstant())
                .claim("scope", conta.perfil()).claim("sid", familia.toString()).build();
        String access = emissor.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),
                claims)).getTokenValue();
        return new Tokens(access, refresh, "Bearer", 300);
    }

    private void revogarFamilia(UUID familia) {
        banco.sql("update sessao_refresh set revogada = true where familia = :familia")
                .param("familia", familia).update();
    }

    private void atualizarFalhas(long id, int falhas, OffsetDateTime ate) {
        banco.sql("update conta_acesso set falhas = :falhas, bloqueada_ate = :ate where id = :id")
                .param("falhas", falhas).param("ate", ate, java.sql.Types.TIMESTAMP_WITH_TIMEZONE)
                .param("id", id).update();
    }

    private void auditar(String evento, Long id) {
        banco.sql("insert into auditoria_autenticacao (evento, conta_id) values (:evento, :id)")
                .param("evento", evento).param("id", id, java.sql.Types.BIGINT).update();
    }

    private Conta lerConta(java.sql.ResultSet rs, int linha) throws java.sql.SQLException {
        return new Conta(rs.getLong("id"), rs.getString("senha_hash"), rs.getString("perfil"),
                rs.getInt("falhas"), rs.getObject("bloqueada_ate", OffsetDateTime.class));
    }

    private static String digest(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String normalizar(String login) {
        return login.strip().toLowerCase(Locale.ROOT);
    }

    private static void verificarSenha(String senha) {
        if (senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Senha excede 72 bytes");
        }
    }

    private record Conta(Long id, String hash, String perfil, int falhas, OffsetDateTime bloqueadaAte) {}
    private record Sessao(UUID familia, long contaId, OffsetDateTime expiraEm, OffsetDateTime limiteEm,
                          boolean consumida, boolean revogada) {}
    public record Tokens(String accessToken, String refreshToken, String tokenType, int expiresIn) {}
    public record Evento(long id, OffsetDateTime ocorridoEm, String evento, Long contaId) {}
    static class CredenciaisInvalidas extends ResponseStatusException {
        CredenciaisInvalidas() {
            super(HttpStatus.UNAUTHORIZED, "Credenciais ou sessão inválidas");
        }
    }
}
