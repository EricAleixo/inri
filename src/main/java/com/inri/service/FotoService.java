package com.inri.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;

import com.inri.exceptions.DadosInvalidosException;

public class FotoService {

    public static final List<String> EXTENSOES = List.of("png", "jpg", "jpeg", "gif", "bmp");
    private static final long TAMANHO_MAXIMO = 5L * 1024 * 1024;

    private final Path pasta = Path.of(System.getProperty("user.home"), ".inri", "fotos");

    public String salvar(File origem, String idUsuario) throws DadosInvalidosException {
        if (origem == null || !origem.isFile()) {
            throw new DadosInvalidosException("Arquivo de imagem não encontrado.");
        }
        String nome = origem.getName().toLowerCase(Locale.ROOT);
        String extensao = nome.contains(".") ? nome.substring(nome.lastIndexOf('.') + 1) : "";
        if (!EXTENSOES.contains(extensao)) {
            throw new DadosInvalidosException("Formato não suportado. Use PNG, JPG, GIF ou BMP.");
        }
        if (origem.length() > TAMANHO_MAXIMO) {
            throw new DadosInvalidosException("A imagem deve ter no máximo 5 MB.");
        }
        try {
            Files.createDirectories(pasta);
            remover(idUsuario);
            Path destino = pasta.resolve(idUsuario + "." + extensao);
            Files.copy(origem.toPath(), destino, StandardCopyOption.REPLACE_EXISTING);
            return destino.toUri().toString();
        } catch (IOException e) {
            throw new DadosInvalidosException("Não foi possível salvar a imagem: " + e.getMessage());
        }
    }

    public void remover(String idUsuario) throws IOException {
        for (String ext : EXTENSOES) {
            Files.deleteIfExists(pasta.resolve(idUsuario + "." + ext));
        }
    }
}
