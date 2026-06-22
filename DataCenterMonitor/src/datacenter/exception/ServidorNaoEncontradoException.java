package datacenter.exception;

// Lançada quando tentamos buscar um servidor que não existe
public class ServidorNaoEncontradoException extends Exception {

    public ServidorNaoEncontradoException(String ip) {
        super("Servidor com IP " + ip + " nao encontrado.");
    }
}
