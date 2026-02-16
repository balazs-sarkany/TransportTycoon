package hu.elte.sztech.azulejos;

import com.badlogic.gdx.Game;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class GameEngine extends Game {
    @Override
    public void create() {
        setScreen(new FirstScreen());
    }
}