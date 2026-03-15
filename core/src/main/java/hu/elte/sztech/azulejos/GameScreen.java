package hu.elte.sztech.azulejos;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;

public class GameScreen implements Screen
{
    private int WINDOW_WIDTH;
    private int WINDOW_HEIGHT;
    private OrthogonalTiledMapRenderer mapRenderer;

    private OrthographicCamera camera;
    private SpriteBatch batch;
    private Map map;

    public GameScreen(Map map) {
        this.map = map;
        // CAMERA CREATION
        camera = new OrthographicCamera();
        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        camera.zoom = 1.25f;
        camera.position.set(
            (map.getWidth() * GameEngine.TILE_SIZE) / 2f,
            (map.getHeight() * GameEngine.TILE_SIZE) / 2f,
            0
        );
        mapRenderer = new OrthogonalTiledMapRenderer(map.getTiledMap());
        batch = new SpriteBatch();
    }

    @Override
    public void show() {

    }

    @Override
    public void render(float v) {
        // KEYDOWN / WASD
        float speed = 500f * v;
        if (Gdx.input.isKeyPressed(Input.Keys.W)) camera.translate(0, speed);
        if (Gdx.input.isKeyPressed(Input.Keys.S)) camera.translate(0, -speed);
        if (Gdx.input.isKeyPressed(Input.Keys.A)) camera.translate(-speed, 0);
        if (Gdx.input.isKeyPressed(Input.Keys.D)) camera.translate(speed, 0);

        // MAP MEASUREMENTS
        float mapPixelWidth = map.getWidth() * GameEngine.TILE_SIZE;
        float mapPixelHeight = map.getHeight() * GameEngine.TILE_SIZE;

        // HALFWAY
        float camHalfW = camera.viewportWidth * camera.zoom / 2f;
        float camHalfH = camera.viewportHeight * camera.zoom / 2f;

        // CAMERA POSITION /
        camera.position.x = Math.max(camHalfW, Math.min(mapPixelWidth - camHalfW, camera.position.x));
        camera.position.y = Math.max(camHalfH, Math.min(mapPixelHeight - camHalfH, camera.position.y));

        // ZOOM / MAX / MIN
        if (Gdx.input.isKeyPressed(Input.Keys.Q)) camera.zoom += 0.02f;
        if (Gdx.input.isKeyPressed(Input.Keys.E)) camera.zoom -= 0.02f;

        camera.zoom = Math.min(camera.zoom,
            Math.min(
                mapPixelWidth / camera.viewportWidth,
                mapPixelHeight / camera.viewportHeight
            )
        );
        camera.zoom = Math.max(camera.zoom, 0.5f);

        // DRAWING
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        camera.update();
        mapRenderer.setView(camera);
        mapRenderer.render();

        batch.begin();
        batch.end();
    }

    @Override
    public void resize(int i, int i1) {
        // RESIZABLE WINDOW
        camera.viewportWidth = i;
        camera.viewportHeight = i1;
        camera.update();
    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void hide() {

    }

    @Override
    public void dispose() {

    }
}
