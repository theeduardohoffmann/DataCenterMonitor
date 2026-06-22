package datacenter.exception;

// Lançada quando um sensor produz um valor fora dos limites
public class LeituraInvalidaException extends Exception {

    public LeituraInvalidaException(String mensagem) {
        super(mensagem);
    }
}
