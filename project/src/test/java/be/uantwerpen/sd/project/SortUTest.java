package be.uantwerpen.sd.project;

import be.uantwerpen.sd.project.algorithms.NameSort;
import be.uantwerpen.sd.project.algorithms.RatingSort;
import be.uantwerpen.sd.project.players.Player;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SortUTest {

    @Test
    @DisplayName("Random to sorted ratings")
    void ratingTest(){
        Random r = new Random(1);

        List<Integer> ratings = new ArrayList<>();
        Player[] p = new Player[10];

        for (int i = 0; i < p.length; i++) {
            p[i] = new Player();
            ratings.add(r.nextInt(500, 3500));
            p[i].setRating(ratings.get(i));

            assertEquals(ratings.get(i).intValue(), p[i].getRating());
        }

        ratings.sort(Comparator.reverseOrder());

        RatingSort ratingSort = new RatingSort(p);


        for (int expected : ratings) {
            int curRating = ratingSort.getTop().getRating();
            //System.out.print(curRating + ", ");
            assertEquals(expected, curRating);
        }
        System.out.println();
    }

    @Test
    @DisplayName("Random to sorted names")
    void nameTest(){
        Player[] p = new Player[10];

        for (int i = 0; i < p.length; i++) p[i] = new Player();
        p[0].setName("Roberto");
        p[1].setName("Julien");
        p[2].setName("Grieke");
        p[3].setName("Valerie");
        p[4].setName("Yorien");
        p[5].setName("Sven");
        p[6].setName("Jean Pierre");
        p[7].setName("Marjolein");
        p[8].setName("Hertog Jan");
        p[9].setName("Bart");


        NameSort nameSort = new NameSort(p);

        String[] sortedStrings = {"Bart", "Grieke", "Hertog Jan", "Jean Pierre", "Julien", "Marjolein", "Roberto", "Sven", "Valerie", "Yorien"};
        for (String name : sortedStrings) {
            String cur = nameSort.getTop().getName();
            System.out.print(cur + ", ");
            assertEquals(name, cur);
        }
        System.out.println();
    }
}
