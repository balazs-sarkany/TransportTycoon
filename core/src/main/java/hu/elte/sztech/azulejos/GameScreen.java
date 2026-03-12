package hu.elte.sztech.azulejos;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;

public class GameScreen
{
    private int WINDOW_WIDTH;
    private int WINDOW_HEIGHT;
    private OrthogonalTiledMapRenderer mapRenderer;

    private OrthographicCamera camera;
    private SpriteBatch batch;

    public GameScreen(Map map) {
        camera = new OrthographicCamera();
        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        mapRenderer = new OrthogonalTiledMapRenderer(map.getTiledMap());
        batch = new SpriteBatch();
    }

    public void render() {
        mapRenderer.setView(camera);
        mapRenderer.render(); // Tiled layerek

        batch.begin();
        // járművek, UI elemek rajzolása
        //for (Vehicle v : vehicles) v.draw(batch);
        batch.end();
    }
}
