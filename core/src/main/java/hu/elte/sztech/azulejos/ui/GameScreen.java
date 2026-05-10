package hu.elte.sztech.azulejos.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Vector3;
import hu.elte.sztech.azulejos.worldmap.*;
import hu.elte.sztech.azulejos.core.TimeStat;
import hu.elte.sztech.azulejos.vehicles.Vehicle;
import hu.elte.sztech.azulejos.core.GameEngine;
import hu.elte.sztech.azulejos.worldmap.facilities.Facility;
import hu.elte.sztech.azulejos.vehicles.Bus;
import hu.elte.sztech.azulejos.vehicles.BigTruck;
import hu.elte.sztech.azulejos.vehicles.Taxi;
import hu.elte.sztech.azulejos.vehicles.SmallTruck;
import hu.elte.sztech.azulejos.worldmap.facilities.Factory;
import hu.elte.sztech.azulejos.core.Player;

public class GameScreen implements Screen
{
    private OrthogonalTiledMapRenderer mapRenderer;

    private OrthographicCamera camera;
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private Map map;

    // MINIMAP NECESSITIES
    private static final int MINIMAP_X = 10;
    private static final int MINIMAP_Y = 10;
    private static final int MINIMAP_W = 200;
    private int MINIMAP_H;

    private FrameBuffer minimapFbo;
    private TextureRegion     minimapRegion;
    private OrthographicCamera minimapCamera;
    private BitmapFont font;
    private Texture roadTexture;
    private Texture biggerRoadTexture;
    private Texture garageTextrue;
    private Texture busStopTexture;
    private Texture SmallBTexture;
    private Texture MediumBTexture;
    private Texture LargeBTexture;

    // PASSENGER TEXTURES
    private Texture passengerTex1;  // 1-2 utas
    private Texture passengerTex2;  // 3-4 utas
    private Texture passengerTex3;  // 5-7 utas
    private Texture passengerTex4;  // 7+  utas

    private final GameEngine gameEngine;
    private GarageMenuScreen garageMenu;

    private boolean roadMode = false;
    private boolean roadModeSmall = false;
    private boolean garageMode = false;
    private boolean busStopMode = false;
    private boolean bridgeMode1 = false;
    private boolean bridgeMode2 = false;
    private boolean bridgeMode3 = false;

    private Bridge selectedBridge = null;

    private int uniqueID = 0;

    // VEHICLES
    private Texture spriteSheet;
    private TextureRegion bigTruckRegion;
    private TextureRegion taxiRegion;
    private TextureRegion busRegion;
    private TextureRegion smallTruckRegion;

    private long lastMaintenanceTime = -1;

    private float roadPlaceTimer = 0f;
    private static final float ROAD_PLACE_INTERVAL = 0.08f;

    private float bridge1PlaceTimer = 0f;
    private float bridge2PlaceTimer = 0f;
    private float bridge3PlaceTimer = 0f;
    private static final float BRIDGE_PLACE_INTERVAL = 0.08f;

    /**
     * generating the map, minimap, textures to the vehicles and passengers, buttons
     * @param map - the map used in the game
     * @param gameEngine - the game engine behind the game
     */
    public GameScreen(Map map, GameEngine gameEngine) {
        this.map = map;
        this.gameEngine = gameEngine;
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
        float mapPixelW = map.getWidth()  * GameEngine.TILE_SIZE;
        float mapPixelH = map.getHeight() * GameEngine.TILE_SIZE;
        MINIMAP_H = (int)(MINIMAP_W * (mapPixelH / mapPixelW));

        minimapCamera = new OrthographicCamera();
        minimapCamera.setToOrtho(false, mapPixelW, mapPixelH);
        minimapCamera.position.set(mapPixelW / 2f, mapPixelH / 2f, 0);
        minimapCamera.update();

        minimapFbo    = new FrameBuffer(Pixmap.Format.RGBA8888, MINIMAP_W, MINIMAP_H, false);
        minimapRegion = new TextureRegion(minimapFbo.getColorBufferTexture());
        minimapRegion.flip(false, true);

        // FONT
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(
            Gdx.files.internal("PressStart2P-Regular.ttf")
        );
        FreeTypeFontGenerator.FreeTypeFontParameter param = new FreeTypeFontGenerator.FreeTypeFontParameter();
        param.size = 10;
        font = generator.generateFont(param);
        generator.dispose();

        roadTexture = new Texture(Gdx.files.internal("road.png"));
        biggerRoadTexture = new Texture(Gdx.files.internal("biggerRoad.jpeg"));
        garageTextrue = new Texture(Gdx.files.internal("garage.png"));
        busStopTexture = new Texture(Gdx.files.internal("busstop.png"));
        SmallBTexture = new Texture(Gdx.files.internal("SmallB.png"));
        MediumBTexture = new Texture(Gdx.files.internal("MediumB.png"));
        LargeBTexture = new Texture(Gdx.files.internal("LargeB.png"));

        // PASSENGER TEXTURES
        passengerTex1 = new Texture(Gdx.files.internal("p1.PNG"));
        passengerTex2 = new Texture(Gdx.files.internal("p2.PNG"));
        passengerTex3 = new Texture(Gdx.files.internal("p3.PNG"));
        passengerTex4 = new Texture(Gdx.files.internal("p4.PNG"));

        // VEHICLES
        spriteSheet = new Texture(Gdx.files.internal("assets/CP_V1.0.4-extruded.png"));
        smallTruckRegion = new TextureRegion(spriteSheet, 196, 680, 64, 37);
        taxiRegion = new TextureRegion(spriteSheet, 194, 583, 72, 37);
        busRegion = new TextureRegion(spriteSheet, 26, 674, 93, 41);
        bigTruckRegion = new TextureRegion(spriteSheet, 26, 580, 97, 38);

        garageMenu = new GarageMenuScreen(gameEngine);
    }

    private void renderToMinimap() {
        minimapFbo.begin();

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        mapRenderer.setView(minimapCamera);
        mapRenderer.render();

        minimapFbo.end();

        Gdx.gl.glViewport(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }


    @Override
    public void show() {
        Gdx.input.setInputProcessor(null);
    }

    /**
     * contains bankruptcy check, maintenance cost
     * all updates that are needed, forest, passengers, minimap, button highlight, camera position ...
     * includes buttons, button handlers, the time
     * @param v
     */
    @Override
    public void render(float v) {
        // TIMER
        gameEngine.getGameTimer().update(v);

        // MAINTENANCE COST
        long currentTime = gameEngine.getGameTimer().getTime();
        if (currentTime > 0 && currentTime % 30 == 0 && currentTime != lastMaintenanceTime) {
            lastMaintenanceTime = currentTime;
            for (Vehicle vehicle : gameEngine.getPlayer().vehicles) {
                Player.addMoney(-vehicle.maintenanceCost);
            }
        }

        // BANKRUPTCY CHECK
        if (gameEngine.getPlayer().getFunds() <= 0) {
            System.out.println("GAME OVER");
            gameEngine.gameOver();
            return;
        }

        // ------- FOREST UPDATE -------------
        if (gameEngine.getGameTimer().getStatus() != TimeStat.PAUSED) {
            for (Forest f : map.getForests()) {
                if (!f.isRemovable) {
                    f.produce(v, gameEngine.getGameTimer());
                }
                f.update(v, map);
            }
            for (Facility facility : map.getFacilities()) {
                if (!(facility instanceof Factory))
                {
                    facility.produce(v, gameEngine.getGameTimer());
                }
            }
            for (BusStop bs : gameEngine.getPlayer().busStops) {
                bs.update(v, gameEngine.getPlayer().busStops);
            }
        }

        // ------ KEYDOWN / WASD----------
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

        // CAMERA POSITION
        camera.position.x = Math.max(camHalfW, Math.min(mapPixelWidth - camHalfW, camera.position.x));
        camera.position.y = Math.max(camHalfH, Math.min(mapPixelHeight - camHalfH, camera.position.y));

        // ----- ZOOM / MAX / MIN---------
        if (Gdx.input.isKeyPressed(Input.Keys.Q)) camera.zoom += 0.02f;
        if (Gdx.input.isKeyPressed(Input.Keys.E)) camera.zoom -= 0.02f;

        camera.zoom = Math.min(camera.zoom,
            Math.min(
                mapPixelWidth / camera.viewportWidth,
                mapPixelHeight / camera.viewportHeight
            )
        );
        camera.zoom = Math.max(camera.zoom, 0.5f);


        // ----------------- MINIMAP CLICK ------------------------
        float mapPixelW = map.getWidth()  * GameEngine.TILE_SIZE;
        float mapPixelH = map.getHeight() * GameEngine.TILE_SIZE;

        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            int mouseX = Gdx.input.getX();
            int mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();
            if (mouseX >= MINIMAP_X && mouseX <= MINIMAP_X + MINIMAP_W
                && mouseY >= MINIMAP_Y && mouseY <= MINIMAP_Y + MINIMAP_H) {
                float relX = (mouseX - MINIMAP_X) / (float) MINIMAP_W;
                float relY = (mouseY - MINIMAP_Y) / (float) MINIMAP_H;
                camera.position.set(relX * mapPixelW, relY * mapPixelH, 0);
            }
        }

        renderToMinimap();

        // DRAWING
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        camera.update();
        mapRenderer.setView(camera);
        mapRenderer.render();


        // -------------- VEHICLES --------------------------
        for (Vehicle vehicle : gameEngine.getPlayer().vehicles) {
            if (gameEngine.getGameTimer().getStatus() != TimeStat.PAUSED) {
                float speedMultiplier = 1f;
                if (gameEngine.getGameTimer().getStatus() == TimeStat.FAST_2X) speedMultiplier = 2f;
                else if (gameEngine.getGameTimer().getStatus() == TimeStat.FAST_4X) speedMultiplier = 4f;
                vehicle.move(v * speedMultiplier, map, gameEngine.getPlayer().vehicles);
            }
        }
        gameEngine.getPlayer().vehicles.removeIf(vehicle -> vehicle.markedForRemoval);

        if (gameEngine.getGameTimer().getStatus() != TimeStat.PAUSED) {
            float speedMultiplier = 1f;
            if (gameEngine.getGameTimer().getStatus() == TimeStat.FAST_2X) speedMultiplier = 2f;
            else if (gameEngine.getGameTimer().getStatus() == TimeStat.FAST_4X) speedMultiplier = 4f;
            for (RepairShop shop : gameEngine.getPlayer().repairShops) {
                shop.update(v * speedMultiplier);
            }
        }

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        for (Vehicle vehicle : gameEngine.getPlayer().vehicles) {
            if (vehicle.inRepair) continue;
            TextureRegion region;
            if (vehicle instanceof BigTruck) region = bigTruckRegion;
            else if (vehicle instanceof SmallTruck) region = smallTruckRegion;
            else if (vehicle instanceof Bus) region = busRegion;
            else if (vehicle instanceof Taxi) region = taxiRegion;
            else region = smallTruckRegion;

            float drawX = vehicle.gridX * GameEngine.TILE_SIZE;
            float drawY = vehicle.gridY * GameEngine.TILE_SIZE;
            float rotation = 0f;
            float drawW = GameEngine.TILE_SIZE * 2;
            float drawH = GameEngine.TILE_SIZE;

            if (vehicle.directionX > 0) {
                drawX = vehicle.gridX * GameEngine.TILE_SIZE + GameEngine.TILE_SIZE * 2;
                drawW = -GameEngine.TILE_SIZE * 2;
            } else if (vehicle.directionX < 0) {
                drawW = GameEngine.TILE_SIZE * 2;
            } else if (vehicle.directionY > 0) {
                rotation = 270f;
            } else if (vehicle.directionY < 0) {
                rotation = 90f;
            }

            batch.draw(region,
                drawX, drawY,
                GameEngine.TILE_SIZE / 2f, GameEngine.TILE_SIZE / 2f,
                drawW, drawH,
                1f, 1f,
                rotation);
        }
        batch.end();

        // PASSENGER SPAWN UPDATE + RENDER
        java.util.List<BusStop> busStops = gameEngine.getPlayer().busStops;
        if (busStops != null && !busStops.isEmpty()) {
            if (gameEngine.getGameTimer().getStatus() != TimeStat.PAUSED) {
                float speedMult = 1f;
                if (gameEngine.getGameTimer().getStatus() == TimeStat.FAST_2X) speedMult = 2f;
                else if (gameEngine.getGameTimer().getStatus() == TimeStat.FAST_4X) speedMult = 4f;
                for (BusStop stop : busStops) {
                    stop.update(v * speedMult, busStops);
                }
            }
            batch.setProjectionMatrix(camera.combined);
            batch.begin();
            for (BusStop stop : busStops) {
                int n = stop.getWaitingPassengers().size();
                if (n == 0) continue;
                Texture tex;
                if      (n <= 2) tex = passengerTex1;
                else if (n <= 4) tex = passengerTex2;
                else if (n <= 7) tex = passengerTex3;
                else             tex = passengerTex4;
                float px = stop.getVisualX() * GameEngine.TILE_SIZE;
                float py = stop.getVisualY() * GameEngine.TILE_SIZE;
                batch.draw(tex, px, py, GameEngine.TILE_SIZE, GameEngine.TILE_SIZE);
            }
            batch.end();
        }


        batch.getProjectionMatrix().setToOrtho2D(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        shapeRenderer.setProjectionMatrix(batch.getProjectionMatrix());

        // MINIMAP kirajzolása (FBO textúra)
        batch.begin();
        batch.draw(minimapRegion, MINIMAP_X, MINIMAP_Y, MINIMAP_W, MINIMAP_H);
        batch.end();

        // MINIMAP keret + piros nézőpont-jelző
        float mmScaleX = MINIMAP_W / mapPixelW;
        float mmScaleY = MINIMAP_H / mapPixelH;
        float camRectW = camera.viewportWidth  * camera.zoom * mmScaleX;
        float camRectH = camera.viewportHeight * camera.zoom * mmScaleY;
        float camRectX = MINIMAP_X + (camera.position.x - camera.viewportWidth  * camera.zoom / 2f) * mmScaleX;
        float camRectY = MINIMAP_Y + (camera.position.y - camera.viewportHeight * camera.zoom / 2f) * mmScaleY;

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.rect(MINIMAP_X, MINIMAP_Y, MINIMAP_W, MINIMAP_H);
        shapeRenderer.setColor(Color.RED);
        shapeRenderer.rect(camRectX, camRectY, camRectW, camRectH);
        shapeRenderer.end();


        int totalMaintenance = 0;
        for (Vehicle vehicle : gameEngine.getPlayer().vehicles) {
            totalMaintenance += vehicle.maintenanceCost;
        }

        // UPPER LEFT CORNER
        batch.begin();
        font.draw(batch, "FUNDS :" + GameEngine.player.getFunds(), 10, Gdx.graphics.getHeight() - 10);
        font.draw(batch, "NUMBER OF GARAGES OWNED : " + GameEngine.player.countRepairShops(), 10, Gdx.graphics.getHeight() - 30);
        font.draw(batch, "MAINTENANCE: " + totalMaintenance + "/30s", 10, Gdx.graphics.getHeight() - 50);
        batch.end();

        // ------------- ROAD BUTTON ------------------------
        int btnX = Gdx.graphics.getWidth() - 48 - 10;
        int btnY = 10;
        batch.begin();
        batch.draw(biggerRoadTexture, btnX, btnY, 48, 48);
        batch.end();

        //Small Road button
        int btnSX = Gdx.graphics.getWidth() - 48 - 10 - 80;
        int btnSY = 10;
        batch.begin();
        batch.draw(roadTexture, btnSX, btnSY, 48, 48);
        batch.end();

        // GARAGE BUTTON
        int btnGX = Gdx.graphics.getWidth() - 48 - 10 - 170; // -80 eddig
        int btnGY = 10;
        batch.begin();
        batch.draw(garageTextrue, btnGX, btnGY, 60, 60);
        batch.end();

        // BUS STOP BUTTON
        int btnBX = Gdx.graphics.getWidth() - 48 - 10;
        int btnBY = 10 + 48 + 10;
        batch.begin();
        batch.draw(busStopTexture, btnBX, btnBY, 48, 48);
        batch.end();

        // SMALL BRIDGE BUTTON
        int btnBrX = Gdx.graphics.getWidth() - 48 - 10;
        int btnBrY = 10 + 116;
        batch.begin();
        batch.draw(SmallBTexture, btnBrX, btnBrY, 48, 48);
        batch.end();

        // MEDIUM BRIDGE BUTTON
        int btnMBrX = Gdx.graphics.getWidth() - 48 - 10 - 80;
        int btnMBrY = 10 + 116;
        batch.begin();
        batch.draw(MediumBTexture, btnMBrX, btnMBrY, 48, 48);
        batch.end();

        // LARGE BRIDGE BUTTON
        int btnLBrX = Gdx.graphics.getWidth() - 48 - 10 - 160;
        int btnLBrY = 10 + 116;
        batch.begin();
        batch.draw(LargeBTexture, btnLBrX, btnLBrY, 48, 48);
        batch.end();


        // ----------- ACTIVE MODE HIGHLIGHT BORDERS -----------
        if (roadMode || roadModeSmall ||garageMode || busStopMode || bridgeMode1 || bridgeMode2 || bridgeMode3) {
            shapeRenderer.setProjectionMatrix(batch.getProjectionMatrix());
            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            shapeRenderer.setColor(1f, 1f, 1f, 1f);
            int border = 3;
            if (roadMode)    shapeRenderer.rect(btnX  - border, btnY  - border, 48 + border * 2, 48 + border * 2);
            if (roadModeSmall)    shapeRenderer.rect(btnSX  - border, btnSY  - border, 48 + border * 2, 48 + border * 2);
            if (garageMode)  shapeRenderer.rect(btnGX - border, btnGY - border, 60 + border * 2, 60 + border * 2);
            if (busStopMode) shapeRenderer.rect(btnBX - border, btnBY - border, 48 + border * 2, 48 + border * 2);
            if (bridgeMode1)
                shapeRenderer.rect(btnBrX - border, btnBrY - border, 48 + border * 2, 48 + border * 2);
            if (bridgeMode2)
                shapeRenderer.rect(btnMBrX - border, btnMBrY - border, 48 + border * 2, 48 + border * 2);
            if (bridgeMode3)
                shapeRenderer.rect(btnLBrX - border, btnLBrY - border, 48 + border * 2, 48 + border * 2);
            shapeRenderer.end();
            Gdx.gl.glDisable(GL20.GL_BLEND);
        }

        // ------------------ TIMER --------------------------
        int btnW = 48, btnH = 30;
        int speedBtnY = Gdx.graphics.getHeight() - btnH - 45;
        int[] speedBtnX = {
            Gdx.graphics.getWidth() - 4 * (btnW + 5) - 10,
            Gdx.graphics.getWidth() - 3 * (btnW + 5) - 10,
            Gdx.graphics.getWidth() - 2 * (btnW + 5) - 10,
            Gdx.graphics.getWidth() - 1 * (btnW + 5) - 10
        };
        String[] speedLabels = { " P", " 1x", " 2x", " 4x" };
        TimeStat[] speedStats = { TimeStat.PAUSED, TimeStat.NORMAL, TimeStat.FAST_2X, TimeStat.FAST_4X };

        int panelX = speedBtnX[0] - 8;
        int panelY = speedBtnY - 8;
        int panelW = 4 * (btnW + 5) + 16;
        int panelH = btnH + 25 + 5 + 8 + 16;
        int timerBgY = speedBtnY + btnH + 5;

        batch.getProjectionMatrix().setToOrtho2D(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        shapeRenderer.setProjectionMatrix(batch.getProjectionMatrix());

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.1f, 0.1f, 0.15f, 0.5f);
        shapeRenderer.rect(panelX, panelY, panelW, panelH);
        for (int i = 0; i < 4; i++) {
            TimeStat current = gameEngine.getGameTimer().getStatus();
            if (current == speedStats[i]) shapeRenderer.setColor(0.4f, 0.4f, 0.9f, 0.9f);
            else shapeRenderer.setColor(0.2f, 0.2f, 0.28f, 0.7f);
            shapeRenderer.rect(speedBtnX[i], speedBtnY, btnW, btnH);
        }
        shapeRenderer.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(0.7f, 0.7f, 1.0f, 1f);
        shapeRenderer.rect(panelX, panelY, panelW, panelH);
        for (int i = 0; i < 4; i++) {
            shapeRenderer.rect(speedBtnX[i], speedBtnY, btnW, btnH);
        }
        shapeRenderer.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.begin();
        font.setColor(0.9f, 0.9f, 1f, 1f);
        font.draw(batch, gameEngine.getGameTimer().getFormattedTime(), panelX + panelW/2 - 15, timerBgY + 18);
        for (int i = 0; i < 4; i++) {
            font.draw(batch, speedLabels[i], speedBtnX[i] + 10, speedBtnY + 20);
        }
        font.setColor(1f, 1f, 1f, 1f);
        batch.end();

        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            int mx = Gdx.input.getX();
            int my = Gdx.graphics.getHeight() - Gdx.input.getY();
            for (int i = 0; i < 4; i++) {
                if (mx >= speedBtnX[i] && mx <= speedBtnX[i] + btnW
                    && my >= speedBtnY && my <= speedBtnY + btnH) {
                    gameEngine.getGameTimer().setStatus(speedStats[i]);
                }
            }
        }

        // ----------- ROAD MODE BUTTON PRESSED ----------------
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            int mx = Gdx.input.getX();
            int my = Gdx.graphics.getHeight() - Gdx.input.getY();
            if (mx >= btnX && mx <= btnX + 48 && my >= btnY && my <= btnY + 48) {
                roadMode = !roadMode;
                roadModeSmall = false;
                garageMode = false;
                busStopMode = false;
                bridgeMode1 = false;
                bridgeMode2 = false;
                bridgeMode3 = false;
                System.out.println("ROAD MODE = " + roadMode);
            }

        }

        if (roadMode && Gdx.input.isButtonPressed(Input.Buttons.LEFT)) {

            int mx = Gdx.input.getX();
            int my = Gdx.input.getY();
            int myFlipped = Gdx.graphics.getHeight() - my;

            boolean overButton = mx >= btnX && mx <= btnX + 48 && myFlipped >= btnY && myFlipped <= btnY + 48;
            boolean overMinimap = mx >= MINIMAP_X && mx <= MINIMAP_X + MINIMAP_W &&
                my >= MINIMAP_Y && my <= MINIMAP_Y + MINIMAP_H;

            if (!overButton && !overMinimap) {
                roadPlaceTimer -= Gdx.graphics.getDeltaTime();

                if (roadPlaceTimer <= 0f) {
                    roadPlaceTimer = ROAD_PLACE_INTERVAL;

                    Vector3 world = camera.unproject(new Vector3(mx, my, 0));
                    int tileX = (int)(world.x / GameEngine.TILE_SIZE);
                    int tileY = (int)(world.y / GameEngine.TILE_SIZE);

                    int size = 2;

                    boolean success = gameEngine.getPlayer().buildRoad(map, tileX, tileY, gameEngine.getPlayer().vehicles, size);

                    if (success) {
                        System.out.println("Road placed at " + tileX + ", " + tileY);
                    } else {
                        System.out.println("Cannot place road here.");
                    }
                }
            }
        } else {
            roadPlaceTimer = 0f; // Reset timer when mouse is released
        }

        // ----------- ROAD MODE SMALL BUTTON PRESSED ----------------
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            int mx = Gdx.input.getX();
            int my = Gdx.graphics.getHeight() - Gdx.input.getY();
            if (mx >= btnSX && mx <= btnSX + 48 && my >= btnSY && my <= btnSY + 48) {
                roadModeSmall = !roadModeSmall;
                roadMode = false;
                garageMode = false;
                busStopMode = false;
                bridgeMode1 = false;
                bridgeMode2 = false;
                bridgeMode3 = false;
                System.out.println("ROAD MODE = " + roadModeSmall);
            }

        }

        if (roadModeSmall && Gdx.input.isButtonPressed(Input.Buttons.LEFT)) {

            int mx = Gdx.input.getX();
            int my = Gdx.input.getY();
            int myFlipped = Gdx.graphics.getHeight() - my;

            boolean overButton = mx >= btnSX && mx <= btnSX + 48 && myFlipped >= btnSY && myFlipped <= btnSY + 48;
            boolean overMinimap = mx >= MINIMAP_X && mx <= MINIMAP_X + MINIMAP_W &&
                my >= MINIMAP_Y && my <= MINIMAP_Y + MINIMAP_H;

            if (!overButton && !overMinimap) {
                roadPlaceTimer -= Gdx.graphics.getDeltaTime();

                if (roadPlaceTimer <= 0f) {
                    roadPlaceTimer = ROAD_PLACE_INTERVAL;

                    Vector3 world = camera.unproject(new Vector3(mx, my, 0));
                    int tileX = (int)(world.x / GameEngine.TILE_SIZE);
                    int tileY = (int)(world.y / GameEngine.TILE_SIZE);

                    int size = 1;

                    boolean success = gameEngine.getPlayer().buildRoad(map, tileX, tileY, gameEngine.getPlayer().vehicles, size);

                    if (success) {
                        System.out.println("Road placed at " + tileX + ", " + tileY);
                    } else {
                        System.out.println("Cannot place road here.");
                    }
                }
            }
        } else {
            roadPlaceTimer = 0f; // Reset timer when mouse is released
        }

        // ----------- BRIDGE1 MODE BUTTON PRESSED ----------------
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            int mx = Gdx.input.getX();
            int my = Gdx.graphics.getHeight() - Gdx.input.getY();

            if (mx >= btnBrX && mx <= btnBrX + 48 && my >= btnBrY && my <= btnBrY + 48) {
                bridgeMode1 = !bridgeMode1;
                roadMode = false;
                roadModeSmall = false;
                garageMode = false;
                busStopMode = false;
                bridgeMode2 = false;
                bridgeMode3 = false;
                selectedBridge = new SmallBridge();
                System.out.println("BRIDGE1 MODE = " + bridgeMode1);
            }
        }

        if (bridgeMode1 && Gdx.input.isButtonPressed(Input.Buttons.LEFT)) {
            int mx = Gdx.input.getX();
            int my = Gdx.input.getY();
            int myFlipped = Gdx.graphics.getHeight() - my;

            boolean overButton = mx >= btnBrX && mx <= btnBrX + 48 && myFlipped >= btnBrY && myFlipped <= btnBrY + 48;
            boolean overMinimap = mx >= MINIMAP_X && mx <= MINIMAP_X + MINIMAP_W &&
                my >= MINIMAP_Y && my <= MINIMAP_Y + MINIMAP_H;

            if (!overButton && !overMinimap) {
                bridge1PlaceTimer -= Gdx.graphics.getDeltaTime();

                if (bridge1PlaceTimer <= 0f) {
                    bridge1PlaceTimer = BRIDGE_PLACE_INTERVAL;

                    Vector3 world = camera.unproject(new Vector3(mx, my, 0));
                    int tileX = (int)(world.x / GameEngine.TILE_SIZE);
                    int tileY = (int)(world.y / GameEngine.TILE_SIZE);

                    boolean success = gameEngine.getPlayer().buildBridge(
                        map, tileX, tileY, gameEngine.getPlayer().vehicles, selectedBridge
                    );

                    if (success) {
                        System.out.println("Bridge1 placed at " + tileX + ", " + tileY);
                    } else {
                        System.out.println("Cannot place bridge1 here.");
                    }
                }
            }
        } else {
            bridge1PlaceTimer = 0f;
        }

        // ----------- BRIDGE2 MODE BUTTON PRESSED ----------------
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            int mx = Gdx.input.getX();
            int my = Gdx.graphics.getHeight() - Gdx.input.getY();

            if (mx >= btnMBrX && mx <= btnMBrX + 48 && my >= btnMBrY && my <= btnMBrY + 48) {
                bridgeMode2 = !bridgeMode2;
                roadMode = false;
                roadModeSmall = false;
                garageMode = false;
                busStopMode = false;
                bridgeMode1 = false;
                bridgeMode3 = false;
                selectedBridge = new MediumBridge();
                System.out.println("BRIDGE2 MODE = " + bridgeMode2);
            }
        }

        if (bridgeMode2 && Gdx.input.isButtonPressed(Input.Buttons.LEFT)) {
            int mx = Gdx.input.getX();
            int my = Gdx.input.getY();
            int myFlipped = Gdx.graphics.getHeight() - my;

            boolean overButton = mx >= btnMBrX && mx <= btnMBrX + 48 && myFlipped >= btnMBrY && myFlipped <= btnMBrY + 48;
            boolean overMinimap = mx >= MINIMAP_X && mx <= MINIMAP_X + MINIMAP_W &&
                my >= MINIMAP_Y && my <= MINIMAP_Y + MINIMAP_H;

            if (!overButton && !overMinimap) {
                bridge2PlaceTimer -= Gdx.graphics.getDeltaTime();

                if (bridge2PlaceTimer <= 0f) {
                    bridge2PlaceTimer = BRIDGE_PLACE_INTERVAL;

                    Vector3 world = camera.unproject(new Vector3(mx, my, 0));
                    int tileX = (int)(world.x / GameEngine.TILE_SIZE);
                    int tileY = (int)(world.y / GameEngine.TILE_SIZE);

                    boolean success = gameEngine.getPlayer().buildBridge(
                        map, tileX, tileY, gameEngine.getPlayer().vehicles, selectedBridge
                    );

                    if (success) {
                        System.out.println("Bridge2 placed at " + tileX + ", " + tileY);
                    } else {
                        System.out.println("Cannot place bridge2 here.");
                    }
                }
            }
        } else {
            bridge2PlaceTimer = 0f;
        }

        // ----------- BRIDGE3 MODE BUTTON PRESSED ----------------
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            int mx = Gdx.input.getX();
            int my = Gdx.graphics.getHeight() - Gdx.input.getY();

            if (mx >= btnLBrX && mx <= btnLBrX + 48 && my >= btnLBrY && my <= btnLBrY + 48) {
                bridgeMode3 = !bridgeMode3;
                roadMode = false;
                roadModeSmall = false;
                garageMode = false;
                busStopMode = false;
                bridgeMode2 = false;
                bridgeMode1 = false;
                selectedBridge = new LargeBridge();
                System.out.println("BRIDGE3 MODE = " + bridgeMode3);
            }
        }

        if (bridgeMode3 && Gdx.input.isButtonPressed(Input.Buttons.LEFT)) {
            int mx = Gdx.input.getX();
            int my = Gdx.input.getY();
            int myFlipped = Gdx.graphics.getHeight() - my;

            boolean overButton = mx >= btnLBrX && mx <= btnLBrX + 48 && myFlipped >= btnLBrY && myFlipped <= btnLBrY + 48;
            boolean overMinimap = mx >= MINIMAP_X && mx <= MINIMAP_X + MINIMAP_W &&
                my >= MINIMAP_Y && my <= MINIMAP_Y + MINIMAP_H;

            if (!overButton && !overMinimap) {
                bridge3PlaceTimer -= Gdx.graphics.getDeltaTime();

                if (bridge3PlaceTimer <= 0f) {
                    bridge3PlaceTimer = BRIDGE_PLACE_INTERVAL;

                    Vector3 world = camera.unproject(new Vector3(mx, my, 0));
                    int tileX = (int)(world.x / GameEngine.TILE_SIZE);
                    int tileY = (int)(world.y / GameEngine.TILE_SIZE);

                    boolean success = gameEngine.getPlayer().buildBridge(
                        map, tileX, tileY, gameEngine.getPlayer().vehicles, selectedBridge
                    );

                    if (success) {
                        System.out.println("Bridge3 placed at " + tileX + ", " + tileY);
                    } else {
                        System.out.println("Cannot place bridge3 here.");
                    }
                }
            }
        } else {
            bridge3PlaceTimer = 0f;
        }


        // ----------- GARAGE MODE BUTTON PRESSED ----------------
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            int mx = Gdx.input.getX();
            int my = Gdx.graphics.getHeight() - Gdx.input.getY();
            if (mx >= btnGX && mx <= btnGX + 60 && my >= btnGY && my <= btnGY + 60) {
                garageMode = !garageMode;
                roadMode = false;
                roadModeSmall = false;
                busStopMode = false;
                bridgeMode1 = false;
                bridgeMode2 = false;
                bridgeMode3 = false;
                System.out.println("GARAGE MODE = " + garageMode);
            }
        }

        if (garageMode && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            int mx = Gdx.input.getX();
            int my = Gdx.graphics.getHeight() - Gdx.input.getY();

            boolean onGarageBtn = mx >= btnGX && mx <= btnGX + 60
                && my >= btnGY && my <= btnGY + 60;
            boolean onMinimap = mx >= MINIMAP_X && mx <= MINIMAP_X + MINIMAP_W
                && my >= MINIMAP_Y && my <= MINIMAP_Y + MINIMAP_H;

            if (!onGarageBtn && !onMinimap) {
                Vector3 world = camera.unproject(new Vector3(mx, Gdx.input.getY(), 0));
                int tileX = (int)(world.x / GameEngine.TILE_SIZE);
                int tileY = (int)(world.y / GameEngine.TILE_SIZE);

                boolean success = gameEngine.getPlayer().buildRepairShop(map, tileX, tileY);
                if (success) {
                    garageMode = false;
                } else {
                    System.out.println("Cannot place garage here.");
                }
            }
        }

        // ----------- BUS STOP MODE BUTTON PRESSED ----------------
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            int mx = Gdx.input.getX();
            int my = Gdx.graphics.getHeight() - Gdx.input.getY();
            if (mx >= btnBX && mx <= btnBX + 48 && my >= btnBY && my <= btnBY + 48) {
                busStopMode = !busStopMode;
                roadMode = false;
                roadModeSmall = false;
                garageMode = false;
                bridgeMode1 = false;
                bridgeMode2 = false;
                bridgeMode3 = false;
                System.out.println("BUS STOP MODE = " + busStopMode);
            }
        }
        if (busStopMode && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            int mx = Gdx.input.getX();
            int my = Gdx.graphics.getHeight() - Gdx.input.getY();

            boolean onBSBtn = mx >= btnBX && mx <= btnBX + 48
                && my >= btnBY && my <= btnBY + 48;
            boolean onMinimap = mx >= MINIMAP_X && mx <= MINIMAP_X + MINIMAP_W
                && my >= MINIMAP_Y && my <= MINIMAP_Y + MINIMAP_H;

            if (!onBSBtn && !onMinimap) {
                Vector3 world = camera.unproject(new Vector3(mx, Gdx.input.getY(), 0));
                int tileX = (int)(world.x / GameEngine.TILE_SIZE);
                int tileY = (int)(world.y / GameEngine.TILE_SIZE);

                boolean success = gameEngine.getPlayer().buildBusStop(map, tileX, tileY, new BusStop(uniqueID, 150));                uniqueID ++;
                if (success) {
                    busStopMode = false;
                } else {
                    System.out.println("Cannot place Bus Stop here.");
                }
            }

        }
        // -------- GARAGE CLICK DETECTION (NO garageMode) --------
        if (garageMenu.isOpen()) {
            garageMenu.update(v);
            return;
        }

        if (!roadMode && !roadModeSmall && !garageMode && !busStopMode && !bridgeMode1 && !bridgeMode2 && !bridgeMode3
            && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {

            int mx = Gdx.input.getX();
            int my = Gdx.graphics.getHeight() - Gdx.input.getY();

            boolean onMinimap = mx >= MINIMAP_X && mx <= MINIMAP_X + MINIMAP_W
                && my >= MINIMAP_Y && my <= MINIMAP_Y + MINIMAP_H;

            if (!onMinimap) {
                Vector3 world = camera.unproject(new Vector3(mx, Gdx.input.getY(), 0));
                int tileX = (int)(world.x / GameEngine.TILE_SIZE);
                int tileY = (int)(world.y / GameEngine.TILE_SIZE);

                for (RepairShop shop : gameEngine.getPlayer().repairShops) {
                    if (tileX >= shop.getX() && tileX < shop.getX() + shop.getWidth()
                        && tileY >= shop.getY() && tileY < shop.getY() + shop.getHeight()) {
                        garageMenu.open(shop);
                        break;
                    }
                }
            }
        }

        // ---------- MINIMAP CAMERA AND FRAME --------------------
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
    public Map getMap() {return map;}
    @Override
    public void resize(int i, int i1) {
        // RESIZABLE WINDOW
        camera.viewportWidth = i;
        camera.viewportHeight = i1;
        camera.update();

        if (minimapFbo != null) minimapFbo.dispose();
        minimapFbo    = new FrameBuffer(Pixmap.Format.RGBA8888, MINIMAP_W, MINIMAP_H, false);
        minimapRegion = new TextureRegion(minimapFbo.getColorBufferTexture());
        minimapRegion.flip(false, true);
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
        minimapFbo.dispose();
        mapRenderer.dispose();
        font.dispose();
        roadTexture.dispose();
        biggerRoadTexture.dispose();
        garageTextrue.dispose();
        busStopTexture.dispose();
        spriteSheet.dispose();
        batch.dispose();
        shapeRenderer.dispose();
        garageMenu.dispose();
        SmallBTexture.dispose();
        MediumBTexture.dispose();
        LargeBTexture.dispose();
        passengerTex1.dispose();
        passengerTex2.dispose();
        passengerTex3.dispose();
        passengerTex4.dispose();

    }
}
