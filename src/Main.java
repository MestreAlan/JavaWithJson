import br.biblioteca.gerenciadorDados.GerenciadorDados;
import br.biblioteca.livro.Livro;

public class Main {
    public static void main(String[] args) throws Exception {
        String caminho = "banco.json";
        GerenciadorDados gd = new GerenciadorDados(caminho);

        gd.registrarLivroBanco(new Livro("Estruturas de Dados", "Goodrich", 2013, 2));
        gd.registrarLivroBanco(new Livro("Banco de Dados", "Elmasri", 2016, 1));
        gd.registrarLivroBanco(new Livro("Banco de Dados", "Elmasri", 2016, 3));

        Livro ultimo = gd.consultarLivroBanco();
        System.out.println("Último livro cadastrado: " + ultimo);

        System.out.println("Pronto! Verifique o arquivo " + caminho);
    }
}
