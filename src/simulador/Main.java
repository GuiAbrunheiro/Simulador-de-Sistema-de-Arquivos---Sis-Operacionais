package simulador;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;

public class Main {
    private static final Path DISK_PATH = Path.of(".fsdisk", "filesystem.dat");
    private static final Path JOURNAL_PATH = Path.of(".fsdisk", "journal.log");

    public static void main(String[] args) {
        try {
            Journal journal = new Journal(JOURNAL_PATH);
            FileSystemSimulator simulator = new FileSystemSimulator(DISK_PATH, journal);

            System.out.println("Simulador de Sistema de Arquivos com Journaling");
            System.out.println(simulator.recoveryReport());
            System.out.println("Digite 'help' para ver os comandos.\n");

            runShell(simulator);
        } catch (IOException e) {
            System.out.println("Erro ao iniciar o simulador: " + e.getMessage());
        }
    }

    private static void runShell(FileSystemSimulator simulator) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print("fs> ");
            String line = scanner.nextLine().trim();

            if (line.isEmpty()) {
                continue;
            }

            try {
                if (line.equalsIgnoreCase("exit") || line.equalsIgnoreCase("sair")) {
                    System.out.println("Encerrando simulador.");
                    break;
                }

                if (line.equalsIgnoreCase("help")) {
                    printHelp();
                    continue;
                }

                executeCommand(simulator, line);
            } catch (Exception e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }
    }

    private static void executeCommand(FileSystemSimulator simulator, String line) throws IOException {
        String[] commandParts = line.split("\\s+", 2);
        String command = commandParts[0].toLowerCase();
        String arguments = commandParts.length > 1 ? commandParts[1].trim() : "";

        switch (command) {
            case "mkdir" -> {
                require(arguments, "Uso: mkdir /caminho/diretorio");
                System.out.println(simulator.createDirectory(arguments));
            }
            case "rmdir" -> {
                require(arguments, "Uso: rmdir /caminho/diretorio");
                System.out.println(simulator.deleteDirectory(arguments));
            }
            case "mvdir" -> {
                String[] parts = splitArguments(arguments, 2, "Uso: mvdir /diretorio novoNome");
                System.out.println(simulator.renameDirectory(parts[0], parts[1]));
            }
            case "mkfile" -> {
                String[] parts = splitArguments(arguments, 2, "Uso: mkfile /arquivo.txt conteúdo do arquivo");
                System.out.println(simulator.createFile(parts[0], parts[1]));
            }
            case "cp" -> {
                String[] parts = splitArguments(arguments, 2, "Uso: cp /origem.txt /destino.txt");
                System.out.println(simulator.copyFile(parts[0], parts[1]));
            }
            case "rm" -> {
                require(arguments, "Uso: rm /arquivo.txt");
                System.out.println(simulator.deleteFile(arguments));
            }
            case "mvfile" -> {
                String[] parts = splitArguments(arguments, 2, "Uso: mvfile /arquivo.txt novoNome.txt");
                System.out.println(simulator.renameFile(parts[0], parts[1]));
            }
            case "ls" -> {
                String path = arguments.isBlank() ? "/" : arguments;
                System.out.println(simulator.listDirectory(path));
            }
            case "cat" -> {
                require(arguments, "Uso: cat /arquivo.txt");
                System.out.println(simulator.readFile(arguments));
            }
            case "recovery" -> System.out.println(simulator.recoveryReport());
            case "paths" -> {
                System.out.println("Arquivo de disco simulado: " + simulator.getDiskPath());
                System.out.println("Arquivo de journal: " + simulator.getJournalPath());
            }
            default -> System.out.println("Comando não reconhecido. Digite 'help' para listar os comandos.");
        }
    }

    private static void printHelp() {
        System.out.println("""
                Comandos disponíveis:
                  mkdir /docs                         cria um diretório
                  rmdir /docs                         apaga um diretório vazio
                  mvdir /docs documentos              renomeia um diretório
                  mkfile /docs/a.txt Olá mundo        cria um arquivo com conteúdo
                  cp /docs/a.txt /docs/b.txt          copia um arquivo
                  rm /docs/a.txt                      apaga um arquivo
                  mvfile /docs/b.txt c.txt            renomeia um arquivo
                  ls /docs                            lista o conteúdo de um diretório
                  cat /docs/c.txt                     exibe o conteúdo de um arquivo
                  recovery                            mostra o estado do journal
                  paths                               mostra os arquivos internos do simulador
                  help                                mostra esta ajuda
                  exit                                encerra o simulador
                """);
    }

    private static void require(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }

    private static String[] splitArguments(String arguments, int expected, String message) {
        require(arguments, message);
        String[] parts = arguments.split("\\s+", expected);
        if (parts.length < expected) {
            throw new IllegalArgumentException(message);
        }
        return parts;
    }
}
