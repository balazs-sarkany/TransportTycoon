package hu.elte.sztech.azulejos.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import hu.elte.sztech.azulejos.core.GameEngine;
import hu.elte.sztech.azulejos.core.Player;
import hu.elte.sztech.azulejos.vehicles.BigTruck;
import hu.elte.sztech.azulejos.vehicles.Bus;
import hu.elte.sztech.azulejos.vehicles.SmallTruck;
import hu.elte.sztech.azulejos.vehicles.Taxi;
import hu.elte.sztech.azulejos.vehicles.Vehicle;
import hu.elte.sztech.azulejos.worldmap.City;
import hu.elte.sztech.azulejos.worldmap.RepairShop;
import hu.elte.sztech.azulejos.worldmap.facilities.Factory;
import hu.elte.sztech.azulejos.worldmap.facilities.Farm;
import hu.elte.sztech.azulejos.worldmap.facilities.Facility;
import hu.elte.sztech.azulejos.worldmap.facilities.Material;
import hu.elte.sztech.azulejos.worldmap.facilities.Materials;
import hu.elte.sztech.azulejos.worldmap.facilities.Mine;
import hu.elte.sztech.azulejos.worldmap.Forest;
import hu.elte.sztech.azulejos.worldmap.Sprite;

import java.util.List;
import java.util.ArrayList;

public class GarageMenuScreen {

    public enum MenuState { CLOSED, MAIN, BUY, SELL, BUY_SELECT_FROM, BUY_SELECT_STOPS }
    private MenuState state = MenuState.CLOSED;

    private final GameEngine gameEngine;
    private RepairShop activeShop;

    private final SpriteBatch batch;
    private final ShapeRenderer sr;
    private BitmapFont font;
    private BitmapFont smallFont;

    private static final int PANEL_W  = 520;
    private static final int PANEL_H  = 420;
    private static final int HEADER_H = 40;
    private static final float BG_A   = 0.82f;

    private static final String[] BUY_LABELS = { "Small Truck\n$1700", "Big Truck\n$2100", "Bus\n$1900", "Taxi\n$1400" };
    private static final int[]    BUY_PRICES = { 1700, 2100, 1900, 1400 };

    /** Index into BUY_PRICES / BUY_LABELS of the vehicle the player clicked */
    private int pendingVehicleIndex = -1;
    /** FROM facility chosen by the player (trucks only) */
    private Facility pendingFrom = null;

    private String feedbackMsg   = "";
    private float  feedbackTimer = 0f;

    private List<Sprite> pendingStops = new ArrayList<>();

    public GarageMenuScreen(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
        batch = new SpriteBatch();
        sr    = new ShapeRenderer();

        FreeTypeFontGenerator gen = new FreeTypeFontGenerator(
            Gdx.files.internal("PressStart2P-Regular.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter p = new FreeTypeFontGenerator.FreeTypeFontParameter();
        p.size = 10; font      = gen.generateFont(p);
        p.size = 8;  smallFont = gen.generateFont(p);
        gen.dispose();
    }

    public boolean isOpen() { return state != MenuState.CLOSED; }

    public void open(RepairShop shop) {
        activeShop  = shop;
        state       = MenuState.MAIN;
        feedbackMsg = "";
        resetPending();
    }

    public void close() {
        state = MenuState.CLOSED;
        resetPending();
    }

    public boolean update(float delta) {
        if (state == MenuState.CLOSED) return false;
        if (feedbackTimer > 0) feedbackTimer -= delta;
        if (feedbackTimer <= 0) feedbackMsg = "";
        render();
        return handleInput();
    }


    private void render() {
        int sw = Gdx.graphics.getWidth();
        int sh = Gdx.graphics.getHeight();
        int px = (sw - PANEL_W) / 2;
        int py = (sh - PANEL_H) / 2;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        sr.setProjectionMatrix(new com.badlogic.gdx.math.Matrix4().setToOrtho2D(0, 0, sw, sh));

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0f, 0f, 0f, 0.45f);
        sr.rect(0, 0, sw, sh);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0.12f, 0.12f, 0.18f, BG_A);
        sr.rect(px, py, PANEL_W, PANEL_H);
        sr.setColor(0.18f, 0.18f, 0.28f, BG_A);
        sr.rect(px, py + PANEL_H - HEADER_H, PANEL_W, HEADER_H);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(0.6f, 0.6f, 0.9f, 1f);
        sr.rect(px, py, PANEL_W, PANEL_H);
        sr.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.getProjectionMatrix().setToOrtho2D(0, 0, sw, sh);
        batch.begin();
        font.setColor(Color.WHITE);
        font.draw(batch, headerTitle(), px + 14, py + PANEL_H - 14);

        if (!feedbackMsg.isEmpty()) {
            smallFont.setColor(feedbackTimer > 0 ? Color.YELLOW : Color.WHITE);
            smallFont.draw(batch, feedbackMsg, px + 14, py + 22);
        }

        smallFont.setColor(Color.CYAN);
        smallFont.draw(batch, "STOCK: $" + gameEngine.getPlayer().getFunds(),
            px + PANEL_W - 160, py + PANEL_H - 16);
        batch.end();

        switch (state) {
            case MAIN:            renderMain(px, py);          break;
            case BUY:             renderBuy(px, py);           break;
            case SELL:            renderSell(px, py);          break;
            case BUY_SELECT_FROM: renderFacilityList(px, py);  break;
            case BUY_SELECT_STOPS: renderStopsList(px, py);    break;
        }
    }

    private String headerTitle() {
        switch (state) {
            case BUY:               return "BUY VEHICLES";
            case SELL:              return "SELL VEHICLES";
            case BUY_SELECT_FROM:   return "SELECT SOURCE";
            case BUY_SELECT_STOPS:  return "SELECT STOPS";
            default:                return "GARAGE MENU";
        }
    }

    private void renderMain(int px, int py) {
        int sw = Gdx.graphics.getWidth(), sh = Gdx.graphics.getHeight();
        int btnW = 200, btnH = 54;
        int btnBuyX  = px + PANEL_W / 2 - btnW - 20;
        int btnSellX = px + PANEL_W / 2 + 20;
        int btnY     = py + PANEL_H / 2 - btnH / 2;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0.2f, 0.5f, 0.2f, 0.9f); sr.rect(btnBuyX,  btnY, btnW, btnH);
        sr.setColor(0.5f, 0.2f, 0.2f, 0.9f); sr.rect(btnSellX, btnY, btnW, btnH);
        sr.end();
        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(Color.WHITE);
        sr.rect(btnBuyX,  btnY, btnW, btnH);
        sr.rect(btnSellX, btnY, btnW, btnH);
        sr.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.getProjectionMatrix().setToOrtho2D(0, 0, sw, sh);
        batch.begin();
        font.setColor(Color.WHITE);
        font.draw(batch, "BUY VEHICLES",  btnBuyX  + 18, btnY + 33);
        font.draw(batch, "SELL VEHICLES", btnSellX + 10, btnY + 33);
        batch.end();

        drawCloseButton(px, py);
    }

    private void renderBuy(int px, int py) {
        int sw = Gdx.graphics.getWidth(), sh = Gdx.graphics.getHeight();
        int cardW = 100, cardH = 130, gap = 16;
        int totalW = 4 * cardW + 3 * gap;
        int startX = px + (PANEL_W - totalW) / 2;
        int cardY  = py + PANEL_H / 2 - cardH / 2 - 10;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        sr.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < 4; i++) {
            sr.setColor(0.18f, 0.22f, 0.32f, 0.95f);
            sr.rect(startX + i * (cardW + gap), cardY, cardW, cardH);
        }
        sr.end();
        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(0.5f, 0.7f, 1f, 1f);
        for (int i = 0; i < 4; i++) sr.rect(startX + i * (cardW + gap), cardY, cardW, cardH);
        sr.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.getProjectionMatrix().setToOrtho2D(0, 0, sw, sh);
        batch.begin();
        for (int i = 0; i < 4; i++) {
            int cx = startX + i * (cardW + gap);
            String[] lines = BUY_LABELS[i].split("\n");
            smallFont.setColor(Color.WHITE);
            smallFont.draw(batch, lines[0], cx + 6, cardY + cardH - 12);
            smallFont.setColor(Color.YELLOW);
            smallFont.draw(batch, lines[1], cx + 6, cardY + 28);
            smallFont.setColor(Color.GREEN);
            smallFont.draw(batch, "[BUY]", cx + 10, cardY + 14);
        }
        font.setColor(Color.LIGHT_GRAY);
        font.draw(batch, "< BACK", px + 14, py + 28);
        batch.end();

        drawCloseButton(px, py);
    }

    private void renderSell(int px, int py) {
        int sw = Gdx.graphics.getWidth(), sh = Gdx.graphics.getHeight();
        List<Vehicle> vehicles = gameEngine.getPlayer().vehicles;
        int rowH   = 36;
        int listY0 = py + PANEL_H - HEADER_H - 16;
        int listX  = px + 16;
        int listW  = PANEL_W - 32;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        if (vehicles.isEmpty()) {
            batch.getProjectionMatrix().setToOrtho2D(0, 0, sw, sh);
            batch.begin();
            font.setColor(Color.LIGHT_GRAY);
            font.draw(batch, "There are no vehicles.", listX, listY0 - 10);
            batch.end();
        } else {
            int maxVisible = (PANEL_H - HEADER_H - 60) / rowH;

            sr.begin(ShapeRenderer.ShapeType.Filled);
            for (int i = 0; i < Math.min(vehicles.size(), maxVisible); i++) {
                int rowY = listY0 - (i + 1) * rowH;
                sr.setColor(i % 2 == 0
                    ? new Color(0.15f, 0.15f, 0.25f, 0.9f)
                    : new Color(0.12f, 0.12f, 0.20f, 0.9f));
                sr.rect(listX, rowY, listW, rowH - 4);
            }
            sr.end();
            sr.begin(ShapeRenderer.ShapeType.Line);
            sr.setColor(0.4f, 0.4f, 0.7f, 1f);
            for (int i = 0; i < Math.min(vehicles.size(), maxVisible); i++)
                sr.rect(listX, listY0 - (i + 1) * rowH, listW, rowH - 4);
            sr.end();
            Gdx.gl.glDisable(GL20.GL_BLEND);

            batch.getProjectionMatrix().setToOrtho2D(0, 0, sw, sh);
            batch.begin();
            for (int i = 0; i < Math.min(vehicles.size(), maxVisible); i++) {
                Vehicle v = vehicles.get(i);
                int rowY = listY0 - (i + 1) * rowH;
                smallFont.setColor(Color.WHITE);
                smallFont.draw(batch,
                    (i + 1) + ". " + v.getClass().getSimpleName()
                        + "  age:" + v.age
                        + "  ~$" + v.getSellPrice(),
                    listX + 8, rowY + rowH - 10);
                smallFont.setColor(Color.RED);
                smallFont.draw(batch, "[SELL]", listX + listW - 70, rowY + rowH - 10);
            }
            batch.end();
        }

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        batch.getProjectionMatrix().setToOrtho2D(0, 0, sw, sh);
        batch.begin();
        font.setColor(Color.LIGHT_GRAY);
        font.draw(batch, "< BACK", px + 14, py + 28);
        batch.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        drawCloseButton(px, py);
    }


    private void renderFacilityList(int px, int py) {
        int sw = Gdx.graphics.getWidth(), sh = Gdx.graphics.getHeight();

        int rowH   = 36;
        int listY0 = py + PANEL_H - HEADER_H - 16;
        int listX  = px + 16;
        int listW  = PANEL_W - 32;

        batch.getProjectionMatrix().setToOrtho2D(0, 0, sw, sh);
        batch.begin();
        smallFont.setColor(Color.CYAN);
        smallFont.draw(batch,
                "Buying: " + BUY_LABELS[pendingVehicleIndex].split("\n")[0],
                px + 14, listY0 + 10);
        batch.end();

        List<Sprite> items = getFilteredSources();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        if (items.isEmpty()) {
            batch.getProjectionMatrix().setToOrtho2D(0, 0, sw, sh);
            batch.begin();
            font.setColor(Color.LIGHT_GRAY);
            font.draw(batch, "No facilities found.", listX, listY0 - 10);
            batch.end();
        } else {
            int maxVisible = (PANEL_H - HEADER_H - 80) / rowH;

            sr.begin(ShapeRenderer.ShapeType.Filled);
            for (int i = 0; i < Math.min(items.size(), maxVisible); i++) {
                int rowY = listY0 - (i + 1) * rowH;
                sr.setColor(i % 2 == 0
                    ? new Color(0.15f, 0.15f, 0.25f, 0.9f)
                    : new Color(0.12f, 0.12f, 0.20f, 0.9f));
                sr.rect(listX, rowY, listW, rowH - 4);
            }
            sr.end();
            sr.begin(ShapeRenderer.ShapeType.Line);
            sr.setColor(0.4f, 0.4f, 0.7f, 1f);
            for (int i = 0; i < Math.min(items.size(), maxVisible); i++)
                sr.rect(listX, listY0 - (i + 1) * rowH, listW, rowH - 4);
            sr.end();
            Gdx.gl.glDisable(GL20.GL_BLEND);

            batch.getProjectionMatrix().setToOrtho2D(0, 0, sw, sh);
            batch.begin();
            for (int i = 0; i < Math.min(items.size(), maxVisible); i++) {
                int rowY = listY0 - (i + 1) * rowH;
                Sprite s = items.get(i);
                String label = (i + 1) + ". " + s.getClass().getSimpleName()
                    + "  [" + s.getX() + "," + s.getY() + "]";
                smallFont.setColor(Color.WHITE);
                smallFont.draw(batch, label, listX + 8, rowY + rowH - 10);
                smallFont.setColor(Color.GREEN);
                smallFont.draw(batch, "[SELECT]", listX + listW - 80, rowY + rowH - 10);
            }
            batch.end();
        }

        batch.getProjectionMatrix().setToOrtho2D(0, 0, sw, sh);
        batch.begin();
        font.setColor(Color.LIGHT_GRAY);
        font.draw(batch, "< BACK", px + 14, py + 28);
        batch.end();

        drawCloseButton(px, py);
    }

    private void renderStopsList(int px, int py) {
        int sw = Gdx.graphics.getWidth(), sh = Gdx.graphics.getHeight();
        int rowH   = 28;
        int listY0 = py + PANEL_H - HEADER_H - 16;
        int listX  = px + 16;
        int listW  = PANEL_W - 32;

        batch.getProjectionMatrix().setToOrtho2D(0, 0, sw, sh);
        batch.begin();
        smallFont.setColor(Color.CYAN);
        smallFont.draw(batch, "Selected: " + pendingStops.size() + " stops", px + 14, listY0 + 10);
        batch.end();

        List<Sprite> items = getAllStops();
        int maxVisible = (PANEL_H - HEADER_H - 80) / rowH;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        sr.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < Math.min(items.size(), maxVisible); i++) {
            int rowY = listY0 - (i + 1) * rowH;
            sr.setColor(i % 2 == 0
                ? new Color(0.15f, 0.15f, 0.25f, 0.9f)
                : new Color(0.12f, 0.12f, 0.20f, 0.9f));
            sr.rect(listX, rowY, listW, rowH - 4);
        }
        sr.end();
        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(0.4f, 0.4f, 0.7f, 1f);
        for (int i = 0; i < Math.min(items.size(), maxVisible); i++)
            sr.rect(listX, listY0 - (i + 1) * rowH, listW, rowH - 4);
        sr.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.getProjectionMatrix().setToOrtho2D(0, 0, sw, sh);
        batch.begin();
        for (int i = 0; i < Math.min(items.size(), maxVisible); i++) {
            int rowY = listY0 - (i + 1) * rowH;
            Sprite s = items.get(i);
            boolean selected = pendingStops.contains(s);
            String label = (i + 1) + ". " + s.getClass().getSimpleName()
                + "  [" + s.getX() + "," + s.getY() + "]"
                + (selected ? " ✓" : "");
            smallFont.setColor(selected ? Color.GREEN : Color.WHITE);
            smallFont.draw(batch, label, listX + 8, rowY + rowH - 10);
            smallFont.setColor(Color.CYAN);
            smallFont.draw(batch, "[ADD]", listX + listW - 80, rowY + rowH - 10);
        }
        if (pendingStops.size() >= 2) {
            smallFont.setColor(Color.YELLOW);
            smallFont.draw(batch, "[DONE]", px + PANEL_W / 2 - 20, py + 28);
        }
        font.setColor(Color.LIGHT_GRAY);
        font.draw(batch, "< BACK", px + 14, py + 28);
        batch.end();

        drawCloseButton(px, py);
    }


    private List<Sprite> getFilteredSources() {
        List<Sprite> filtered = new ArrayList<>();
        if (pendingVehicleIndex == 0) {
            for (Facility f : gameEngine.getMap().getFacilities()) {
                if (f instanceof Factory || f instanceof Farm) filtered.add(f);
            }
        } else {
            for (Facility f : gameEngine.getMap().getFacilities()) {
                if (f instanceof Mine) filtered.add(f);
            }
            for (Forest f : gameEngine.getMap().getForests()) {
                if (!f.isRemovable) filtered.add(f);
            }
        }
        return filtered;
    }

    private List<Sprite> getAllStops() {
        List<Sprite> stops = new ArrayList<>();
        for (City c : gameEngine.getMap().getCities()) {
            stops.add(c);
        }
        for (Facility f : gameEngine.getMap().getFacilities()) {
            stops.add(f);
        }
        for (Forest f : gameEngine.getMap().getForests()) {
            if (!f.isRemovable) stops.add(f);
        }
        return stops;
    }

    private int getArrivalX(Sprite s) {
        if (s instanceof City) return ((City) s).arrivalX;
        if (s instanceof Facility) return ((Facility) s).arrivalX;
        if (s instanceof Forest) return ((Forest) s).arrivalX;
        return s.getX();
    }

    private int getArrivalY(Sprite s) {
        if (s instanceof City) return ((City) s).arrivalY;
        if (s instanceof Facility) return ((Facility) s).arrivalY;
        if (s instanceof Forest) return ((Forest) s).arrivalY;
        return s.getY();
    }


    private boolean handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            if      (state == MenuState.MAIN)            close();
            else if (state == MenuState.BUY_SELECT_FROM) { resetPending(); state = MenuState.BUY; }
            else if (state == MenuState.BUY_SELECT_STOPS) { pendingStops.clear(); state = MenuState.BUY; }
            else                                          state = MenuState.MAIN;
            return true;
        }

        if (!Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) return true;

        int sw = Gdx.graphics.getWidth(), sh = Gdx.graphics.getHeight();
        int mx = Gdx.input.getX();
        int my = sh - Gdx.input.getY();
        int px = (sw - PANEL_W) / 2;
        int py = (sh - PANEL_H) / 2;

        int closeX = px + PANEL_W - 30;
        int closeY = py + PANEL_H - HEADER_H;
        if (mx >= closeX && mx <= closeX + 24 && my >= closeY && my <= closeY + HEADER_H) {
            close(); return true;
        }

        switch (state) {
            case MAIN:            handleMainClick(px, py, mx, my);  break;
            case BUY:             handleBuyClick(px, py, mx, my);   break;
            case SELL:            handleSellClick(px, py, mx, my);  break;
            case BUY_SELECT_FROM: handleFromClick(px, py, mx, my);  break;
            case BUY_SELECT_STOPS: handleStopsClick(px, py, mx, my); break;
        }
        return true;
    }

    private void handleMainClick(int px, int py, int mx, int my) {
        int btnW = 200, btnH = 54;
        int btnBuyX  = px + PANEL_W / 2 - btnW - 20;
        int btnSellX = px + PANEL_W / 2 + 20;
        int btnY     = py + PANEL_H / 2 - btnH / 2;

        if (mx >= btnBuyX && mx <= btnBuyX + btnW && my >= btnY && my <= btnY + btnH)
            state = MenuState.BUY;
        else if (mx >= btnSellX && mx <= btnSellX + btnW && my >= btnY && my <= btnY + btnH)
            state = MenuState.SELL;
    }

    private void handleBuyClick(int px, int py, int mx, int my) {
        if (my >= py + 14 && my <= py + 30 && mx >= px + 14 && mx <= px + 90) {
            state = MenuState.MAIN; return;
        }

        int cardW = 100, cardH = 130, gap = 16;
        int totalW = 4 * cardW + 3 * gap;
        int startX = px + (PANEL_W - totalW) / 2;
        int cardY  = py + PANEL_H / 2 - cardH / 2 - 10;

        for (int i = 0; i < 4; i++) {
            int cx = startX + i * (cardW + gap);
            if (mx >= cx && mx <= cx + cardW && my >= cardY && my <= cardY + cardH) {
                if (gameEngine.getPlayer().getFunds() < BUY_PRICES[i]) {
                    showFeedback("NOT ENOUGH FUNDS!"); return;
                }
                pendingVehicleIndex = i;
                if (i == 2 || i == 3) {
                    finalizeBusTaxiPurchase(i, BUY_PRICES[i]);
                } else {
                    state = MenuState.BUY_SELECT_FROM;
                }
                return;
            }
        }
    }

    private void handleFromClick(int px, int py, int mx, int my) {
        if (my >= py + 14 && my <= py + 30 && mx >= px + 14 && mx <= px + 90) {
            resetPending(); state = MenuState.BUY; return;
        }

        List<Sprite> facilities = getFilteredSources();
        int rowH       = 36;
        int listY0     = py + PANEL_H - HEADER_H - 16;
        int listX      = px + 16;
        int listW      = PANEL_W - 32;
        int maxVisible = (PANEL_H - HEADER_H - 80) / rowH;

        for (int i = 0; i < Math.min(facilities.size(), maxVisible); i++) {
            int rowY    = listY0 - (i + 1) * rowH;
            int selectX = listX + listW - 80;
            if (mx >= selectX && mx <= listX + listW && my >= rowY && my <= rowY + rowH - 4) {
                finalizeTruckPurchase(pendingVehicleIndex, BUY_PRICES[pendingVehicleIndex], facilities.get(i));
                return;
            }
        }
    }


    private void handleStopsClick(int px, int py, int mx, int my) {
        if (my >= py + 14 && my <= py + 30 && mx >= px + 14 && mx <= px + 90) {
            pendingStops.clear(); state = MenuState.BUY; return;
        }

        // DONE gomb
        if (pendingStops.size() >= 2) {
            int doneX = px + PANEL_W / 2 - 20;
            if (mx >= doneX && mx <= doneX + 60 && my >= py + 14 && my <= py + 30) {
                finalizeBusTaxiRoute();
                return;
            }
        }

        List<Sprite> items = getAllStops();
        int rowH       = 28;
        int listY0     = py + PANEL_H - HEADER_H - 16;
        int listX      = px + 16;
        int listW      = PANEL_W - 32;
        int maxVisible = (PANEL_H - HEADER_H - 80) / rowH;

        for (int i = 0; i < Math.min(items.size(), maxVisible); i++) {
            int rowY    = listY0 - (i + 1) * rowH;
            int selectX = listX + listW - 80;
            if (mx >= selectX && mx <= listX + listW && my >= rowY && my <= rowY + rowH - 4) {
                Sprite s = items.get(i);
                if (!pendingStops.contains(s)) {
                    pendingStops.add(s);
                }
                return;
            }
        }
    }


    private void handleSellClick(int px, int py, int mx, int my) {
        if (my >= py + 14 && my <= py + 30 && mx >= px + 14 && mx <= px + 90) {
            state = MenuState.MAIN; return;
        }

        List<Vehicle> vehicles = gameEngine.getPlayer().vehicles;
        int rowH       = 36;
        int listY0     = py + PANEL_H - HEADER_H - 16;
        int listX      = px + 16;
        int listW      = PANEL_W - 32;
        int maxVisible = (PANEL_H - HEADER_H - 60) / rowH;

        for (int i = 0; i < Math.min(vehicles.size(), maxVisible); i++) {
            int rowY     = listY0 - (i + 1) * rowH;
            int sellBtnX = listX + listW - 70;
            if (mx >= sellBtnX && mx <= listX + listW && my >= rowY && my <= rowY + rowH - 4) {
                Vehicle sold      = vehicles.remove(i);
                int     sellPrice = sold.getSellPrice();
                Player.addMoney(sellPrice);
                showFeedback("YOU SOLD: " + sold.getClass().getSimpleName() + "  +$" + sellPrice);
                return;
            }
        }
    }


    private void finalizeTruckPurchase(int vehicleIdx, int price, Sprite from) {
        String matType = "";
        int spawnX = 0, spawnY = 0, spawnDirX = 1, spawnDirY = 0;
        int arrivalX = -1, arrivalY = -1;

        if (from instanceof Facility) {
            Facility f = (Facility) from;
            matType = f.materialType;
            spawnX = f.spawnX; spawnY = f.spawnY;
            spawnDirX = f.spawnDirX; spawnDirY = f.spawnDirY;
            arrivalX = f.arrivalX; arrivalY = f.arrivalY;
        } else if (from instanceof Forest) {
            Forest f = (Forest) from;
            matType = f.materialType;
            spawnX = f.spawnX; spawnY = f.spawnY;
            spawnDirX = f.spawnDirX; spawnDirY = f.spawnDirY;
            arrivalX = f.arrivalX; arrivalY = f.arrivalY;
        }

        Materials mat = matType.isEmpty() ? Materials.WOOD : Materials.valueOf(matType);
        Material material = new Material(mat, mat.value, from);

        Vehicle newVehicle;
        if (vehicleIdx == 0) {
            newVehicle = new SmallTruck(material, (Facility) from, null);
        } else {
            newVehicle = new BigTruck(material, from, null);
        }

        newVehicle.price = price;
        newVehicle.gridX = spawnX != -1 ? spawnX : activeShop.getX();
        newVehicle.gridY = spawnY != -1 ? spawnY : activeShop.getY();
        newVehicle.directionX = spawnDirX;
        newVehicle.directionY = spawnDirY;
        newVehicle.arrivalTile = gameEngine.getMap().getTile(arrivalX, arrivalY);
        newVehicle.startTile = gameEngine.getMap().getTile(spawnX, spawnY);

        if (newVehicle instanceof BigTruck) {
            BigTruck truck = (BigTruck) newVehicle;
            String materialType = truck.material != null ? truck.material.getType().name() : null;
            if (materialType != null) {
                Factory nearestFactory = gameEngine.getMap().findNearestFactory(
                    gameEngine.getMap().getTile(spawnX, spawnY), materialType);
                if (nearestFactory != null) {
                    truck.endTile = gameEngine.getMap().getTile(arrivalX, arrivalY);
                    truck.factoryTile = gameEngine.getMap().getTile(nearestFactory.arrivalX, nearestFactory.arrivalY);
                    truck.setDestinationFactory(nearestFactory);
                    List<hu.elte.sztech.azulejos.worldmap.Tile> path = gameEngine.getMap().findShortestPath(truck.startTile, truck.endTile);
                    if (!path.isEmpty()) truck.path = path;
                }
            }
        } else if (newVehicle instanceof SmallTruck) {
            SmallTruck st = (SmallTruck) newVehicle;
            st.cityTile = gameEngine.getMap().findNearestCity(gameEngine.getMap().getTile(spawnX, spawnY));
            if (st.cityTile != null) {
                newVehicle.endTile = gameEngine.getMap().getTile(arrivalX, arrivalY);
                List<hu.elte.sztech.azulejos.worldmap.Tile> path = gameEngine.getMap().findShortestPath(newVehicle.startTile, newVehicle.endTile);
                if (!path.isEmpty()) newVehicle.path = path;
            }
        }

        gameEngine.getPlayer().vehicles.add(newVehicle);
        Player.addMoney(-price);
        showFeedback("BOUGHT: " + BUY_LABELS[vehicleIdx].split("\n")[0]);

        resetPending();
        state = MenuState.MAIN;
    }

    /**
     * Bus / Taxi vásárlás — nincs facility-választás, a garázs pozíciójára spawnolja.
     */
    private void finalizeBusTaxiPurchase(int vehicleIdx, int price) {
        pendingStops.clear();
        state = MenuState.BUY_SELECT_STOPS;
    }

    private void finalizeBusTaxiRoute() {
        int price = BUY_PRICES[pendingVehicleIndex];

        Vehicle newVehicle;
        if (pendingVehicleIndex == 2) {
            newVehicle = new Bus((int) activeShop.getX(), (int) activeShop.getY());
        } else {
            newVehicle = new Taxi((int) activeShop.getX(), (int) activeShop.getY());
        }

        newVehicle.price = price;
        Sprite firstStop = pendingStops.get(0);
        int spawnX = 0, spawnY = 0;

        if (firstStop instanceof City) {
            City c = (City) firstStop;
            spawnX = c.spawnX; spawnY = c.spawnY;
        } else if (firstStop instanceof Facility) {
            Facility f = (Facility) firstStop;
            spawnX = f.spawnX; spawnY = f.spawnY;
        } else if (firstStop instanceof Forest) {
            Forest f = (Forest) firstStop;
            spawnX = f.spawnX; spawnY = f.spawnY;
        }

        newVehicle.gridX = spawnX;
        newVehicle.gridY = spawnY;
        newVehicle.startTile = gameEngine.getMap().getTile(spawnX, spawnY);

        // stops beállítása a Bus/Taxi-nak
        if (newVehicle instanceof Bus) {
            ((Bus) newVehicle).stops = new ArrayList<>(pendingStops);
        } else if (newVehicle instanceof Taxi) {
            ((Taxi) newVehicle).stops = new ArrayList<>(pendingStops);
        }

        // ellenőrizzük hogy minden megálló elérhető-e
        boolean allConnected = true;
        for (int i = 0; i < pendingStops.size(); i++) {
            Sprite from = pendingStops.get(i);
            Sprite to = pendingStops.get((i + 1) % pendingStops.size());

            int fromArrX = getArrivalX(from);
            int fromArrY = getArrivalY(from);
            int toArrX = getArrivalX(to);
            int toArrY = getArrivalY(to);

            hu.elte.sztech.azulejos.worldmap.Tile fromTile = gameEngine.getMap().getTile(fromArrX, fromArrY);
            hu.elte.sztech.azulejos.worldmap.Tile toTile = gameEngine.getMap().getTile(toArrX, toArrY);
            List<hu.elte.sztech.azulejos.worldmap.Tile> path = gameEngine.getMap().findShortestPath(fromTile, toTile);
            if (path.isEmpty()) {
                allConnected = false;
                break;
            }
        }

        if (allConnected) {
            Sprite secondStop = pendingStops.get(1);
            newVehicle.endTile = gameEngine.getMap().getTile(getArrivalX(secondStop), getArrivalY(secondStop));
            List<hu.elte.sztech.azulejos.worldmap.Tile> path = gameEngine.getMap().findShortestPath(newVehicle.startTile, newVehicle.endTile);
            if (!path.isEmpty()) newVehicle.path = path;
        } else {
            showFeedback("NOT ALL STOPS CONNECTED!");
            return;
        }

        gameEngine.getPlayer().vehicles.add(newVehicle);
        Player.addMoney(-price);
        showFeedback("BOUGHT: " + BUY_LABELS[pendingVehicleIndex].split("\n")[0]);

        pendingStops.clear();
        resetPending();
        state = MenuState.MAIN;
    }


    private void resetPending() {
        pendingVehicleIndex = -1;
        pendingFrom         = null;
        pendingStops.clear();
    }

    private void drawCloseButton(int px, int py) {
        int sw = Gdx.graphics.getWidth(), sh = Gdx.graphics.getHeight();
        int cx = px + PANEL_W - 30;
        int cy = py + PANEL_H - HEADER_H;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0.6f, 0.15f, 0.15f, 0.9f);
        sr.rect(cx, cy, 24, HEADER_H);
        sr.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.getProjectionMatrix().setToOrtho2D(0, 0, sw, sh);
        batch.begin();
        font.setColor(Color.WHITE);
        font.draw(batch, "X", cx + 7, cy + HEADER_H - 12);
        batch.end();
    }

    private void showFeedback(String msg) {
        feedbackMsg   = msg;
        feedbackTimer = 3f;
    }

    public void dispose() {
        batch.dispose();
        sr.dispose();
        font.dispose();
        smallFont.dispose();
    }
}
