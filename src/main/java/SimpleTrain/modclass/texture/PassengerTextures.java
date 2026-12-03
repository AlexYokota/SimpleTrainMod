package SimpleTrain.modclass.texture;

import necesse.engine.GameLog;
import necesse.gfx.gameTexture.GameTexture;

public class PassengerTextures {
    public static GameTexture passengerwagon;
    public static GameTexture passengerwagon_shadow;
    public static GameTexture[] passengerwagon_mask;

    public static void load() {
        passengerwagon = GameTexture.fromFile("mobs/passengerwagon");
        passengerwagon_shadow = GameTexture.fromFile("mobs/passengerwagon_shadow");
        GameTexture maskSprites = GameTexture.fromFile("mobs/passengerwagonmask");
        int maskCount = maskSprites.getHeight() / 64;
        if (maskCount < 1) {
            GameLog.warn.println("SimpleTrain: mobs/passengerwagonmask.png is " + maskSprites.getHeight() + "px tall, expected a multiple of 64.");
            maskCount = 1;
        }
        passengerwagon_mask = new GameTexture[maskCount];
        for (int i = 0; i < maskCount; i++) {
            passengerwagon_mask[i] = new GameTexture(maskSprites, 0, i, 64);
        }
    }
}