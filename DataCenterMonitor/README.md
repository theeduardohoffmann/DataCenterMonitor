# 🖥️ DataCenter Monitor — Relatório Final de POO

Este repositório contém o código-fonte e a documentação do **DataCenter Monitor**, um sistema desenvolvido em Java puro que simula e monitora a saúde de servidores em um ambiente de infraestrutura corporativa. O projeto foi concebido como o Trabalho Final da disciplina de Programação Orientada a Objetos (POO).

---

## 👥 Informações do Projeto

| | |
|---|---|
| **Autores** | Eduardo Hoffmann e Vinicius Pires |
| **Componente Curricular** | Programação Orientada a Objetos |
| **Docente Responsável** | Profa. Andréa Aparecida Konzen |

---

## 📌 1. Fundamentação Teórica: O que é um Datacenter?

### Definição e Importância
Um **datacenter** é uma instalação física projetada para abrigar a infraestrutura de TI essencial de uma organização, consolidando servidores, sistemas de armazenamento de dados e ativos de rede. À medida que as empresas escalam suas operações, gerenciar ativos pulverizados em filiais torna-se financeiramente e operacionalmente inviável; o datacenter resolve esse desafio centralizando recursos para suportar com eficiência aplicações web, serviços ao consumidor e rotinas operacionais.

> **💡 Benefícios Operacionais Fundamentais:**
> * **Alimentação Ininterrupta:** Fontes de energia redundantes e sistemas de contingência para mitigar quedas de luz.
> * **Recuperação de Desastres:** Replicação de dados em múltiplos hardwares para tolerância a falhas.
> * **Climatização de Precisão:** Ambientes térmicos controlados para prolongar o ciclo de vida dos equipamentos.
> * **Compliance e Segurança:** Facilidade no controle de acesso físico e lógico exigido por regulamentações legais de proteção de dados.

### Níveis de Resiliência (Tiers do Uptime Institute)
* **Tier I:** Suporte básico. Vulnerável a interrupções não planejadas. *(Downtime anual: ~29 horas)*.
* **Tier II:** Componentes redundantes de arrefecimento e energia. *(Downtime anual: ~22 horas)*.
* **Tier III:** Redundância total. Manutenção sem impacto na operação. *(Downtime anual: ~1,6 horas)*.
* **Tier IV:** Múltiplos sistemas isolados. Resiliência absoluta. *(Downtime anual: ~26 minutos)*.

---

## ⚙️ 2. O Sistema DataCenter Monitor

O software realiza leituras periódicas simuladas através de sensores de CPU, memória, temperatura e consumo energético, emitindo alertas em tempo real, gerando relatórios consolidados e permitindo interação via menu no terminal e interface gráfica.

### Estrutura de Pacotes

```
DataCenterMonitor/
├── docs/
│   └── RELATORIO_FINAL.md
├── relatorios/                        ← Arquivos gerados em tempo de execução
│   ├── relatorio.txt                  ← Relatório legível em texto
│   └── relatorio.dat                  ← Relatório serializado em binário
└── src/datacenter/
    ├── Main.java                      ← Orquestração, monitoramento e menu interativo
    ├── enums/
    │   ├── StatusDataCenter.java      ← ATIVO, EM_MANUTENCAO, INATIVO
    │   └── StatusServidor.java        ← ONLINE, OFFLINE, SOBRECARGA, MANUTENCAO
    ├── exception/
    │   ├── LeituraInvalidaException.java       ← Exceção checked de falha de sensor
    │   └── ServidorNaoEncontradoException.java ← Exceção de busca por IP inválido
    ├── device/
    │   ├── Monitoravel.java           ← Interface: ligar(), desligar(), verificarStatus()
    │   ├── SistemaRefrigeracao.java   ← Implementa Monitoravel
    │   ├── GeradorEnergia.java        ← Implementa Monitoravel
    │   ├── Nobreak.java               ← Implementa Monitoravel
    │   └── SistemaAlerta.java         ← Implementa Monitoravel + fila de alertas (Queue)
    ├── sensor/
    │   ├── Sensor.java                ← Classe abstrata com lerDado() e verificarAlerta()
    │   ├── SensorCPU.java             ← Simulação: 10% a 100%
    │   ├── SensorMemoria.java         ← Simulação: 20% a 95%
    │   ├── SensorTemperatura.java     ← Simulação: 30°C a 80°C
    │   └── SensorEnergia.java         ← Simulação: 80W a 450W
    ├── model/
    │   ├── Servidor.java              ← Entidade servidor com sensores e histórico de leituras
    │   ├── DataCenter.java            ← Gerencia servidores (List + Map) e calcula médias (Streams)
    │   └── Relatorio.java             ← Persistência em .txt e binário (.dat), leitura com BufferedReader
    └── ui/
        └── TelaMonitor.java           ← Interface gráfica Swing com 4 abas
```

---

## 🛠️ 3. Aplicação dos Paradigmas de POO

### Herança e Polimorfismo
A classe abstrata `Sensor` força o contrato do método `lerDado()`. Cada subclasse concreta calcula seu valor via `Math.random()`. O **polimorfismo** se manifesta em `Servidor`, que itera sobre `List<Sensor>` disparando leituras sem conhecer o tipo exato de cada sensor em tempo de compilação.

### Interfaces e Polimorfismo de Contrato
A interface `Monitoravel` define `ligar()`, `desligar()` e `verificarStatus()`. Os quatro dispositivos físicos implementam essa interface, e o `DataCenter` os gerencia via `List<Monitoravel>` — permitindo ligar e desligar todos com um único loop.

### Gestão de Coleções

| Coleção | Onde | Justificativa |
|:---|:---|:---|
| `ArrayList<Servidor>` | `DataCenter` | Lista sequencial de servidores cadastrados |
| `ArrayList<Sensor>` | `Servidor` | Sensores acoplados a cada servidor |
| `HashMap<String, Servidor>` | `DataCenter` | Busca por IP com complexidade O(1) |
| `Queue<Double>` | `Servidor` | Histórico das últimas 5 leituras (CPU e Temperatura) para previsão de sobrecarga |
| `Queue<String>` | `SistemaAlerta` e `Relatorio` | Fila FIFO de alertas gerados no ciclo |

### Tratamento de Exceções Customizadas
* **`LeituraInvalidaException` (Checked):** Lançada em `lerDado()` se o sensor gerar um valor fisicamente inválido. O compilador obriga o tratamento com `try/catch`.
* **`ServidorNaoEncontradoException` (Unchecked):** Lançada em `buscarPorIP()` quando o IP consultado não existe no `HashMap`.

### Streams e Lambdas
Os métodos de cálculo de médias no `DataCenter` usam a API de Streams do Java:
```java
servidores.stream()
    .flatMap(s -> s.getSensores().stream())
    .filter(s -> s instanceof SensorCPU)
    .mapToDouble(s -> s.getLeituraAtual())
    .average()
    .orElse(0);
```
Streams também são usados em `Relatorio` para montar as linhas de alerta e em `lerDoArquivo()` para leitura linha a linha via `BufferedReader.lines()`.

---

## 💾 4. Persistência de Dados

A classe `Relatorio` implementa `Serializable` e oferece duas formas de salvar os dados gerados:

### Arquivo de Texto (.txt) — `salvarEmArquivo()`
Usa `BufferedWriter` + `FileWriter` para gravar o relatório formatado e legível em `relatorios/relatorio.txt`. O método `lerDoArquivo()` usa `BufferedReader` + Stream para ler e imprimir o conteúdo no console.

### Arquivo Binário (.dat) — `salvarEmBinario()`
Usa `ObjectOutputStream` + `BufferedOutputStream` para serializar o objeto `Relatorio` inteiro em `relatorios/relatorio.dat`. O método estático `lerDoBinario()` usa `ObjectInputStream` para reconstruir o objeto a partir do arquivo, permitindo recarregar os dados de sessões anteriores.

---

## 🔮 5. Funcionalidade Inovadora: Previsão de Sobrecarga

Cada servidor mantém duas `Queue<Double>` com as últimas 5 leituras de CPU e Temperatura. O método `hasTendenciaDeAlta()` verifica se todas as leituras estão em crescimento estritamente consecutivo. Se **ambas** estiverem subindo ao mesmo tempo, o sistema emite um aviso preventivo **antes** de atingir os limites máximos.

```java
for (int i = 1; i < cpu.length; i++) {
    if (cpu[i] <= cpu[i - 1]) { cpuCrescendo = false; break; }
}
return cpuCrescendo && tempCrescendo; // risco iminente detectado
```

---

## 🖱️ 6. Interface Gráfica (Swing)

A classe `TelaMonitor` abre uma janela com **4 abas**:

| Aba | Conteúdo |
|---|---|
| **Visão Geral** | Nome, localização, status do DataCenter e médias do último ciclo |
| **Servidores** | Tabela com todos os servidores, IPs, sistema operacional, status e leitura de cada sensor (marcado com `[!]` se em alerta) |
| **Relatório** | Texto completo do relatório com botão para salvar nos arquivos `.txt` e `.dat` |
| **Alertas** | Lista de todos os alertas emitidos no último ciclo |

---

## 🗂️ 7. Menu Interativo

Após os ciclos de monitoramento, o sistema exibe um menu no terminal:

```
========================================
  O QUE DESEJA FAZER?
========================================
  1. Ler relatorio salvo (arquivo .txt)
  2. Carregar relatorio binario (.dat)
  3. Ver resumo dos servidores
  4. Buscar servidor por IP
  5. Abrir interface grafica
  0. Encerrar
========================================
```

---

## ▶️ 8. Como Executar

**Pré-requisito:** JDK 17 ou superior instalado.

### Windows (Prompt de Comando)
```cmd
mkdir out
mkdir relatorios
dir /s /b src\*.java > arquivos.txt
javac -encoding UTF-8 -d out @arquivos.txt
java -cp out datacenter.Main
```

### Linux / macOS
```bash
mkdir -p out relatorios
find src -name "*.java" > arquivos.txt
javac -encoding UTF-8 -d out @arquivos.txt
java -cp out datacenter.Main
```

> Os arquivos `relatorios/relatorio.txt` e `relatorios/relatorio.dat` são gerados automaticamente ao final dos ciclos de monitoramento.

---

## 📚 9. Referências

**Bibliografia Acadêmica**
- DEITEL, Paul; DEITEL, Harvey. *Java: Como Programar*. 10ª ed. São Paulo: Pearson, 2017.
- SIERRA, Kathy; BATES, Bert. *Use a Cabeça! Java*. 2ª ed. Rio de Janeiro: Alta Books, 2007.

**Ferramentas e Auxílio Tecnológico**
- Apoio no desenvolvimento e estruturação do projeto: **Claude** (Anthropic) e **Gemini** (Google).
- Fundamentação técnica de infraestrutura: documentação oficial da **AWS (Amazon Web Services)**.
