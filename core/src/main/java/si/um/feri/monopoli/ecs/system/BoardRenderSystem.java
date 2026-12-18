package si.um.feri.monopoli.ecs.system;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.Viewport;

import si.um.feri.monopoli.assets.RegionNames;
import si.um.feri.monopoli.ecs.Mappers;
import si.um.feri.monopoli.ecs.MonopolyState;
import si.um.feri.monopoli.ecs.TileType;
import si.um.feri.monopoli.ecs.component.DiceComponent;
import si.um.feri.monopoli.ecs.component.FloatingTextComponent;
import si.um.feri.monopoli.ecs.component.ParticleComponent;
import si.um.feri.monopoli.ecs.component.PlayerComponent;
import si.um.feri.monopoli.ecs.component.PositionComponent;
import si.um.feri.monopoli.ecs.component.TextureComponent;
import si.um.feri.monopoli.ecs.component.TileComponent;

/** Ashley system rendering the 24-tile Monopoly board, houses/hotels, tokens, dice, deed preview, and effects. */
public class BoardRenderSystem extends EntitySystem {

    private static final Color FRAME_COLOR = new Color(0.05f, 0.14f, 0.10f, 1f);
    private static final Color CENTER_FELT = new Color(0.14f, 0.34f, 0.25f, 1f);
    private static final Color CENTER_CARD_BG = new Color(0.07f, 0.18f, 0.13f, 0.94f);
    private static final Color TILE_BG = new Color(0.93f, 0.96f, 0.91f, 1f);
    private static final Color TILE_CORNER_BG = new Color(0.86f, 0.93f, 0.85f, 1f);
    private static final Color TILE_MORTGAGED_BG = new Color(0.70f, 0.72f, 0.70f, 1f);
    private static final Color TILE_BORDER = new Color(0.12f, 0.24f, 0.18f, 1f);
    private static final Color ACTIVE_HIGHLIGHT = new Color(0.98f, 0.85f, 0.25f, 1f);
    private static final Color SELECT_HIGHLIGHT = new Color(0.32f, 0.88f, 0.98f, 1f);
    private static final Color DARK_TEXT = new Color(0.10f, 0.15f, 0.12f, 1f);
    private static final Color GOLD = new Color(0.98f, 0.86f, 0.36f, 1f);
    private static final Color LIGHT_TEXT = new Color(0.92f, 0.98f, 0.94f, 1f);
    private static final Color MUTED_TEXT = new Color(0.72f, 0.88f, 0.78f, 1f);

    private static final float BAND_THICKNESS = 18f;

    private final Viewport viewport;
    private final SpriteBatch batch;
    private final ShapeRenderer shapeRenderer;
    private final TextureAtlas atlas;
    private final MonopolyState state;

    private final BitmapFont smallFont;
    private final BitmapFont mediumFont;
    private final BitmapFont titleFont;
    private final GlyphLayout layout = new GlyphLayout();

    private final TextureRegion houseRegion;
    private final TextureRegion hotelRegion;
    private final TextureRegion bankRegion;
    private final TextureRegion opportunityRegion;
    private final TextureRegion freeParkingRegion;

    private ImmutableArray<Entity> floatingEntities;
    private ImmutableArray<Entity> particleEntities;
    private float pulseTime;

    public BoardRenderSystem(Viewport viewport, SpriteBatch batch, TextureAtlas atlas, Skin skin, MonopolyState state) {
        this.viewport = viewport;
        this.batch = batch;
        this.atlas = atlas;
        this.state = state;
        this.shapeRenderer = new ShapeRenderer();

        this.smallFont = skin.getFont("font");
        this.mediumFont = skin.getFont("button");
        this.titleFont = skin.getFont("title");

        this.houseRegion = atlas.findRegion(RegionNames.GREEN_HOUSE);
        this.hotelRegion = atlas.findRegion(RegionNames.RED_HOTEL);
        this.bankRegion = atlas.findRegion(RegionNames.BANK);
        this.opportunityRegion = atlas.findRegion(RegionNames.OPPORTUNITY);
        this.freeParkingRegion = atlas.findRegion(RegionNames.FREE_PARKING);
    }

    @Override
    public void addedToEngine(Engine engine) {
        floatingEntities = engine.getEntitiesFor(Family.all(FloatingTextComponent.class, PositionComponent.class).get());
        particleEntities = engine.getEntitiesFor(Family.all(ParticleComponent.class).get());
    }

    @Override
    public void update(float deltaTime) {
        pulseTime += deltaTime;

        viewport.apply();
        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);
        batch.setProjectionMatrix(viewport.getCamera().combined);

        drawBoardShapes();
        drawBoardSpritesAndText();
        drawTokenRings();
        drawPlayerTokensAndEffects();
    }

    private void drawBoardShapes() {
        float bx = MonopolyState.BOARD_X;
        float by = MonopolyState.BOARD_Y;
        float bs = MonopolyState.BOARD_SIZE;
        float cs = MonopolyState.CORNER_SIZE;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Outer dark board frame
        shapeRenderer.setColor(FRAME_COLOR);
        shapeRenderer.rect(bx - 6f, by - 6f, bs + 12f, bs + 12f);

        // Inner center felt
        shapeRenderer.setColor(CENTER_FELT);
        shapeRenderer.rect(bx + cs, by + cs, bs - 2f * cs, bs - 2f * cs);

        // Center info panels (deed card box, dice box, card box, status strip)
        float innerX = bx + cs;
        float innerY = by + cs;
        float innerSize = bs - 2f * cs; // 416

        shapeRenderer.setColor(CENTER_CARD_BG);
        // Header strip (Free Parking pot)
        shapeRenderer.rect(innerX + 12f, innerY + innerSize - 56f, innerSize - 24f, 44f);
        // Left deed preview card frame
        shapeRenderer.rect(innerX + 12f, innerY + 72f, 186f, 274f);
        // Right top dice box
        shapeRenderer.rect(innerX + 210f, innerY + 214f, 194f, 132f);
        // Right bottom card / info box
        shapeRenderer.rect(innerX + 210f, innerY + 72f, 194f, 130f);
        // Bottom status bar
        shapeRenderer.rect(innerX + 12f, innerY + 12f, innerSize - 24f, 48f);

        // 24 Tiles fill + colored property band + owner strip
        for (int i = 0; i < state.tileEntities.size; i++) {
            Entity e = state.tileEntities.get(i);
            TileComponent tile = Mappers.TILE.get(e);
            PositionComponent pos = Mappers.POSITION.get(e);

            if (tile.mortgaged) {
                shapeRenderer.setColor(TILE_MORTGAGED_BG);
            } else if (tile.side == -1) {
                shapeRenderer.setColor(TILE_CORNER_BG);
            } else {
                shapeRenderer.setColor(TILE_BG);
            }
            shapeRenderer.rect(pos.x, pos.y, pos.width, pos.height);

            // Colored property strip on the edge facing the center
            if (tile.type == TileType.PROPERTY) {
                shapeRenderer.setColor(tile.colorGroup.color);
                drawBandRect(pos, tile.side, BAND_THICKNESS);
            }

            // Owner badge bar along outer edge
            if (tile.ownerPlayerId >= 0) {
                PlayerComponent owner = state.getPlayerById(tile.ownerPlayerId);
                if (owner != null) {
                    shapeRenderer.setColor(owner.badgeColor);
                    drawOuterEdgeStrip(pos, tile.side, 6f);
                }
            }
        }

        // Deed card color header when a property is selected
        TileComponent selectedTile = state.getTile(state.selectedTileIndex);
        if (selectedTile != null && selectedTile.type == TileType.PROPERTY) {
            shapeRenderer.setColor(selectedTile.colorGroup.color);
            shapeRenderer.rect(innerX + 16f, innerY + 306f, 178f, 36f);
        } else if (selectedTile != null && selectedTile.type == TileType.STATION) {
            shapeRenderer.setColor(selectedTile.colorGroup.color);
            shapeRenderer.rect(innerX + 16f, innerY + 306f, 178f, 36f);
        }

        shapeRenderer.end();

        // Crisp grid lines & highlights
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(TILE_BORDER);
        for (int i = 0; i < state.tileEntities.size; i++) {
            PositionComponent pos = Mappers.POSITION.get(state.tileEntities.get(i));
            shapeRenderer.rect(pos.x, pos.y, pos.width, pos.height);
        }

        // Highlight inspected tile (cyan)
        if (state.selectedTileIndex >= 0 && state.selectedTileIndex < state.tileEntities.size) {
            PositionComponent selPos = Mappers.POSITION.get(state.getTileEntity(state.selectedTileIndex));
            shapeRenderer.setColor(SELECT_HIGHLIGHT);
            shapeRenderer.rect(selPos.x + 2f, selPos.y + 2f, selPos.width - 4f, selPos.height - 4f);
            shapeRenderer.rect(selPos.x + 3f, selPos.y + 3f, selPos.width - 6f, selPos.height - 6f);
        }

        // Highlight active player's current tile (gold)
        PlayerComponent activePlayer = state.getCurrentPlayer();
        if (activePlayer != null && !activePlayer.bankrupt) {
            PositionComponent curPos = Mappers.POSITION.get(state.getTileEntity(activePlayer.tileIndex));
            shapeRenderer.setColor(ACTIVE_HIGHLIGHT);
            shapeRenderer.rect(curPos.x + 1f, curPos.y + 1f, curPos.width - 2f, curPos.height - 2f);
        }

        shapeRenderer.end();
    }

    private void drawBandRect(PositionComponent pos, int side, float thickness) {
        if (side == 0) {
            shapeRenderer.rect(pos.x, pos.y + pos.height - thickness, pos.width, thickness);
        } else if (side == 1) {
            shapeRenderer.rect(pos.x + pos.width - thickness, pos.y, thickness, pos.height);
        } else if (side == 2) {
            shapeRenderer.rect(pos.x, pos.y, pos.width, thickness);
        } else if (side == 3) {
            shapeRenderer.rect(pos.x, pos.y, thickness, pos.height);
        }
    }

    private void drawOuterEdgeStrip(PositionComponent pos, int side, float thickness) {
        if (side == 0) {
            shapeRenderer.rect(pos.x, pos.y, pos.width, thickness);
        } else if (side == 1) {
            shapeRenderer.rect(pos.x, pos.y, thickness, pos.height);
        } else if (side == 2) {
            shapeRenderer.rect(pos.x, pos.y + pos.height - thickness, pos.width, thickness);
        } else if (side == 3) {
            shapeRenderer.rect(pos.x + pos.width - thickness, pos.y, thickness, pos.height);
        }
    }

    private void drawBoardSpritesAndText() {
        batch.begin();

        // 1. Tile icons, names, prices, houses/hotels
        for (int i = 0; i < state.tileEntities.size; i++) {
            Entity e = state.tileEntities.get(i);
            TileComponent tile = Mappers.TILE.get(e);
            PositionComponent pos = Mappers.POSITION.get(e);
            TextureComponent tex = Mappers.TEXTURE.get(e);

            drawTileContents(tile, pos, tex);
            if (tile.houses > 0) {
                drawTileBuildings(tile, pos);
            }
        }

        // 2. Center board UI (Header + Deed Inspector + Animated Dice + Card/Status)
        drawCenterBoardInfo();

        batch.end();
    }

    private void drawTileContents(TileComponent tile, PositionComponent pos, TextureComponent tex) {
        float contentX = pos.x + 3f;
        float contentY = pos.y + 4f;
        float contentW = pos.width - 6f;
        float contentH = pos.height - 8f;

        if (tile.type == TileType.PROPERTY) {
            if (tile.side == 0) contentH -= BAND_THICKNESS;
            else if (tile.side == 1) contentW -= BAND_THICKNESS;
            else if (tile.side == 2) { contentY += BAND_THICKNESS; contentH -= BAND_THICKNESS; }
            else if (tile.side == 3) { contentX += BAND_THICKNESS; contentW -= BAND_THICKNESS; }
        }

        // Draw icon for stations, corners, tax, opportunity
        if (tex != null && tex.region != null) {
            float iconSize = (tile.side == -1) ? 40f : 28f;
            float aspect = (float) tex.region.getRegionWidth() / Math.max(1f, tex.region.getRegionHeight());
            float drawW = (aspect >= 1f) ? iconSize : iconSize * aspect;
            float drawH = (aspect >= 1f) ? iconSize / aspect : iconSize;
            float ix = contentX + (contentW - drawW) / 2f;
            float iy = contentY + 18f + (contentH - 42f - drawH) / 2f;
            batch.setColor(Color.WHITE);
            batch.draw(tex.region, ix, iy, drawW, drawH);
        }

        // Tile title
        smallFont.getData().setScale(0.84f);
        smallFont.setColor(DARK_TEXT);
        float textTopY = contentY + contentH - 3f;
        smallFont.draw(batch, tile.name, contentX, textTopY, contentW, Align.center, true);

        // Price / Rent / Status at bottom of tile
        String bottomLine = "";
        if (tile.isBuyable()) {
            if (tile.mortgaged) {
                bottomLine = "MORT.";
            } else if (tile.ownerPlayerId >= 0) {
                boolean mono = state.playerHasMonopoly(tile.ownerPlayerId, tile.colorGroup);
                int stations = state.countOwnedStations(tile.ownerPlayerId);
                bottomLine = "R:" + tile.calculateRent(mono, stations);
            } else {
                bottomLine = tile.price + " E";
            }
        } else if (tile.type == TileType.START) {
            bottomLine = "+" + MonopolyState.PASS_START_REWARD + " E";
        } else if (tile.type == TileType.TAX) {
            bottomLine = "-100 E";
        }

        if (!bottomLine.isEmpty()) {
            smallFont.getData().setScale(0.82f);
            smallFont.setColor(tile.mortgaged ? Color.FIREBRICK : DARK_TEXT);
            smallFont.draw(batch, bottomLine, contentX, contentY + 14f, contentW, Align.center, false);
        }
        smallFont.getData().setScale(1f);
    }

    private void drawTileBuildings(TileComponent tile, PositionComponent pos) {
        batch.setColor(Color.WHITE);
        boolean isHorizontal = (tile.side == 0 || tile.side == 2);

        if (tile.houses == 5 && hotelRegion != null) {
            float size = 18f;
            float hx, hy;
            if (tile.side == 0) {
                hx = pos.x + (pos.width - size) / 2f;
                hy = pos.y + pos.height - BAND_THICKNESS;
            } else if (tile.side == 1) {
                hx = pos.x + pos.width - BAND_THICKNESS;
                hy = pos.y + (pos.height - size) / 2f;
            } else if (tile.side == 2) {
                hx = pos.x + (pos.width - size) / 2f;
                hy = pos.y;
            } else {
                hx = pos.x;
                hy = pos.y + (pos.height - size) / 2f;
            }
            batch.draw(hotelRegion, hx, hy, size, size);
            return;
        }

        if (houseRegion == null) {
            return;
        }
        float size = 14f;
        float spacing = 2f;
        float totalSpan = tile.houses * size + (tile.houses - 1) * spacing;
        for (int h = 0; h < tile.houses; h++) {
            float hx, hy;
            if (isHorizontal) {
                hx = pos.x + (pos.width - totalSpan) / 2f + h * (size + spacing);
                hy = (tile.side == 0) ? (pos.y + pos.height - BAND_THICKNESS + 2f) : (pos.y + 2f);
            } else {
                hx = (tile.side == 1) ? (pos.x + pos.width - BAND_THICKNESS + 2f) : (pos.x + 2f);
                hy = pos.y + (pos.height - totalSpan) / 2f + h * (size + spacing);
            }
            batch.draw(houseRegion, hx, hy, size, size);
        }
    }

    private void drawCenterBoardInfo() {
        float innerX = MonopolyState.BOARD_X + MonopolyState.CORNER_SIZE;
        float innerY = MonopolyState.BOARD_Y + MonopolyState.CORNER_SIZE;
        float innerSize = MonopolyState.BOARD_SIZE - 2f * MonopolyState.CORNER_SIZE;

        // 1. Top center header strip: MONOPOLI + Free Parking pot
        batch.setColor(Color.WHITE);
        if (bankRegion != null) {
            batch.draw(bankRegion, innerX + 20f, innerY + innerSize - 49f, 30f, 30f);
        }
        titleFont.getData().setScale(0.62f);
        titleFont.setColor(GOLD);
        titleFont.draw(batch, "MONOPOLI", innerX + 56f, innerY + innerSize - 23f);
        titleFont.getData().setScale(1f);

        if (freeParkingRegion != null) {
            batch.draw(freeParkingRegion, innerX + 218f, innerY + innerSize - 49f, 28f, 28f);
        }
        smallFont.setColor(LIGHT_TEXT);
        smallFont.draw(batch, "Pot: " + state.freeParkingPot + " EUR", innerX + 252f, innerY + innerSize - 28f);

        // 2. Left Deed Card Inspector (selectedTileIndex)
        drawDeedInspector(innerX + 16f, innerY + 76f, 178f, 266f);

        // 3. Right Top Animated Dice Box
        drawDiceBox(innerX + 210f, innerY + 214f, 194f, 132f);

        // 4. Right Bottom Event Card / Tip Box
        drawCardInfoBox(innerX + 210f, innerY + 72f, 194f, 130f);

        // 5. Bottom Status Banner
        smallFont.setColor(GOLD);
        smallFont.draw(batch, state.statusMessage, innerX + 20f, innerY + 46f, innerSize - 40f, Align.center, true);
    }

    private void drawDeedInspector(float x, float y, float w, float h) {
        TileComponent tile = state.getTile(state.selectedTileIndex);
        if (tile == null) {
            return;
        }

        // Card header title
        mediumFont.getData().setScale(0.76f);
        mediumFont.setColor(Color.WHITE);
        mediumFont.draw(batch, tile.name, x + 4f, y + h - 10f, w - 8f, Align.center, false);
        mediumFont.getData().setScale(1f);

        float curY = y + h - 46f;
        if (tile.type == TileType.PROPERTY) {
            // Miniature Inkscape street card icon on right-bottom of deed preview
            if (tile.colorGroup.cardRegionName != null) {
                TextureRegion cardReg = atlas.findRegion(tile.colorGroup.cardRegionName);
                if (cardReg != null) {
                    batch.setColor(1f, 1f, 1f, 0.25f);
                    batch.draw(cardReg, x + w - 58f, y + 6f, 52f, 76f);
                    batch.setColor(Color.WHITE);
                }
            }

            drawDeedRow("Price:", tile.price + " EUR", x + 8f, curY, w - 16f, GOLD); curY -= 19f;
            drawDeedRow("Base Rent:", tile.baseRent + " EUR", x + 8f, curY, w - 16f, LIGHT_TEXT); curY -= 17f;
            drawDeedRow("Monopoly:", (tile.baseRent * 2) + " EUR", x + 8f, curY, w - 16f, LIGHT_TEXT); curY -= 17f;
            drawDeedRow("1 House:", (tile.baseRent * 3) + " EUR", x + 8f, curY, w - 16f, LIGHT_TEXT); curY -= 17f;
            drawDeedRow("2 Houses:", (tile.baseRent * 5) + " EUR", x + 8f, curY, w - 16f, LIGHT_TEXT); curY -= 17f;
            drawDeedRow("3 Houses:", (tile.baseRent * 8) + " EUR", x + 8f, curY, w - 16f, LIGHT_TEXT); curY -= 17f;
            drawDeedRow("4 Houses:", (tile.baseRent * 11) + " EUR", x + 8f, curY, w - 16f, LIGHT_TEXT); curY -= 17f;
            drawDeedRow("Hotel:", (tile.baseRent * 15) + " EUR", x + 8f, curY, w - 16f, GOLD); curY -= 19f;
            drawDeedRow("Build Cost:", tile.houseCost + " EUR", x + 8f, curY, w - 16f, MUTED_TEXT); curY -= 20f;

            String ownerText = getOwnerText(tile);
            smallFont.setColor(tile.ownerPlayerId >= 0 ? GOLD : MUTED_TEXT);
            smallFont.draw(batch, ownerText, x + 8f, curY, w - 16f, Align.left, true);
        } else if (tile.type == TileType.STATION) {
            TextureComponent tex = Mappers.TEXTURE.get(state.getTileEntity(tile.index));
            if (tex != null && tex.region != null) {
                batch.setColor(Color.WHITE);
                batch.draw(tex.region, x + (w - 52f) / 2f, curY - 46f, 52f, 52f);
                curY -= 60f;
            }
            drawDeedRow("Price:", tile.price + " EUR", x + 8f, curY, w - 16f, GOLD); curY -= 20f;
            drawDeedRow("1 Station:", tile.baseRent + " EUR", x + 8f, curY, w - 16f, LIGHT_TEXT); curY -= 19f;
            drawDeedRow("2 Stations:", (tile.baseRent * 2 + 5) + " EUR", x + 8f, curY, w - 16f, GOLD); curY -= 22f;
            smallFont.setColor(tile.ownerPlayerId >= 0 ? GOLD : MUTED_TEXT);
            smallFont.draw(batch, getOwnerText(tile), x + 8f, curY, w - 16f, Align.left, true);
        } else {
            TextureComponent tex = Mappers.TEXTURE.get(state.getTileEntity(tile.index));
            if (tex != null && tex.region != null) {
                batch.setColor(Color.WHITE);
                batch.draw(tex.region, x + (w - 64f) / 2f, curY - 66f, 64f, 64f);
                curY -= 82f;
            }
            smallFont.setColor(LIGHT_TEXT);
            smallFont.draw(batch, getSpecialTileDescription(tile.type), x + 8f, curY, w - 16f, Align.center, true);
        }
    }

    private void drawDeedRow(String label, String value, float x, float y, float w, Color valueColor) {
        smallFont.setColor(MUTED_TEXT);
        smallFont.draw(batch, label, x, y);
        smallFont.setColor(valueColor);
        layout.setText(smallFont, value);
        smallFont.draw(batch, value, x + w - layout.width, y);
    }

    private String getOwnerText(TileComponent tile) {
        if (tile.ownerPlayerId < 0) {
            return "Owner: Bank (For Sale)";
        }
        PlayerComponent owner = state.getPlayerById(tile.ownerPlayerId);
        String suffix = tile.mortgaged ? " [MORTGAGED]" : (tile.houses == 5 ? " [HOTEL]" : (tile.houses > 0 ? " [" + tile.houses + "H]" : ""));
        return "Owner: " + (owner != null ? owner.name : "?") + suffix;
    }

    private String getSpecialTileDescription(TileType type) {
        switch (type) {
            case START:
                return "Pass or land on START to collect +" + MonopolyState.PASS_START_REWARD + " EUR from the Bank.";
            case JAIL:
                return "Just visiting, or serve up to 3 turns. Roll doubles, use card, or pay 50 EUR.";
            case FREE_PARKING:
                return "Land here to win the entire Free Parking jackpot pot!";
            case GO_TO_JAIL:
                return "Police! Go directly to Jail. Do not pass START.";
            case TAX:
                return "Pay 100 EUR Bank Tax into the Free Parking pot.";
            case OPPORTUNITY:
                return "Draw a random Monopoly event card!";
            default:
                return "";
        }
    }

    private void drawDiceBox(float x, float y, float w, float h) {
        smallFont.setColor(MUTED_TEXT);
        smallFont.draw(batch, "DICE", x, y + h - 8f, w, Align.center, false);

        if (state.diceEntity == null) {
            return;
        }
        DiceComponent dice = Mappers.DICE.get(state.diceEntity);
        TextureRegion r1 = findDiceRegion(dice.displayDie1);
        TextureRegion r2 = findDiceRegion(dice.displayDie2);

        float diceSize = 56f;
        float d1x = x + w / 2f - diceSize - 10f;
        float d2x = x + w / 2f + 10f;
        float dy = y + 40f;

        batch.setColor(Color.WHITE);
        if (r1 != null) {
            batch.draw(r1, d1x, dy, diceSize / 2f, diceSize / 2f, diceSize, diceSize, 1f, 1f, -dice.spinAngle);
        }
        if (r2 != null) {
            batch.draw(r2, d2x, dy, diceSize / 2f, diceSize / 2f, diceSize, diceSize, 1f, 1f, dice.spinAngle);
        }

        String labelText;
        Color labelColor;
        if (dice.rolling) {
            labelText = "Rolling...";
            labelColor = GOLD;
        } else {
            int total = dice.getTotal();
            labelText = dice.isDoubles() ? ("Total: " + total + " (DOUBLES!)") : ("Total: " + total);
            labelColor = dice.isDoubles() ? GOLD : LIGHT_TEXT;
        }
        smallFont.setColor(labelColor);
        smallFont.draw(batch, labelText, x + 6f, y + 24f, w - 12f, Align.center, false);
    }

    private void drawCardInfoBox(float x, float y, float w, float h) {
        if (state.lastCardTitle != null && !state.lastCardTitle.isEmpty()) {
            if (opportunityRegion != null) {
                batch.setColor(1f, 1f, 1f, 0.22f);
                batch.draw(opportunityRegion, x + w - 48f, y + 8f, 40f, 40f);
                batch.setColor(Color.WHITE);
            }
            mediumFont.getData().setScale(0.72f);
            mediumFont.setColor(GOLD);
            mediumFont.draw(batch, state.lastCardTitle, x + 8f, y + h - 12f, w - 16f, Align.center, true);
            mediumFont.getData().setScale(1f);

            smallFont.setColor(LIGHT_TEXT);
            smallFont.draw(batch, state.lastCardText, x + 10f, y + h - 48f, w - 20f, Align.center, true);
        } else {
            smallFont.setColor(GOLD);
            smallFont.draw(batch, "TURN #" + state.turnNumber, x + 8f, y + h - 14f, w - 16f, Align.center, false);

            smallFont.setColor(MUTED_TEXT);
            smallFont.draw(batch, "Click any board tile to inspect its deed card, build houses, or mortgage.",
                    x + 10f, y + h - 42f, w - 20f, Align.center, true);
        }
    }

    private void drawTokenRings() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < state.playerEntities.size; i++) {
            Entity e = state.playerEntities.get(i);
            PlayerComponent player = Mappers.PLAYER.get(e);
            if (player.bankrupt) {
                continue;
            }
            PositionComponent pos = Mappers.POSITION.get(e);
            float cx = pos.x + pos.width / 2f;
            float cy = pos.y + pos.height / 2f;

            boolean isCurrent = (i == state.currentPlayerIndex);
            if (isCurrent) {
                float pulse = 20f + MathUtils.sin(pulseTime * 5f) * 2.5f;
                shapeRenderer.setColor(GOLD.r, GOLD.g, GOLD.b, 0.85f);
                shapeRenderer.circle(cx, cy, pulse, 24);
            }
            shapeRenderer.setColor(player.badgeColor.r, player.badgeColor.g, player.badgeColor.b, 0.92f);
            shapeRenderer.circle(cx, cy, 17f, 24);

            shapeRenderer.setColor(0.08f, 0.16f, 0.12f, 0.92f);
            shapeRenderer.circle(cx, cy, 14f, 24);
        }
        shapeRenderer.end();
    }

    private void drawPlayerTokensAndEffects() {
        batch.begin();

        // Player tokens
        for (int i = 0; i < state.playerEntities.size; i++) {
            Entity e = state.playerEntities.get(i);
            PlayerComponent player = Mappers.PLAYER.get(e);
            if (player.bankrupt) {
                continue;
            }
            PositionComponent pos = Mappers.POSITION.get(e);
            TextureComponent tex = Mappers.TEXTURE.get(e);
            if (tex != null && tex.region != null) {
                float aspect = (float) tex.region.getRegionWidth() / Math.max(1f, tex.region.getRegionHeight());
                float maxDim = 26f;
                float drawW = (aspect >= 1f) ? maxDim : maxDim * aspect;
                float drawH = (aspect >= 1f) ? maxDim / aspect : maxDim;
                batch.setColor(Color.WHITE);
                batch.draw(tex.region,
                        pos.x + (pos.width - drawW) / 2f,
                        pos.y + (pos.height - drawH) / 2f,
                        drawW, drawH);
            }
        }

        // Coin particle bursts
        for (int i = 0; i < particleEntities.size(); i++) {
            ParticleComponent pc = Mappers.PARTICLE.get(particleEntities.get(i));
            if (pc.effect != null) {
                pc.effect.draw(batch);
            }
        }

        // Floating cash/status popups
        for (int i = 0; i < floatingEntities.size(); i++) {
            Entity e = floatingEntities.get(i);
            FloatingTextComponent ft = Mappers.FLOATING_TEXT.get(e);
            PositionComponent pos = Mappers.POSITION.get(e);
            float alpha = MathUtils.clamp(1f - (ft.elapsed / ft.duration), 0f, 1f);

            mediumFont.getData().setScale(0.85f);
            mediumFont.setColor(0f, 0f, 0f, alpha * 0.75f);
            layout.setText(mediumFont, ft.text);
            mediumFont.draw(batch, ft.text, pos.x - layout.width / 2f + 1.5f, pos.y - 1.5f);

            mediumFont.setColor(ft.color.r, ft.color.g, ft.color.b, alpha);
            mediumFont.draw(batch, ft.text, pos.x - layout.width / 2f, pos.y);
            mediumFont.getData().setScale(1f);
        }

        batch.end();
    }

    private TextureRegion findDiceRegion(int value) {
        TextureRegion region = atlas.findRegion("dice_" + value);
        if (region == null) {
            region = atlas.findRegion("dice", value);
        }
        return region;
    }

    public void dispose() {
        shapeRenderer.dispose();
    }
}
