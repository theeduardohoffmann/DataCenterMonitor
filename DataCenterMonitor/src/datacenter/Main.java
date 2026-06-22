package datacenter;

import datacenter.device.*;
import datacenter.enums.StatusDataCenter;
import datacenter.exception.ServidorNaoEncontradoException;
import datacenter.model.DataCenter;
import datacenter.model.Relatorio;
import datacenter.model.Servidor;
import datacenter.sensor.*;
import datacenter.ui.TelaMonitor;

import java.util.Scanner;

public class Main {

    // Caminhos dos arquivos gerados
    static final String ARQUIVO_TXT = "relatorios/relatorio.txt";
    static final String ARQUIVO_BIN = "relatorios/relatorio.dat";

    // Objetos principais acessiveis pelo menu
    static DataCenter dc;
    static SistemaAlerta sistemaAlerta;
    static Relatorio ultimoRelatorio;

    public static void main(String[] args) {

        // Cria pasta de relatorios se nao existir
        new java.io.File("relatorios").mkdirs();

        configurarSistema();
        executarMonitoramento();

        // Apos o monitoramento, exibe o menu de opcoes
        exibirMenu();
    }

    // Monta o DataCenter, dispositivos e servidores
    static void configurarSistema() {
        System.out.println("=== Sistema DataCenter Monitor ===\n");

        dc = new DataCenter("DC-01", "DataCenter Principal", "Sao Paulo - SP");

        SistemaRefrigeracao refrigeracao = new SistemaRefrigeracao("Refrigeracao A");
        GeradorEnergia gerador = new GeradorEnergia("Gerador Diesel", 500);
        Nobreak nobreak = new Nobreak("Nobreak APC", 90);
        sistemaAlerta = new SistemaAlerta("Central de Alertas");

        dc.cadastrarDispositivo(refrigeracao);
        dc.cadastrarDispositivo(gerador);
        dc.cadastrarDispositivo(nobreak);
        dc.cadastrarDispositivo(sistemaAlerta);

        for (Monitoravel d : dc.getDispositivos()) {
            d.ligar();
        }

        System.out.println();

        Servidor sv1 = new Servidor("SV-01", "Servidor Web", "192.168.0.1", "Ubuntu 22.04");
        sv1.adicionarSensor(new SensorCPU("CPU-01"));
        sv1.adicionarSensor(new SensorMemoria("MEM-01"));
        sv1.adicionarSensor(new SensorTemperatura("TMP-01"));
        sv1.adicionarSensor(new SensorEnergia("ENR-01"));

        Servidor sv2 = new Servidor("SV-02", "Servidor BD", "192.168.0.2", "Red Hat 9");
        sv2.adicionarSensor(new SensorCPU("CPU-02"));
        sv2.adicionarSensor(new SensorMemoria("MEM-02"));
        sv2.adicionarSensor(new SensorTemperatura("TMP-02"));
        sv2.adicionarSensor(new SensorEnergia("ENR-02"));

        Servidor sv3 = new Servidor("SV-03", "Servidor Backup", "192.168.0.3", "Windows Server 2022");
        sv3.adicionarSensor(new SensorCPU("CPU-03"));
        sv3.adicionarSensor(new SensorMemoria("MEM-03"));
        sv3.adicionarSensor(new SensorTemperatura("TMP-03"));
        sv3.adicionarSensor(new SensorEnergia("ENR-03"));

        dc.cadastrarServidor(sv1);
        dc.cadastrarServidor(sv2);
        dc.cadastrarServidor(sv3);
    }

    // Roda os ciclos de monitoramento e salva o relatorio
    static void executarMonitoramento() {
        System.out.println("\n-- Iniciando Monitoramento (5 ciclos) --");

        for (int ciclo = 1; ciclo <= 5; ciclo++) {
            System.out.println("\n=== CICLO " + ciclo + " ===");

            for (Servidor s : dc.getServidores()) {
                s.realizarLeituras();
            }

            for (Servidor s : dc.getServidores()) {
                if (!s.verificarSaudeServidor()) {
                    sistemaAlerta.emitirAlerta("Servidor " + s.getNome() + " em SOBRECARGA!");
                }
            }

            for (Servidor s : dc.getServidores()) {
                if (s.hasTendenciaDeAlta()) {
                    System.out.println("  !! RISCO DE SOBRECARGA: " + s.getNome());
                    sistemaAlerta.emitirAlerta("Risco de sobrecarga previsto em: " + s.getNome());
                }
            }

            Relatorio relatorio = dc.gerarRelatorioGeral();
            for (String alerta : sistemaAlerta.getFilaAlertas()) {
                relatorio.adicionarAlerta(alerta);
            }

            System.out.printf("\nResumo ciclo %d: CPU=%.1f%% | Mem=%.1f%% | Temp=%.1fC | Energia=%.1fW%n",
                    ciclo,
                    relatorio.getMediaCPU(),
                    relatorio.getMediaMemoria(),
                    relatorio.getMediaTemperatura(),
                    relatorio.getMediaEnergia());

            ultimoRelatorio = relatorio;
        }

        // Salva automaticamente em texto e em binario
        if (ultimoRelatorio != null) {
            System.out.println();
            ultimoRelatorio.salvarEmArquivo(ARQUIVO_TXT);
            ultimoRelatorio.salvarEmBinario(ARQUIVO_BIN);
        }
    }

    // Menu interativo exibido apos o monitoramento
    static void exibirMenu() {
        Scanner scanner = new Scanner(System.in);
        int opcao = -1;

        while (opcao != 0) {
            System.out.println("\n========================================");
            System.out.println("  O QUE DESEJA FAZER?");
            System.out.println("========================================");
            System.out.println("  1. Ler relatorio salvo (arquivo .txt)");
            System.out.println("  2. Carregar relatorio binario (.dat)");
            System.out.println("  3. Ver resumo dos servidores");
            System.out.println("  4. Buscar servidor por IP");
            System.out.println("  5. Abrir interface grafica");
            System.out.println("  0. Encerrar");
            System.out.println("========================================");
            System.out.print("  Opcao: ");

            try {
                opcao = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                opcao = -1;
            }

            switch (opcao) {
                case 1:
                    Relatorio.lerDoArquivo(ARQUIVO_TXT);
                    break;

                case 2:
                    Relatorio carregado = Relatorio.lerDoBinario(ARQUIVO_BIN);
                    if (carregado != null) {
                        System.out.println("\nRelatorio carregado do binario:");
                        System.out.println(carregado.gerarResumo());
                    }
                    break;

                case 3:
                    System.out.println();
                    for (Servidor s : dc.getServidores()) {
                        System.out.print(s.gerarResumo());
                    }
                    break;

                case 4:
                    System.out.print("  Digite o IP: ");
                    String ip = scanner.nextLine().trim();
                    try {
                        Servidor encontrado = dc.buscarPorIP(ip);
                        System.out.println("Encontrado: " + encontrado);
                    } catch (ServidorNaoEncontradoException e) {
                        System.out.println(e.getMessage());
                    }
                    break;

                case 5:
                    TelaMonitor.abrir(dc, ultimoRelatorio);
                    break;

                case 0:
                    System.out.println("\nSistema encerrado.");
                    dc.setStatus(StatusDataCenter.INATIVO);
                    for (Monitoravel d : dc.getDispositivos()) {
                        d.desligar();
                    }
                    break;

                default:
                    System.out.println("  Opcao invalida.");
            }
        }

        scanner.close();
    }
}
