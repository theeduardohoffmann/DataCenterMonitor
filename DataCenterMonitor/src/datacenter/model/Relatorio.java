package datacenter.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedList;
import java.util.Queue;

public class Relatorio {

    private LocalDateTime dataGeracao;
    private DataCenter dataCenter;
    private double mediaCPU;
    private double mediaMemoria;
    private double mediaTemperatura;
    private double mediaEnergia;
    private Queue<String> alertasGerados;

    public Relatorio(DataCenter dataCenter, double mediaCPU, double mediaMemoria,
                     double mediaTemperatura, double mediaEnergia) {
        this.dataGeracao = LocalDateTime.now();
        this.dataCenter = dataCenter;
        this.mediaCPU = mediaCPU;
        this.mediaMemoria = mediaMemoria;
        this.mediaTemperatura = mediaTemperatura;
        this.mediaEnergia = mediaEnergia;
        this.alertasGerados = new LinkedList<>();
    }

    public void adicionarAlerta(String alerta) {
        alertasGerados.offer(alerta);
    }

    public String gerarTexto() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        StringBuilder sb = new StringBuilder();

        sb.append("================================================\n");
        sb.append("         RELATORIO DE MONITORAMENTO\n");
        sb.append("================================================\n");
        sb.append("Data/Hora  : ").append(dataGeracao.format(fmt)).append("\n");
        sb.append("DataCenter : ").append(dataCenter.getNome()).append("\n");
        sb.append("Localizacao: ").append(dataCenter.getLocalizacao()).append("\n");
        sb.append("Status     : ").append(dataCenter.getStatus()).append("\n");
        sb.append("Servidores : ").append(dataCenter.getServidores().size()).append("\n");
        sb.append("------------------------------------------------\n");
        sb.append("MEDIAS DO CICLO:\n");
        sb.append(String.format("  CPU        : %.2f %%\n", mediaCPU));
        sb.append(String.format("  Memoria    : %.2f %%\n", mediaMemoria));
        sb.append(String.format("  Temperatura: %.2f C\n", mediaTemperatura));
        sb.append(String.format("  Energia    : %.2f W\n", mediaEnergia));
        sb.append("------------------------------------------------\n");
        sb.append("ALERTAS (").append(alertasGerados.size()).append("):\n");

        if (alertasGerados.isEmpty()) {
            sb.append("  Nenhum alerta.\n");
        } else {
            for (String alerta : alertasGerados) {
                sb.append("  - ").append(alerta).append("\n");
            }
        }
        sb.append("================================================\n");

        return sb.toString();
    }

    // Getters
    public LocalDateTime getDataGeracao() { return dataGeracao; }
    public DataCenter getDataCenter() { return dataCenter; }
    public double getMediaCPU() { return mediaCPU; }
    public double getMediaMemoria() { return mediaMemoria; }
    public double getMediaTemperatura() { return mediaTemperatura; }
    public double getMediaEnergia() { return mediaEnergia; }
    public Queue<String> getAlertasGerados() { return alertasGerados; }
}
