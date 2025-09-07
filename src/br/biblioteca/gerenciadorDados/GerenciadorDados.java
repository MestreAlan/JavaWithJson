package br.biblioteca.gerenciadorDados;

import br.biblioteca.livro.Livro;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class GerenciadorDados {
    private final Path dbPath;
    private final Gson gson;

    private static class Database {
        List<Object> USUARIO = new ArrayList<>();
        List<Livro>  LIVRO   = new ArrayList<>();
        List<Object> EMPRESTIMO = new ArrayList<>();
    }

    public GerenciadorDados(String caminhoArquivoJson) throws IOException {
        this.dbPath = Path.of(caminhoArquivoJson);
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        garantirArquivoInicial();
    }

    public synchronized boolean registrarLivroBanco(Livro l) {
        try {
            Database db = carregar();
            for (Livro existente : db.LIVRO) {
                if (igualLivro(existente, l)) {
                    existente.setQuantidade(existente.getQuantidade() + l.getQuantidade());
                    salvar(db);
                    return true;
                }
            }
            db.LIVRO.add(l);
            salvar(db);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public synchronized Livro consultarLivroBanco() {
        try {
            Database db = carregar();
            if (db.LIVRO.isEmpty()) return null;
            return db.LIVRO.get(db.LIVRO.size() - 1);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private boolean igualLivro(Livro a, Livro b) {
        return a.getTitulo().equalsIgnoreCase(b.getTitulo())
            && a.getAutor().equalsIgnoreCase(b.getAutor())
            && a.getAno() == b.getAno();
    }

    private void garantirArquivoInicial() throws IOException {
        if (Files.notExists(dbPath)) {
            Database vazio = new Database();
            String json = gson.toJson(vazio);
            Files.writeString(dbPath, json, StandardCharsets.UTF_8);
        }
    }

    private Database carregar() throws IOException {
        String conteudo = Files.readString(dbPath, StandardCharsets.UTF_8);
        Type tipo = new TypeToken<Database>(){}.getType();
        Database db = gson.fromJson(conteudo, tipo);
        if (db == null) db = new Database();
        if (db.LIVRO == null) db.LIVRO = new ArrayList<>();
        if (db.USUARIO == null) db.USUARIO = new ArrayList<>();
        if (db.EMPRESTIMO == null) db.EMPRESTIMO = new ArrayList<>();
        return db;
    }

    private void salvar(Database db) throws IOException {
        String json = gson.toJson(db);
        Files.writeString(dbPath, json, StandardCharsets.UTF_8);
    }
}
