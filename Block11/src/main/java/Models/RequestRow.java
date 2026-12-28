package Models;

public record RequestRow(String title, String priority, String status) {
    public RequestRow(String title, String priority) {
        this(title, priority, "");
    }
}