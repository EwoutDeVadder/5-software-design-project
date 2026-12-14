package be.uantwerpen.sd.project.games;

public class Game {
    private String name;
    private int minPlayers;
    private int maxPlayers;
    private String description;
    private double pointsWin;
    private double pointsLose;
    private double pointsDraw;

    public Game(String name, int minPlayers, int maxPlayers, String description, double pointsWin, double pointsLose, double pointsDraw){
        this.name = name;
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
        this.description = description;
        this.pointsWin = pointsWin;
        this.pointsLose = pointsLose;
        this.pointsDraw = pointsDraw;
    }

    public Game(String name, int playerCount, String description, double pointsWin, double pointsLose, double pointsDraw){
        this(name, playerCount, playerCount, description, pointsWin, pointsLose, pointsDraw);
    }

    //VOORGEKOZEN GAMES
    public static Game chess(){
        return new Game("Chess", 2,
                "A two-player strategy game on an 8-by-8 board where each side moves one of 16 pieces in turn, aiming to checkmate the opponent's king.",
                1.0, 0.0, 0.5);
    }

    public static Game rummikub(){
        return new Game("Rummikub", 2, 4,
                "A tile-based game, played with numbered tiles, where players race to empty their racks by forming groups of tiles on the table.",
                1.0, 0.0, 0.0);
    }

    // GETTERS
    public String getName(){
        return name;
    }

    public int getPlayerMinCount(){
        return minPlayers;
    }

    public int getPlayerMaxCount(){
        return maxPlayers;
    }

    public String getDescription(){
        return description;
    }

    public double getPointsWin(){
        return pointsWin;
    }

    public double getPointsLose(){
        return pointsLose;
    }

    public double getPointsDraw(){
        return pointsDraw;
    }

    // SETTERS
    public void setName(String name){
        this.name = name;
    }

    public void setMinPlayers(int minPlayers){
        this.minPlayers = minPlayers;
    }

    public void setMaxPlayers(int maxPlayers){
        this.maxPlayers = maxPlayers;
    }

    public void setDescription(String description){
        this.description = description;
    }

    public void setPointsWin(double pointsWin){
        this.pointsWin = pointsWin;
    }

    public void setPointsLose(double pointsLose){
        this.pointsLose = pointsLose;
    }

    public void setPointsDraw(double pointsDraw){
        this.pointsDraw = pointsDraw;
    }
}
