# Simulador de Sistema de Arquivos

**Projeto:** Simulador de Sistema de Arquivos com Journaling  
**Linguagem:** Java  
**Disciplina:** Sistemas Operacionais  
**Integrantes:** Guilherme Abrunheiro de Souza 
**Link do GitHub:** `https://github.com/GuiAbrunheiro/Simulador-de-Sistema-de-Arquivos---Sis-Operacionais`

---

## Resumo

Este trabalho propõe o desenvolvimento de um simulador para compreender o funcionamento básico de um sistema de arquivos. O projeto foi implementado em Java e permite executar operações comuns em arquivos e diretórios, como criar, copiar, apagar, renomear e listar conteúdos.

Além disso, o simulador utiliza um mecanismo de **Journaling**, registrando as operações executadas em um arquivo de log. Esse recurso ajuda a demonstrar como sistemas de arquivos reais buscam manter a integridade dos dados mesmo diante de falhas durante uma operação.

---

## Introdução

O gerenciamento eficiente de arquivos é crucial para o funcionamento dos sistemas operacionais. Um sistema operacional precisa organizar dados em unidades lógicas, permitindo que usuários e programas armazenem, encontrem, modifiquem e removam informações de maneira segura.

Para compreender melhor esse funcionamento, este projeto simula uma estrutura de sistema de arquivos composta por diretórios, arquivos e operações básicas. O objetivo é aproximar o estudante dos conceitos presentes em sistemas reais, como organização hierárquica, manipulação de arquivos e controle de integridade por meio de journaling.

---

## Objetivo

Desenvolver um simulador de sistema de arquivos em Java que implemente funcionalidades básicas de manipulação de arquivos e diretórios, com suporte a Journaling para garantir maior integridade dos dados.

O simulador permite criar um arquivo interno que representa o sistema de arquivos e realizar operações como:

- Copiar arquivos;
- Apagar arquivos;
- Renomear arquivos;
- Criar diretórios;
- Apagar diretórios;
- Renomear diretórios;
- Listar arquivos de um diretório;
- Criar arquivos para teste do simulador;
- Consultar o journal de recuperação.

---

# Parte 1: Introdução ao Sistema de Arquivos com Journaling

## O que é um sistema de arquivos?

Um sistema de arquivos é o mecanismo utilizado pelo sistema operacional para organizar, armazenar e recuperar dados em dispositivos de armazenamento, como HDs, SSDs e pendrives.

Ele define como os arquivos são nomeados, como são organizados em diretórios, como permissões podem ser aplicadas e como o sistema localiza os dados fisicamente ou logicamente dentro do dispositivo.

Em sistemas operacionais, o sistema de arquivos é uma camada essencial porque faz a ponte entre o usuário, os programas e o armazenamento físico. Sem ele, os dados seriam apenas blocos desorganizados, difíceis de acessar e controlar.

## Importância do sistema de arquivos

A importância do sistema de arquivos está relacionada à organização e segurança dos dados. Ele permite que os arquivos sejam agrupados em diretórios, facilita buscas, evita conflitos de nomes e possibilita operações como cópia, exclusão e renomeação.

Além disso, sistemas de arquivos modernos também trabalham com mecanismos de proteção, controle de acesso, recuperação de falhas e otimização de desempenho.

## O que é Journaling?

Journaling é uma técnica usada em sistemas de arquivos para registrar operações antes ou durante sua execução. Esse registro funciona como um histórico de transações.

A ideia principal é simples: antes de alterar a estrutura do sistema de arquivos, o sistema registra no journal qual operação será realizada. Depois que a operação termina corretamente, ela recebe uma marcação de confirmação, chamada de **COMMIT**.

Se houver uma falha, como desligamento inesperado ou erro durante a operação, o sistema pode consultar o journal e identificar se alguma transação ficou incompleta.

## Propósito do Journaling

O propósito do journaling é aumentar a confiabilidade e a integridade dos dados. Ele ajuda a evitar que o sistema de arquivos fique em um estado inconsistente após uma falha.

Por exemplo, se um arquivo estiver sendo renomeado e o sistema falhar no meio da operação, o journal pode indicar que a transação não foi finalizada. Assim, o sistema pode tomar medidas de recuperação.

## Tipos de Journaling

Existem diferentes abordagens de journaling. Entre elas, destacam-se:

### Write-Ahead Logging

No modelo de **Write-Ahead Logging**, a operação é registrada no journal antes de ser aplicada definitivamente. Esse é o conceito usado neste simulador.

Fluxo básico:

1. Registrar início da operação no journal;
2. Executar a operação na estrutura do sistema de arquivos;
3. Salvar o estado atualizado;
4. Registrar confirmação da operação com COMMIT.

### Log-Structured File System

Em sistemas baseados em log, as alterações são gravadas como uma sequência contínua de registros. Em vez de atualizar os dados diretamente no local original, o sistema grava novas versões no log.

Esse modelo pode melhorar o desempenho de escrita e facilitar a recuperação, mas exige estratégias para compactar e limpar registros antigos.

### Journaling de Metadados

Nesse tipo, apenas os metadados são registrados no journal. Metadados são informações sobre os arquivos, como nome, tamanho, localização e estrutura de diretórios.

Esse tipo é comum porque reduz o custo de gravação e protege a estrutura principal do sistema de arquivos.

### Journaling Completo

No journaling completo, tanto os metadados quanto os dados dos arquivos podem ser registrados. Ele oferece maior segurança, mas pode ter custo maior de desempenho.

---

# Parte 2: Arquitetura do Simulador

## Visão geral da arquitetura

O simulador foi desenvolvido em Java utilizando classes para representar os principais elementos de um sistema de arquivos.

A arquitetura foi organizada da seguinte forma:

```text
simulador-sistema-arquivos/
├── README.md
├── .gitignore
└── src/
    └── simulador/
        ├── Main.java
        ├── FileSystemSimulator.java
        ├── FSNode.java
        ├── FileNode.java
        ├── DirectoryNode.java
        └── Journal.java
```

## Estrutura de Dados

A estrutura de dados principal do simulador é uma árvore hierárquica.

O diretório raiz `/` funciona como ponto inicial do sistema. A partir dele, podem ser criados outros diretórios e arquivos.

## Classes utilizadas

### FSNode

A classe `FSNode` representa um nó genérico do sistema de arquivos. Ela é uma classe abstrata e serve como base para arquivos e diretórios.

Ela armazena informações como:

- Nome;
- Data de criação;
- Data de atualização;
- Método para identificar se o nó é arquivo ou diretório.

### FileNode

A classe `FileNode` representa um arquivo dentro do sistema simulado.

Ela possui:

- Nome do arquivo;
- Conteúdo textual;
- Método para copiar o arquivo;
- Identificação de que não é diretório.

### DirectoryNode

A classe `DirectoryNode` representa um diretório.

Ela possui uma estrutura `Map<String, FSNode>` para armazenar os filhos do diretório. Esses filhos podem ser arquivos ou outros diretórios.

Essa estrutura facilita a busca por nome e mantém a organização hierárquica do sistema.

### FileSystemSimulator

A classe `FileSystemSimulator` concentra as operações principais do simulador.

Ela possui métodos para:

- Criar arquivo;
- Copiar arquivo;
- Apagar arquivo;
- Renomear arquivo;
- Criar diretório;
- Apagar diretório;
- Renomear diretório;
- Listar diretório;
- Ler arquivo;
- Salvar o estado do sistema de arquivos.

### Journal

A classe `Journal` gerencia o log das operações executadas.

Cada operação gera registros como:

```text
START
COMMIT
ROLLBACK
```

O `START` indica que a operação começou.  
O `COMMIT` indica que a operação foi concluída com sucesso.  
O `ROLLBACK` indica que a operação falhou e não foi confirmada.

## Como o Journaling foi implementado

O journaling foi implementado usando um arquivo de log chamado `journal.log`, criado dentro da pasta oculta `.fsdisk/`.

Antes de executar uma operação, o simulador registra uma transação no journal com status `START`. Se a operação for executada corretamente, o sistema salva o estado atualizado e registra `COMMIT`. Se ocorrer erro, o journal registra `ROLLBACK`.

Exemplo de registro:

```text
2026-06-04T13:20:10 | TX=uuid | START | OP=CREATE_DIRECTORY | /docs
2026-06-04T13:20:10 | TX=uuid | COMMIT | OP=CREATE_DIRECTORY | /docs
```

Esse processo simula o conceito de **write-ahead logging**, pois o registro da operação acontece antes da gravação definitiva do estado.

## Arquivo interno do simulador

O estado do sistema de arquivos é salvo em:

```text
.fsdisk/filesystem.dat
```

O journal é salvo em:

```text
.fsdisk/journal.log
```

Esses arquivos são internos do simulador e não devem ser alterados manualmente. Eles também estão no `.gitignore`, ou seja, não devem ser enviados para o GitHub.

Esse ponto é importante porque o repositório deve conter o código-fonte e o README, mas não precisa expor os arquivos internos gerados durante a execução.

---

# Parte 3: Implementação em Java

## Classe FileSystemSimulator

A classe `FileSystemSimulator` implementa o simulador e centraliza as operações do sistema de arquivos.

Principais métodos:

```java
createFile(String filePath, String content)
copyFile(String sourcePath, String destinationPath)
deleteFile(String filePath)
renameFile(String filePath, String newName)
createDirectory(String directoryPath)
deleteDirectory(String directoryPath)
renameDirectory(String directoryPath, String newName)
listDirectory(String directoryPath)
readFile(String filePath)
recoveryReport()
```

Cada método executa uma operação e registra a transação no journal.

## Classes FileNode e DirectoryNode

A classe `FileNode` representa arquivos e guarda conteúdo textual.

A classe `DirectoryNode` representa diretórios e armazena seus filhos em uma estrutura de mapa.

Essa organização permite representar um sistema semelhante a:

```text
/
├── docs
│   ├── trabalho.txt
│   └── copia.txt
└── imagens
```

## Classe Journal

A classe `Journal` registra as transações realizadas pelo simulador.

Ela possui métodos para:

```java
start(String operation, String details)
commit(String transactionId, String operation, String details)
rollback(String transactionId, String operation, String details)
recoveryReport()
```

O método `recoveryReport()` verifica se existem transações iniciadas que não possuem `COMMIT` ou `ROLLBACK`.

---

# Parte 4: Instalação e funcionamento

## Recursos usados

Para executar o projeto, é necessário ter instalado:

- Java JDK 17 ou superior;
- Terminal, Prompt de Comando, PowerShell ou terminal da IDE;
- Git, caso o projeto seja enviado para o GitHub.

O projeto foi desenvolvido em Java puro, sem dependências externas.

## Execução rápida

No Windows, é possível executar:

```bash
run.bat
```

No Linux ou macOS, é possível executar:

```bash
./run.sh
```

Esses scripts compilam e executam o projeto automaticamente.

## Como compilar

Na pasta raiz do projeto, execute:

```bash
javac -d out src/simulador/*.java
```

Esse comando compila os arquivos `.java` e coloca os arquivos compilados dentro da pasta `out`.

## Como executar

Depois de compilar, execute:

```bash
java -cp out simulador.Main
```

O sistema abrirá um modo shell:

```text
fs>
```

A partir desse shell, o usuário pode digitar comandos para manipular o sistema de arquivos simulado.

## Comandos disponíveis

### Criar diretório

```bash
mkdir /docs
```

### Apagar diretório vazio

```bash
rmdir /docs
```

### Renomear diretório

```bash
mvdir /docs documentos
```

### Criar arquivo

```bash
mkfile /documentos/a.txt Conteúdo do arquivo
```

### Copiar arquivo

```bash
cp /documentos/a.txt /documentos/b.txt
```

### Apagar arquivo

```bash
rm /documentos/a.txt
```

### Renomear arquivo

```bash
mvfile /documentos/b.txt c.txt
```

### Listar conteúdo de diretório

```bash
ls /documentos
```

### Ler conteúdo de arquivo

```bash
cat /documentos/c.txt
```

### Verificar recuperação do journal

```bash
recovery
```

### Ver arquivos internos usados pelo simulador

```bash
paths
```

### Sair do simulador

```bash
exit
```

## Exemplo de execução

```text
fs> mkdir /docs
Diretório criado: /docs

fs> mkfile /docs/a.txt Olá mundo
Arquivo criado: /docs/a.txt

fs> cp /docs/a.txt /docs/b.txt
Arquivo copiado de /docs/a.txt para /docs/b.txt

fs> ls /docs
Conteúdo de /docs:
  [FILE] a.txt
  [FILE] b.txt

fs> mvfile /docs/b.txt copia.txt
Arquivo renomeado para: copia.txt

fs> rm /docs/a.txt
Arquivo apagado: /docs/a.txt

fs> recovery
Recuperação concluída: não existem transações pendentes no journal.
```

---

# Resultados esperados

Espera-se que o simulador forneça uma visão prática sobre o funcionamento de um sistema de arquivos. Por meio das operações implementadas, é possível compreender como arquivos e diretórios podem ser organizados em uma estrutura hierárquica.

Com o uso do journaling, também é possível observar como sistemas de arquivos podem registrar operações para preservar a integridade dos dados e auxiliar em processos de recuperação.

O projeto demonstra, de forma simplificada, conceitos importantes de sistemas operacionais, como:

- Organização de diretórios;
- Manipulação de arquivos;
- Persistência de estado;
- Registro de operações;
- Controle de falhas com journal;
- Separação entre interface de comandos e estrutura interna.

---

# Observação sobre arquivos internos

Durante a execução, o simulador cria a pasta:

```text
.fsdisk/
```

Dentro dela ficam o arquivo que simula o sistema de arquivos e o arquivo de journaling.

Esses arquivos não são parte do código-fonte e não devem ser enviados ao GitHub. Por isso, eles foram adicionados ao `.gitignore`.

O professor poderá executar o projeto e o próprio programa criará novamente esses arquivos quando necessário.

---

# Conclusão

O simulador desenvolvido cumpre o objetivo de demonstrar, de forma prática, como um sistema de arquivos pode organizar arquivos e diretórios e como o journaling pode ser usado para registrar operações e melhorar a confiabilidade do sistema.

Embora seja uma implementação simplificada, o projeto ajuda a compreender conceitos essenciais presentes em sistemas operacionais reais, como estrutura hierárquica, persistência, manipulação de arquivos e recuperação de falhas.
