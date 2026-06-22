package datacenter.sensor;

import datacenter.exception.LeituraInvalidaException;

public class SensorCPU extends Sensor {

    public SensorCPU(String id) {
        super(id, "CPU", "%", 0, 90);
    }

    @Override
    public double lerDado() throws LeituraInvalidaException {
        // Simula uso de CPU entre 10% e 100%
        leituraAtual = 10 + (Math.random() * 90);

        if (leituraAtual < 0) {
            throw new LeituraInvalidaException("Leitura de CPU invalida: " + leituraAtual);
        }

        return leituraAtual;
    }
}
