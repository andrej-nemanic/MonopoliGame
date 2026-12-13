package si.um.feri.monopoli.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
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

public class LeaderboardScreen extends ScreenAdapter {

    private static final Color PANEL_COLOR = new Color(0.06f, 0.16f, 0.12f, 0.95f);
    private static final Color HEADER_ROW_COLOR = new Color(0.04f, 0.11f, 0.08f, 1f);
    private static final Color ROW_EVEN_COLOR = new Color(0.10f, 0.23f, 0.17f, 0.95f);
    private static final Color ROW_ODD_COLOR = new Color(0.08f, 0.19f, 0.14f, 0.95f);

    private static final Color GOLD_COLOR = new Color(0.98f, 0.84f, 0.30f, 1f);
    private static final Color SILVER_COLOR = new Color(0.83f, 0.87f, 0.90f, 1f);
    private static final Color BRONZE_COLOR = new Color(0.86f, 0.58f, 0.36f, 1f);
    private static final Color TEXT_LIGHT = new Color(0.93f, 0.98f, 0.94f, 1f);
    private static final Color HEADER_TEXT_COLOR = new Color(0.56f, 0.90f, 0.65f, 1f);

    // Column widths shared between header and rows for crisp alignment
    private static final float COL_RANK_W = 68f;
    private static final float COL_TOKEN_W = 58f;
    private static final float COL_PLAYER_W = 240f;
    private static final float COL_PROPS_W = 124f;
    private static final float COL_SCORE_W = 165f;

    private static final LeaderboardEntry[] HARDCODED_ENTRIES = {
            new LeaderboardEntry("Luka Novak", 18450, 14, RegionNames.TOKEN_FOX),
            new LeaderboardEntry("Ana Kovac", 15900, 12, RegionNames.TOKEN_CAT_1),
            new LeaderboardEntry("Marko Horvat", 13750, 11, RegionNames.TOKEN_CAT_2),
            new LeaderboardEntry("Nina Zupan", 11600, 9, RegionNames.TOKEN_FOX),
            new LeaderboardEntry("Jan Vidmar", 9850, 8, RegionNames.TOKEN_CAT_1),
            new LeaderboardEntry("Maja Kralj", 8400, 7, RegionNames.TOKEN_CAT_2),
            new LeaderboardEntry("Tilen Kos", 7150, 6, RegionNames.TOKEN_FOX),
            new LeaderboardEntry("Sara Mlakar", 5900, 5, RegionNames.TOKEN_CAT_1),
            new LeaderboardEntry("Rok Bizjak", 4650, 4, RegionNames.TOKEN_CAT_2),
            new LeaderboardEntry("Eva Kranjc", 3400, 3, RegionNames.TOKEN_FOX)
    };

    private final MonopoliGame game;
    private final AssetManager assetManager;

    private Viewport viewport;
    private Stage stage;

    private Skin skin;
    private TextureAtlas gameplayAtlas;

    public LeaderboardScreen(MonopoliGame game) {
        this.game = game;
        this.assetManager = game.getAssetManager();
    }

    @Override
    public void show() {
        viewport = new FitViewport(GameConfig.HUD_WIDTH, GameConfig.HUD_HEIGHT);
        stage = new Stage(viewport, game.getBatch());

        skin = assetManager.get(AssetDescriptors.UI_SKIN);
        gameplayAtlas = assetManager.get(AssetDescriptors.GAMEPLAY);

        stage.addActor(createUi());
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

    private Actor createUi() {
        Table rootTable = new Table();
        rootTable.setFillParent(true);
        rootTable.pad(24f);

        // Screen header
        Table titleBar = new Table();
        Image bankIcon = new Image(gameplayAtlas.findRegion(RegionNames.BANK));
        bankIcon.setScaling(Scaling.fit);
        Image moneyIcon = new Image(gameplayAtlas.findRegion(RegionNames.MONEY_100));
        moneyIcon.setScaling(Scaling.fit);

        Label titleLabel = new Label("LEADERBOARD", skin, "title");
        titleLabel.setColor(GOLD_COLOR);

        titleBar.add(bankIcon).size(42f).padRight(16f);
        titleBar.add(titleLabel);
        titleBar.add(moneyIcon).size(66f, 36f).padLeft(16f);

        // Leaderboard card container
        Table cardTable = new Table();
        cardTable.setBackground(skin.newDrawable("tooltip", PANEL_COLOR));
        cardTable.pad(18f, 22f, 18f, 22f);

        // Fixed column header row
        Table headerRow = createHeaderRow();

        // Scrollable rows table
        Table rowsTable = new Table();
        rowsTable.top();
        for (int i = 0; i < HARDCODED_ENTRIES.length; i++) {
            rowsTable.add(createEntryRow(i + 1, HARDCODED_ENTRIES[i])).growX().row();
        }

        ScrollPane scrollPane = new ScrollPane(rowsTable, skin);
        scrollPane.setFadeScrollBars(false);
        scrollPane.setScrollingDisabled(true, false);
        scrollPane.setOverscroll(false, false);

        float tableWidth = COL_RANK_W + COL_TOKEN_W + COL_PLAYER_W + COL_PROPS_W + COL_SCORE_W + 32f;

        cardTable.add(headerRow).width(tableWidth).padBottom(6f).row();
        cardTable.add(scrollPane).width(tableWidth).height(330f).row();

        // Back button to MenuScreen
        TextButton backButton = new TextButton("BACK TO MENU", skin);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.playClickSound();
                game.setScreen(new MenuScreen(game));
            }
        });

        rootTable.add(titleBar).padBottom(18f).row();
        rootTable.add(cardTable).padBottom(22f).row();
        rootTable.add(backButton).width(240f).height(50f);

        rootTable.getColor().a = 0f;
        rootTable.addAction(Actions.fadeIn(0.3f));

        return rootTable;
    }

    private Table createHeaderRow() {
        Table header = new Table();
        header.setBackground(skin.newDrawable("white", HEADER_ROW_COLOR));
        header.pad(10f, 12f, 10f, 20f);

        Label rankHeader = createStyledLabel("RANK", "button", HEADER_TEXT_COLOR, Align.center);
        Label tokenHeader = createStyledLabel("TOKEN", "button", HEADER_TEXT_COLOR, Align.center);
        Label playerHeader = createStyledLabel("PLAYER", "button", HEADER_TEXT_COLOR, Align.left);
        Label propsHeader = createStyledLabel("PROPERTIES", "button", HEADER_TEXT_COLOR, Align.center);
        Label scoreHeader = createStyledLabel("NET WORTH", "button", HEADER_TEXT_COLOR, Align.right);

        header.add(rankHeader).width(COL_RANK_W).align(Align.center);
        header.add(tokenHeader).width(COL_TOKEN_W).align(Align.center);
        header.add(playerHeader).width(COL_PLAYER_W).align(Align.left).padLeft(8f);
        header.add(propsHeader).width(COL_PROPS_W).align(Align.center);
        header.add(scoreHeader).width(COL_SCORE_W).align(Align.right);

        return header;
    }

    private Table createEntryRow(int rank, LeaderboardEntry entry) {
        Table row = new Table();
        Color bgColor = (rank % 2 == 0) ? ROW_EVEN_COLOR : ROW_ODD_COLOR;
        row.setBackground(skin.newDrawable("white", bgColor));
        row.pad(9f, 12f, 9f, 20f);

        Color rankColor = getRankColor(rank);
        Color scoreColor = (rank <= 3) ? GOLD_COLOR : TEXT_LIGHT;

        Label rankLabel = createStyledLabel("#" + rank, "button", rankColor, Align.center);

        Image tokenImage = new Image(gameplayAtlas.findRegion(entry.tokenRegion));
        tokenImage.setScaling(Scaling.fit);

        Label playerLabel = createStyledLabel(entry.playerName, "button", TEXT_LIGHT, Align.left);
        Label propsLabel = createStyledLabel(String.valueOf(entry.propertiesOwned), "button", TEXT_LIGHT, Align.center);
        Label scoreLabel = createStyledLabel(formatMoney(entry.netWorth), "button", scoreColor, Align.right);

        row.add(rankLabel).width(COL_RANK_W).align(Align.center);
        row.add(tokenImage).size(28f).width(COL_TOKEN_W).align(Align.center);
        row.add(playerLabel).width(COL_PLAYER_W).align(Align.left).padLeft(8f);
        row.add(propsLabel).width(COL_PROPS_W).align(Align.center);
        row.add(scoreLabel).width(COL_SCORE_W).align(Align.right);

        return row;
    }

    private Label createStyledLabel(String text, String styleName, Color color, int alignment) {
        Label label = new Label(text, skin, styleName);
        label.setColor(color);
        label.setAlignment(alignment);
        return label;
    }

    private Color getRankColor(int rank) {
        if (rank == 1) {
            return GOLD_COLOR;
        }
        if (rank == 2) {
            return SILVER_COLOR;
        }
        if (rank == 3) {
            return BRONZE_COLOR;
        }
        return TEXT_LIGHT;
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

    private static class LeaderboardEntry {
        final String playerName;
        final int netWorth;
        final int propertiesOwned;
        final String tokenRegion;

        LeaderboardEntry(String playerName, int netWorth, int propertiesOwned, String tokenRegion) {
            this.playerName = playerName;
            this.netWorth = netWorth;
            this.propertiesOwned = propertiesOwned;
            this.tokenRegion = tokenRegion;
        }
    }
}
