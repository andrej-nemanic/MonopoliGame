package si.um.feri.monopoli.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import si.um.feri.monopoli.MonopoliGame;
import si.um.feri.monopoli.assets.AssetDescriptors;
import si.um.feri.monopoli.assets.RegionNames;

public class IntroScreen extends ScreenAdapter {

    public static final float INTRO_DURATION_IN_SEC = 4.5f;

    private final MonopoliGame game;
    private final AssetManager assetManager;

    private Viewport viewport;
    private TextureAtlas gameplayAtlas;
    private Stage stage;

    private float duration = 0f;
    private boolean transitioned = false;

    public IntroScreen(MonopoliGame game) {
        this.game = game;
        assetManager = game.getAssetManager();
    }

    @Override
    public void show() {
        viewport = new FitViewport(MonopoliGame.HUD_WIDTH, MonopoliGame.HUD_HEIGHT);
        stage = new Stage(viewport, game.getBatch());

        assetManager.load(AssetDescriptors.UI_FONT);
        assetManager.load(AssetDescriptors.UI_SKIN);
        assetManager.load(AssetDescriptors.GAMEPLAY);
        assetManager.finishLoading();

        gameplayAtlas = assetManager.get(AssetDescriptors.GAMEPLAY);

        addStreetCards();
        addDiceAnimation();
        addTokenAndBuildingAnimation();
        addMoneyRainAnimation();

        // Klik na zaslon preskoči uvodno animacijo
        stage.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                goToMenu();
            }
        });
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;
        viewport.update(width, height, true);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(24 / 255f, 68 / 255f, 45 / 255f, 1f);

        duration += delta;
        if (duration > INTRO_DURATION_IN_SEC) {
            goToMenu();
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
        stage.dispose();
    }

    private void goToMenu() {
        if (!transitioned) {
            transitioned = true;
            game.setScreen(new MenuScreen(game));
        }
    }

    private TextureRegion getRegion(String regionName) {
        TextureRegion region = gameplayAtlas.findRegion(regionName);

        // Če je TexturePacker ime z "_številka" (npr. "dice_3") shranil kot indeksirano regijo
        if (region == null && regionName.contains("_")) {
            int lastUnderscore = regionName.lastIndexOf('_');
            String baseName = regionName.substring(0, lastUnderscore);
            String suffix = regionName.substring(lastUnderscore + 1);
            try {
                int index = Integer.parseInt(suffix);
                region = gameplayAtlas.findRegion(baseName, index);
            } catch (NumberFormatException ignored) {
            }
        }

        if (region == null) {
            Gdx.app.error("IntroScreen", "Manjkajoča regija v gameplay.atlas: " + regionName);
            for (TextureAtlas.AtlasRegion r : gameplayAtlas.getRegions()) {
                Gdx.app.log("IntroScreen", "Razpoložljiva regija: " + r.name + " (index=" + r.index + ")");
            }
            throw new IllegalArgumentException("Regija ne obstaja v gameplay.atlas: " + regionName);
        }

        return region;
    }

    private void addStreetCards() {
        String[] cardRegions = {
            RegionNames.CARD_BROWN,
            RegionNames.CARD_CYAN,
            RegionNames.CARD_RED,
            RegionNames.CARD_BLUE
        };

        float cardWidth = 75f;
        float cardHeight = 105f;
        float spacing = 22f;
        float totalWidth = cardRegions.length * cardWidth + (cardRegions.length - 1) * spacing;
        float startX = (viewport.getWorldWidth() - totalWidth) / 2f;
        float baseY = 95f;

        for (int i = 0; i < cardRegions.length; i++) {
            Image card = new Image(getRegion(cardRegions[i]));
            card.setSize(cardWidth, cardHeight);
            card.setOrigin(Align.center);
            card.setPosition(startX + i * (cardWidth + spacing), baseY);
            card.getColor().a = 0f;
            card.setScale(0.5f);

            card.addAction(Actions.sequence(
                Actions.delay(i * 0.15f),
                Actions.parallel(
                    Actions.fadeIn(0.35f),
                    Actions.scaleTo(1f, 1f, 0.35f)
                )
            ));

            stage.addActor(card);
        }
    }

    private void addDiceAnimation() {
        Image diceLeft = new Image(getRegion(RegionNames.DICE_3));
        diceLeft.setSize(48f, 48f);
        diceLeft.setOrigin(Align.center);
        diceLeft.setPosition(-60f, 360f);

        diceLeft.addAction(Actions.sequence(
            Actions.delay(0.4f),
            Actions.parallel(
                Actions.moveTo(255f, 345f, 0.8f),
                Actions.rotateBy(720f, 0.8f)
            ),
            Actions.moveBy(0f, 18f, 0.12f),
            Actions.moveBy(0f, -18f, 0.12f)
        ));

        Image diceRight = new Image(getRegion(RegionNames.DICE_5));
        diceRight.setSize(48f, 48f);
        diceRight.setOrigin(Align.center);
        diceRight.setPosition(viewport.getWorldWidth() + 60f, 360f);

        diceRight.addAction(Actions.sequence(
            Actions.delay(0.5f),
            Actions.parallel(
                Actions.moveTo(335f, 345f, 0.8f),
                Actions.rotateBy(-720f, 0.8f)
            ),
            Actions.moveBy(0f, 18f, 0.12f),
            Actions.moveBy(0f, -18f, 0.12f)
        ));

        stage.addActor(diceLeft);
        stage.addActor(diceRight);
    }

    private void addTokenAndBuildingAnimation() {
        // Igralna figurica poskoči po karticah do rdeče ulice (3. kartica)
        Image token = new Image(getRegion(RegionNames.TOKEN_BUS));
        token.setSize(52f, 52f);
        token.setOrigin(Align.center);
        token.setPosition(-60f, 155f);

        token.addAction(Actions.sequence(
            Actions.delay(1.1f),
            Actions.moveTo(150f, 155f, 0.35f),
            Actions.moveBy(0f, 35f, 0.15f),
            Actions.moveTo(247f, 155f, 0.25f),
            Actions.moveBy(0f, 35f, 0.15f),
            Actions.moveTo(344f, 155f, 0.25f),
            Actions.scaleTo(1.15f, 1.15f, 0.15f),
            Actions.scaleTo(1f, 1f, 0.15f)
        ));
        stage.addActor(token);

        // Nad rdečo ulico najprej zrastejo 3 zelene hiške
        float redCardCenterX = 370f;
        for (int i = 0; i < 3; i++) {
            Image house = new Image(getRegion(RegionNames.GREEN_HOUSE));
            house.setSize(28f, 28f);
            house.setOrigin(Align.center);
            house.setPosition(redCardCenterX - 42f + i * 28f, 215f);
            house.setScale(0f);

            house.addAction(Actions.sequence(
                Actions.delay(2.3f + i * 0.15f),
                Actions.scaleTo(1f, 1f, 0.2f),
                Actions.delay(0.55f - i * 0.15f),
                Actions.scaleTo(0f, 0f, 0.2f),
                Actions.removeActor()
            ));
            stage.addActor(house);
        }

        // Zelene hiške se nadgradijo v rdeči hotel
        Image hotel = new Image(getRegion(RegionNames.RED_HOTEL));
        hotel.setSize(46f, 46f);
        hotel.setOrigin(Align.center);
        hotel.setPosition(redCardCenterX - 23f, 212f);
        hotel.setScale(0f);

        hotel.addAction(Actions.sequence(
            Actions.delay(3.2f),
            Actions.scaleTo(1.25f, 1.25f, 0.25f),
            Actions.scaleTo(1f, 1f, 0.15f)
        ));
        stage.addActor(hotel);
    }

    private void addMoneyRainAnimation() {
        String[] moneyRegions = {
            RegionNames.MONEY_20,
            RegionNames.MONEY_50,
            RegionNames.MONEY_100,
            RegionNames.MONEY_50,
            RegionNames.MONEY_100
        };

        for (int i = 0; i < moneyRegions.length; i++) {
            Image bill = new Image(getRegion(moneyRegions[i]));
            bill.setSize(56f, 28f);
            bill.setOrigin(Align.center);
            bill.setPosition(110f + i * 95f, viewport.getWorldHeight() + 40f);
            bill.getColor().a = 0f;

            bill.addAction(Actions.sequence(
                Actions.delay(3.15f + i * 0.1f),
                Actions.parallel(
                    Actions.fadeIn(0.2f),
                    Actions.moveBy(0f, -210f, 0.9f),
                    Actions.rotateBy(i % 2 == 0 ? 25f : -25f, 0.9f)
                ),
                Actions.fadeOut(0.25f),
                Actions.removeActor()
            ));
            stage.addActor(bill);
        }
    }
}
