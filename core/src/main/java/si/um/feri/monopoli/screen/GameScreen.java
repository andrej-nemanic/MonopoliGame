package si.um.feri.monopoli.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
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
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import si.um.feri.monopoli.MonopoliGame;
import si.um.feri.monopoli.assets.AssetDescriptors;
import si.um.feri.monopoli.assets.RegionNames;
import si.um.feri.monopoli.common.GameManager;
import si.um.feri.monopoli.config.GameConfig;

public class GameScreen extends ScreenAdapter {

    private static final Color PANEL_COLOR = new Color(0.06f, 0.16f, 0.12f, 0.94f);
    private static final Color GOLD_COLOR = new Color(0.98f, 0.86f, 0.36f, 1f);
    private static final Color TEXT_LIGHT = new Color(0.92f, 0.98f, 0.94f, 1f);
    private static final Color ACCENT_GREEN = new Color(0.56f, 0.92f, 0.66f, 1f);

    private static final int PROPERTY_COST = 200;
    private static final int PROPERTY_VALUE = 350;
    private static final int DOUBLES_BONUS = 200;

    private final MonopoliGame game;
    private final AssetManager assetManager;

    private Viewport hudViewport;
    private Stage hudStage;

    private Skin skin;
    private TextureAtlas gameplayAtlas;

    private Image dieOneImage;
    private Image dieTwoImage;
    private Label playerInfoLabel;
    private Label rollResultLabel;

    private int currentBalance;
    private int propertiesOwned;

    public GameScreen(MonopoliGame game) {
        this.game = game;
        this.assetManager = game.getAssetManager();
    }

    @Override
    public void show() {
        hudViewport = new FitViewport(GameConfig.HUD_WIDTH, GameConfig.HUD_HEIGHT);
        hudStage = new Stage(hudViewport, game.getBatch());

        skin = assetManager.get(AssetDescriptors.UI_SKIN);
        gameplayAtlas = assetManager.get(AssetDescriptors.GAMEPLAY);

        currentBalance = GameManager.INSTANCE.getStartingCash();
        propertiesOwned = 0;

        hudStage.addActor(createUi());

        // Switch to dedicated gameplay music track
        game.playGameplayMusic();
        Gdx.input.setInputProcessor(hudStage);
    }

    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        hudViewport.update(width, height, true);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.10f, 0.26f, 0.19f, 1f);

        hudStage.act(delta);
        hudStage.draw();
    }

    @Override
    public void hide() {
        dispose();
    }

    @Override
    public void dispose() {
        if (hudStage != null) {
            hudStage.dispose();
        }
    }

    private Actor createUi() {
        Table rootTable = new Table();
        rootTable.setFillParent(true);
        rootTable.pad(24f);

        // Top HUD bar
        Table hudBar = new Table();
        hudBar.setBackground(skin.newDrawable("tooltip", PANEL_COLOR));
        hudBar.pad(12f, 20f, 12f, 20f);

        Image tokenIcon = new Image(gameplayAtlas.findRegion(GameManager.INSTANCE.getSelectedToken()));
        tokenIcon.setScaling(Scaling.fit);

        playerInfoLabel = new Label("", skin, "button");
        playerInfoLabel.setColor(TEXT_LIGHT);
        updateHudInfo();

        TextButton backButton = new TextButton("MENU", skin);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.playClickSound();
                game.setScreen(new MenuScreen(game));
            }
        });

        hudBar.add(tokenIcon).size(34f).padRight(12f);
        hudBar.add(playerInfoLabel).expandX().left();
        hudBar.add(backButton).width(130f).height(42f);

        // Center preview board panel
        Table centerPanel = new Table();
        centerPanel.setBackground(skin.newDrawable("tooltip", PANEL_COLOR));
        centerPanel.pad(24f, 40f, 24f, 40f);

        Label titleLabel = new Label("MONOPOLI BOARD", skin, "title");
        titleLabel.setColor(GOLD_COLOR);

        // Sample Monopoly street cards strip (all 7 street color groups)
        Table cardsRow = new Table();
        String[] sampleCards = {
                RegionNames.CARD_BROWN,
                RegionNames.CARD_CYAN,
                RegionNames.CARD_PURPLE,
                RegionNames.CARD_RED,
                RegionNames.CARD_YELLOW,
                RegionNames.CARD_GREEN,
                RegionNames.CARD_BLUE
        };
        for (int i = 0; i < sampleCards.length; i++) {
            Image card = new Image(gameplayAtlas.findRegion(sampleCards[i]));
            card.setScaling(Scaling.fit);
            cardsRow.add(card).size(62f, 92f).pad(0f, 5f, 0f, 5f);
        }

        // Dice roller preview
        dieOneImage = new Image(findDiceRegion(1));
        dieOneImage.setSize(72f, 72f);
        dieOneImage.setOrigin(Align.center);

        dieTwoImage = new Image(findDiceRegion(6));
        dieTwoImage.setSize(72f, 72f);
        dieTwoImage.setOrigin(Align.center);

        Table diceRow = new Table();
        diceRow.add(dieOneImage).size(72f).padRight(24f);
        diceRow.add(dieTwoImage).size(72f);

        rollResultLabel = new Label("Roll dice or buy a property to test gameplay audio!", skin, "button");
        rollResultLabel.setColor(TEXT_LIGHT);

        TextButton rollButton = new TextButton("ROLL DICE", skin);
        rollButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                rollDice();
            }
        });

        TextButton buyButton = new TextButton("BUY STREET (-200)", skin);
        buyButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                buySampleProperty();
            }
        });

        TextButton saveScoreButton = new TextButton("SAVE SCORE", skin);
        saveScoreButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                saveCurrentScore();
            }
        });

        Table actionsRow = new Table();
        actionsRow.add(rollButton).width(175f).height(48f).padRight(12f);
        actionsRow.add(buyButton).width(220f).height(48f).padRight(12f);
        actionsRow.add(saveScoreButton).width(175f).height(48f);

        centerPanel.add(titleLabel).padBottom(16f).row();
        centerPanel.add(cardsRow).padBottom(20f).row();
        centerPanel.add(diceRow).padBottom(14f).row();
        centerPanel.add(rollResultLabel).padBottom(18f).row();
        centerPanel.add(actionsRow);

        rootTable.add(hudBar).growX().top().padBottom(20f).row();
        rootTable.add(centerPanel).expand().center();

        rootTable.getColor().a = 0f;
        rootTable.addAction(Actions.fadeIn(0.3f));

        return rootTable;
    }

    private void rollDice() {
        int val1 = MathUtils.random(1, 6);
        int val2 = MathUtils.random(1, 6);

        dieOneImage.setDrawable(new TextureRegionDrawable(findDiceRegion(val1)));
        dieTwoImage.setDrawable(new TextureRegionDrawable(findDiceRegion(val2)));

        animateDieBounce(dieOneImage, -360f);
        animateDieBounce(dieTwoImage, 360f);

        int sum = val1 + val2;
        if (val1 == val2) {
            currentBalance += DOUBLES_BONUS;
            updateHudInfo();
            game.playCashWinSound();
            rollResultLabel.setText("Rolled " + val1 + " + " + val2 + " = " + sum + " (DOUBLES! +200 EUR)");
            rollResultLabel.setColor(GOLD_COLOR);
        } else {
            game.playDiceRollSound();
            rollResultLabel.setText("Rolled " + val1 + " + " + val2 + " = " + sum);
            rollResultLabel.setColor(TEXT_LIGHT);
        }
    }

    private void buySampleProperty() {
        if (currentBalance < PROPERTY_COST) {
            game.playDiceRollSound();
            rollResultLabel.setText("Not enough cash! Roll doubles to earn +200 EUR.");
            rollResultLabel.setColor(GOLD_COLOR);
            return;
        }
        currentBalance -= PROPERTY_COST;
        propertiesOwned++;
        updateHudInfo();
        game.playCashWinSound();
        rollResultLabel.setText("Bought street #" + propertiesOwned + "! Net worth: " + formatMoney(getNetWorth()));
        rollResultLabel.setColor(ACCENT_GREEN);
    }

    private void saveCurrentScore() {
        int netWorth = getNetWorth();
        GameManager.INSTANCE.addLeaderboardEntry(
                "Player (" + getTokenDisplayName() + ")",
                netWorth,
                propertiesOwned,
                GameManager.INSTANCE.getSelectedToken()
        );
        game.playCashWinSound();
        rollResultLabel.setText("Saved " + formatMoney(netWorth) + " to leaderboard.json!");
        rollResultLabel.setColor(GOLD_COLOR);
    }

    private int getNetWorth() {
        return currentBalance + propertiesOwned * PROPERTY_VALUE;
    }

    private void updateHudInfo() {
        playerInfoLabel.setText(
                "Players: " + GameManager.INSTANCE.getPlayerCount()
                        + "   |   Cash: " + formatMoney(currentBalance)
                        + "   |   Props: " + propertiesOwned
        );
    }

    private String getTokenDisplayName() {
        String token = GameManager.INSTANCE.getSelectedToken();
        if (RegionNames.TOKEN_CAT_1.equals(token)) {
            return "Nyan Cat";
        }
        if (RegionNames.TOKEN_CAT_2.equals(token)) {
            return "Panther";
        }
        return "Fox";
    }

    private String formatMoney(int amount) {
        String digits = String.valueOf(amount);
        StringBuilder sb = new StringBuilder();
        int len = digits.length();
        for (int i = 0; i < len; i++) {
            sb.append(digits.charAt(i));
            int remaining = len - i - 1;
            if (remaining > 0 && remaining % 3 == 0) {
                sb.append(',');
            }
        }
        sb.append(" EUR");
        return sb.toString();
    }

    private void animateDieBounce(Image die, float spinDegrees) {
        die.clearActions();
        die.setOrigin(Align.center);
        die.setRotation(0f);
        die.setScale(1f);
        die.addAction(Actions.parallel(
                Actions.rotateBy(spinDegrees, 0.35f, Interpolation.pow2Out),
                Actions.sequence(
                        Actions.scaleTo(1.22f, 1.22f, 0.14f, Interpolation.pow2Out),
                        Actions.scaleTo(1f, 1f, 0.21f, Interpolation.bounceOut)
                )
        ));
    }

    private TextureRegion findDiceRegion(int value) {
        TextureRegion region = gameplayAtlas.findRegion("dice_" + value);
        if (region == null) {
            region = gameplayAtlas.findRegion("dice", value);
        }
        return region;
    }
}
