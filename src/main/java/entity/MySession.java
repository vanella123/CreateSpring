package entity;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class MySession {
    private final Map<String, Object> attributes;
    private final Set<String> initialAttributeNames;

    public MySession() {
        this(Collections.emptyMap());
    }

    public MySession(Map<String, Object> attributes) {
        this.attributes = new HashMap<>(Objects.requireNonNull(attributes, "Les attributs sont obligatoires"));
        this.initialAttributeNames = new HashSet<>(this.attributes.keySet());
    }

    public Object getAttribute(String name) {
        return attributes.get(name);
    }

    public void setAttribute(String name, Object value) {
        Objects.requireNonNull(name, "Le nom de l'attribut est obligatoire");
        if (value == null) {
            removeAttribute(name);
        } else {
            attributes.put(name, value);
        }
    }

    public Object removeAttribute(String name) {
        return attributes.remove(name);
    }

    public boolean containsAttribute(String name) {
        return attributes.containsKey(name);
    }

    public Map<String, Object> getAttributes() {
        return attributes;
    }

    public Set<String> getInitialAttributeNames() {
        return Collections.unmodifiableSet(initialAttributeNames);
    }
}
