package core.excecoes;

public class DeckVazioException extends Exception {
    private static final long serialVersionUID = 1L;

    public DeckVazioException() {
        super("O baralho está vazio!");
    }
}
