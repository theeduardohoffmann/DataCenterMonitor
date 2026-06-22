package datacenter.model;

import datacenter.enums.StatusServidor;
import datacenter.exception.LeituraInvalidaException;
import datacenter.sensor.*;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class Servidor {

    private String id;
    private String nome;
    private String enderecoIP;
    private String sistemaOperacional;
    private List<Sensor> sensores;
    private StatusServidor status;

    // Queue para guardar as ultimas leituras de CPU e Temperatura
    // Usada na previsao de sobrecarga
    private Queue<Double> historicoLeiturasCPU;
    private Queue<Double> historicoLeiturasTemperatura;

    public Servidor(String id, String nome, String enderecoIP, String sistemaOperacional) {
        this.id = id;
        this.nome = nome;
        this.enderecoIP = enderecoIP;
        this.sistemaOperacional = sistemaOperacional;
        this.sensores = new ArrayList<>();
        this.status = StatusServidor.ONLINE;
        this.historicoLeiturasCPU = new LinkedList<>();
        this.historicoLeiturasTemperatura = new LinkedList<>();
    }

    public void adicionarSensor(Sensor sensor) {
        sensores.add(sensor);
    }

    public void removerSensor(String idSensor) {
        sensores.removeIf(s -> s.getId().equals(idSensor));
    }

    // Faz a leitura de todos os sensores do servidor
    public void realizarLeituras() {
        System.out.println("  Leituras do servidor: " + nome);

        for (Sensor sensor : sensores) {
            try {
                sensor.lerDado();
                System.out.println("    " + sensor);

                // Guarda no historico para a previsao de sobrecarga
                if (sensor instanceof SensorCPU) {
                    if (historicoLeiturasCPU.size() >= 5) {
                        historicoLeiturasCPU.poll(); // remove o mais antigo
                    }
                    historicoLeiturasCPU.offer(sensor.getLeituraAtual());
                }

                if (sensor instanceof SensorTemperatura) {
                    if (historicoLeiturasTemperatura.size() >= 5) {
                        historicoLeiturasTemperatura.poll();
                    }
                    historicoLeiturasTemperatura.offer(sensor.getLeituraAtual());
                }

            } catch (LeituraInvalidaException e) {
                System.out.println("    ERRO no sensor " + sensor.getId() + ": " + e.getMessage());
            }
        }
    }

    // Calcula a media de CPU do servidor
    public double calcularCargaMedia() {
        double soma = 0;
        int contador = 0;

        for (Sensor s : sensores) {
            if (s instanceof SensorCPU) {
                soma += s.getLeituraAtual();
                contador++;
            }
        }

        if (contador == 0)
            return 0;
        return soma / contador;
    }

    // Verifica se o servidor esta saudavel
    public boolean verificarSaudeServidor() {
        for (Sensor s : sensores) {
            if (s.verificarAlerta()) {
                this.status = StatusServidor.SOBRECARGA;
                return false;
            }
        }
        this.status = StatusServidor.ONLINE;
        return true;
    }

    // Analisa se ha tendencia de alta nas ultimas leituras (previsao de sobrecarga)
    public boolean hasTendenciaDeAlta() {
        // Precisa de pelo menos 3 leituras para analisar
        if (historicoLeiturasCPU.size() < 3 || historicoLeiturasTemperatura.size() < 3) {
            return false;
        }

        Double[] cpu = historicoLeiturasCPU.toArray(new Double[0]);
        Double[] temp = historicoLeiturasTemperatura.toArray(new Double[0]);

        // Verifica se cada leitura e maior que a anterior (tendencia crescente)
        boolean cpuCrescendo = true;
        for (int i = 1; i < cpu.length; i++) {
            if (cpu[i] <= cpu[i - 1]) {
                cpuCrescendo = false;
                break;
            }
        }

        boolean tempCrescendo = true;
        for (int i = 1; i < temp.length; i++) {
            if (temp[i] <= temp[i - 1]) {
                tempCrescendo = false;
                break;
            }
        }

        // So avisa se as duas estiverem subindo juntas
        return cpuCrescendo && tempCrescendo;
    }

    // Getters e Setters
    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEnderecoIP() {
        return enderecoIP;
    }

    public String getSistemaOperacional() {
        return sistemaOperacional;
    }

    public List<Sensor> getSensores() {
        return sensores;
    }

    public StatusServidor getStatus() {
        return status;
    }

    public void setStatus(StatusServidor status) {
        this.status = status;
    }

    public String gerarResumo() {
        StringBuilder sb = new StringBuilder();
        sb.append("Servidor: ").append(nome).append(" | IP: ").append(enderecoIP);
        sb.append(" | SO: ").append(sistemaOperacional);
        sb.append(" | Status: ").append(status).append("\n");
        sb.append("  Sensores:\n");
        for (Sensor s : sensores) {
            sb.append("    ").append(s).append(s.verificarAlerta() ? " [ALERTA]" : "").append("\n");
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return "Servidor{id='" + id + "', nome='" + nome + "', ip='" + enderecoIP + "', status=" + status + "}";
    }
}
