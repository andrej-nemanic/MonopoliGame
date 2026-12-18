package si.um.feri.monopoli.ecs;

/** Decoupled audio callback interface so ECS systems do not depend directly on MonopoliGame. */
public interface AudioHooks {
    void playDiceRoll();
    void playCashWin();
    void playStep();
    void playCardFlip();
}
