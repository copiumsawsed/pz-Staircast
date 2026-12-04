package pzmod.staircast;

import zombie.CombatManager;
import zombie.characters.IsoGameCharacter;
import zombie.core.PerformanceSettings;
import zombie.debug.BooleanDebugOption;
import zombie.debug.options.IDebugOptionGroup;
import zombie.debug.options.OptionGroup;
import zombie.iso.*;
import zombie.iso.SpriteDetails.IsoFlagType;
import zombie.iso.SpriteDetails.IsoObjectType;
import zombie.network.GameClient;

public final class Game {
    private static final ClassField field_drawWorld = new ClassField(IsoWorld.class, "drawWorld");
    // Removed in 42.23 along with the legacy renderer.
    private static final ClassField field_fboRenderChunk = new ClassField(PerformanceSettings.class, "fboRenderChunk");
    private static final ClassField field_objectX = new ClassField(IsoMovingObject.class, "x");
    private static final ClassField field_objectY = new ClassField(IsoMovingObject.class, "y");
    private static final ClassField field_objectZ = new ClassField(IsoMovingObject.class, "z");

    public static IsoGameCharacter getCamChar(IsoCamera.FrameState fs) {
        return fs.camCharacter;
    }

    public static IsoGameCharacter getCamChar() {
        return IsoCamera.getCameraCharacter();
    }

    public static void setCamCharPos(IsoCamera.FrameState fs, float x, float y, float z) {
        fs.camCharacterX = x;
        fs.camCharacterY = y;
        fs.camCharacterZ = z;
    }

    public static void setCamCharSquare(IsoCamera.FrameState fs, IsoGridSquare square) {
        fs.camCharacterSquare = square;
    }

    public static IsoGridSquare getCamCharSquare(IsoCamera.FrameState fs) {
        return fs.camCharacterSquare;
    }

    public static Vector3 getCamCharPos(IsoCamera.FrameState fs) {
        return new Vector3(fs.camCharacterX, fs.camCharacterY, fs.camCharacterZ);
    }

    public static boolean getDrawWorld(IsoWorld world) {
        return field_drawWorld.getBoolean(world, false);
    }

    public static boolean isClient() {
        return GameClient.client;
    }

    public static boolean isRendererSupported() {
        return field_fboRenderChunk.getBoolean(true);
    }

    public static OptionGroup createOptionGroup(IDebugOptionGroup parent, String name) {
        return new OptionGroup(parent, name);
    }

    public static BooleanDebugOption newOption(IDebugOptionGroup parentGroup, String name, boolean defaultValue) {
        return BooleanDebugOption.newOption(parentGroup, name, defaultValue);
    }

    public static BooleanDebugOption newDebugOnlyOption(IDebugOptionGroup parentGroup, String name, boolean defaultValue) {
        return BooleanDebugOption.newDebugOnlyOption(parentGroup, name, defaultValue);
    }

    public static Vector3 getBoneWorldPos(IsoMovingObject target, String boneName, Vector3 bonePos) {
        return CombatManager.getBoneWorldPos(target, boneName, bonePos);
    }

    public static boolean squareHas(IsoGridSquare square, IsoObjectType type) {
        return square.has(type);
    }

    public static boolean squareHas(IsoGridSquare square, IsoFlagType flag) {
        return square.has(flag);
    }

    public static void setSquareProperty(IsoGridSquare square, IsoFlagType flag, boolean set) {
        if (set == !squareHas(square, flag)) {
            if (set) {
                square.getProperties().set(flag);
            } else {
                square.getProperties().unset(flag);
            }
        }
    }

    public static void assignRoomId(IsoGridSquare square, long roomId) {
        square.roomId = roomId;
    }

    public static void setPos(IsoMovingObject o, float x, float y, float z) {
        if (!field_objectX.setFloat(o, x)) o.setX(x);
        if (!field_objectY.setFloat(o, y)) o.setY(y);
        if (!field_objectZ.setFloat(o, z)) o.setZ(z);
    }

    public static void setLastPos(IsoMovingObject o, float x, float y, float z) {
        o.setLastX(x);
        o.setLastY(y);
        o.setLastZ(z);
    }
}
