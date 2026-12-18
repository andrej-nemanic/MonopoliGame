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
import com.badlogic.gdx.scenes.scene2d.ui.ButtonGroup;
import com.badlogic.gdx.scenes.scene2d.ui.CheckBox;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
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

public class SettingsScreen extends ScreenAdapter {

    private static final Color PANEL_COLOR = new Color(0.06f, 0.16f, 0.12f, 0.95f);
    private static final Color GOLD_COLOR = new Color(0.98f, 0.86f, 0.36f, 1f);
    private static final Color TEXT_LIGHT = new Color(0.92f, 0.98f, 0.94f, 1f);

    private final MonopoliGame game;
    private final AssetManager assetManager;

    private Viewport viewport;
    private Stage stage;

    private Skin skin;
    private TextureAtlas gameplayAtlas;

    public SettingsScreen(MonopoliGame game) {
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
        rootTable.pad(20f);

        Label titleLabel = new Label("SETTINGS", skin, "title");
        titleLabel.setColor(GOLD_COLOR);

        Table contentTable = new Table();
        contentTable.setBackground(skin.newDrawable("tooltip", PANEL_COLOR));
        contentTable.pad(24f, 38f, 24f, 38f);

        // --- Sound Effects (stored in Preferences) ---
        CheckBox soundCheckBox = new CheckBox(" Sound Effects", skin);
        soundCheckBox.setChecked(GameManager.INSTANCE.isSoundEnabled());

        final Label soundValueLabel = new Label(formatPercent(GameManager.INSTANCE.getSoundVolume()), skin, "button");
        soundValueLabel.setColor(TEXT_LIGHT);
        soundValueLabel.setAlignment(Align.right);

        final Slider soundSlider = new Slider(0f, 1f, 0.05f, false, skin);
        soundSlider.setValue(GameManager.INSTANCE.getSoundVolume());

        soundCheckBox.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                GameManager.INSTANCE.setSoundEnabled(soundCheckBox.isChecked());
                game.playClickSound();
            }
        });
        soundSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                float val = soundSlider.getValue();
                GameManager.INSTANCE.setSoundVolume(val);
                soundValueLabel.setText(formatPercent(val));
            }
        });

        // --- Background Music (stored in Preferences) ---
        CheckBox musicCheckBox = new CheckBox(" Background Music", skin);
        musicCheckBox.setChecked(GameManager.INSTANCE.isMusicEnabled());

        final Label musicValueLabel = new Label(formatPercent(GameManager.INSTANCE.getMusicVolume()), skin, "button");
        musicValueLabel.setColor(TEXT_LIGHT);
        musicValueLabel.setAlignment(Align.right);

        final Slider musicSlider = new Slider(0f, 1f, 0.05f, false, skin);
        musicSlider.setValue(GameManager.INSTANCE.getMusicVolume());

        musicCheckBox.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                GameManager.INSTANCE.setMusicEnabled(musicCheckBox.isChecked());
                game.updateBackgroundMusic();
                game.playClickSound();
            }
        });
        musicSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                float val = musicSlider.getValue();
                GameManager.INSTANCE.setMusicVolume(val);
                musicValueLabel.setText(formatPercent(val));
                game.updateBackgroundMusic();
            }
        });

        // --- Game Setting 1: Player Count ---
        Label playersLabel = new Label("Players:", skin, "button");
        playersLabel.setColor(TEXT_LIGHT);

        final CheckBox players2 = new CheckBox(" 2", skin, "radio");
        final CheckBox players3 = new CheckBox(" 3", skin, "radio");

        ButtonGroup<CheckBox> playersGroup = new ButtonGroup<>(players2, players3);
        if (GameManager.INSTANCE.getPlayerCount() == 3) {
            players3.setChecked(true);
        } else {
            players2.setChecked(true);
        }

        ChangeListener playersListener = new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                CheckBox checked = playersGroup.getChecked();
                if (checked == players2) {
                    GameManager.INSTANCE.setPlayerCount(2);
                } else if (checked == players3) {
                    GameManager.INSTANCE.setPlayerCount(3);
                }
                game.playClickSound();
            }
        };
        players2.addListener(playersListener);
        players3.addListener(playersListener);

        Table playersRow = new Table();
        playersRow.add(players2).padRight(24f);
        playersRow.add(players3).padRight(28f);

        final CheckBox aiCheckBox = new CheckBox(" AI Opponents", skin);
        aiCheckBox.setChecked(GameManager.INSTANCE.isAiOpponents());
        aiCheckBox.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                GameManager.INSTANCE.setAiOpponents(aiCheckBox.isChecked());
                game.playClickSound();
            }
        });
        playersRow.add(aiCheckBox);

        // --- Game Setting 2: Starting Cash ---
        Label cashLabel = new Label("Starting Cash:", skin, "button");
        cashLabel.setColor(TEXT_LIGHT);

        final CheckBox cash1000 = new CheckBox(" 1,000 EUR", skin, "radio");
        final CheckBox cash1500 = new CheckBox(" 1,500 EUR", skin, "radio");
        final CheckBox cash2000 = new CheckBox(" 2,000 EUR", skin, "radio");

        ButtonGroup<CheckBox> cashGroup = new ButtonGroup<>(cash1000, cash1500, cash2000);
        int savedCash = GameManager.INSTANCE.getStartingCash();
        if (savedCash == 1000) {
            cash1000.setChecked(true);
        } else if (savedCash == 2000) {
            cash2000.setChecked(true);
        } else {
            cash1500.setChecked(true);
        }

        ChangeListener cashListener = new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                CheckBox checked = cashGroup.getChecked();
                if (checked == cash1000) {
                    GameManager.INSTANCE.setStartingCash(1000);
                } else if (checked == cash1500) {
                    GameManager.INSTANCE.setStartingCash(1500);
                } else if (checked == cash2000) {
                    GameManager.INSTANCE.setStartingCash(2000);
                }
                game.playClickSound();
            }
        };
        cash1000.addListener(cashListener);
        cash1500.addListener(cashListener);
        cash2000.addListener(cashListener);

        Table cashRow = new Table();
        cashRow.add(cash1000).padRight(18f);
        cashRow.add(cash1500).padRight(18f);
        cashRow.add(cash2000);

        // --- Game Setting 3: Preferred Token ---
        Label tokenLabel = new Label("Your Token:", skin, "button");
        tokenLabel.setColor(TEXT_LIGHT);

        final String[] tokenRegions = {
                RegionNames.TOKEN_FOX,
                RegionNames.TOKEN_CAT_1,
                RegionNames.TOKEN_CAT_2
        };
        final String[] tokenNames = { " Fox", " Nyan Cat", " Panther" };
        final CheckBox[] tokenChecks = new CheckBox[tokenRegions.length];
        Table tokensRow = new Table();

        String savedToken = GameManager.INSTANCE.getSelectedToken();
        for (int i = 0; i < tokenRegions.length; i++) {
            final String regionName = tokenRegions[i];
            CheckBox cb = new CheckBox(tokenNames[i], skin, "radio");
            tokenChecks[i] = cb;

            Image icon = new Image(gameplayAtlas.findRegion(regionName));
            icon.setScaling(Scaling.fit);

            Table optionCell = new Table();
            optionCell.add(icon).size(30f).padRight(6f);
            optionCell.add(cb);

            tokensRow.add(optionCell).padRight(i < tokenRegions.length - 1 ? 18f : 0f);
        }

        ButtonGroup<CheckBox> tokenGroup = new ButtonGroup<>(tokenChecks);
        for (int i = 0; i < tokenRegions.length; i++) {
            if (tokenRegions[i].equals(savedToken)) {
                tokenChecks[i].setChecked(true);
                break;
            }
        }
        for (int i = 0; i < tokenChecks.length; i++) {
            final int index = i;
            tokenChecks[i].addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    if (tokenGroup.getChecked() == tokenChecks[index]) {
                        GameManager.INSTANCE.setSelectedToken(tokenRegions[index]);
                        game.playClickSound();
                    }
                }
            });
        }

        // Layout inside content panel
        contentTable.add(soundCheckBox).left().padRight(24f).padBottom(16f);
        contentTable.add(soundSlider).width(240f).padRight(14f).padBottom(16f);
        contentTable.add(soundValueLabel).width(58f).right().padBottom(16f).row();

        contentTable.add(musicCheckBox).left().padRight(24f).padBottom(24f);
        contentTable.add(musicSlider).width(240f).padRight(14f).padBottom(24f);
        contentTable.add(musicValueLabel).width(58f).right().padBottom(24f).row();

        contentTable.add(playersLabel).left().padRight(24f).padBottom(18f);
        contentTable.add(playersRow).colspan(2).left().padBottom(18f).row();

        contentTable.add(cashLabel).left().padRight(24f).padBottom(18f);
        contentTable.add(cashRow).colspan(2).left().padBottom(18f).row();

        contentTable.add(tokenLabel).left().padRight(24f);
        contentTable.add(tokensRow).colspan(2).left();

        // Back button
        TextButton backButton = new TextButton("BACK TO MENU", skin);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.playClickSound();
                game.setScreen(new MenuScreen(game));
            }
        });

        rootTable.add(titleLabel).padBottom(20f).row();
        rootTable.add(contentTable).padBottom(24f).row();
        rootTable.add(backButton).width(240f).height(50f);

        rootTable.getColor().a = 0f;
        rootTable.addAction(Actions.fadeIn(0.3f));

        return rootTable;
    }

    private String formatPercent(float value) {
        return Math.round(value * 100f) + "%";
    }
}
