package rpg;

import rpg.presenter.GamePresenter; // We will use it in line 10 (3shan n3ml object mn el presenter)
import rpg.view.GameView; // We will use it in line 9 (3shan n3ml object mn el view)

public class Main {
    // Hena el bdaya, awl haga btshtghl fel program kolo
    public static void main(String[] args) {
        // Bn3ml create lel View (el shasha)
        GameView view = new GameView();

        // Bn3ml create lel Presenter (el 3a2l elmoudaber) w ndelo el view
        GamePresenter presenter = new GamePresenter(view);

        // Bnzhir el shasha lel user
        view.setVisible(true);

        // Bnbda2 el le3ba
        presenter.startGame();
    }
}