package datacenter.device;

public class SistemaRefrigeracao implements Monitoravel {

    private String nome;
    private boolean ligado;

    public SistemaRefrigeracao(String nome) {
        this.nome = nome;
        this.ligado = false;
    }

    @Override
    public void ligar() {
        ligado = true;
        System.out.println("[" + nome + "] Sistema de refrigeracao LIGADO.");
    }

    @Override
    public void desligar() {
        ligado = false;
        System.out.println("[" + nome + "] Sistema de refrigeracao DESLIGADO.");
    }

    @Override
    public boolean verificarStatus() {
        return ligado;
    }

    public String getNome() {
        return nome;
    }
}
