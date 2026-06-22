package datacenter;

import datacenter.device.*;
import datacenter.enums.StatusDataCenter;
import datacenter.exception.ServidorNaoEncontradoException;
import datacenter.model.DataCenter;
import datacenter.model.Relatorio;
import datacenter.model.Servidor;
import datacenter.sensor.*;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class Main {

    public static void main(String[] args) {

        System.out.println("=== Sistema DataCenter Monitor ===\n");

        // -------------------------------------------------------
        // 1. Criando o DataCenter
        // -------------------------------------------------------
        DataCenter dc = new DataCenter("DC-01", "DataCenter Principal", "Sao Paulo - SP");

        // -------------------------------------------------------
        // 2. Criando e ligando os dispositivos (Interface Monitoravel)
        // -------------------------------------------------------
        System.out.println("-- Dispositivos --");
        SistemaRefrigeracao refrigeracao = new SistemaRefrigeracao("Refrigeracao A");
        GeradorEnergia gerador = new GeradorEnergia("Gerador Diesel", 500);
        Nobreak nobreak = new Nobreak("Nobreak APC", 90);
        SistemaAlerta sistemaAlerta = new SistemaAlerta("Central de Alertas");

        // Polimorfismo: todos sao Monitoravel
        Monitoravel[] dispositivos = { refrigeracao, gerador, nobreak, sistemaAlerta };
        for (Monitoravel d : dispositivos) {
            d.ligar();
        }

        // -------------------------------------------------------
        // 3. Criando os servidores com sensores
        // -------------------------------------------------------
        System.out.println("\n-- Cadastro de Servidores --");

        Servidor sv1 = new Servidor("SV-01", "Servidor Web", "192.168.0.1", "Ubuntu 22.04");
        sv1.adicionarSensor(new SensorCPU("CPU-01"));
        sv1.adicionarSensor(new SensorMemoria("MEM-01"));
        sv1.adicionarSensor(new SensorTemperatura("TMP-01"));
        sv1.adicionarSensor(new SensorEnergia("ENR-01"));

        Servidor sv2 = new Servidor("SV-02", "Servidor Banco de Dados", "192.168.0.2", "Red Hat 9");
        sv2.adicionarSensor(new SensorCPU("CPU-02"));
        sv2.adicionarSensor(new SensorMemoria("MEM-02"));
        sv2.adicionarSensor(new SensorTemperatura("TMP-02"));
        sv2.adicionarSensor(new SensorEnergia("ENR-02"));

        Servidor sv3 = new Servidor("SV-03", "Servidor de Backup", "192.168.0.3", "Windows Server 2022");
        sv3.adicionarSensor(new SensorCPU("CPU-03"));
        sv3.adicionarSensor(new SensorMemoria("MEM-03"));
        sv3.adicionarSensor(new SensorTemperatura("TMP-03"));
        sv3.adicionarSensor(new SensorEnergia("ENR-03"));

        dc.cadastrarServidor(sv1);
        dc.cadastrarServidor(sv2);
        dc.cadastrarServidor(sv3);

        // -------------------------------------------------------
        // 4. Ciclos de monitoramento
        // -------------------------------------------------------
        System.out.println("\n-- Iniciando Monitoramento (5 ciclos) --");

        Relatorio ultimoRelatorio = null;

        for (int ciclo = 1; ciclo <= 5; ciclo++) {
            System.out.println("\n=== CICLO " + ciclo + " ===");

            // Faz leitura de todos os servidores
            for (Servidor s : dc.getServidores()) {
                s.realizarLeituras();
            }

            // Verifica saude de cada servidor e emite alertas
            for (Servidor s : dc.getServidores()) {
                if (!s.verificarSaude()) {
                    sistemaAlerta.emitirAlerta("Servidor " + s.getNome() + " em SOBRECARGA!");
                }
            }

            // Previsao de sobrecarga (funcionalidade inovadora)
            for (Servidor s : dc.getServidores()) {
                if (s.hasTendenciaDeAlta()) {
                    System.out.println("  !! RISCO DE SOBRECARGA detectado no servidor: " + s.getNome());
                    sistemaAlerta.emitirAlerta("Risco de sobrecarga previsto em: " + s.getNome());
                }
            }

            // Gera relatorio do ciclo usando os calculos com Streams do DataCenter
            Relatorio relatorio = new Relatorio(
                    dc,
                    dc.calcularMediaCPU(),
                    dc.calcularMediaMemoria(),
                    dc.calcularMediaTemperatura(),
                    dc.calcularMediaEnergia()
            );

            // Adiciona alertas do ciclo ao relatorio
            for (String alerta : sistemaAlerta.getFilaAlertas()) {
                relatorio.adicionarAlerta(alerta);
            }

            System.out.println("\nResumo do ciclo " + ciclo + ":");
            System.out.printf("  CPU Media    : %.1f %%\n", relatorio.getMediaCPU());
            System.out.printf("  Memoria Media: %.1f %%\n", relatorio.getMediaMemoria());
            System.out.printf("  Temp. Media  : %.1f C\n", relatorio.getMediaTemperatura());
            System.out.printf("  Energia Media: %.1f W\n", relatorio.getMediaEnergia());

            ultimoRelatorio = relatorio;
        }

        // -------------------------------------------------------
        // 5. Persistencia: salva o ultimo relatorio em arquivo .txt
        // -------------------------------------------------------
        System.out.println("\n-- Salvando relatorio em arquivo --");
        salvarRelatorio(ultimoRelatorio);

        // -------------------------------------------------------
        // 6. Demonstracao de busca por IP usando o Map
        // -------------------------------------------------------
        System.out.println("\n-- Busca por IP --");
        try {
            Servidor encontrado = dc.buscarPorIP("192.168.0.2");
            System.out.println("Servidor encontrado: " + encontrado);
        } catch (ServidorNaoEncontradoException e) {
            System.out.println("Erro: " + e.getMessage());
        }

        // Testa com IP que nao existe (dispara a excecao customizada)
        try {
            dc.buscarPorIP("10.0.0.99");
        } catch (ServidorNaoEncontradoException e) {
            System.out.println("Excecao capturada: " + e.getMessage());
        }

        // -------------------------------------------------------
        // 7. Demonstracao de remocao de servidor
        // -------------------------------------------------------
        System.out.println("\n-- Remocao de Servidor --");
        dc.removerServidor("SV-03");
        System.out.println("Total de servidores agora: " + dc.getServidores().size());

        // -------------------------------------------------------
        // 8. Desligando dispositivos
        // -------------------------------------------------------
        System.out.println("\n-- Desligando dispositivos --");
        for (Monitoravel d : dispositivos) {
            d.desligar();
        }

        dc.setStatus(StatusDataCenter.INATIVO);
        System.out.println("\nDataCenter encerrado. Status: " + dc.getStatus());
    }

    // Metodo para salvar relatorio em arquivo .txt usando I/O padrao do Java
    public static void salvarRelatorio(Relatorio relatorio) {
        if (relatorio == null) return;

        String nomeArquivo = "relatorios/relatorio.txt";

        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(nomeArquivo));
            writer.write(relatorio.gerarTexto());
            writer.close();
            System.out.println("Relatorio salvo em: " + nomeArquivo);
        } catch (IOException e) {
            System.out.println("Erro ao salvar relatorio: " + e.getMessage());
        }
    }
}
