package datacenter.device;

public class GeradorEnergia implements Monitoravel {

    private String nome;
    private boolean ligado;
    private double capacidadeKVA;

    public GeradorEnergia(String nome, double capacidadeKVA) {
        this.nome = nome;
        this.capacidadeKVA = capacidadeKVA;
        this.ligado = false;
    }

    @Override
    public void ligar() {
        ligado = true;
        System.out.println("[" + nome + "] Gerador de energia LIGADO. Capacidade: " + capacidadeKVA + " KVA.");
    }

    @Override
    public void desligar() {
        ligado = false;
        System.out.println("[" + nome + "] Gerador de energia DESLIGADO.");
    }

    @Override
    public boolean verificarStatus() {
        return ligado;
    }

    public String getNome() {
        return nome;
    }
}
