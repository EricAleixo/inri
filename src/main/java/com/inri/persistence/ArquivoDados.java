package com.inri.persistence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.inri.exceptions.PersistenciaException;
import com.inri.model.Coordenador;
import com.inri.model.Encontro;
import com.inri.model.Evento;
import com.inri.model.GrupoJovem;
import com.inri.model.Jovem;
import com.inri.model.Participacao;
import com.inri.model.Perfil;
import com.inri.model.Presenca;
import com.inri.model.Responsavel;
import com.inri.model.Usuario;

public class ArquivoDados {

    private static final String CABECALHO = "# INRI dados v1";
    private static final String NULO = "\\N";
    private static final char SEPARADOR = '|';

    private static final Map<String, Integer> CAMPOS = Map.of(
            "COORDENADOR", 5,
            "RESPONSAVEL", 6,
            "JOVEM", 10,
            "PERFIL", 5,
            "GRUPO", 5,
            "ENCONTRO", 8,
            "EVENTO", 6,
            "PRESENCA", 5,
            "PARTICIPACAO", 5);

    private final Path caminho;

    public ArquivoDados(Path caminho) {
        this.caminho = caminho;
    }

    public Path getCaminho() {
        return caminho;
    }

    public boolean existe() {
        return Files.isRegularFile(caminho);
    }

    public void salvar(BaseDados base) throws PersistenciaException {
        Set<String> idsJovens = ids(base.jovens);
        Set<String> idsResp = ids(base.responsaveis);
        Set<String> idsCoord = ids(base.coordenadores);
        Set<String> idsGrupos = new HashSet<>();
        base.grupos.forEach(g -> idsGrupos.add(g.getId()));
        Set<String> idsEncontros = new HashSet<>();
        base.encontros.forEach(e -> idsEncontros.add(e.getId()));
        Set<String> idsEventos = new HashSet<>();
        base.eventos.forEach(e -> idsEventos.add(e.getId()));

        StringBuilder sb = new StringBuilder(CABECALHO).append('\n');

        for (Coordenador c : base.coordenadores) {
            linha(sb, "COORDENADOR", c.getId(), c.getNome(), c.getEmail(), c.getTelefone(), c.getSenha());
        }
        for (Responsavel r : base.responsaveis) {
            linha(sb, "RESPONSAVEL", r.getId(), r.getNome(), r.getEmail(), r.getTelefone(), r.getSenha(),
                    r.getParentesco());
        }
        for (Jovem j : base.jovens) {
            linha(sb, "JOVEM", j.getId(), j.getNome(), j.getEmail(), j.getTelefone(), j.getSenha(),
                    j.getDataNascimento(), j.getEndereco(), j.getSituacao(),
                    j.getResponsavel() != null && idsResp.contains(j.getResponsavel().getId())
                            ? j.getResponsavel().getId() : null,
                    j.getGrupo() != null && idsGrupos.contains(j.getGrupo().getId())
                            ? j.getGrupo().getId() : null);
        }
        List<Usuario> todos = new ArrayList<>();
        todos.addAll(base.coordenadores);
        todos.addAll(base.responsaveis);
        todos.addAll(base.jovens);
        for (Usuario u : todos) {
            Perfil p = u.getPerfil();
            if (p != null) {
                linha(sb, "PERFIL", u.getId(), p.getBiografia(), p.getFotoDePerfil(), p.getLocalizacao(),
                        p.getDataDeNascimento());
            }
        }
        for (GrupoJovem g : base.grupos) {
            linha(sb, "GRUPO", g.getId(), g.getNome(), g.getDescricao(), g.getDataCriacao(),
                    g.getCoordenador() != null && idsCoord.contains(g.getCoordenador().getId())
                            ? g.getCoordenador().getId() : null);
        }
        for (Encontro e : base.encontros) {
            linha(sb, "ENCONTRO", e.getId(), e.getTema(), e.getData(), e.getHorario(), e.getLocal(),
                    e.getDescricao(),
                    e.getGrupo() != null && idsGrupos.contains(e.getGrupo().getId()) ? e.getGrupo().getId() : null,
                    e.getCoordenador() != null && idsCoord.contains(e.getCoordenador().getId())
                            ? e.getCoordenador().getId() : null);
        }
        for (Evento e : base.eventos) {
            linha(sb, "EVENTO", e.getId(), e.getNome(), e.getDescricao(), e.getData(), e.getLocal(), e.getTipo());
        }
        for (Presenca p : base.presencas) {
            if (p.getJovem() != null && idsJovens.contains(p.getJovem().getId())
                    && p.getEncontro() != null && idsEncontros.contains(p.getEncontro().getId())) {
                linha(sb, "PRESENCA", p.getId(), p.getDataRegistro(), p.getStatus(),
                        p.getEncontro().getId(), p.getJovem().getId());
            }
        }
        for (Participacao p : base.participacoes) {
            if (p.getJovem() != null && idsJovens.contains(p.getJovem().getId())
                    && p.getEvento() != null && idsEventos.contains(p.getEvento().getId())) {
                linha(sb, "PARTICIPACAO", p.getId(), p.getDataInscricao(), p.getStatus(),
                        p.getJovem().getId(), p.getEvento().getId());
            }
        }

        gravar(sb.toString());
    }

    public BaseDados carregar() throws PersistenciaException {
        List<String> linhas;
        try {
            linhas = Files.readAllLines(caminho, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PersistenciaException("Não foi possível ler " + caminho + ": " + e.getMessage(), e);
        }

        List<Registro> registros = new ArrayList<>();
        for (int i = 0; i < linhas.size(); i++) {
            String texto = linhas.get(i);
            if (texto.isBlank() || texto.startsWith("#")) {
                continue;
            }
            registros.add(interpretar(texto, i + 1));
        }

        BaseDados base = new BaseDados();
        Map<String, Usuario> usuarios = new HashMap<>();
        Map<String, Coordenador> coordenadores = new HashMap<>();
        Map<String, Responsavel> responsaveis = new HashMap<>();
        Map<String, Jovem> jovens = new HashMap<>();
        Map<String, GrupoJovem> grupos = new HashMap<>();
        Map<String, Encontro> encontros = new HashMap<>();
        Map<String, Evento> eventos = new HashMap<>();

        for (Registro r : registros) {
            String[] f = r.campos;
            switch (r.tipo) {
                case "COORDENADOR" -> {
                    Coordenador c = new Coordenador(f[0], f[1], f[2], f[3], f[4], null,
                            new ArrayList<>(), new ArrayList<>());
                    unico(usuarios, f[0], c, r);
                    coordenadores.put(f[0], c);
                    base.coordenadores.add(c);
                }
                case "RESPONSAVEL" -> {
                    Responsavel resp = new Responsavel(f[0], f[1], f[2], f[3], f[4], null, f[5], new ArrayList<>());
                    unico(usuarios, f[0], resp, r);
                    responsaveis.put(f[0], resp);
                    base.responsaveis.add(resp);
                }
                case "JOVEM" -> {
                    Jovem j = new Jovem(f[0], f[1], f[2], f[3], f[4], null, data(f[5], r), f[6], f[7],
                            null, null, new ArrayList<>(), new ArrayList<>());
                    unico(usuarios, f[0], j, r);
                    jovens.put(f[0], j);
                    base.jovens.add(j);
                }
                case "GRUPO" -> {
                    GrupoJovem g = new GrupoJovem();
                    g.setId(f[0]);
                    g.setNome(f[1]);
                    g.setDescricao(f[2]);
                    g.setDataCriacao(data(f[3], r));
                    g.setJovens(new ArrayList<>());
                    g.setEncontros(new ArrayList<>());
                    unico(grupos, f[0], g, r);
                    base.grupos.add(g);
                }
                case "ENCONTRO" -> {
                    Encontro e = new Encontro();
                    e.setId(f[0]);
                    e.setTema(f[1]);
                    e.setData(data(f[2], r));
                    e.setHorario(f[3]);
                    e.setLocal(f[4]);
                    e.setDescricao(f[5]);
                    e.setPresencas(new ArrayList<>());
                    unico(encontros, f[0], e, r);
                    base.encontros.add(e);
                }
                case "EVENTO" -> {
                    Evento e = new Evento();
                    e.setId(f[0]);
                    e.setNome(f[1]);
                    e.setDescricao(f[2]);
                    e.setData(data(f[3], r));
                    e.setLocal(f[4]);
                    e.setTipo(f[5]);
                    e.setParticipacoes(new ArrayList<>());
                    unico(eventos, f[0], e, r);
                    base.eventos.add(e);
                }
                default -> {
                }
            }
        }

        for (Registro r : registros) {
            String[] f = r.campos;
            switch (r.tipo) {
                case "PERFIL" -> {
                    Usuario u = usuarios.get(f[0]);
                    if (u != null) {
                        u.setPerfil(new Perfil(f[1], f[2], f[3], data(f[4], r)));
                    }
                }
                case "JOVEM" -> {
                    Jovem j = jovens.get(f[0]);
                    Responsavel resp = f[8] == null ? null : responsaveis.get(f[8]);
                    GrupoJovem g = f[9] == null ? null : grupos.get(f[9]);
                    j.setResponsavel(resp);
                    if (resp != null) {
                        resp.getJovens().add(j);
                    }
                    j.setGrupo(g);
                    if (g != null) {
                        g.getJovens().add(j);
                    }
                }
                case "GRUPO" -> {
                    GrupoJovem g = grupos.get(f[0]);
                    Coordenador c = f[4] == null ? null : coordenadores.get(f[4]);
                    g.setCoordenador(c);
                    if (c != null) {
                        c.getGrupos().add(g);
                    }
                }
                case "ENCONTRO" -> {
                    Encontro e = encontros.get(f[0]);
                    GrupoJovem g = f[6] == null ? null : grupos.get(f[6]);
                    Coordenador c = f[7] == null ? null : coordenadores.get(f[7]);
                    e.setGrupo(g);
                    if (g != null) {
                        g.getEncontros().add(e);
                    }
                    e.setCoordenador(c);
                    if (c != null) {
                        c.getEncontros().add(e);
                    }
                }
                case "PRESENCA" -> {
                    Encontro e = f[3] == null ? null : encontros.get(f[3]);
                    Jovem j = f[4] == null ? null : jovens.get(f[4]);
                    if (e != null && j != null) {
                        Presenca p = new Presenca(f[0], data(f[1], r), f[2], e, j);
                        e.getPresencas().add(p);
                        j.getPresencas().add(p);
                        base.presencas.add(p);
                    }
                }
                case "PARTICIPACAO" -> {
                    Jovem j = f[3] == null ? null : jovens.get(f[3]);
                    Evento e = f[4] == null ? null : eventos.get(f[4]);
                    if (j != null && e != null) {
                        Participacao p = new Participacao(f[0], data(f[1], r), f[2], j, e);
                        e.getParticipacoes().add(p);
                        j.getParticipacoes().add(p);
                        base.participacoes.add(p);
                    }
                }
                default -> {
                }
            }
        }
        return base;
    }

    private static final class Registro {
        final String tipo;
        final String[] campos;
        final int numeroLinha;

        Registro(String tipo, String[] campos, int numeroLinha) {
            this.tipo = tipo;
            this.campos = campos;
            this.numeroLinha = numeroLinha;
        }
    }

    private static Registro interpretar(String texto, int numeroLinha) throws PersistenciaException {
        int corte = texto.indexOf(SEPARADOR);
        if (corte < 0) {
            throw new PersistenciaException("Linha " + numeroLinha + " inválida: " + texto);
        }
        String tipo = texto.substring(0, corte);
        Integer esperado = CAMPOS.get(tipo);
        if (esperado == null) {
            throw new PersistenciaException("Linha " + numeroLinha + ": tipo desconhecido '" + tipo + "'.");
        }
        String[] brutos = texto.substring(corte + 1).split("\\|", -1);
        if (brutos.length != esperado) {
            throw new PersistenciaException("Linha " + numeroLinha + ": " + tipo + " deveria ter " + esperado
                    + " campos, mas tem " + brutos.length + ".");
        }
        String[] campos = new String[brutos.length];
        for (int i = 0; i < brutos.length; i++) {
            campos[i] = desescapar(brutos[i]);
        }
        return new Registro(tipo, campos, numeroLinha);
    }

    private static <T> void unico(Map<String, T> mapa, String id, T valor, Registro r) throws PersistenciaException {
        if (id == null || mapa.put(id, valor) != null) {
            throw new PersistenciaException("Linha " + r.numeroLinha + ": id ausente ou repetido em " + r.tipo + ".");
        }
    }

    private static LocalDate data(String texto, Registro r) throws PersistenciaException {
        if (texto == null) {
            return null;
        }
        try {
            return LocalDate.parse(texto);
        } catch (DateTimeParseException e) {
            throw new PersistenciaException("Linha " + r.numeroLinha + ": data inválida '" + texto + "'.", e);
        }
    }

    private static Set<String> ids(List<? extends Usuario> usuarios) {
        Set<String> ids = new HashSet<>();
        usuarios.forEach(u -> ids.add(u.getId()));
        return ids;
    }

    private static void linha(StringBuilder sb, String tipo, Object... campos) {
        sb.append(tipo);
        for (Object campo : campos) {
            sb.append(SEPARADOR).append(escapar(campo == null ? null : campo.toString()));
        }
        sb.append('\n');
    }

    static String escapar(String texto) {
        if (texto == null) {
            return NULO;
        }
        StringBuilder sb = new StringBuilder();
        for (char c : texto.toCharArray()) {
            switch (c) {
                case '\\' -> sb.append("\\\\");
                case '|' -> sb.append("\\p");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }

    static String desescapar(String texto) {
        if (texto.equals(NULO)) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (c == '\\' && i + 1 < texto.length()) {
                char proximo = texto.charAt(++i);
                switch (proximo) {
                    case 'p' -> sb.append('|');
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    default -> sb.append(proximo);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private void gravar(String conteudo) throws PersistenciaException {
        try {
            Path pasta = caminho.toAbsolutePath().getParent();
            Files.createDirectories(pasta);
            Path temporario = pasta.resolve(caminho.getFileName() + ".tmp");
            Files.writeString(temporario, conteudo, StandardCharsets.UTF_8);
            try {
                Files.move(temporario, caminho, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporario, caminho, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new PersistenciaException("Não foi possível salvar " + caminho + ": " + e.getMessage(), e);
        }
    }
}
