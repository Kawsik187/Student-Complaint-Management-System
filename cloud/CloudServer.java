public final class CloudServer {
    private static String required(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) throw new IllegalStateException("Set " + name);
        return value.strip();
    }

    public static void main(String[] args) throws Exception {
        String password = required("ADMIN_PASSWORD");
        if (password.length()<16) throw new IllegalStateException("Use at least 16 characters for ADMIN_PASSWORD");
        var store = new TursoStore(required("TURSO_DATABASE_URL"), required("TURSO_AUTH_TOKEN"));
        var backend = new GrievanceRedressalSystem(store,password);
        GrievanceWebServer.startWebServer(backend,Integer.parseInt(System.getenv().getOrDefault("PORT","10000")),true);
    }
}
