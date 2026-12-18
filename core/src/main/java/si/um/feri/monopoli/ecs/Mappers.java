package si.um.feri.monopoli.ecs;

import com.badlogic.ashley.core.ComponentMapper;

import si.um.feri.monopoli.ecs.component.DiceComponent;
import si.um.feri.monopoli.ecs.component.FloatingTextComponent;
import si.um.feri.monopoli.ecs.component.MovementComponent;
import si.um.feri.monopoli.ecs.component.ParticleComponent;
import si.um.feri.monopoli.ecs.component.PlayerComponent;
import si.um.feri.monopoli.ecs.component.PositionComponent;
import si.um.feri.monopoli.ecs.component.TextureComponent;
import si.um.feri.monopoli.ecs.component.TileComponent;

/** Centralized Ashley ComponentMappers for O(1) component lookups in all systems. */
public final class Mappers {

    public static final ComponentMapper<PositionComponent> POSITION = ComponentMapper.getFor(PositionComponent.class);
    public static final ComponentMapper<TextureComponent> TEXTURE = ComponentMapper.getFor(TextureComponent.class);
    public static final ComponentMapper<TileComponent> TILE = ComponentMapper.getFor(TileComponent.class);
    public static final ComponentMapper<PlayerComponent> PLAYER = ComponentMapper.getFor(PlayerComponent.class);
    public static final ComponentMapper<MovementComponent> MOVEMENT = ComponentMapper.getFor(MovementComponent.class);
    public static final ComponentMapper<DiceComponent> DICE = ComponentMapper.getFor(DiceComponent.class);
    public static final ComponentMapper<FloatingTextComponent> FLOATING_TEXT = ComponentMapper.getFor(FloatingTextComponent.class);
    public static final ComponentMapper<ParticleComponent> PARTICLE = ComponentMapper.getFor(ParticleComponent.class);

    private Mappers() {
    }
}
