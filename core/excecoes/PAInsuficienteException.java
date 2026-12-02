package core.excecoes;

public class PAInsuficienteException extends Exception {
    private static final long serialVersionUID = 1L;

    public PAInsuficienteException(int necessario, int disponivel) {
        super("PA insuficiente: a carta custa " + necessario + " PA e você tem " + disponivel + ".");
    }
}
