package sk.projekt.model;

/**
 * Reprezentuje používateľa (zákazníka) v systéme.
 * Je to nemenný (immutable) dátový objekt.
 */
public final class User {
    private final String id;
    private final String name;
    private final String address;

    /**
     * Konštruktor pre vytvorenie zákazníka
     * @param id unikátny identifikátor
     * @param name meno zákazníka
     * @param address adresa zákazníka
     */
    public User(String id, String name, String address) {
        this.id = id;
        this.name = name;
        this.address = address;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }

    @Override
    public String toString() {
        return "User{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", address='" + address + '\'' +
                '}';
    }
}
