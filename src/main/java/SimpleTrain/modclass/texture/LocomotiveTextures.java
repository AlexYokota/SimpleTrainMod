package SimpleTrain.modclass.texture;

import necesse.gfx.gameTexture.GameTexture;

public class LocomotiveTextures {
    public static GameTexture locomotive;
    public static GameTexture locomotive_shadow;
    public static GameTexture[] locomotive_mask;

    public static void load() {
        locomotive = GameTexture.fromFile("mobs/locomotive");
        locomotive_shadow = GameTexture.fromFile("mobs/locomotive_shadow");
        GameTexture maskSprites = GameTexture.fromFile("mobs/locomotivemask");
        int maskCount = maskSprites.getHeight() / 64;
        locomotive_mask = new GameTexture[maskCount];
        for (int i = 0; i < maskCount; i++) {
            locomotive_mask[i] = new GameTexture(maskSprites, 0, i, 64);
        }
    }
}