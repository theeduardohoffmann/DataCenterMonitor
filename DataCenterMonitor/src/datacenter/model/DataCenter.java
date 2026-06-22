package datacenter.model;

import datacenter.device.Monitoravel;
import datacenter.enums.StatusDataCenter;
import datacenter.exception.ServidorNaoEncontradoException;
import datacenter.sensor.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataCenter {

    private String id;
    private String nome;
    private String localizacao;
    private StatusDataCenter status;

    // Lista para guardar todos os servidores
    private List<Servidor> servidores;

    // Lista de dispositivos fisicos (refrigeracao, gerador, etc)
    private List<Monitoravel> dispositivos;

    // Map para buscar servidor rapidamente pelo IP
    private Map<String, Servidor> servidoresPorIP;

    public DataCenter(String id, String nome, String localizacao) {
        this.id = id;
        this.nome = nome;
        this.localizacao = localizacao;
        this.status = StatusDataCenter.ATIVO;
        this.servidores = new ArrayList<>();
        this.dispositivos = new ArrayList<>();
        this.servidoresPorIP = new HashMap<>();
    }

    public void cadastrarServidor(Servidor servidor) {
        servidores.add(servidor);
        servidoresPorIP.put(servidor.getEnderecoIP(), servidor);
        System.out.println("Servidor '" + servidor.getNome() + "' cadastrado com sucesso.");
    }

    public void removerServidor(String id) {
        Servidor para_remover = null;
        for (Servidor s : servidores) {
            if (s.getId().equals(id)) {
                para_remover = s;
                break;
            }
        }
        if (para_remover != null) {
            servidores.remove(para_remover);
            servidoresPorIP.remove(para_remover.getEnderecoIP());
            System.out.println("Servidor '" + para_remover.getNome() + "' removido.");
        }
    }

    public void cadastrarDispositivo(Monitoravel dispositivo) {
        dispositivos.add(dispositivo);
    }

    // Busca rapida pelo IP usando o Map (O(1))
    public Servidor buscarPorIP(String ip) throws ServidorNaoEncontradoException {
        Servidor s = servidoresPorIP.get(ip);
        if (s == null) {
            throw new ServidorNaoEncontradoException(ip);
        }
        return s;
    }

    // Calcula media de CPU de todos os servidores usando Stream
    public double calcularMediaUsoCPU() {
        return servidores.stream()
                .flatMap(s -> s.getSensores().stream())
                .filter(s -> s instanceof SensorCPU)
                .mapToDouble(s -> s.getLeituraAtual())
                .average()
                .orElse(0);
    }

    // Calcula media de Memoria usando Stream
    public double calcularMediaMemoria() {
        return servidores.stream()
                .flatMap(s -> s.getSensores().stream())
                .filter(s -> s instanceof SensorMemoria)
                .mapToDouble(s -> s.getLeituraAtual())
                .average()
                .orElse(0);
    }

    // Calcula media de Temperatura usando Stream
    public double calcularMediaTemperatura() {
        return servidores.stream()
                .flatMap(s -> s.getSensores().stream())
                .filter(s -> s instanceof SensorTemperatura)
                .mapToDouble(s -> s.getLeituraAtual())
                .average()
                .orElse(0);
    }

    // Calcula media de Energia usando Stream
    public double calcularMediaConsumoEnergia() {
        return servidores.stream()
                .flatMap(s -> s.getSensores().stream())
                .filter(s -> s instanceof SensorEnergia)
                .mapToDouble(s -> s.getLeituraAtual())
                .average()
                .orElse(0);
    }

    // Gera um relatorio geral do DataCenter com todos os servidores
    public Relatorio gerarRelatorioGeral() {
        Relatorio relatorio = new Relatorio(
                this,
                calcularMediaUsoCPU(),
                calcularMediaMemoria(),
                calcularMediaTemperatura(),
                calcularMediaConsumoEnergia());
        return relatorio;
    }

    // Getters e Setters
    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getLocalizacao() {
        return localizacao;
    }

    public StatusDataCenter getStatus() {
        return status;
    }

    public void setStatus(StatusDataCenter status) {
        this.status = status;
    }

    public List<Servidor> getServidores() {
        return servidores;
    }

    public List<Monitoravel> getDispositivos() {
        return dispositivos;
    }

    @Override
    public String toString() {
        return "DataCenter{id='" + id + "', nome='" + nome + "', servidores=" + servidores.size() + ", status=" + status
                + "}";
    }
}
