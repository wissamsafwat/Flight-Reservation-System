public abstract class Person {
    private int id;
    private String username;
    private String name;
    private String password;
    private String phone;

    public Person(int id, String username, String name, String password, String phone) {
        this.id = id;
        this.username = username;
        this.name = name;
        this.password = password;
        this.phone = phone;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getName() {
        return name;
    }

    public String getPassword() {
        return password;
    }

    public String getPhone() {
        return phone;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public boolean checkPassword(String pwd) {
        return password != null && password.equals(pwd);
    }

    public abstract String getRole();

    @Override
    public String toString() {
        return id + "|" + username + "|" + name + "|" + password + "|" + phone + "|" + getRole();
    }
}