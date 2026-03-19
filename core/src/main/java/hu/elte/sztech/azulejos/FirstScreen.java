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
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class FirstScreen implements Screen {

    private final GameEngine game;
    private Stage stage;
    private BitmapFont font;
    private Texture logo;
    private Texture buttonTexture;
    private Texture fieldTexture;
    private Table newGameTable;
    private TextField nameField;

    public FirstScreen(GameEngine game) {
        this.game = game;
    }

    @Override
    public void show() {
        font  = new BitmapFont();
        logo  = new Texture("logo.png");
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        Pixmap p1 = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        p1.setColor(Color.DARK_GRAY);
        p1.fill();
        buttonTexture = new Texture(p1);
        p1.dispose();

        Pixmap p2 = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        p2.setColor(0.2f, 0.2f, 0.25f, 1f);
        p2.fill();
        fieldTexture = new Texture(p2);
        p2.dispose();

        TextButton.TextButtonStyle btnStyle = new TextButton.TextButtonStyle();
        btnStyle.font      = font;
        btnStyle.fontColor = Color.WHITE;
        btnStyle.up   = new TextureRegionDrawable(buttonTexture);
        btnStyle.over = new TextureRegionDrawable(buttonTexture);
        btnStyle.down = new TextureRegionDrawable(buttonTexture);

        TextField.TextFieldStyle fieldStyle = new TextField.TextFieldStyle();
        fieldStyle.font             = font;
        fieldStyle.fontColor        = Color.WHITE;
        fieldStyle.background       = new TextureRegionDrawable(fieldTexture);
        fieldStyle.messageFontColor = Color.GRAY;
        fieldStyle.messageFont      = font;

        Label.LabelStyle lblStyle = new Label.LabelStyle(font, Color.WHITE);

        TextButton newGameBtn    = new TextButton("New Game",    btnStyle);
        TextButton savedGamesBtn = new TextButton("Saved Games", btnStyle);
        TextButton exitBtn       = new TextButton("Exit",        btnStyle);

        Table root = new Table();
        root.setFillParent(true);
        root.center();
        root.add(new Image(logo)).padBottom(60).row();
        root.add(newGameBtn).width(300).height(70).padBottom(20).row();
        root.add(savedGamesBtn).width(300).height(70).padBottom(20).row();
        root.add(exitBtn).width(300).height(70);
        stage.addActor(root);

        nameField = new TextField("", fieldStyle);
        nameField.setMessageText("Enter your name...");

        TextButton startBtn = new TextButton("Start Game", btnStyle);
        TextButton backBtn  = new TextButton("Back",       btnStyle);

        newGameTable = new Table();
        newGameTable.setFillParent(true);
        newGameTable.center();
        newGameTable.add(new Label("New Game", lblStyle)).padBottom(40).row();
        newGameTable.add(new Label("Player name:", lblStyle)).left().padBottom(8).row();
        newGameTable.add(nameField).width(400).height(50).padBottom(30).row();
        newGameTable.add(startBtn).width(400).height(60).padBottom(15).row();
        newGameTable.add(backBtn).width(400).height(60);
        newGameTable.setVisible(false);
        stage.addActor(newGameTable);

        newGameBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                newGameTable.setVisible(true);
            }
        });

        backBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                newGameTable.setVisible(false);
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
        Gdx.gl.glClearColor(0.08f, 0.08f, 0.12f, 1f);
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
        if (font          != null) font.dispose();
        if (logo          != null) logo.dispose();
        if (buttonTexture != null) buttonTexture.dispose();
        if (fieldTexture  != null) fieldTexture.dispose();
        if (stage         != null) stage.dispose();
    }
}
