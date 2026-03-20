package hu.elte.sztech.azulejos;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.graphics.g2d.BitmapFont;


import java.awt.*;

public class GameScreen implements Screen
{
    private OrthogonalTiledMapRenderer mapRenderer;

    private OrthographicCamera camera;
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private Map map;

    // MINIMAP NECESSITIES
    private Texture minimapTexture;
    private static final int MINIMAP_X = 10;
    private static final int MINIMAP_Y = 10;
    private int MINIMAP_W ;
    private int MINIMAP_H;

    private BitmapFont font;
    private Texture roadTexture;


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
        shapeRenderer = new ShapeRenderer();

        // MINIMAP
        minimapTexture = new Texture("assets/mainmap.png");
        float minimapRatio = (float) minimapTexture.getWidth() / minimapTexture.getHeight();
        MINIMAP_W = 200;
        MINIMAP_H = (int)(MINIMAP_W / minimapRatio);

        font = new BitmapFont();
        roadTexture = new Texture(Gdx.files.internal("road.png"));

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


        // MINIMAP CLICK
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            int mouseX = Gdx.input.getX();
            int mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();

            if (mouseX >= MINIMAP_X && mouseX <= MINIMAP_X + MINIMAP_W
                && mouseY >= MINIMAP_Y && mouseY <= MINIMAP_Y + MINIMAP_H) {

                float relX = (mouseX - MINIMAP_X) / (float) MINIMAP_W;
                float relY = (mouseY - MINIMAP_Y) / (float) MINIMAP_H;

                camera.position.set(
                    relX * mapPixelWidth,
                    relY * mapPixelHeight,
                    0
                );
            }
        }


        // DRAWING
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        camera.update();
        mapRenderer.setView(camera);
        mapRenderer.render();

        batch.getProjectionMatrix().setToOrtho2D(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        batch.begin();
        batch.draw(minimapTexture, MINIMAP_X, MINIMAP_Y, MINIMAP_W, MINIMAP_H);
        batch.end();

        // + GameEngine.player.getFunds() TO BE DONE
        batch.begin();
        font.draw(batch, "FUNDS :", 10, Gdx.graphics.getHeight() - 10);
        //font.draw(batch, "I DONT KNOW YET", 10, Gdx.graphics.getHeight() - 30);
        batch.end();

        // BUTTON
        int btnX = Gdx.graphics.getWidth() - 48 - 10;
        int btnY = 10;
        batch.begin();
        batch.draw(roadTexture, btnX, btnY, 48, 48);
        batch.end();

        // BUTTON LISTENER SKELETON - TO DO LOGIC @szabi
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            int mx = Gdx.input.getX();
            int my = Gdx.graphics.getHeight() - Gdx.input.getY();
            if (mx >= btnX && mx <= btnX + 48 && my >= btnY && my <= btnY + 48) {
                System.out.println("Click!");
            }
        }

        // MINIMAP CAMERA AND FRAME
        float scaleX = MINIMAP_W / mapPixelWidth;
        float scaleY = MINIMAP_H / mapPixelHeight;
        float camW = camera.viewportWidth * camera.zoom * scaleX;
        float camH = camera.viewportHeight * camera.zoom * scaleY;
        float camX = MINIMAP_X + (camera.position.x - camera.viewportWidth * camera.zoom / 2f) * scaleX;
        float camY = MINIMAP_Y + (camera.position.y - camera.viewportHeight * camera.zoom / 2f) * scaleY;

        batch.getProjectionMatrix().setToOrtho2D(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        shapeRenderer.setProjectionMatrix(batch.getProjectionMatrix());
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(1f, 1f, 1f, 1f);
        shapeRenderer.rect(MINIMAP_X, MINIMAP_Y, MINIMAP_W, MINIMAP_H);
        shapeRenderer.rect(camX, camY, camW, camH);
        shapeRenderer.end();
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
        minimapTexture.dispose();
        mapRenderer.dispose();
        font.dispose();
        roadTexture.dispose();
        batch.dispose();
    }
}
