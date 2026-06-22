package datacenter.sensor;

import datacenter.exception.LeituraInvalidaException;

public class SensorEnergia extends Sensor {

    public SensorEnergia(String id) {
        super(id, "Energia", "W", 50, 400);
    }

    @Override
    public double lerDado() throws LeituraInvalidaException {
        // Simula consumo entre 80W e 450W
        leituraAtual = 80 + (Math.random() * 370);

        if (leituraAtual < 0) {
            throw new LeituraInvalidaException("Leitura de energia invalida: " + leituraAtual);
        }

        return leituraAtual;
    }
}
