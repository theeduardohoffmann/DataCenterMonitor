package datacenter.sensor;

import datacenter.exception.LeituraInvalidaException;

public class SensorMemoria extends Sensor {

    public SensorMemoria(String id) {
        super(id, "Memoria", "%", 0, 85);
    }

    @Override
    public double lerDado() throws LeituraInvalidaException {
        // Simula uso de memoria entre 20% e 95%
        leituraAtual = 20 + (Math.random() * 75);

        if (leituraAtual < 0) {
            throw new LeituraInvalidaException("Leitura de memoria invalida: " + leituraAtual);
        }

        return leituraAtual;
    }
}
