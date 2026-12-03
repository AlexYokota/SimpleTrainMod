package SimpleTrain.modclass.texture;

import necesse.gfx.gameTexture.GameTexture;

public class WagonTextures {
    public static GameTexture cargowagon;
    public static GameTexture cargowagon_shadow;

    public static void load() {
        cargowagon = GameTexture.fromFile("mobs/cargowagon");
        cargowagon_shadow = GameTexture.fromFile("mobs/cargowagon_shadow");
    }
}