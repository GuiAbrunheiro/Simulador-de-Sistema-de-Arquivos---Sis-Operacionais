package simulador;

import java.io.Serializable;
import java.time.LocalDateTime;

public abstract class FSNode implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String name;
    protected LocalDateTime createdAt;
    protected LocalDateTime updatedAt;

    public FSNode(String name) {
        this.name = name;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        touch();
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void touch() {
        this.updatedAt = LocalDateTime.now();
    }

    public abstract boolean isDirectory();
}
