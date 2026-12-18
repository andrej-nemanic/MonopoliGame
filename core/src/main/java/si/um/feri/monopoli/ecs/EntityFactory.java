package si.um.feri.monopoli.ecs;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import si.um.feri.monopoli.assets.RegionNames;
import si.um.feri.monopoli.ecs.component.DiceComponent;
import si.um.feri.monopoli.ecs.component.FloatingTextComponent;
import si.um.feri.monopoli.ecs.component.MovementComponent;
import si.um.feri.monopoli.ecs.component.ParticleComponent;
import si.um.feri.monopoli.ecs.component.PlayerComponent;
import si.um.feri.monopoli.ecs.component.PositionComponent;
import si.um.feri.monopoli.ecs.component.TextureComponent;
import si.um.feri.monopoli.ecs.component.TileComponent;

/** Factory responsible for assembling all Monopoly ECS entities and adding them to the Ashley Engine. */
public class EntityFactory {

    private static final Color[] PLAYER_COLORS = {
            new Color(0.98f, 0.56f, 0.18f, 1f), // Orange (Fox / Player 1)
            new Color(0.95f, 0.36f, 0.68f, 1f), // Pink (Cat / Player 2)
            new Color(0.28f, 0.78f, 0.96f, 1f)  // Sky Blue (Player 3)
    };

    private final Engine engine;
    private final TextureAtlas gameplayAtlas;
    private final ParticleEffect coinEffectTemplate;

    public EntityFactory(Engine engine, TextureAtlas gameplayAtlas, ParticleEffect coinEffectTemplate) {
        this.engine = engine;
        this.gameplayAtlas = gameplayAtlas;
        this.coinEffectTemplate = coinEffectTemplate;
    }

    public void createBoardTiles(MonopolyState state) {
        state.tileEntities.clear();

        // 24-tile Slovenian Monopoly perimeter (4 corners + 5 tiles per side)
        addTile(state, 0, "START", TileType.START, ColorGroup.NONE, 0, 0, 0, RegionNames.MONEY_100);
        addTile(state, 1, "Ptuj", TileType.PROPERTY, ColorGroup.BROWN, 60, 10, 50, null);
        addTile(state, 2, "Priloznost", TileType.OPPORTUNITY, ColorGroup.NONE, 0, 0, 0, RegionNames.OPPORTUNITY);
        addTile(state, 3, "Velenje", TileType.PROPERTY, ColorGroup.BROWN, 80, 14, 50, null);
        addTile(state, 4, "Davek Banke", TileType.TAX, ColorGroup.NONE, 0, MonopolyState.TAX_AMOUNT, 0, RegionNames.BANK);
        addTile(state, 5, "Slov. zeleznice", TileType.STATION, ColorGroup.STATION, 150, 30, 0, RegionNames.STATION_TRAIN);

        addTile(state, 6, "ZAPOR", TileType.JAIL, ColorGroup.NONE, 0, 0, 0, RegionNames.JAIL);
        addTile(state, 7, "Kranj", TileType.PROPERTY, ColorGroup.CYAN, 100, 18, 60, null);
        addTile(state, 8, "Novo mesto", TileType.PROPERTY, ColorGroup.CYAN, 120, 22, 60, null);
        addTile(state, 9, "Priloznost", TileType.OPPORTUNITY, ColorGroup.NONE, 0, 0, 0, RegionNames.OPPORTUNITY);
        addTile(state, 10, "Nova Gorica", TileType.PROPERTY, ColorGroup.PURPLE, 140, 26, 80, null);
        addTile(state, 11, "Murska Sobota", TileType.PROPERTY, ColorGroup.PURPLE, 160, 30, 80, null);

        addTile(state, 12, "FREE PARKING", TileType.FREE_PARKING, ColorGroup.NONE, 0, 0, 0, RegionNames.FREE_PARKING);
        addTile(state, 13, "Celje", TileType.PROPERTY, ColorGroup.RED, 180, 34, 100, null);
        addTile(state, 14, "Priloznost", TileType.OPPORTUNITY, ColorGroup.NONE, 0, 0, 0, RegionNames.OPPORTUNITY);
        addTile(state, 15, "Koper", TileType.PROPERTY, ColorGroup.RED, 200, 38, 100, null);
        addTile(state, 16, "Avtobusna post.", TileType.STATION, ColorGroup.STATION, 150, 30, 0, RegionNames.STATION_BUS);
        addTile(state, 17, "Izola", TileType.PROPERTY, ColorGroup.YELLOW, 220, 42, 110, null);

        addTile(state, 18, "POJDI V ZAPOR", TileType.GO_TO_JAIL, ColorGroup.NONE, 0, 0, 0, RegionNames.POLICE);
        addTile(state, 19, "Piran", TileType.PROPERTY, ColorGroup.YELLOW, 240, 46, 110, null);
        addTile(state, 20, "Maribor", TileType.PROPERTY, ColorGroup.GREEN, 280, 55, 130, null);
        addTile(state, 21, "Portoroz", TileType.PROPERTY, ColorGroup.GREEN, 300, 60, 130, null);
        addTile(state, 22, "Bled", TileType.PROPERTY, ColorGroup.BLUE, 340, 70, 150, null);
        addTile(state, 23, "Ljubljana", TileType.PROPERTY, ColorGroup.BLUE, 400, 85, 180, null);
    }

    private void addTile(MonopolyState state, int index, String name, TileType type, ColorGroup group,
                         int price, int baseRent, int houseCost, String iconRegionName) {
        Entity entity = engine.createEntity();

        TileComponent tile = new TileComponent();
        tile.index = index;
        tile.name = name;
        tile.type = type;
        tile.colorGroup = group;
        tile.price = price;
        tile.baseRent = baseRent;
        tile.houseCost = houseCost;

        PositionComponent pos = computeTileRect(index, tile);

        TextureComponent tex = new TextureComponent();
        if (iconRegionName != null && gameplayAtlas != null) {
            tex.region = gameplayAtlas.findRegion(iconRegionName);
        }
        tex.zIndex = 1;

        entity.add(tile);
        entity.add(pos);
        entity.add(tex);

        engine.addEntity(entity);
        state.tileEntities.add(entity);
    }

    private PositionComponent computeTileRect(int index, TileComponent tile) {
        PositionComponent pos = new PositionComponent();
        float bx = MonopolyState.BOARD_X;
        float by = MonopolyState.BOARD_Y;
        float bs = MonopolyState.BOARD_SIZE;
        float cs = MonopolyState.CORNER_SIZE;
        float ts = MonopolyState.TILE_SPAN;

        if (index == 0) {
            pos.x = bx + bs - cs;
            pos.y = by;
            pos.width = cs;
            pos.height = cs;
            tile.side = -1;
        } else if (index >= 1 && index <= 5) {
            pos.x = bx + bs - cs - index * ts;
            pos.y = by;
            pos.width = ts;
            pos.height = cs;
            tile.side = 0;
        } else if (index == 6) {
            pos.x = bx;
            pos.y = by;
            pos.width = cs;
            pos.height = cs;
            tile.side = -1;
        } else if (index >= 7 && index <= 11) {
            int k = index - 6;
            pos.x = bx;
            pos.y = by + cs + (k - 1) * ts;
            pos.width = cs;
            pos.height = ts;
            tile.side = 1;
        } else if (index == 12) {
            pos.x = bx;
            pos.y = by + bs - cs;
            pos.width = cs;
            pos.height = cs;
            tile.side = -1;
        } else if (index >= 13 && index <= 17) {
            int k = index - 12;
            pos.x = bx + cs + (k - 1) * ts;
            pos.y = by + bs - cs;
            pos.width = ts;
            pos.height = cs;
            tile.side = 2;
        } else if (index == 18) {
            pos.x = bx + bs - cs;
            pos.y = by + bs - cs;
            pos.width = cs;
            pos.height = cs;
            tile.side = -1;
        } else {
            int k = index - 18;
            pos.x = bx + bs - cs;
            pos.y = by + bs - cs - k * ts;
            pos.width = cs;
            pos.height = ts;
            tile.side = 3;
        }
        return pos;
    }

    public void createPlayers(MonopolyState state, int playerCount, String preferredToken,
                              int startingCash, boolean aiOpponents) {
        state.playerEntities.clear();

        // Build ordered token list starting with the user's preferred token from Settings
        String[] allTokens = { RegionNames.TOKEN_FOX, RegionNames.TOKEN_CAT_1, RegionNames.TOKEN_CAT_2 };
        String[] chosenTokens = new String[playerCount];
        chosenTokens[0] = preferredToken;
        int fillIdx = 1;
        for (int i = 0; i < allTokens.length && fillIdx < playerCount; i++) {
            if (!allTokens[i].equals(preferredToken)) {
                chosenTokens[fillIdx++] = allTokens[i];
            }
        }

        PositionComponent startTilePos = Mappers.POSITION.get(state.getTileEntity(0));

        for (int i = 0; i < playerCount; i++) {
            Entity entity = engine.createEntity();

            PlayerComponent player = new PlayerComponent();
            player.playerId = i;
            player.tokenRegion = chosenTokens[i];
            player.isAi = aiOpponents && i > 0;
            player.name = buildPlayerName(i, chosenTokens[i], player.isAi);
            player.badgeColor.set(PLAYER_COLORS[i % PLAYER_COLORS.length]);
            player.cash = startingCash;
            player.tileIndex = 0;

            PositionComponent pos = new PositionComponent();
            pos.width = 34f;
            pos.height = 34f;
            placeTokenAtTile(pos, startTilePos, i);

            TextureComponent tex = new TextureComponent();
            if (gameplayAtlas != null) {
                TextureRegion region = gameplayAtlas.findRegion(chosenTokens[i]);
                tex.region = region;
            }
            tex.zIndex = 10 + i;

            MovementComponent movement = new MovementComponent();

            entity.add(player);
            entity.add(pos);
            entity.add(tex);
            entity.add(movement);

            engine.addEntity(entity);
            state.playerEntities.add(entity);
        }
    }

    public void createDice(MonopolyState state) {
        Entity entity = engine.createEntity();
        DiceComponent dice = new DiceComponent();
        entity.add(dice);
        engine.addEntity(entity);
        state.diceEntity = entity;
    }

    public void spawnFloatingText(float x, float y, String text, Color color) {
        Entity entity = engine.createEntity();

        PositionComponent pos = new PositionComponent();
        pos.x = x;
        pos.y = y;

        FloatingTextComponent ft = new FloatingTextComponent();
        ft.text = text;
        ft.color.set(color);

        entity.add(pos);
        entity.add(ft);
        engine.addEntity(entity);
    }

    public void spawnCoinBurst(float x, float y) {
        if (coinEffectTemplate == null) {
            return;
        }
        Entity entity = engine.createEntity();

        PositionComponent pos = new PositionComponent();
        pos.x = x;
        pos.y = y;

        ParticleComponent pc = new ParticleComponent();
        pc.effect = new ParticleEffect(coinEffectTemplate);
        pc.effect.setPosition(x, y);
        pc.effect.scaleEffect(0.65f);
        pc.effect.start();

        entity.add(pos);
        entity.add(pc);
        engine.addEntity(entity);
    }

    public static void placeTokenAtTile(PositionComponent tokenPos, PositionComponent tilePos, int playerId) {
        float offsetX = (playerId == 0) ? -16f : (playerId == 1 ? 16f : 0f);
        float offsetY = (playerId == 2) ? 14f : -10f;
        tokenPos.x = tilePos.x + tilePos.width / 2f - tokenPos.width / 2f + offsetX;
        tokenPos.y = tilePos.y + tilePos.height / 2f - tokenPos.height / 2f + offsetY;
    }

    private String buildPlayerName(int index, String tokenRegion, boolean isAi) {
        String tokenLabel;
        if (RegionNames.TOKEN_CAT_1.equals(tokenRegion)) {
            tokenLabel = "Nyan Cat";
        } else if (RegionNames.TOKEN_CAT_2.equals(tokenRegion)) {
            tokenLabel = "Panther";
        } else {
            tokenLabel = "Fox";
        }
        if (isAi) {
            return "Bot " + tokenLabel;
        }
        return "P" + (index + 1) + " " + tokenLabel;
    }
}
