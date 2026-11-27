package helper;

public class Tip {
    private int id;
    private String email;
    private String tip;

    public Tip(int id, String email, String tip) {
        this.id = id;
        this.email = email;
        this.tip = tip;
    }

    public int getId() { return id; }
    public String getEmail() { return email; }
    public String getTip() { return tip; }
}
