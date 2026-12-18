package si.um.feri.monopoli.ecs.system;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.utils.Array;

import si.um.feri.monopoli.ecs.Mappers;
import si.um.feri.monopoli.ecs.component.FloatingTextComponent;
import si.um.feri.monopoli.ecs.component.ParticleComponent;
import si.um.feri.monopoli.ecs.component.PositionComponent;

/** Ashley system updating transient visual effects (floating cash text and coin particle bursts). */
public class EffectsSystem extends EntitySystem {

    private ImmutableArray<Entity> floatingEntities;
    private ImmutableArray<Entity> particleEntities;
    private final Array<Entity> toRemove = new Array<>();

    @Override
    public void addedToEngine(Engine engine) {
        floatingEntities = engine.getEntitiesFor(Family.all(FloatingTextComponent.class, PositionComponent.class).get());
        particleEntities = engine.getEntitiesFor(Family.all(ParticleComponent.class).get());
    }

    @Override
    public void update(float deltaTime) {
        toRemove.clear();

        for (int i = 0; i < floatingEntities.size(); i++) {
            Entity entity = floatingEntities.get(i);
            FloatingTextComponent ft = Mappers.FLOATING_TEXT.get(entity);
            PositionComponent pos = Mappers.POSITION.get(entity);

            ft.elapsed += deltaTime;
            pos.y += ft.velocityY * deltaTime;
            if (ft.elapsed >= ft.duration) {
                toRemove.add(entity);
            }
        }

        for (int i = 0; i < particleEntities.size(); i++) {
            Entity entity = particleEntities.get(i);
            ParticleComponent pc = Mappers.PARTICLE.get(entity);
            if (pc.effect == null) {
                toRemove.add(entity);
                continue;
            }
            pc.effect.update(deltaTime);
            if (pc.effect.isComplete()) {
                pc.effect.dispose();
                pc.effect = null;
                toRemove.add(entity);
            }
        }

        for (int i = 0; i < toRemove.size; i++) {
            getEngine().removeEntity(toRemove.get(i));
        }
    }

    public void disposeParticles() {
        if (particleEntities == null) {
            return;
        }
        for (int i = 0; i < particleEntities.size(); i++) {
            ParticleComponent pc = Mappers.PARTICLE.get(particleEntities.get(i));
            if (pc.effect != null) {
                pc.effect.dispose();
                pc.effect = null;
            }
        }
    }
}
