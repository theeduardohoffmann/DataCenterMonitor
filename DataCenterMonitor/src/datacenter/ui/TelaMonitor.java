package datacenter.ui;

import datacenter.model.DataCenter;
import datacenter.model.Relatorio;
import datacenter.model.Servidor;
import datacenter.sensor.Sensor;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class TelaMonitor extends JFrame {

    private DataCenter dc;
    private Relatorio relatorio;

    public TelaMonitor(DataCenter dc, Relatorio relatorio) {
        this.dc = dc;
        this.relatorio = relatorio;
        construirTela();
    }

    // Metodo estatico chamado do Main
    public static void abrir(DataCenter dc, Relatorio relatorio) {
        SwingUtilities.invokeLater(() -> {
            TelaMonitor tela = new TelaMonitor(dc, relatorio);
            tela.setVisible(true);
        });
    }

    private void construirTela() {
        setTitle("DataCenter Monitor - " + dc.getNome());
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // Painel principal com abas
        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Visao Geral", criarAbaGeral());
        abas.addTab("Servidores", criarAbaServidores());
        abas.addTab("Relatorio", criarAbaRelatorio());
        abas.addTab("Alertas", criarAbaAlertas());

        add(abas);
    }

    // Aba 1: informacoes gerais do DataCenter e medias
    private JPanel criarAbaGeral() {
        JPanel painel = new JPanel(new GridLayout(0, 1, 5, 5));
        painel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Info do DataCenter
        JPanel infoPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        infoPanel.setBorder(new TitledBorder("DataCenter"));
        infoPanel.add(new JLabel("Nome:"));
        infoPanel.add(new JLabel(dc.getNome()));
        infoPanel.add(new JLabel("Localizacao:"));
        infoPanel.add(new JLabel(dc.getLocalizacao()));
        infoPanel.add(new JLabel("Status:"));
        infoPanel.add(new JLabel(dc.getStatus().toString()));
        infoPanel.add(new JLabel("Total de Servidores:"));
        infoPanel.add(new JLabel(String.valueOf(dc.getServidores().size())));
        painel.add(infoPanel);

        // Medias do ultimo relatorio
        if (relatorio != null) {
            JPanel mediasPanel = new JPanel(new GridLayout(0, 2, 5, 5));
            mediasPanel.setBorder(new TitledBorder("Medias do Ultimo Ciclo"));
            mediasPanel.add(new JLabel("CPU Media:"));
            mediasPanel.add(new JLabel(String.format("%.2f %%", relatorio.getMediaCPU())));
            mediasPanel.add(new JLabel("Memoria Media:"));
            mediasPanel.add(new JLabel(String.format("%.2f %%", relatorio.getMediaMemoria())));
            mediasPanel.add(new JLabel("Temperatura Media:"));
            mediasPanel.add(new JLabel(String.format("%.2f C", relatorio.getMediaTemperatura())));
            mediasPanel.add(new JLabel("Energia Media:"));
            mediasPanel.add(new JLabel(String.format("%.2f W", relatorio.getMediaEnergia())));
            mediasPanel.add(new JLabel("Alertas Gerados:"));
            mediasPanel.add(new JLabel(String.valueOf(relatorio.getAlertasGerados().size())));
            painel.add(mediasPanel);
        }

        return painel;
    }

    // Aba 2: tabela com todos os servidores e seus sensores
    private JPanel criarAbaServidores() {
        JPanel painel = new JPanel(new BorderLayout(5, 5));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] colunas = { "Servidor", "IP", "Sistema Op.", "Status", "Sensor", "Leitura" };
        DefaultTableModel modelo = new DefaultTableModel(colunas, 0) {
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        for (Servidor s : dc.getServidores()) {
            for (Sensor sensor : s.getSensores()) {
                String leitura = String.format("%.1f %s", sensor.getLeituraAtual(), sensor.getUnidade());
                String alerta = sensor.verificarAlerta() ? " [!]" : "";
                modelo.addRow(new Object[] {
                        s.getNome(),
                        s.getEnderecoIP(),
                        s.getSistemaOperacional(),
                        s.getStatus().toString(),
                        sensor.getTipo(),
                        leitura + alerta
                });
            }
        }

        JTable tabela = new JTable(modelo);
        tabela.setRowHeight(22);
        tabela.getTableHeader().setReorderingAllowed(false);

        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);

        // Botao para recarregar os dados
        JButton btnAtualizar = new JButton("Atualizar Dados");
        btnAtualizar.addActionListener(e -> {
            modelo.setRowCount(0);
            for (Servidor s : dc.getServidores()) {
                for (Sensor sensor : s.getSensores()) {
                    String leitura = String.format("%.1f %s", sensor.getLeituraAtual(), sensor.getUnidade());
                    String alerta = sensor.verificarAlerta() ? " [!]" : "";
                    modelo.addRow(new Object[] {
                            s.getNome(),
                            s.getEnderecoIP(),
                            s.getSistemaOperacional(),
                            s.getStatus().toString(),
                            sensor.getTipo(),
                            leitura + alerta
                    });
                }
            }
        });

        painel.add(btnAtualizar, BorderLayout.SOUTH);
        return painel;
    }

    // Aba 3: texto completo do relatorio
    private JPanel criarAbaRelatorio() {
        JPanel painel = new JPanel(new BorderLayout(5, 5));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        if (relatorio != null) {
            area.setText(relatorio.gerarResumo());
        } else {
            area.setText("Nenhum relatorio disponivel.");
        }

        painel.add(new JScrollPane(area), BorderLayout.CENTER);

        // Botao para salvar novamente
        JButton btnSalvar = new JButton("Salvar Relatorio");
        btnSalvar.addActionListener(e -> {
            if (relatorio != null) {
                relatorio.salvarEmArquivo("relatorios/relatorio.txt");
                relatorio.salvarEmBinario("relatorios/relatorio.dat");
                JOptionPane.showMessageDialog(this,
                        "Relatorio salvo em:\n- relatorios/relatorio.txt\n- relatorios/relatorio.dat",
                        "Salvo", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        painel.add(btnSalvar, BorderLayout.SOUTH);
        return painel;
    }

    // Aba 4: lista de alertas
    private JPanel criarAbaAlertas() {
        JPanel painel = new JPanel(new BorderLayout(5, 5));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        DefaultListModel<String> listaModelo = new DefaultListModel<>();

        if (relatorio != null && !relatorio.getAlertasGerados().isEmpty()) {
            for (String alerta : relatorio.getAlertasGerados()) {
                listaModelo.addElement(alerta);
            }
        } else {
            listaModelo.addElement("Nenhum alerta gerado.");
        }

        JList<String> lista = new JList<>(listaModelo);
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JLabel labelTotal = new JLabel("Total de alertas: " + listaModelo.size());
        labelTotal.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));

        painel.add(new JScrollPane(lista), BorderLayout.CENTER);
        painel.add(labelTotal, BorderLayout.SOUTH);
        return painel;
    }
}
