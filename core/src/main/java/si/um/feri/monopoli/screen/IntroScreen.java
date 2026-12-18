package si.um.feri.monopoli.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import si.um.feri.monopoli.MonopoliGame;
import si.um.feri.monopoli.assets.AssetDescriptors;
import si.um.feri.monopoli.assets.RegionNames;
import si.um.feri.monopoli.config.GameConfig;

public class IntroScreen extends ScreenAdapter {

    public static final float INTRO_DURATION_IN_SEC = 5.2f;

    private final MonopoliGame game;
    private final AssetManager assetManager;

    private Viewport viewport;
    private Stage stage;
    private TextureAtlas gameplayAtlas;
    private Skin skin;

    private float duration = 0f;

    public IntroScreen(MonopoliGame game) {
        this.game = game;
        this.assetManager = game.getAssetManager();
    }

    @Override
    public void show() {
        viewport = new FitViewport(GameConfig.HUD_WIDTH, GameConfig.HUD_HEIGHT);
        stage = new Stage(viewport, game.getBatch());

        // Load all game assets through the single AssetManager instance
        assetManager.load(AssetDescriptors.UI_FONT);
        assetManager.load(AssetDescriptors.UI_SKIN);
        assetManager.load(AssetDescriptors.GAMEPLAY);
        assetManager.load(AssetDescriptors.SOUND_CARD_FLIP);
        assetManager.load(AssetDescriptors.SOUND_STEP);
        assetManager.load(AssetDescriptors.SOUND_DICE_ROLL);
        assetManager.load(AssetDescriptors.SOUND_CASH_WIN);
        assetManager.load(AssetDescriptors.MUSIC_BACKGROUND);
        assetManager.load(AssetDescriptors.MUSIC_GAMEPLAY);
        assetManager.load(AssetDescriptors.PARTICLE_COINS);
        assetManager.finishLoading();

        gameplayAtlas = assetManager.get(AssetDescriptors.GAMEPLAY);
        skin = assetManager.get(AssetDescriptors.UI_SKIN);

        buildMonopolyIntroAnimation();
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
        // Classic Monopoly felt-table green background
        ScreenUtils.clear(0.10f, 0.26f, 0.19f, 1f);

        duration += delta;

        boolean skipRequested = Gdx.input.justTouched()
                || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)
                || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
                || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE);

        if (duration >= INTRO_DURATION_IN_SEC || skipRequested) {
            game.setScreen(new MenuScreen(game));
            return;
        }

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

    private void buildMonopolyIntroAnimation() {
        float centerX = viewport.getWorldWidth() / 2f;
        float centerY = viewport.getWorldHeight() / 2f;

        // Background decorative bank watermark pulsing softly behind the scene
        stage.addActor(createBankBackdrop(centerX, centerY + 10f));

        // Act 4 layer (behind cards/title): Fluttering banknotes and coins celebration
        addMoneyBurst(centerX, centerY + 20f);

        // Act 1 (0.0s - 1.4s): Fan out 5 colorful Monopoly street property cards
        addPropertyCardFan(centerX, centerY - 55f);

        // Act 2 (1.2s - 2.3s): Drop green houses & red hotel onto the property cards
        addBuildingsDrop(centerX, centerY + 35f);

        // Act 3 (1.9s - 3.6s): Roll two dice from opposite sides & hop the player token across the board
        addRollingDice(centerX, centerY - 120f);
        stage.addActor(createHoppingToken(centerX, 68f));

        // Act 4 (2.4s - 4.8s): Reveal MONOPOLI title banner & subtitle
        stage.addActor(createTitleBanner(centerX, viewport.getWorldHeight() - 108f));
        stage.addActor(createSubtitleLabel(centerX, viewport.getWorldHeight() - 154f));
        stage.addActor(createSkipHint(centerX, 24f));
    }

    private Actor createBankBackdrop(float centerX, float centerY) {
        Image bank = new Image(gameplayAtlas.findRegion(RegionNames.BANK));
        bank.setSize(280f, 280f);
        bank.setOrigin(Align.center);
        bank.setPosition(centerX - bank.getWidth() / 2f, centerY - bank.getHeight() / 2f);
        bank.setColor(1f, 1f, 1f, 0f);
        bank.setScale(0.6f);

        bank.addAction(Actions.sequence(
                Actions.parallel(
                        Actions.alpha(0.14f, 0.9f, Interpolation.pow2Out),
                        Actions.scaleTo(1.1f, 1.1f, 1.2f, Interpolation.pow2Out)
                ),
                Actions.delay(3.2f),
                Actions.fadeOut(0.7f)
        ));
        return bank;
    }

    private void addPropertyCardFan(float centerX, float baseY) {
        String[] cardRegions = {
                RegionNames.CARD_BROWN,
                RegionNames.CARD_CYAN,
                RegionNames.CARD_RED,
                RegionNames.CARD_YELLOW,
                RegionNames.CARD_BLUE
        };
        float[] targetOffsetsX = { -210f, -105f, 0f, 105f, 210f };
        float[] targetOffsetsY = { -16f, 6f, 18f, 6f, -16f };
        float[] targetAngles = { 16f, 8f, 0f, -8f, -16f };

        float cardWidth = 108f;
        float cardHeight = 162f;

        for (int i = 0; i < cardRegions.length; i++) {
            Image card = new Image(gameplayAtlas.findRegion(cardRegions[i]));
            card.setSize(cardWidth, cardHeight);
            card.setOrigin(Align.center);

            // Start stacked below the screen
            card.setPosition(centerX - cardWidth / 2f, -cardHeight - 20f);
            card.setScale(0.35f);
            card.setRotation(-30f + i * 15f);
            card.getColor().a = 0f;

            float targetX = centerX + targetOffsetsX[i] - cardWidth / 2f;
            float targetY = baseY + targetOffsetsY[i] - cardHeight / 2f;
            float delay = 0.12f * i;

            card.addAction(Actions.sequence(
                    Actions.delay(delay),
                    Actions.run(game::playClickSound),
                    Actions.parallel(
                            Actions.fadeIn(0.25f),
                            Actions.moveTo(targetX, targetY, 0.6f, Interpolation.swingOut),
                            Actions.rotateTo(targetAngles[i], 0.6f, Interpolation.pow2Out),
                            Actions.scaleTo(1f, 1f, 0.5f, Interpolation.pow2Out)
                    ),
                    Actions.delay(3.4f - delay),
                    Actions.parallel(
                            Actions.moveBy(0f, -30f, 0.5f, Interpolation.pow2In),
                            Actions.fadeOut(0.5f)
                    )
            ));

            stage.addActor(card);
        }
    }

    private void addBuildingsDrop(float centerX, float roofY) {
        // Three green houses land on the side cards
        float[] houseOffsetsX = { -205f, -105f, 105f, 205f };
        float[] houseOffsetsY = { -18f, 6f, 6f, -18f };
        float houseSize = 52f;

        for (int i = 0; i < houseOffsetsX.length; i++) {
            Image house = new Image(gameplayAtlas.findRegion(RegionNames.GREEN_HOUSE));
            house.setSize(houseSize, houseSize);
            house.setOrigin(Align.center);

            float targetX = centerX + houseOffsetsX[i] - houseSize / 2f;
            float targetY = roofY + houseOffsetsY[i];
            house.setPosition(targetX, viewport.getWorldHeight() + 60f);
            house.setScale(0.5f);
            house.getColor().a = 0f;

            float delay = 1.15f + i * 0.14f;
            house.addAction(Actions.sequence(
                    Actions.delay(delay),
                    Actions.parallel(
                            Actions.fadeIn(0.15f),
                            Actions.scaleTo(1f, 1f, 0.35f, Interpolation.pow2Out),
                            Actions.moveTo(targetX, targetY, 0.55f, Interpolation.bounceOut)
                    ),
                    Actions.delay(2.75f - i * 0.14f),
                    Actions.fadeOut(0.45f)
            ));
            stage.addActor(house);
        }

        // Grand red hotel drops onto the center card with bounce and pulse
        Image hotel = new Image(gameplayAtlas.findRegion(RegionNames.RED_HOTEL));
        float hotelSize = 78f;
        hotel.setSize(hotelSize, hotelSize);
        hotel.setOrigin(Align.center);

        float hotelX = centerX - hotelSize / 2f;
        float hotelY = roofY + 22f;
        hotel.setPosition(hotelX, viewport.getWorldHeight() + 90f);
        hotel.setScale(0.4f);
        hotel.getColor().a = 0f;

        hotel.addAction(Actions.sequence(
                Actions.delay(1.75f),
                Actions.parallel(
                        Actions.fadeIn(0.18f),
                        Actions.scaleTo(1f, 1f, 0.35f, Interpolation.pow2Out),
                        Actions.moveTo(hotelX, hotelY, 0.65f, Interpolation.bounceOut)
                ),
                Actions.run(game::playStepSound),
                Actions.scaleTo(1.16f, 1.16f, 0.14f, Interpolation.pow2Out),
                Actions.scaleTo(1f, 1f, 0.16f, Interpolation.pow2In),
                Actions.delay(1.7f),
                Actions.fadeOut(0.45f)
        ));
        stage.addActor(hotel);
    }

    private void addRollingDice(float centerX, float diceY) {
        float diceSize = 68f;

        // Left die rolls in from the left edge spinning clockwise
        Image leftDie = new Image(findDiceRegion(5));
        leftDie.setSize(diceSize, diceSize);
        leftDie.setOrigin(Align.center);
        leftDie.setPosition(-diceSize - 20f, diceY + 80f);
        leftDie.getColor().a = 0f;

        leftDie.addAction(Actions.sequence(
                Actions.delay(1.9f),
                Actions.run(game::playStepSound),
                Actions.parallel(
                        Actions.fadeIn(0.2f),
                        Actions.rotateBy(-720f, 0.85f, Interpolation.pow2Out),
                        Actions.moveTo(centerX - 315f, diceY, 0.85f, Interpolation.bounceOut)
                ),
                Actions.delay(1.65f),
                Actions.parallel(
                        Actions.rotateBy(-180f, 0.45f),
                        Actions.fadeOut(0.45f)
                )
        ));
        stage.addActor(leftDie);

        // Right die rolls in from the right edge spinning counter-clockwise
        Image rightDie = new Image(findDiceRegion(6));
        rightDie.setSize(diceSize, diceSize);
        rightDie.setOrigin(Align.center);
        rightDie.setPosition(viewport.getWorldWidth() + 20f, diceY + 80f);
        rightDie.getColor().a = 0f;

        rightDie.addAction(Actions.sequence(
                Actions.delay(2.05f),
                Actions.run(game::playStepSound),
                Actions.parallel(
                        Actions.fadeIn(0.2f),
                        Actions.rotateBy(720f, 0.85f, Interpolation.pow2Out),
                        Actions.moveTo(centerX + 247f, diceY, 0.85f, Interpolation.bounceOut)
                ),
                Actions.delay(1.5f),
                Actions.parallel(
                        Actions.rotateBy(180f, 0.45f),
                        Actions.fadeOut(0.45f)
                )
        ));
        stage.addActor(rightDie);
    }

    private Actor createHoppingToken(float centerX, float startY) {
        Image token = new Image(gameplayAtlas.findRegion(RegionNames.TOKEN_FOX));
        float tokenSize = 66f;
        token.setSize(tokenSize, tokenSize);
        token.setOrigin(Align.center);
        token.setPosition(centerX - 240f - tokenSize / 2f, startY);
        token.getColor().a = 0f;

        // Board-game token hops 4 spaces horizontally with arcade bounce arcs
        token.addAction(Actions.sequence(
                Actions.delay(2.25f),
                Actions.fadeIn(0.2f),
                createHopStep(120f),
                createHopStep(120f),
                createHopStep(120f),
                createHopStep(120f),
                Actions.parallel(
                        Actions.scaleTo(1.2f, 1.2f, 0.15f, Interpolation.pow2Out),
                        Actions.rotateBy(360f, 0.45f, Interpolation.pow2Out)
                ),
                Actions.scaleTo(1f, 1f, 0.15f),
                Actions.delay(0.35f),
                Actions.fadeOut(0.45f)
        ));

        return token;
    }

    private com.badlogic.gdx.scenes.scene2d.Action createHopStep(float stepX) {
        return Actions.sequence(
                Actions.run(game::playStepSound),
                Actions.parallel(
                        Actions.moveBy(stepX, 0f, 0.32f, Interpolation.linear),
                        Actions.sequence(
                                Actions.moveBy(0f, 36f, 0.16f, Interpolation.pow2Out),
                                Actions.moveBy(0f, -36f, 0.16f, Interpolation.pow2In)
                        )
                )
        );
    }

    private void addMoneyBurst(float centerX, float centerY) {
        String[] moneyRegions = {
                RegionNames.MONEY_100,
                RegionNames.MONEY_50,
                RegionNames.MONEY_20,
                RegionNames.MONEY_10,
                RegionNames.MONEY_1,
                RegionNames.MONEY_2
        };
        float[] dx = { -355f, 355f, -310f, 310f, -210f, 210f };
        float[] dy = { 145f, 145f, -35f, -35f, 185f, 185f };
        float[] rotations = { -22f, 22f, 18f, -18f, 360f, -360f };

        for (int i = 0; i < moneyRegions.length; i++) {
            boolean isCoin = i >= 4;
            Image money = new Image(gameplayAtlas.findRegion(moneyRegions[i]));
            float w = isCoin ? 48f : 104f;
            float h = isCoin ? 48f : 56f;
            money.setSize(w, h);
            money.setOrigin(Align.center);
            money.setPosition(centerX - w / 2f, centerY - h / 2f);
            money.setScale(0.25f);
            money.getColor().a = 0f;

            float delay = 2.45f + i * 0.08f;
            money.addAction(Actions.sequence(
                    Actions.delay(delay),
                    Actions.parallel(
                            Actions.alpha(0.88f, 0.3f),
                            Actions.scaleTo(1f, 1f, 0.55f, Interpolation.swingOut),
                            Actions.moveBy(dx[i], dy[i], 0.9f, Interpolation.pow3Out),
                            Actions.rotateBy(rotations[i], 1.1f, Interpolation.pow2Out)
                    ),
                    Actions.moveBy(0f, -18f, 0.85f, Interpolation.sine),
                    Actions.fadeOut(0.45f)
            ));
            stage.addActor(money);
        }
    }

    private Actor createTitleBanner(float centerX, float titleY) {
        Label titleLabel = new Label("MONOPOLI", skin, "title");
        titleLabel.setColor(new Color(0.98f, 0.86f, 0.36f, 1f));
        titleLabel.setFontScale(1.45f);

        Container<Label> container = new Container<>(titleLabel);
        container.setTransform(true);
        container.pack();
        container.setOrigin(Align.center);
        container.setPosition(centerX - container.getWidth() / 2f, titleY - container.getHeight() / 2f);
        container.setScale(0.2f);
        container.getColor().a = 0f;

        container.addAction(Actions.sequence(
                Actions.delay(2.35f),
                Actions.parallel(
                        Actions.fadeIn(0.35f),
                        Actions.scaleTo(1f, 1f, 0.65f, Interpolation.swingOut)
                ),
                Actions.delay(1.45f),
                Actions.fadeOut(0.45f)
        ));
        return container;
    }

    private Actor createSubtitleLabel(float centerX, float subtitleY) {
        Label subtitle = new Label("REAL ESTATE BOARD GAME", skin, "button");
        subtitle.setColor(new Color(0.85f, 0.96f, 0.88f, 1f));
        subtitle.pack();
        subtitle.setPosition(centerX - subtitle.getWidth() / 2f, subtitleY - subtitle.getHeight() / 2f - 14f);
        subtitle.getColor().a = 0f;

        subtitle.addAction(Actions.sequence(
                Actions.delay(2.75f),
                Actions.parallel(
                        Actions.fadeIn(0.4f),
                        Actions.moveBy(0f, 14f, 0.4f, Interpolation.pow2Out)
                ),
                Actions.delay(1.3f),
                Actions.fadeOut(0.45f)
        ));
        return subtitle;
    }

    private Actor createSkipHint(float centerX, float hintY) {
        Label hint = new Label("Click or press SPACE to skip", skin);
        hint.setColor(new Color(0.75f, 0.90f, 0.80f, 0.7f));
        hint.pack();
        hint.setPosition(centerX - hint.getWidth() / 2f, hintY);
        hint.getColor().a = 0f;

        hint.addAction(Actions.sequence(
                Actions.delay(0.8f),
                Actions.forever(Actions.sequence(
                        Actions.alpha(0.75f, 0.65f),
                        Actions.alpha(0.25f, 0.65f)
                ))
        ));
        return hint;
    }

    private TextureRegion findDiceRegion(int value) {
        TextureRegion region = gameplayAtlas.findRegion("dice_" + value);
        if (region == null) {
            region = gameplayAtlas.findRegion("dice", value);
        }
        return region;
    }
}
