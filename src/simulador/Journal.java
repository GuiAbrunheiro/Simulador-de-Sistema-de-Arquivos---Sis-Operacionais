package simulador;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class Journal {
    private final Path journalPath;

    public Journal(Path journalPath) throws IOException {
        this.journalPath = journalPath;
        if (journalPath.getParent() != null) {
            Files.createDirectories(journalPath.getParent());
        }
        if (!Files.exists(journalPath)) {
            Files.createFile(journalPath);
        }
    }

    public String start(String operation, String details) throws IOException {
        String transactionId = UUID.randomUUID().toString();
        append(transactionId, "START", operation, details);
        return transactionId;
    }

    public void commit(String transactionId, String operation, String details) throws IOException {
        append(transactionId, "COMMIT", operation, details);
    }

    public void rollback(String transactionId, String operation, String details) throws IOException {
        append(transactionId, "ROLLBACK", operation, details);
    }

    private void append(String transactionId, String status, String operation, String details) throws IOException {
        String line = String.format("%s | TX=%s | %s | OP=%s | %s%n",
                LocalDateTime.now(), transactionId, status, operation, details);

        try (BufferedWriter writer = Files.newBufferedWriter(
                journalPath,
                StandardCharsets.UTF_8,
                StandardOpenOption.APPEND
        )) {
            writer.write(line);
        }
    }

    public String recoveryReport() throws IOException {
        if (!Files.exists(journalPath)) {
            return "Journal ainda não foi criado.";
        }

        List<String> lines = Files.readAllLines(journalPath, StandardCharsets.UTF_8);
        Set<String> started = new HashSet<>();
        Set<String> finished = new HashSet<>();

        for (String line : lines) {
            String tx = extractTransactionId(line);
            if (tx == null) {
                continue;
            }
            if (line.contains("| START |")) {
                started.add(tx);
            }
            if (line.contains("| COMMIT |") || line.contains("| ROLLBACK |")) {
                finished.add(tx);
            }
        }

        started.removeAll(finished);

        if (started.isEmpty()) {
            return "Recuperação concluída: não existem transações pendentes no journal.";
        }

        return "Atenção: existem transações iniciadas sem COMMIT/ROLLBACK: " + started;
    }

    public Path getJournalPath() {
        return journalPath;
    }

    private String extractTransactionId(String line) {
        int start = line.indexOf("TX=");
        if (start == -1) {
            return null;
        }
        int end = line.indexOf(" |", start);
        if (end == -1) {
            return null;
        }
        return line.substring(start + 3, end).trim();
    }
}
