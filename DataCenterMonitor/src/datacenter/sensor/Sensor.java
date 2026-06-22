package datacenter.sensor;

import datacenter.exception.LeituraInvalidaException;

public abstract class Sensor {

    protected String id;
    protected String tipo;
    protected String unidade;
    protected double leituraAtual;
    protected double limiteMinimo;
    protected double limiteMaximo;

    public Sensor(String id, String tipo, String unidade, double limiteMinimo, double limiteMaximo) {
        this.id = id;
        this.tipo = tipo;
        this.unidade = unidade;
        this.limiteMinimo = limiteMinimo;
        this.limiteMaximo = limiteMaximo;
        this.leituraAtual = 0;
    }

    // Cada subclasse implementa sua logica de leitura
    public abstract double lerDado() throws LeituraInvalidaException;

    public boolean verificarAlerta() {
        return leituraAtual > limiteMaximo || leituraAtual < limiteMinimo;
    }

    // Getters
    public String getId() {
        return id;
    }

    public String getTipo() {
        return tipo;
    }

    public String getUnidade() {
        return unidade;
    }

    public double getLeituraAtual() {
        return leituraAtual;
    }

    public double getLimiteMaximo() {
        return limiteMaximo;
    }

    public double getLimiteMinimo() {
        return limiteMinimo;
    }

    @Override
    public String toString() {
        return tipo + " [" + id + "]: " + String.format("%.1f", leituraAtual) + " " + unidade;
    }
}
