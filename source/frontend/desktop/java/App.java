public class App {
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            AuthApiClient authApiClient = new AuthApiClient("http://localhost:8080");
            new AuthFrame(authApiClient);
        });
    }
}
