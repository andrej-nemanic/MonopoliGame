package si.um.feri.monopoli.screen;

import com.badlogic.ashley.core.PooledEngine;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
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
import si.um.feri.monopoli.common.GameManager;
import si.um.feri.monopoli.config.GameConfig;
import si.um.feri.monopoli.ecs.AudioHooks;
import si.um.feri.monopoli.ecs.EntityFactory;
import si.um.feri.monopoli.ecs.Mappers;
import si.um.feri.monopoli.ecs.MonopolyState;
import si.um.feri.monopoli.ecs.TurnPhase;
import si.um.feri.monopoli.ecs.component.PlayerComponent;
import si.um.feri.monopoli.ecs.component.PositionComponent;
import si.um.feri.monopoli.ecs.component.TileComponent;
import si.um.feri.monopoli.ecs.system.AiPlayerSystem;
import si.um.feri.monopoli.ecs.system.BoardRenderSystem;
import si.um.feri.monopoli.ecs.system.DiceSystem;
import si.um.feri.monopoli.ecs.system.EffectsSystem;
import si.um.feri.monopoli.ecs.system.MovementSystem;
import si.um.feri.monopoli.ecs.system.TurnRulesSystem;

/**
 * Full Monopoly gameplay screen powered by Ashley ECS (PooledEngine + Systems)
 * combined with a Scene2D HUD Stage and InputMultiplexer.
 */
public class GameScreen extends ScreenAdapter {

    private static final Color PANEL_COLOR = new Color(0.06f, 0.16f, 0.12f, 0.95f);
    private static final Color ROW_ACTIVE_COLOR = new Color(0.14f, 0.34f, 0.24f, 0.98f);
    private static final Color ROW_IDLE_COLOR = new Color(0.08f, 0.20f, 0.15f, 0.95f);
    private static final Color ROW_BANKRUPT_COLOR = new Color(0.18f, 0.10f, 0.10f, 0.85f);
    private static final Color GOLD_COLOR = new Color(0.98f, 0.86f, 0.36f, 1f);
    private static final Color TEXT_LIGHT = new Color(0.92f, 0.98f, 0.94f, 1f);
    private static final Color MUTED_TEXT = new Color(0.72f, 0.88f, 0.78f, 1f);

    private static final float HUD_PANEL_X = 632f;
    private static final float HUD_PANEL_Y = 14f;
    private static final float HUD_PANEL_W = 314f;
    private static final float HUD_PANEL_H = 612f;

    private final MonopoliGame game;
    private final AssetManager assetManager;

    private Viewport worldViewport;
    private Viewport hudViewport;
    private Stage hudStage;

    private Skin skin;
    private TextureAtlas gameplayAtlas;

    // Ashley ECS engine, state, and systems
    private PooledEngine engine;
    private MonopolyState state;
    private TurnRulesSystem turnRulesSystem;
    private EffectsSystem effectsSystem;
    private BoardRenderSystem boardRenderSystem;

    // HUD widgets refreshed when MonopolyState changes
    private Table playersContainer;
    private Table actionsContainer;
    private Table logContainer;

    private final Vector2 touchWorld = new Vector2();

    public GameScreen(MonopoliGame game) {
        this.game = game;
        this.assetManager = game.getAssetManager();
    }

    @Override
    public void show() {
        worldViewport = new FitViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
        hudViewport = new FitViewport(GameConfig.HUD_WIDTH, GameConfig.HUD_HEIGHT);
        hudStage = new Stage(hudViewport, game.getBatch());

        skin = assetManager.get(AssetDescriptors.UI_SKIN);
        gameplayAtlas = assetManager.get(AssetDescriptors.GAMEPLAY);

        initEcsWorld();
        buildHudUi();
        refreshHud();

        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(hudStage);
        multiplexer.addProcessor(createBoardInputProcessor());
        Gdx.input.setInputProcessor(multiplexer);

        game.playGameplayMusic();
    }

    private void initEcsWorld() {
        engine = new PooledEngine();
        state = new MonopolyState();

        ParticleEffect coinTemplate = assetManager.isLoaded(AssetDescriptors.PARTICLE_COINS)
                ? assetManager.get(AssetDescriptors.PARTICLE_COINS)
                : null;

        AudioHooks audioHooks = new AudioHooks() {
            @Override
            public void playDiceRoll() {
                game.playDiceRollSound();
            }

            @Override
            public void playCashWin() {
                game.playCashWinSound();
            }

            @Override
            public void playStep() {
                game.playStepSound();
            }

            @Override
            public void playCardFlip() {
                game.playClickSound();
            }
        };

        EntityFactory factory = new EntityFactory(engine, gameplayAtlas, coinTemplate);
        factory.createBoardTiles(state);
        factory.createPlayers(
                state,
                GameManager.INSTANCE.getPlayerCount(),
                GameManager.INSTANCE.getSelectedToken(),
                GameManager.INSTANCE.getStartingCash(),
                GameManager.INSTANCE.isAiOpponents()
        );
        factory.createDice(state);

        // Register Ashley systems in deterministic update order
        DiceSystem diceSystem = new DiceSystem();
        turnRulesSystem = new TurnRulesSystem(state, factory, audioHooks);
        MovementSystem movementSystem = new MovementSystem(state, factory, audioHooks, turnRulesSystem);
        turnRulesSystem.setMovementSystem(movementSystem);
        AiPlayerSystem aiPlayerSystem = new AiPlayerSystem(state, turnRulesSystem);
        effectsSystem = new EffectsSystem();
        boardRenderSystem = new BoardRenderSystem(worldViewport, game.getBatch(), gameplayAtlas, skin, state);

        engine.addSystem(diceSystem);
        engine.addSystem(movementSystem);
        engine.addSystem(turnRulesSystem);
        engine.addSystem(aiPlayerSystem);
        engine.addSystem(effectsSystem);
        engine.addSystem(boardRenderSystem);

        PlayerComponent first = state.getCurrentPlayer();
        state.addLog("Game started! " + (first != null ? first.name : "Player 1") + "'s turn.");
    }

    private void buildHudUi() {
        Table sidePanel = new Table();
        sidePanel.setBounds(HUD_PANEL_X, HUD_PANEL_Y, HUD_PANEL_W, HUD_PANEL_H);
        sidePanel.top();

        // Top navigation buttons
        Table topBar = new Table();
        TextButton menuButton = new TextButton("MENU", skin);
        menuButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.playClickSound();
                game.setScreen(new MenuScreen(game));
            }
        });

        TextButton restartButton = new TextButton("NEW GAME", skin);
        restartButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.playClickSound();
                game.setScreen(new GameScreen(game));
            }
        });

        topBar.add(menuButton).width(126f).height(40f).padRight(10f);
        topBar.add(restartButton).width(166f).height(40f);

        // Players card
        playersContainer = new Table();
        playersContainer.setBackground(skin.newDrawable("tooltip", PANEL_COLOR));
        playersContainer.pad(10f, 12f, 10f, 12f);

        // Context-aware actions card
        actionsContainer = new Table();
        actionsContainer.setBackground(skin.newDrawable("tooltip", PANEL_COLOR));
        actionsContainer.pad(12f, 12f, 12f, 12f);

        // Recent event log card
        logContainer = new Table();
        logContainer.setBackground(skin.newDrawable("tooltip", PANEL_COLOR));
        logContainer.pad(10f, 12f, 10f, 12f);
        logContainer.top();

        sidePanel.add(topBar).growX().padBottom(10f).row();
        sidePanel.add(playersContainer).growX().padBottom(10f).row();
        sidePanel.add(actionsContainer).growX().padBottom(10f).row();
        sidePanel.add(logContainer).grow().top();

        hudStage.addActor(sidePanel);
    }

    private void refreshHud() {
        refreshPlayersPanel();
        refreshActionsPanel();
        refreshLogPanel();
    }

    private void refreshPlayersPanel() {
        playersContainer.clearChildren();

        Label header = new Label("PLAYERS", skin);
        header.setColor(GOLD_COLOR);
        playersContainer.add(header).left().padBottom(6f).row();

        for (int i = 0; i < state.playerEntities.size; i++) {
            PlayerComponent p = Mappers.PLAYER.get(state.playerEntities.get(i));
            boolean isCurrent = (i == state.currentPlayerIndex && state.phase != TurnPhase.GAME_OVER);

            Table row = new Table();
            Color bg = p.bankrupt ? ROW_BANKRUPT_COLOR : (isCurrent ? ROW_ACTIVE_COLOR : ROW_IDLE_COLOR);
            row.setBackground(skin.newDrawable("white", bg));
            row.pad(6f, 8f, 6f, 8f);

            Image tokenImg = new Image(gameplayAtlas.findRegion(p.tokenRegion));
            tokenImg.setScaling(Scaling.fit);

            String nameLine = (isCurrent ? "> " : "") + p.name;
            if (p.bankrupt) {
                nameLine += " [OUT]";
            } else if (p.inJail) {
                nameLine += " [JAIL]";
            }

            Label nameLabel = new Label(nameLine, skin);
            nameLabel.setColor(p.bankrupt ? Color.LIGHT_GRAY : (isCurrent ? GOLD_COLOR : TEXT_LIGHT));

            int props = state.countOwnedProperties(p.playerId);
            String stats = p.bankrupt
                    ? "Bankrupt"
                    : (formatMoney(p.cash) + "  |  " + props + " props");
            Label statsLabel = new Label(stats, skin);
            statsLabel.setColor(p.bankrupt ? Color.SALMON : MUTED_TEXT);

            Table infoCol = new Table();
            infoCol.add(nameLabel).left().row();
            infoCol.add(statsLabel).left().padTop(2f);

            row.add(tokenImg).size(26f).padRight(8f);
            row.add(infoCol).expandX().left();

            if (p.getOutOfJailCards > 0 && !p.bankrupt) {
                Image jailCardImg = new Image(gameplayAtlas.findRegion(RegionNames.GET_OUT_OF_JAIL));
                jailCardImg.setScaling(Scaling.fit);
                row.add(jailCardImg).size(28f, 18f).right();
            }

            playersContainer.add(row).growX().padBottom(i < state.playerEntities.size - 1 ? 5f : 0f).row();
        }
    }

    private void refreshActionsPanel() {
        actionsContainer.clearChildren();

        if (state.phase == TurnPhase.GAME_OVER) {
            PlayerComponent winner = state.winnerEntity != null ? Mappers.PLAYER.get(state.winnerEntity) : null;
            Label winTitle = new Label("GAME OVER!", skin, "button");
            winTitle.setColor(GOLD_COLOR);
            actionsContainer.add(winTitle).padBottom(6f).row();

            if (winner != null) {
                Label winName = new Label(winner.name + " wins!", skin, "button");
                winName.setColor(TEXT_LIGHT);
                Label winWorth = new Label("Net Worth: " + formatMoney(state.calculateNetWorth(winner.playerId)), skin);
                winWorth.setColor(GOLD_COLOR);
                Label savedHint = new Label("Score saved to leaderboard.json", skin);
                savedHint.setColor(MUTED_TEXT);

                actionsContainer.add(winName).padBottom(4f).row();
                actionsContainer.add(winWorth).padBottom(4f).row();
                actionsContainer.add(savedHint).padBottom(10f).row();
            }

            TextButton lbBtn = new TextButton("LEADERBOARD", skin);
            lbBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    game.playClickSound();
                    game.setScreen(new LeaderboardScreen(game));
                }
            });
            actionsContainer.add(lbBtn).growX().height(42f).padBottom(8f).row();

            TextButton playAgainBtn = new TextButton("PLAY AGAIN", skin);
            playAgainBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    game.playClickSound();
                    game.setScreen(new GameScreen(game));
                }
            });
            actionsContainer.add(playAgainBtn).growX().height(42f);
            return;
        }

        PlayerComponent current = state.getCurrentPlayer();
        if (current == null) {
            return;
        }

        Label turnHeader = new Label("TURN: " + current.name, skin);
        turnHeader.setColor(GOLD_COLOR);
        actionsContainer.add(turnHeader).left().padBottom(8f).row();

        if (current.isAi) {
            Label botStatus = new Label("AI bot is playing...", skin, "button");
            botStatus.setColor(MUTED_TEXT);
            actionsContainer.add(botStatus).pad(16f, 0f, 16f, 0f).row();
            return;
        }

        // Human player controls by TurnPhase
        if (state.phase == TurnPhase.WAITING_FOR_ROLL) {
            if (current.inJail) {
                if (turnRulesSystem.canUseJailCard()) {
                    TextButton cardBtn = new TextButton("USE JAIL FREE CARD", skin);
                    cardBtn.addListener(new ClickListener() {
                        @Override
                        public void clicked(InputEvent event, float x, float y) {
                            turnRulesSystem.useGetOutOfJailCard();
                        }
                    });
                    actionsContainer.add(cardBtn).growX().height(40f).padBottom(6f).row();
                }
                if (turnRulesSystem.canPayJailBail()) {
                    TextButton bailBtn = new TextButton("PAY BAIL (50 EUR)", skin);
                    bailBtn.addListener(new ClickListener() {
                        @Override
                        public void clicked(InputEvent event, float x, float y) {
                            turnRulesSystem.payJailBail();
                        }
                    });
                    actionsContainer.add(bailBtn).growX().height(40f).padBottom(6f).row();
                }
            }

            TextButton rollBtn = new TextButton(current.inJail ? "ROLL FOR DOUBLES" : "ROLL DICE", skin);
            rollBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    turnRulesSystem.requestRollDice();
                }
            });
            actionsContainer.add(rollBtn).growX().height(46f).padBottom(8f).row();
            addPropertyManagementButtons();

        } else if (state.phase == TurnPhase.AWAITING_DECISION) {
            TileComponent tile = state.getTile(current.tileIndex);
            Label offerLabel = new Label(tile.name + " - " + formatMoney(tile.price), skin);
            offerLabel.setColor(TEXT_LIGHT);
            actionsContainer.add(offerLabel).padBottom(8f).row();

            if (turnRulesSystem.canBuyCurrentTile()) {
                TextButton buyBtn = new TextButton("BUY (" + tile.price + " EUR)", skin);
                buyBtn.addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        turnRulesSystem.buyCurrentTile();
                    }
                });
                actionsContainer.add(buyBtn).growX().height(44f).padBottom(6f).row();
            } else {
                Label noCash = new Label("Not enough cash to buy.", skin);
                noCash.setColor(Color.SALMON);
                actionsContainer.add(noCash).padBottom(6f).row();
            }

            TextButton skipBtn = new TextButton("SKIP", skin);
            skipBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    game.playClickSound();
                    turnRulesSystem.skipBuy();
                }
            });
            actionsContainer.add(skipBtn).growX().height(40f).row();

        } else if (state.phase == TurnPhase.TURN_END_READY) {
            String endLabel = current.extraRollEarned ? "ROLL AGAIN (DOUBLES)" : "END TURN";
            TextButton endBtn = new TextButton(endLabel, skin);
            endBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    game.playClickSound();
                    turnRulesSystem.endTurn();
                }
            });
            actionsContainer.add(endBtn).growX().height(46f).padBottom(8f).row();
            addPropertyManagementButtons();

        } else {
            Label busyLabel = new Label(
                    state.phase == TurnPhase.ROLLING_DICE ? "Rolling dice..." : "Moving token...",
                    skin, "button");
            busyLabel.setColor(MUTED_TEXT);
            actionsContainer.add(busyLabel).pad(14f, 0f, 14f, 0f).row();
        }
    }

    private void addPropertyManagementButtons() {
        final int selIdx = state.selectedTileIndex;
        TileComponent selTile = state.getTile(selIdx);
        boolean addedAny = false;

        if (turnRulesSystem.canBuyoutTile(selIdx)) {
            int buyoutCost = turnRulesSystem.getBuyoutCost(selTile);
            TextButton buyoutBtn = new TextButton("BUYOUT (" + buyoutCost + " E)", skin);
            buyoutBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    turnRulesSystem.buyoutTile(selIdx);
                }
            });
            actionsContainer.add(buyoutBtn).growX().height(38f).padBottom(5f).row();
            addedAny = true;
        }

        if (turnRulesSystem.canBuildOnTile(selIdx)) {
            String buildText = (selTile.houses == 4)
                    ? ("BUILD HOTEL (" + selTile.houseCost + " E)")
                    : ("BUILD HOUSE (" + selTile.houseCost + " E)");
            TextButton buildBtn = new TextButton(buildText, skin);
            buildBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    turnRulesSystem.buildOnTile(selIdx);
                }
            });
            actionsContainer.add(buildBtn).growX().height(38f).padBottom(5f).row();
            addedAny = true;
        }

        if (turnRulesSystem.canMortgageTile(selIdx)) {
            TextButton mortBtn = new TextButton("MORTGAGE (+" + selTile.getMortgageValue() + " E)", skin);
            mortBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    turnRulesSystem.mortgageTile(selIdx);
                }
            });
            actionsContainer.add(mortBtn).growX().height(36f).padBottom(4f).row();
            addedAny = true;
        } else if (turnRulesSystem.canUnmortgageTile(selIdx)) {
            TextButton unmortBtn = new TextButton("UNMORTGAGE (-" + selTile.getUnmortgageCost() + " E)", skin);
            unmortBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    turnRulesSystem.unmortgageTile(selIdx);
                }
            });
            actionsContainer.add(unmortBtn).growX().height(36f).padBottom(4f).row();
            addedAny = true;
        }

        if (!addedAny) {
            Label hint = new Label("Tip: Click owned tiles to build/mortgage.", skin);
            hint.setColor(MUTED_TEXT);
            hint.setWrap(true);
            actionsContainer.add(hint).growX().left();
        }
    }

    private void refreshLogPanel() {
        logContainer.clearChildren();

        Label header = new Label("EVENT LOG", skin);
        header.setColor(GOLD_COLOR);
        logContainer.add(header).left().padBottom(6f).row();

        int maxLines = Math.min(state.eventLog.size, 6);
        for (int i = 0; i < maxLines; i++) {
            Label line = new Label("- " + state.eventLog.get(i), skin);
            line.setColor(i == 0 ? TEXT_LIGHT : MUTED_TEXT);
            line.setWrap(true);
            line.setAlignment(Align.left);
            logContainer.add(line).growX().left().padBottom(4f).row();
        }
    }

    private InputAdapter createBoardInputProcessor() {
        return new InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                touchWorld.set(screenX, screenY);
                worldViewport.unproject(touchWorld);

                for (int i = 0; i < state.tileEntities.size; i++) {
                    PositionComponent pos = Mappers.POSITION.get(state.tileEntities.get(i));
                    if (touchWorld.x >= pos.x && touchWorld.x <= pos.x + pos.width
                            && touchWorld.y >= pos.y && touchWorld.y <= pos.y + pos.height) {
                        state.selectedTileIndex = i;
                        state.markHudDirty();
                        game.playClickSound();
                        return true;
                    }
                }
                return false;
            }

            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.SPACE) {
                    PlayerComponent current = state.getCurrentPlayer();
                    if (current != null && !current.isAi) {
                        if (turnRulesSystem.canRollDice()) {
                            turnRulesSystem.requestRollDice();
                            return true;
                        } else if (turnRulesSystem.canEndTurn()) {
                            game.playClickSound();
                            turnRulesSystem.endTurn();
                            return true;
                        }
                    }
                }
                return false;
            }
        };
    }

    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        worldViewport.update(width, height, true);
        hudViewport.update(width, height, true);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.10f, 0.26f, 0.19f, 1f);

        float clampedDelta = Math.min(delta, 0.1f);

        // 1. Update and render Ashley ECS world (dice, movement, rules, AI, effects, board)
        engine.update(clampedDelta);

        // 2. Refresh HUD only when game state changed, then update & draw Scene2D HUD
        if (state.consumeHudDirty()) {
            refreshHud();
        }
        hudStage.act(clampedDelta);
        hudStage.draw();
    }

    @Override
    public void hide() {
        dispose();
    }

    @Override
    public void dispose() {
        if (effectsSystem != null) {
            effectsSystem.disposeParticles();
        }
        if (boardRenderSystem != null) {
            boardRenderSystem.dispose();
        }
        if (hudStage != null) {
            hudStage.dispose();
        }
    }

    private String formatMoney(int amount) {
        String digits = String.valueOf(Math.abs(amount));
        StringBuilder sb = new StringBuilder();
        if (amount < 0) {
            sb.append('-');
        }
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
}
