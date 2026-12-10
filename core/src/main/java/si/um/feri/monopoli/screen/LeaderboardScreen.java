package si.um.feri.monopoli.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import si.um.feri.monopoli.MonopoliGame;
import si.um.feri.monopoli.assets.AssetDescriptors;

public class LeaderboardScreen extends ScreenAdapter {

    private final MonopoliGame game;
    private final AssetManager assetManager;

    private Viewport viewport;
    private Stage stage;

    public LeaderboardScreen(MonopoliGame game) {
        this.game = game;
        assetManager = game.getAssetManager();
    }

    @Override
    public void show() {
        viewport = new FitViewport(MonopoliGame.HUD_WIDTH, MonopoliGame.HUD_HEIGHT);
        stage = new Stage(viewport, game.getBatch());

        stage.addActor(createUi());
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

    private Actor createUi() {
        Table table = new Table();
        table.defaults().pad(20);

        Skin uiSkin = assetManager.get(AssetDescriptors.UI_SKIN);

        String[][] leaderboardData = {
            {"1.", "Ana", "4250 EUR"},
            {"2.", "Marko", "3800 EUR"},
            {"3.", "Luka", "2950 EUR"},
            {"4.", "Nina", "2100 EUR"},
            {"5.", "Jan", "1500 EUR"}
        };

        TextButton backButton = new TextButton("Back", uiSkin);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MenuScreen(game));
            }
        });

        Table contentTable = new Table(uiSkin);
        contentTable.defaults().padLeft(14f).padRight(14f);

        // Naslov
        contentTable.add(new Label("Leaderboard", uiSkin)).padBottom(24f).colspan(3).row();

        // Glava tabele
        contentTable.add(new Label("#", uiSkin)).width(35f).align(Align.left).padBottom(10f);
        contentTable.add(new Label("Player", uiSkin)).width(170f).align(Align.left).padBottom(10f);
        contentTable.add(new Label("Score", uiSkin)).width(110f).align(Align.right).padBottom(10f);
        contentTable.row();

        // Vrstice z rezultati
        for (String[] entry : leaderboardData) {
            contentTable.add(new Label(entry[0], uiSkin)).width(35f).align(Align.left).padBottom(6f);
            contentTable.add(new Label(entry[1], uiSkin)).width(170f).align(Align.left).padBottom(6f);
            contentTable.add(new Label(entry[2], uiSkin)).width(110f).align(Align.right).padBottom(6f);
            contentTable.row();
        }

        // Gumb za vrnitev
        contentTable.add(backButton).width(140f).height(42f).padTop(28f).colspan(3);

        table.add(contentTable);
        table.center();
        table.setFillParent(true);
        table.pack();

        return table;
    }
}
