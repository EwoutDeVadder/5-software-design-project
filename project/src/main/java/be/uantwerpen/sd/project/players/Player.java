package be.uantwerpen.sd.project.players;

public class Player {
    private String name;
    private int rating;
    private String description;
    private int age;

    //extra
    //private double scoring;

    //GETTERS
    public String getName() {
        return name;
    }

    public int getRating() {
        return rating;
    }

    public String getDescription() {
        return description;
    }

    public int getAge(){
        return age;
    }


    //SETTERS
    public void setName(String name) {
        this.name = name;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setAge(int age) {
        this.age = age;
    }

}
