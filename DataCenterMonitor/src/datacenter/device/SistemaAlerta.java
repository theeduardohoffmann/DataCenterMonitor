package datacenter.device;

import java.util.LinkedList;
import java.util.Queue;

public class SistemaAlerta implements Monitoravel {

    private String nome;
    private boolean ligado;
    private Queue<String> filaAlertas;

    public SistemaAlerta(String nome) {
        this.nome = nome;
        this.ligado = false;
        this.filaAlertas = new LinkedList<>();
    }

    @Override
    public void ligar() {
        ligado = true;
        System.out.println("[" + nome + "] Sistema de alertas LIGADO.");
    }

    @Override
    public void desligar() {
        ligado = false;
        System.out.println("[" + nome + "] Sistema de alertas DESLIGADO.");
    }

    @Override
    public boolean verificarStatus() {
        return ligado;
    }

    public void emitirAlerta(String mensagem) {
        filaAlertas.offer(mensagem);
        System.out.println("  *** ALERTA: " + mensagem + " ***");
    }

    public Queue<String> getFilaAlertas() {
        return filaAlertas;
    }

    public String getNome() {
        return nome;
    }
}
