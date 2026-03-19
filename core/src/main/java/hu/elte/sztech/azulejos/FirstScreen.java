package hu.elte.sztech.azulejos;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ExtendViewport;

public class FirstScreen implements Screen {

    private final GameEngine game;
    private Stage stage;
    private BitmapFont font;
    private Texture logo;
    private Texture btnNormal;
    private Texture btnHover;
    private Texture btnDown;
    private Texture fieldTexture;
    private Table root;
    private Table newGameTable;
    private TextField nameField;

    public FirstScreen(GameEngine game) {
        this.game = game;
    }

    private Texture colorTexture(float r, float g, float b, float a) {
        Pixmap p = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        p.setColor(r, g, b, a);
        p.fill();
        Texture t = new Texture(p);
        p.dispose();
        return t;
    }

    @Override
    public void show() {
        font = new BitmapFont();
        font.getData().setScale(1.2f);
        font.setUseIntegerPositions(false);

        logo  = new Texture("logo.png");
        stage = new Stage(new ExtendViewport(1280, 720));
        Gdx.input.setInputProcessor(stage);

        btnNormal    = colorTexture(0.15f, 0.15f, 0.20f, 1f);
        btnHover     = colorTexture(0.25f, 0.25f, 0.35f, 1f);
        btnDown      = colorTexture(0.10f, 0.10f, 0.15f, 1f);
        fieldTexture = colorTexture(0.18f, 0.18f, 0.22f, 1f);

        TextButton.TextButtonStyle btnStyle = new TextButton.TextButtonStyle();
        btnStyle.font      = font;
        btnStyle.fontColor = Color.valueOf("CCCCFF");
        btnStyle.up   = new TextureRegionDrawable(btnNormal);
        btnStyle.over = new TextureRegionDrawable(btnHover);
        btnStyle.down = new TextureRegionDrawable(btnDown);

        TextField.TextFieldStyle fieldStyle = new TextField.TextFieldStyle();
        fieldStyle.font             = font;
        fieldStyle.fontColor        = Color.WHITE;
        fieldStyle.background       = new TextureRegionDrawable(fieldTexture);
        fieldStyle.messageFontColor = Color.GRAY;
        fieldStyle.messageFont      = font;

        Label.LabelStyle titleStyle = new Label.LabelStyle(font, Color.valueOf("EEEEFF"));
        Label.LabelStyle lblStyle   = new Label.LabelStyle(font, Color.WHITE);

        TextButton newGameBtn    = new TextButton("New Game",    btnStyle);
        TextButton savedGamesBtn = new TextButton("Saved Games", btnStyle);
        TextButton exitBtn       = new TextButton("Exit",        btnStyle);

        root = new Table();
        root.setFillParent(true);
        root.top().center();
        root.add(new Image(logo)).width(450).height(225).padTop(40).padBottom(50).row();
        root.add(newGameBtn).width(350).height(70).padBottom(20).row();
        root.add(savedGamesBtn).width(350).height(70).padBottom(20).row();
        root.add(exitBtn).width(350).height(70);
        stage.addActor(root);

        nameField = new TextField("", fieldStyle);
        nameField.setMessageText("Enter your name...");

        TextButton startBtn = new TextButton("Start Game", btnStyle);
        TextButton backBtn  = new TextButton("Back",       btnStyle);

        newGameTable = new Table();
        newGameTable.setFillParent(true);
        newGameTable.top().center();
        newGameTable.add(new Image(logo)).width(450).height(225).padTop(40).padBottom(30).row();
        newGameTable.add(new Label("New Game", titleStyle)).padBottom(20).row();
        newGameTable.add(new Label("Player name:", lblStyle)).left().padBottom(8).row();
        newGameTable.add(nameField).width(400).height(55).padBottom(25).row();
        newGameTable.add(startBtn).width(400).height(70).padBottom(15).row();
        newGameTable.add(backBtn).width(400).height(70);
        newGameTable.setVisible(false);
        stage.addActor(newGameTable);

        newGameBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                root.setVisible(false);
                newGameTable.setVisible(true);
            }
        });

        backBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                newGameTable.setVisible(false);
                root.setVisible(true);
            }
        });

        startBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                String name = nameField.getText().trim();
                if (name.isEmpty()) name = "Player";
                Map map = new Map(100 * GameEngine.TILE_SIZE, 70 * GameEngine.TILE_SIZE);
                map.load();
                game.setScreen(new GameScreen(map));
            }
        });

        exitBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(1f, 1f, 1f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;
        stage.getViewport().update(width, height, true);
    }

    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}

    @Override
    public void dispose() {
        if (font         != null) font.dispose();
        if (logo         != null) logo.dispose();
        if (btnNormal    != null) btnNormal.dispose();
        if (btnHover     != null) btnHover.dispose();
        if (btnDown      != null) btnDown.dispose();
        if (fieldTexture != null) fieldTexture.dispose();
        if (stage        != null) stage.dispose();
    }
}
