package be.uantwerpen.sd.project.players;

public class PlayerView {
    public void printPlayerView(String playername, int rating, String description, int age) {
        System.out.println("Player:");
        System.out.println("Name: " + playername);
        System.out.println("Rating: " + rating);
        System.out.println("Description: " + description);
        System.out.println("Age: " + age);
    }
}