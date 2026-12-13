package si.um.feri.monopoli.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import si.um.feri.monopoli.MonopoliGame;
import si.um.feri.monopoli.assets.AssetDescriptors;
import si.um.feri.monopoli.assets.RegionNames;
import si.um.feri.monopoli.config.GameConfig;

public class MenuScreen extends ScreenAdapter {

    private static final Color PANEL_COLOR = new Color(0.06f, 0.16f, 0.12f, 0.92f);
    private static final Color GOLD_COLOR = new Color(0.98f, 0.86f, 0.36f, 1f);
    private static final Color SUBTITLE_COLOR = new Color(0.84f, 0.95f, 0.87f, 1f);

    private final MonopoliGame game;
    private final AssetManager assetManager;

    private Viewport viewport;
    private Stage stage;

    private Skin skin;
    private TextureAtlas gameplayAtlas;

    public MenuScreen(MonopoliGame game) {
        this.game = game;
        this.assetManager = game.getAssetManager();
    }

    @Override
    public void show() {
        viewport = new FitViewport(GameConfig.HUD_WIDTH, GameConfig.HUD_HEIGHT);
        stage = new Stage(viewport, game.getBatch());

        skin = assetManager.get(AssetDescriptors.UI_SKIN);
        gameplayAtlas = assetManager.get(AssetDescriptors.GAMEPLAY);

        addDecorativeElements();
        stage.addActor(createUi());

        game.updateBackgroundMusic();
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        viewport.update(width, height, true);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.10f, 0.26f, 0.19f, 1f);

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void hide() {
        dispose();
    }

    @Override
    public void dispose() {
        if (stage != null) {
            stage.dispose();
        }
    }

    private void addDecorativeElements() {
        // Left side decorative Monopoly cards & banknote
        Image leftCard = createFloatingProp(gameplayAtlas.findRegion(RegionNames.CARD_RED),
                110f, 165f, 65f, 220f, 14f, 0.28f, 2.4f);
        Image leftMoney = createFloatingProp(gameplayAtlas.findRegion(RegionNames.MONEY_100),
                130f, 70f, 88f, 120f, -12f, 0.35f, 2.9f);
        Image leftDice = createFloatingProp(findDiceRegion(6),
                64f, 64f, 130f, 430f, -15f, 0.40f, 2.2f);

        // Right side decorative Monopoly cards & banknote
        Image rightCard = createFloatingProp(gameplayAtlas.findRegion(RegionNames.CARD_BLUE),
                110f, 165f, viewport.getWorldWidth() - 175f, 220f, -14f, 0.28f, 2.6f);
        Image rightMoney = createFloatingProp(gameplayAtlas.findRegion(RegionNames.MONEY_50),
                130f, 70f, viewport.getWorldWidth() - 218f, 120f, 12f, 0.35f, 3.1f);
        Image rightDice = createFloatingProp(findDiceRegion(5),
                64f, 64f, viewport.getWorldWidth() - 194f, 430f, 15f, 0.40f, 2.5f);

        stage.addActor(leftCard);
        stage.addActor(leftMoney);
        stage.addActor(leftDice);
        stage.addActor(rightCard);
        stage.addActor(rightMoney);
        stage.addActor(rightDice);
    }

    private Image createFloatingProp(TextureRegion region, float width, float height,
                                     float x, float y, float angle, float alpha, float cycleSec) {
        Image image = new Image(region);
        image.setSize(width, height);
        image.setOrigin(Align.center);
        image.setPosition(x, y);
        image.setRotation(angle);
        image.setColor(1f, 1f, 1f, alpha);
        image.addAction(Actions.forever(Actions.sequence(
                Actions.moveBy(0f, 10f, cycleSec / 2f, Interpolation.sine),
                Actions.moveBy(0f, -10f, cycleSec / 2f, Interpolation.sine)
        )));
        return image;
    }

    private Actor createUi() {
        Table rootTable = new Table();
        rootTable.setFillParent(true);
        rootTable.center();

        // Title header with Monopoly icons
        Table headerTable = new Table();

        Image houseIcon = new Image(gameplayAtlas.findRegion(RegionNames.GREEN_HOUSE));
        houseIcon.setScaling(Scaling.fit);
        Image hotelIcon = new Image(gameplayAtlas.findRegion(RegionNames.RED_HOTEL));
        hotelIcon.setScaling(Scaling.fit);

        Label titleLabel = new Label("MONOPOLI", skin, "title");
        titleLabel.setColor(GOLD_COLOR);
        titleLabel.setFontScale(1.25f);

        headerTable.add(houseIcon).size(44f).padRight(18f);
        headerTable.add(titleLabel);
        headerTable.add(hotelIcon).size(48f).padLeft(18f).row();

        Label subtitleLabel = new Label("REAL ESTATE BOARD GAME", skin, "button");
        subtitleLabel.setColor(SUBTITLE_COLOR);
        headerTable.add(subtitleLabel).colspan(3).padTop(6f);

        // Menu buttons
        TextButton playButton = new TextButton("PLAY", skin);
        playButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.playClickSound();
                game.setScreen(new GameScreen(game));
            }
        });

        TextButton leaderboardButton = new TextButton("LEADERBOARD", skin);
        leaderboardButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.playClickSound();
                game.setScreen(new LeaderboardScreen(game));
            }
        });

        TextButton settingsButton = new TextButton("SETTINGS", skin);
        settingsButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.playClickSound();
                game.setScreen(new SettingsScreen(game));
            }
        });

        TextButton quitButton = new TextButton("QUIT", skin);
        quitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.playClickSound();
                Gdx.app.exit();
            }
        });

        Table buttonTable = new Table();
        buttonTable.setBackground(skin.newDrawable("tooltip", PANEL_COLOR));
        buttonTable.pad(28f, 44f, 28f, 44f);
        buttonTable.defaults().width(280f).height(52f).padBottom(14f);

        buttonTable.add(playButton).row();
        buttonTable.add(leaderboardButton).row();
        buttonTable.add(settingsButton).row();
        buttonTable.add(quitButton).padBottom(0f);

        rootTable.add(headerTable).padBottom(28f).row();
        rootTable.add(buttonTable);

        rootTable.getColor().a = 0f;
        rootTable.addAction(Actions.fadeIn(0.3f));

        return rootTable;
    }

    private TextureRegion findDiceRegion(int value) {
        TextureRegion region = gameplayAtlas.findRegion("dice_" + value);
        if (region == null) {
            region = gameplayAtlas.findRegion("dice", value);
        }
        return region;
    }
}
