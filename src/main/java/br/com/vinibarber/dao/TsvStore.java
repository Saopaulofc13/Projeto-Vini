package br.com.vinibarber.dao;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

final class TsvStore {
    private final Path path;
    TsvStore(Path path) { this.path=path; }
    List<String[]> read() {
        try {
            if (!Files.exists(path)) return new ArrayList<>();
            List<String[]> rows = new ArrayList<>();
            for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) rows.add(Arrays.stream(line.split("\t", -1)).map(TsvStore::decode).toArray(String[]::new));
            return rows;
        } catch (IOException e) { throw new IllegalStateException("Não foi possível ler os dados.", e); }
    }
    void write(List<String[]> rows) {
        try {
            Files.createDirectories(path.getParent());
            List<String> lines = rows.stream().map(row -> String.join("\t", Arrays.stream(row).map(TsvStore::encode).toList())).toList();
            Files.write(path, lines, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) { throw new IllegalStateException("Não foi possível salvar os dados.", e); }
    }
    private static String encode(String s) { return Base64.getUrlEncoder().withoutPadding().encodeToString(s.getBytes(StandardCharsets.UTF_8)); }
    private static String decode(String s) { return new String(Base64.getUrlDecoder().decode(s), StandardCharsets.UTF_8); }
}
