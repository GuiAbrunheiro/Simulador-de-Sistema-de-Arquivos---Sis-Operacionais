package simulador;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;

public class FileSystemSimulator {
    private DirectoryNode root;
    private final Path diskPath;
    private final Journal journal;

    public FileSystemSimulator(Path diskPath, Journal journal) throws IOException {
        this.diskPath = diskPath;
        this.journal = journal;
        loadOrCreate();
    }

    private void loadOrCreate() throws IOException {
        if (diskPath.getParent() != null) {
            Files.createDirectories(diskPath.getParent());
        }

        if (Files.exists(diskPath)) {
            try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(diskPath))) {
                root = (DirectoryNode) input.readObject();
            } catch (ClassNotFoundException | IOException e) {
                throw new IOException("Não foi possível carregar o sistema de arquivos simulado.", e);
            }
        } else {
            root = new DirectoryNode("/");
            save();
        }
    }

    private void save() throws IOException {
        Path tempPath = diskPath.resolveSibling(diskPath.getFileName() + ".tmp");
        try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(tempPath))) {
            output.writeObject(root);
        }
        Files.move(tempPath, diskPath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }

    public String createFile(String filePath, String content) throws IOException {
        return execute("CREATE_FILE", filePath, () -> {
            PathParts parts = splitPath(filePath);
            DirectoryNode parent = resolveDirectory(parts.parentPath);
            validateName(parts.name);
            if (parent.contains(parts.name)) {
                throw new IllegalArgumentException("Já existe um arquivo ou diretório com esse nome.");
            }
            parent.add(new FileNode(parts.name, content));
            return "Arquivo criado: " + normalize(filePath);
        });
    }

    public String copyFile(String sourcePath, String destinationPath) throws IOException {
        return execute("COPY_FILE", sourcePath + " -> " + destinationPath, () -> {
            FSNode source = resolveNode(sourcePath);
            if (source == null || source.isDirectory()) {
                throw new IllegalArgumentException("Arquivo de origem não encontrado.");
            }

            PathParts destination = splitPath(destinationPath);
            DirectoryNode parent = resolveDirectory(destination.parentPath);
            validateName(destination.name);
            if (parent.contains(destination.name)) {
                throw new IllegalArgumentException("Já existe um arquivo ou diretório no destino.");
            }

            FileNode copied = ((FileNode) source).copy(destination.name);
            parent.add(copied);
            return "Arquivo copiado de " + normalize(sourcePath) + " para " + normalize(destinationPath);
        });
    }

    public String deleteFile(String filePath) throws IOException {
        return execute("DELETE_FILE", filePath, () -> {
            PathParts parts = splitPath(filePath);
            DirectoryNode parent = resolveDirectory(parts.parentPath);
            FSNode node = parent.get(parts.name);
            if (node == null || node.isDirectory()) {
                throw new IllegalArgumentException("Arquivo não encontrado.");
            }
            parent.remove(parts.name);
            return "Arquivo apagado: " + normalize(filePath);
        });
    }

    public String renameFile(String filePath, String newName) throws IOException {
        return execute("RENAME_FILE", filePath + " -> " + newName, () -> {
            validateName(newName);
            PathParts parts = splitPath(filePath);
            DirectoryNode parent = resolveDirectory(parts.parentPath);
            FSNode node = parent.get(parts.name);
            if (node == null || node.isDirectory()) {
                throw new IllegalArgumentException("Arquivo não encontrado.");
            }
            if (parent.contains(newName)) {
                throw new IllegalArgumentException("Já existe um item com esse novo nome.");
            }
            parent.remove(parts.name);
            node.setName(newName);
            parent.add(node);
            return "Arquivo renomeado para: " + newName;
        });
    }

    public String createDirectory(String directoryPath) throws IOException {
        return execute("CREATE_DIRECTORY", directoryPath, () -> {
            PathParts parts = splitPath(directoryPath);
            DirectoryNode parent = resolveDirectory(parts.parentPath);
            validateName(parts.name);
            if (parent.contains(parts.name)) {
                throw new IllegalArgumentException("Já existe um arquivo ou diretório com esse nome.");
            }
            parent.add(new DirectoryNode(parts.name));
            return "Diretório criado: " + normalize(directoryPath);
        });
    }

    public String deleteDirectory(String directoryPath) throws IOException {
        return execute("DELETE_DIRECTORY", directoryPath, () -> {
            if (normalize(directoryPath).equals("/")) {
                throw new IllegalArgumentException("Não é permitido apagar o diretório raiz.");
            }
            PathParts parts = splitPath(directoryPath);
            DirectoryNode parent = resolveDirectory(parts.parentPath);
            FSNode node = parent.get(parts.name);
            if (node == null || !node.isDirectory()) {
                throw new IllegalArgumentException("Diretório não encontrado.");
            }
            DirectoryNode directory = (DirectoryNode) node;
            if (!directory.getChildren().isEmpty()) {
                throw new IllegalArgumentException("O diretório precisa estar vazio para ser apagado.");
            }
            parent.remove(parts.name);
            return "Diretório apagado: " + normalize(directoryPath);
        });
    }

    public String renameDirectory(String directoryPath, String newName) throws IOException {
        return execute("RENAME_DIRECTORY", directoryPath + " -> " + newName, () -> {
            if (normalize(directoryPath).equals("/")) {
                throw new IllegalArgumentException("Não é permitido renomear o diretório raiz.");
            }
            validateName(newName);
            PathParts parts = splitPath(directoryPath);
            DirectoryNode parent = resolveDirectory(parts.parentPath);
            FSNode node = parent.get(parts.name);
            if (node == null || !node.isDirectory()) {
                throw new IllegalArgumentException("Diretório não encontrado.");
            }
            if (parent.contains(newName)) {
                throw new IllegalArgumentException("Já existe um item com esse novo nome.");
            }
            parent.remove(parts.name);
            node.setName(newName);
            parent.add(node);
            return "Diretório renomeado para: " + newName;
        });
    }

    public String listDirectory(String directoryPath) {
        DirectoryNode directory = resolveDirectory(directoryPath);
        StringBuilder builder = new StringBuilder();
        builder.append("Conteúdo de ").append(normalize(directoryPath)).append(":\n");

        if (directory.getChildren().isEmpty()) {
            builder.append("  [vazio]");
            return builder.toString();
        }

        for (Map.Entry<String, FSNode> entry : directory.getChildren().entrySet()) {
            FSNode node = entry.getValue();
            builder.append("  ")
                    .append(node.isDirectory() ? "[DIR]  " : "[FILE] ")
                    .append(node.getName())
                    .append("\n");
        }
        return builder.toString();
    }

    public String readFile(String filePath) {
        FSNode node = resolveNode(filePath);
        if (node == null || node.isDirectory()) {
            throw new IllegalArgumentException("Arquivo não encontrado.");
        }
        return ((FileNode) node).getContent();
    }

    public String recoveryReport() throws IOException {
        return journal.recoveryReport();
    }

    public Path getDiskPath() {
        return diskPath;
    }

    public Path getJournalPath() {
        return journal.getJournalPath();
    }

    private String execute(String operation, String details, FileSystemAction action) throws IOException {
        String tx = journal.start(operation, details);
        try {
            String result = action.run();
            save();
            journal.commit(tx, operation, details);
            return result;
        } catch (RuntimeException | IOException e) {
            journal.rollback(tx, operation, details + " | ERRO=" + e.getMessage());
            throw e;
        }
    }

    private DirectoryNode resolveDirectory(String path) {
        FSNode node = resolveNode(path);
        if (node == null || !node.isDirectory()) {
            throw new IllegalArgumentException("Diretório não encontrado: " + normalize(path));
        }
        return (DirectoryNode) node;
    }

    private FSNode resolveNode(String path) {
        String normalized = normalize(path);
        if (normalized.equals("/")) {
            return root;
        }

        String[] parts = normalized.substring(1).split("/");
        DirectoryNode current = root;

        for (int i = 0; i < parts.length; i++) {
            FSNode next = current.get(parts[i]);
            if (next == null) {
                return null;
            }
            if (i == parts.length - 1) {
                return next;
            }
            if (!next.isDirectory()) {
                return null;
            }
            current = (DirectoryNode) next;
        }

        return current;
    }

    private PathParts splitPath(String path) {
        String normalized = normalize(path);
        if (normalized.equals("/")) {
            throw new IllegalArgumentException("Operação inválida no diretório raiz.");
        }

        int lastSlash = normalized.lastIndexOf('/');
        String parentPath = lastSlash == 0 ? "/" : normalized.substring(0, lastSlash);
        String name = normalized.substring(lastSlash + 1);
        return new PathParts(parentPath, name);
    }

    private String normalize(String path) {
        if (path == null || path.trim().isEmpty()) {
            return "/";
        }

        String normalized = path.trim().replace("\\", "/");
        if (!normalized.startsWith("/")) {
            normalized = "/" + normalized;
        }
        normalized = normalized.replaceAll("/ +", "/");
        normalized = normalized.replaceAll("/\\./", "/");
        normalized = normalized.replaceAll("/{2,}", "/");
        if (normalized.length() > 1 && normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }

    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Nome inválido.");
        }
        if (name.contains("/") || name.contains("\\")) {
            throw new IllegalArgumentException("O nome não pode conter barras.");
        }
    }

    @FunctionalInterface
    private interface FileSystemAction {
        String run() throws IOException;
    }

    private static class PathParts {
        private final String parentPath;
        private final String name;

        private PathParts(String parentPath, String name) {
            this.parentPath = parentPath;
            this.name = name;
        }
    }
}
