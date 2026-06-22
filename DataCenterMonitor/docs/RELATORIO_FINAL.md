# 🖥️ DataCenter Monitor — Relatório Final de POO

Este repositório contém o código-fonte e a documentação do **DataCenter Monitor**, um sistema desenvolvido em Java puro que simula e monitora a saúde de servidores em um ambiente de infraestrutura corporativa. O projeto foi concebido como o Relatório Final da disciplina de Programação Orientada a Objetos (POO).

---

## 👥 Informações do Projeto
* **Autores:** Eduardo Hoffmann e Vinicius Pires
* **Componente Curricular:** Programação Orientada a Objetos
* **Docente Responsável:** Profa. Andréa Aparecida Konzen

---

## 📌 1. Fundamentação Teórica: O que é um Datacenter?

### Definição e Importância
Um **datacenter** é uma instalação física projetada para abrigar a infraestrutura de TI essencial de uma organização, consolidando servidores, sistemas de armazenamento de dados e ativos de rede. À medida que as empresas escalam suas operações, gerenciar ativos pulverizados em filiais torna-se financeiramente e operacionalmente inviável; o datacenter resolve esse desafio centralizando recursos para suportar com eficiência aplicações web, serviços ao consumidor e rotinas operacionais (contabilidade, RH e vendas).

> **💡 Benefícios Operacionais Fundamentais:**
> * **Alimentação Ininterrupta:** Fontes de energia redundantes e sistemas de contingência para mitigar quedas de luz.
> * **Recuperação de Desastres:** Replicação de dados em múltiplos hardwares para tolerância a falhas.
> * **Climatização de Precisão:** Ambientes térmicos controlados para prolongar o ciclo de vida dos equipamentos.
> * **Compliance e Segurança:** Facilidade no controle de acesso físico e lógico exigido por regulamentações legais de proteção de dados.

### Arquitetura de Componentes
1. **Infraestrutura de Computação:** Composta por **Servidores de Rack** (empilhados em gabinetes estruturados para fluxo de ar) e **Servidores Blade** (módulos modulares e finos instalados em um chassi compartilhado, otimizando processamento, espaço e fiação).
2. **Infraestrutura de Armazenamento:** Organizada em **SANs** (*Storage Area Networks* — armazenamento estruturado em blocos via HDDs/SSDs de alta performance) ou **NAS** (*Network Attached Storage* — voltado a grandes volumes de arquivos brutos como imagens e vídeos).
3. **Infraestrutura de Rede e Suporte:** Ativos como switches, roteadores e firewalls acoplados a uma robusta infraestrutura de utilidades (geradores, no-breaks/UPS e combate a incêndios).

### Níveis de Resiliência (Tiers do Uptime Institute)
* **Tier I:** Suporte básico de escritório. Vulnerável a interrupções não planejadas. *(Downtime anual estimado: ~29 horas)*.
* **Tier II:** Componentes redundantes de arrefecimento e energia. Permite manutenções parciais sem desligamento completo. *(Downtime anual estimado: ~22 horas)*.
* **Tier III (Manutenção Concorrente):** Redundância total nos sistemas de suporte. Troca e manutenção de hardware executadas sem impactar a operação. *(Downtime anual estimado: ~1,6 horas)*.
* **Tier IV (Tolerante a Falhas):** Múltiplos sistemas isolados de ponta a ponta. Resiliência absoluta contra eventos planejados ou acidentais. *(Downtime anual estimado: ~26 minutos)*.

---

## ⚙️ 2. O Sistema DataCenter Monitor

O software realiza leituras periódicas simuladas através de sensores de CPU, memória, temperatura e consumo energético, despachando alertas em tempo real e consolidando relatórios consolidados em arquivos de texto.

### Estrutura de Pacotes do Projeto

src/datacenter/
├── Main.java                         ← Classe principal de execução e orquestração
│
├── enums/
│   ├── StatusDataCenter.java         ← Estados do centro (ATIVO, EM_MANUTENCAO, INATIVO)
│   └── StatusServidor.java           ← Estados da máquina (ONLINE, OFFLINE, SOBRECARGA, etc.)
│
├── exception/
│   ├── LeituraInvalidaException.java       ← Exceção de falha física do sensor (Checked)
│   └── ServidorNaoEncontradoException.java ← Exceção de busca de ativo de rede
│
├── device/
│   ├── Monitoravel.java              ← Interface de contrato operacional de hardware
│   ├── SistemaRefrigeracao.java      ← Implementação do ecossistema de arrefecimento
│   ├── GeradorEnergia.java           ← Implementação de energia motriz reserva
│   ├── Nobreak.java                  ← Implementação do subsistema UPS
│   └── SistemaAlerta.java            ← Gerenciador e despachante da fila de alertas
│
├── sensor/
│   ├── Sensor.java                   ← Classe abstrata base para dispositivos de leitura
│   ├── SensorCPU.java                ← Subclasse especializada (Simulação: 10% a 100%)
│   ├── SensorMemoria.java            ← Subclasse especializada (Simulação: 20% a 95%)
│   ├── SensorTemperatura.java         ← Subclasse especializada (Simulação: 30°C a 80°C)
│   └── SensorEnergia.java            ← Subclasse especializada (Simulação: 80W a 450W)
│
└── model/
├── Servidor.java                 ← Entidade representativa do hardware e histórico
├── DataCenter.java               ← Gerenciador de ativos (Mapeamento e API Streams)
└── Relatorio.java                ← Entidade responsável pela persistência do estado

---

## 🛠️ 3. Aplicação dos Paradigmas de POO

### Herança e Polimorfismo
A classe abstrata `Sensor` força o contrato do método `lerDado()`. Cada subclasse concreta calcula seu valor simulado através de lógica interna com base no método `Math.random()`. O **polimorfismo** manifesta-se na classe `Servidor`, que itera sobre uma coleção genérica `List<Sensor>` disparando o gatilho de leitura sem necessitar conhecer o tipo exato do sensor em tempo de compilação.

### Interfaces e Polimorfismo de Contrato
A interface `Monitoravel` estipula as assinaturas `ligar()`, `desligar()` e `verificarStatus()`. Na classe de entrada `Main`, todos os subsistemas de suporte do ambiente de datacenter são armazenados sob uma referência do tipo `Monitoravel[]`, permitindo o gerenciamento e a auditoria de múltiplos componentes físicos via laço único estruturado.

### Gestão Arquitetural de Coleções
O projeto adota estrategicamente diferentes tipos de estruturas de dados do Java Collections Framework:

| Coleção | Aplicação Prática | Justificativa Técnica |
| :--- | :--- | :--- |
| `ArrayList<Servidor>` | Classe `DataCenter` | Armazenamento sequencial e indexado da lista base de ativos. |
| `ArrayList<Sensor>` | Classe `Servidor` | Agrupamento de sensores acoplados à placa física do servidor. |
| `HashMap<String, Servidor>` | Classe `DataCenter` | Mecanismo de indexação por Endereço IP para buscas instantâneas com complexidade temporal $O(1)$. |
| `Queue<Double>` | Classe `Servidor` | Buffer circular de tamanho fixo para analisar as últimas janelas de telemetria. |
| `Queue<String>` | `SistemaAlerta` / `Relatorio` | Fila com comportamento FIFO (*First-In, First-Out*) para consumo e escrita cronológica de logs. |

### Tratamento e Lançamento de Exceções Customizadas
* **`LeituraInvalidaException` (Checked):** Lançada no ecossistema de sensores se as variáveis geradas randonicamente ultrapassarem as barreiras limítrofes físicas simuladas. O compilador obriga o encapsulamento em blocos `try/catch`.
* **`ServidorNaoEncontradoException` (Unchecked/Runtime):** Lançada no método `buscarPorIP()` caso uma consulta no mapa de endereçamento retorne chave nula, validando a integridade das chamadas de rede do sistema.

### Funcionalidade Inovadora: Previsão Preditiva de Sobrecarga
Como diferencial técnico, cada servidor analisa as últimas 5 leituras armazenadas em estruturas de fila (`Queue`). Através do método analítico `hasTendenciaDeAlta()`, o sistema rastreia se os indicadores de telemetria (CPU e Temperatura) registram crescimento rigorosamente progressivo. Caso detectado, o sistema emite um alerta preventivo **antes** do estouro dos limites críticos.

```java
// Lógica interna simplificada da análise de tendência preditiva
for (int i = 1; i < cpu.length; i++) {
    if (cpu[i] <= cpu[i - 1]) { cpuCrescendo = false; break; }
}
return cpuCrescendo && tempCrescendo; // Estado de risco iminente detectado

4. Como Executar o Sistema
Certifique-se de possuir o Java Development Kit (JDK) 17 ou superior configurado no seu ambiente.

Execução em Ambientes Unix (Linux / macOS)
Bash
chmod +x compilar_e_executar.sh
./compilar_e_executar.sh

Execução em Ambientes Windows (Prompt de Comando/CMD)
DOS
mkdir out
mkdir relatorios
dir /s /b src\*.java > arquivos.txt
javac -encoding UTF-8 -d out @arquivos.txt
java -cp out datacenter.Main

5. Referências e Créditos
Bibliografia Acadêmica
DEITEL, Paul; DEITEL, Harvey. Java: Como Programar. 10ª ed. São Paulo: Pearson, 2017.

SIERRA, Kathy; BATES, Bert. Use a Cabeça! Java. 2ª ed. Rio de Janeiro: Alta Books, 2007.

Ferramentas, Documentações e Auxílio Tecnológico
Apoio no Desenvolvimento: Toda a modelagem do código arquitetural em Java, bem como a estruturação e otimização técnica deste relatório, foram aperfeiçoadas com o auxílio das inteligências artificiais Claude (Anthropic) e Gemini (Google).

Fundamentação Técnica de Infraestrutura: Para a conceituação do ciclo de vida moderno de infraestruturas centralizadas, padrões de redundância e computação em nuvem, foi utilizada a base de conhecimento oficial da AWS (Amazon Web Services), referência e pioneira em infraestruturas globais de datacenter.