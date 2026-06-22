package datacenter.sensor;

import datacenter.exception.LeituraInvalidaException;

public class SensorTemperatura extends Sensor {

    public SensorTemperatura(String id) {
        super(id, "Temperatura", "C", 10, 70);
    }

    @Override
    public double lerDado() throws LeituraInvalidaException {
        // Simula temperatura entre 30°C e 80°C
        leituraAtual = 30 + (Math.random() * 50);

        if (leituraAtual < 0) {
            throw new LeituraInvalidaException("Leitura de temperatura invalida: " + leituraAtual);
        }

        return leituraAtual;
    }
}
