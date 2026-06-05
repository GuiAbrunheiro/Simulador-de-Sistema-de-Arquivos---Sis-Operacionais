package simulador;

import java.util.LinkedHashMap;
import java.util.Map;

public class DirectoryNode extends FSNode {
    private static final long serialVersionUID = 1L;

    private final Map<String, FSNode> children = new LinkedHashMap<>();

    public DirectoryNode(String name) {
        super(name);
    }

    public Map<String, FSNode> getChildren() {
        return children;
    }

    public boolean contains(String name) {
        return children.containsKey(name);
    }

    public FSNode get(String name) {
        return children.get(name);
    }

    public void add(FSNode node) {
        children.put(node.getName(), node);
        touch();
    }

    public FSNode remove(String name) {
        FSNode removed = children.remove(name);
        touch();
        return removed;
    }

    @Override
    public boolean isDirectory() {
        return true;
    }
}
