package datacenter.device;

public class Nobreak implements Monitoravel {

    private String nome;
    private boolean ligado;
    private int bateriaPercent;

    public Nobreak(String nome, int bateriaPercent) {
        this.nome = nome;
        this.bateriaPercent = bateriaPercent;
        this.ligado = false;
    }

    @Override
    public void ligar() {
        ligado = true;
        System.out.println("[" + nome + "] Nobreak LIGADO. Bateria: " + bateriaPercent + "%.");
    }

    @Override
    public void desligar() {
        ligado = false;
        System.out.println("[" + nome + "] Nobreak DESLIGADO.");
    }

    @Override
    public boolean verificarStatus() {
        return ligado;
    }

    public String getNome() {
        return nome;
    }
}
