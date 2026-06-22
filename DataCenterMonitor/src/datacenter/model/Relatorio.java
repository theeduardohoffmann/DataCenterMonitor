package datacenter.model;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.stream.Collectors;

// Relatorio implementa Serializable para poder ser salvo em binario
public class Relatorio implements Serializable {

    private static final long serialVersionUID = 1L;

    private LocalDateTime dataGeracao;
    private String nomeDataCenter;
    private String localizacaoDataCenter;
    private String statusDataCenter;
    private int totalServidores;
    private double mediaCPU;
    private double mediaMemoria;
    private double mediaTemperatura;
    private double mediaEnergia;
    private Queue<String> alertasGerados;

    public Relatorio(DataCenter dataCenter, double mediaCPU, double mediaMemoria,
            double mediaTemperatura, double mediaEnergia) {
        this.dataGeracao = LocalDateTime.now();
        // Guarda os dados do DataCenter como String para nao precisar
        // que DataCenter tambem seja Serializable
        this.nomeDataCenter = dataCenter.getNome();
        this.localizacaoDataCenter = dataCenter.getLocalizacao();
        this.statusDataCenter = dataCenter.getStatus().toString();
        this.totalServidores = dataCenter.getServidores().size();
        this.mediaCPU = mediaCPU;
        this.mediaMemoria = mediaMemoria;
        this.mediaTemperatura = mediaTemperatura;
        this.mediaEnergia = mediaEnergia;
        this.alertasGerados = new LinkedList<>();
    }

    public void adicionarAlerta(String alerta) {
        alertasGerados.offer(alerta);
    }

    // Monta o texto formatado do relatorio
    public String gerarResumo() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        StringBuilder sb = new StringBuilder();

        sb.append("================================================\n");
        sb.append("         RELATORIO DE MONITORAMENTO\n");
        sb.append("================================================\n");
        sb.append("Data/Hora  : ").append(dataGeracao.format(fmt)).append("\n");
        sb.append("DataCenter : ").append(nomeDataCenter).append("\n");
        sb.append("Localizacao: ").append(localizacaoDataCenter).append("\n");
        sb.append("Status     : ").append(statusDataCenter).append("\n");
        sb.append("Servidores : ").append(totalServidores).append("\n");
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
            // Stream para montar as linhas de alerta
            String linhas = alertasGerados.stream()
                    .map(a -> "  - " + a)
                    .collect(Collectors.joining("\n"));
            sb.append(linhas).append("\n");
        }

        sb.append("================================================\n");
        return sb.toString();
    }

    // Salva o texto legivel em .txt usando BufferedWriter
    public void salvarEmArquivo(String caminho) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(caminho))) {
            writer.write(gerarResumo());
            System.out.println("Relatorio texto salvo em: " + caminho);
        } catch (IOException e) {
            System.out.println("Erro ao salvar relatorio texto: " + e.getMessage());
        }
    }

    // Salva o objeto inteiro em binario (.dat) usando ObjectOutputStream
    public void salvarEmBinario(String caminho) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(caminho)))) {
            oos.writeObject(this);
            System.out.println("Relatorio binario salvo em: " + caminho);
        } catch (IOException e) {
            System.out.println("Erro ao salvar binario: " + e.getMessage());
        }
    }

    // Le um relatorio salvo em binario e retorna o objeto
    public static Relatorio lerDoBinario(String caminho) {
        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(caminho)))) {
            Relatorio r = (Relatorio) ois.readObject();
            System.out.println("Relatorio binario carregado de: " + caminho);
            return r;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Erro ao ler binario: " + e.getMessage());
            return null;
        }
    }

    // Le e imprime o arquivo .txt no console usando BufferedReader + Stream
    public static void lerDoArquivo(String caminho) {
        System.out.println("\n-- Lendo relatorio: " + caminho + " --");
        try (BufferedReader reader = new BufferedReader(new FileReader(caminho))) {
            List<String> linhas = reader.lines().collect(Collectors.toList());
            linhas.forEach(System.out::println);
            System.out.println("(Total: " + linhas.size() + " linhas)");
        } catch (IOException e) {
            System.out.println("Erro ao ler arquivo: " + e.getMessage());
        }
    }

    // Getters
    public LocalDateTime getDataGeracao() {
        return dataGeracao;
    }

    public String getNomeDataCenter() {
        return nomeDataCenter;
    }

    public String getLocalizacaoDataCenter() {
        return localizacaoDataCenter;
    }

    public String getStatusDataCenter() {
        return statusDataCenter;
    }

    public int getTotalServidores() {
        return totalServidores;
    }

    public double getMediaCPU() {
        return mediaCPU;
    }

    public double getMediaMemoria() {
        return mediaMemoria;
    }

    public double getMediaTemperatura() {
        return mediaTemperatura;
    }

    public double getMediaEnergia() {
        return mediaEnergia;
    }

    public Queue<String> getAlertasGerados() {
        return alertasGerados;
    }
}
