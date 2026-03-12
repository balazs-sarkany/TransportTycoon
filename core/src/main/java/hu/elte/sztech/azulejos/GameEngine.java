package hu.elte.sztech.azulejos;

import com.badlogic.gdx.Game;

import java.util.List;
import java.util.Timer;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class GameEngine extends Game {
    public static final int TILE_SIZE = 16;
    public static final int treeRemoveCost = 2;

    @Override
    public void create() {
        map = new Map(100*TILE_SIZE, 70*TILE_SIZE);
        map.load();
        gameScreen = new GameScreen(map);
        setScreen(gameScreen);
    }

    private Player player;
    private Timer timer;
    private FirstScreen firstScreen;
    private Database database;
    private Map map;
    private boolean isGameOver;
    private List<Vehicle> vehicles;
    private GameScreen gameScreen;
    private int WINDOW_WIDTH;
    private int WINDOW_HEIGHT;

    public void newGame(){}

    public void saveGame(){}

    public void loadGame(){}

    private void updateGame(){}

    private void gameOver(){}

    private void initializeEntities(){}

    public void changeSpeed(){}
}
