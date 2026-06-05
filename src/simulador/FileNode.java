package simulador;

public class FileNode extends FSNode {
    private static final long serialVersionUID = 1L;

    private String content;

    public FileNode(String name, String content) {
        super(name);
        this.content = content == null ? "" : content;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content == null ? "" : content;
        touch();
    }

    public FileNode copy(String newName) {
        return new FileNode(newName, this.content);
    }

    @Override
    public boolean isDirectory() {
        return false;
    }
}
