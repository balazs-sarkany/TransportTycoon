package hu.elte.sztech.azulejos.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import hu.elte.sztech.azulejos.core.GameEngine;
import hu.elte.sztech.azulejos.core.TimeStat;

public class FirstScreen implements Screen {

    private final GameEngine gameEngine;
    private Stage stage;
    private BitmapFont font;
    private BitmapFont boldFont;
    private BitmapFont guideFont;
    private Texture logo;
    private Texture background;
    private Texture btnNormal;
    private Texture btnHover;
    private Texture btnDown;
    private Texture fieldTexture;
    private Texture panelTexture;

    private Table root;
    private Table newGameTable;
    private TextField nameField;
    private Table userGuideTable;

    public FirstScreen(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
    }

    private Texture colorTexture(float r, float g, float b, float a) {
        Pixmap p = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        p.setColor(r, g, b, a);
        p.fill();
        Texture t = new Texture(p);
        p.dispose();
        return t;
    }

    /**
     * includes all buttons and handlers
     * includes subtables for the guide and the new game
     */
    @Override
    public void show() {
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("PressStart2P-Regular.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = 14;
        font = generator.generateFont(parameter);
        generator.dispose();

        FreeTypeFontGenerator guideGenerator = new FreeTypeFontGenerator(Gdx.files.internal("PressStart2P-Regular.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter guideParameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        guideParameter.size   = 11;
        guideParameter.spaceY = 6;
        guideFont = guideGenerator.generateFont(guideParameter);
        guideGenerator.dispose();

        FreeTypeFontGenerator boldGenerator = new FreeTypeFontGenerator(Gdx.files.internal("PressStart2P-Regular.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter boldParameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        boldParameter.size = 20;
        boldFont = boldGenerator.generateFont(boldParameter);
        boldGenerator.dispose();

        logo       = new Texture("logo.png");
        background = new Texture("background.png");
        stage      = new Stage(new ExtendViewport(1280, 720));
        Gdx.input.setInputProcessor(stage);

        btnNormal    = colorTexture(0.15f, 0.15f, 0.20f, 1f);
        btnHover     = colorTexture(0.25f, 0.25f, 0.35f, 1f);
        btnDown      = colorTexture(0.10f, 0.10f, 0.15f, 1f);
        fieldTexture = colorTexture(0.18f, 0.18f, 0.22f, 1f);

        TextButton.TextButtonStyle btnStyle = new TextButton.TextButtonStyle();
        btnStyle.font      = boldFont;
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

        Label.LabelStyle titleStyle = new Label.LabelStyle(boldFont, Color.valueOf("CCCCFF"));
        Label.LabelStyle lblStyle   = new Label.LabelStyle(boldFont, Color.valueOf("CCCCFF"));

        TextButton newGameBtn    = new TextButton("New Game",    btnStyle);
        TextButton savedGamesBtn = new TextButton("User Guide", btnStyle);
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
        nameField.getStyle().background = new TextureRegionDrawable(fieldTexture) {
            @Override public float getLeftWidth() { return 15f; }
        };

        TextButton startBtn = new TextButton("Start Game", btnStyle);
        TextButton backBtn  = new TextButton("Back",       btnStyle);

        Label playerNameLabel = new Label("Player name:", lblStyle);
        playerNameLabel.setAlignment(com.badlogic.gdx.utils.Align.left);

        newGameTable = new Table();
        newGameTable.setFillParent(true);
        newGameTable.top().center();
        newGameTable.add(new Image(logo)).width(450).height(225).padTop(15).padBottom(30).row();
        newGameTable.add(new Label("New Game", titleStyle)).padBottom(20).row();
        newGameTable.add(playerNameLabel).width(400).padBottom(8).row();
        newGameTable.add(nameField).width(400).height(55).padBottom(25).row();
        newGameTable.add(startBtn).width(400).height(70).padBottom(15).row();
        newGameTable.add(backBtn).width(400).height(70);
        newGameTable.setVisible(false);
        stage.addActor(newGameTable);
        Label.LabelStyle guideStyle = new Label.LabelStyle(guideFont, Color.valueOf("DDDDFF"));
        String guideText =
            "Welcome to Puerto Sol!\n\n" +
                "In this game, you can build your dream Spanish city and boost its economy! " +
                "Here, we'll share some tips and tricks with you for a more enjoyable gameplay experience. :)\n\n" +
                "In this world, there is no place for destruction, so be cautious of what and where you place things. " +
                "Your goal is to connect cities to factories to start production, and to satisfy passengers by building " +
                "bus stops and buying either taxis or buses. This will help you gather more money and ensure transportation for your townies.\n\n" +
                "Think of your whole game as a body. In order to ensure your economic safety and your townies' happiness, " +
                "you have to invest in buying more vehicles and maintaining your old ones. There are two types of materials: " +
                "raw materials - for example, what comes out of a mine - and finished products that you have to deliver to the city. " +
                "Of course, to not make it too simple for you, you have to explore which factory produces which materials.\n\n" +
                "Bus stops can be placed in the city or next to the factories. Buying garages is a must if you don't want to lose " +
                "your vehicles when they get too old. Build bridges to go over the river!\n\n" +
                "And lastly... don't forget to enjoy the process and have fun! " +
                "There is no saving, just living in the moment and believing in starting over. ;)\n\n" +
                "xo, your developers";

        Label guideLabel = new Label(guideText, guideStyle);
        guideLabel.setWrap(true);
        guideLabel.setAlignment(com.badlogic.gdx.utils.Align.left);

        panelTexture = colorTexture(0.10f, 0.10f, 0.16f, 0.92f);
        Table innerPanel = new Table();
        innerPanel.background(new TextureRegionDrawable(panelTexture));
        innerPanel.pad(20);
        innerPanel.add(guideLabel).width(760).left().expand();

        ScrollPane.ScrollPaneStyle scrollStyle = new ScrollPane.ScrollPaneStyle();
        ScrollPane scroll = new ScrollPane(innerPanel, scrollStyle);
        scroll.setFadeScrollBars(false);
        scroll.setScrollingDisabled(true, false);
        scroll.setOverscroll(false, false);
        scroll.setSmoothScrolling(true);

        TextButton guideBackBtn = new TextButton("Back", btnStyle);

        userGuideTable = new Table();
        userGuideTable.setFillParent(true);
        userGuideTable.top().center();
        userGuideTable.add(new Image(logo)).width(400).height(200).padTop(15).padBottom(15).row();
        userGuideTable.add(new Label("User Guide", titleStyle)).padBottom(15).row();
        userGuideTable.add(scroll).width(820).height(310).padBottom(15).row();
        userGuideTable.add(guideBackBtn).width(350).height(60);
        userGuideTable.setVisible(false);
        stage.addActor(userGuideTable);

        guideBackBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                userGuideTable.setVisible(false);
                root.setVisible(true);
            }
        });
        newGameBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                root.setVisible(false);
                newGameTable.setVisible(true);
            }
        });

        savedGamesBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                root.setVisible(false);
                userGuideTable.setVisible(true);
                stage.setScrollFocus(scroll);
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
                if (name.isEmpty()) return;
                Gdx.input.setInputProcessor(null);
                gameEngine.reset();
                gameEngine.getGameTimer().reset();
                gameEngine.getGameTimer().setStatus(TimeStat.NORMAL);
                gameEngine.setScreen(new GameScreen(gameEngine.getMap(), gameEngine));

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
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.getBatch().begin();
        stage.getBatch().draw(background, 0, 0, stage.getViewport().getWorldWidth(), stage.getViewport().getWorldHeight());
        stage.getBatch().end();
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
    @Override public void hide()   { Gdx.input.setInputProcessor(null);}

    @Override
    public void dispose() {
        if (font         != null) font.dispose();
        if (boldFont     != null) boldFont.dispose();
        if (logo         != null) logo.dispose();
        if (background   != null) background.dispose();
        if (btnNormal    != null) btnNormal.dispose();
        if (btnHover     != null) btnHover.dispose();
        if (btnDown      != null) btnDown.dispose();
        if (fieldTexture != null) fieldTexture.dispose();
        if (stage        != null) stage.dispose();
    }
}
