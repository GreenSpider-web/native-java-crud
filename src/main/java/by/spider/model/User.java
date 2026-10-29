package by.spider.model;

//Додати поле createdAt, яке буде зберігати дату та час створення користувача, а також метод getCreatedAt(), який повертатиме значення цього поля.
public class User {
    private final String username;
    private final String email;
    private final String password;

    public User(UserBuilder userBuilder){
        this.username = userBuilder.username;

        this.email = userBuilder.email;
        this.password = userBuilder.password;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public static UserBuilder builder(){
        return new UserBuilder();
    }

    public static class UserBuilder
    {
        private String username;
        private String email;
        private String password;

        public UserBuilder username(String username){
            if(username != null && !username.isBlank()){
                this.username = username;
            }
            return this;
        }
        public UserBuilder email(String email){
            if(email != null && !email.isBlank()){
                this.email = email;
            }
            return this;
        }
        public UserBuilder password(String password){
            if(password != null && !password.isBlank()){
                this.password = password;
            }
            return this;
        }
        public User build(){
            return new User(this);
        }

    }
}

