package pzmod.staircast;

import zombie.characters.IsoGameCharacter;
import zombie.characters.IsoPlayer;
import zombie.debug.DebugLog;
import zombie.debug.DebugType;
import zombie.iso.IsoCamera;
import zombie.iso.IsoGridSquare;
import zombie.iso.SpriteDetails.IsoFlagType;
import zombie.iso.Vector3;

public class FakeFrameState {
    public static FakeFrameState[] frameState = new FakeFrameState[4];

    public Vector3 realPos = new Vector3();
    public Vector3 fakePos = new Vector3();
    public IsoGridSquare realSquare;
    public IsoGridSquare fakeSquare;
    public IsoGridSquare fakeRoomSquare;
    public Boolean isFakeSquareExterior;
    public int frameCounter;
    public boolean renderLighting;
    public boolean rendering;
    public float lastViewpointZ;

    public static boolean isActiveFrame(int playerIndex) {
        if (Mod.instance.disabled || playerIndex < 0 || playerIndex >= frameState.length || !Game.isRendererSupported()) {
            return false;
        }
        return frameState[playerIndex] != null && frameState[playerIndex].frameCounter == IsoCamera.frameState.frameCount;
    }

    public static FakeFrameState getActive(int playerIndex) {
        if (isActiveFrame(playerIndex)) {
            return get(playerIndex);
        }
        return null;
    }

    public static FakeFrameState get(int playerIndex) {
        return frameState[playerIndex];
    }

    public static void applyPos(IsoGameCharacter c, Vector3 pos) {
        Game.setPos(c, pos.x, pos.y, pos.z);
    }

    public static void applyCurrentSquare(IsoGameCharacter c, IsoGridSquare square) {
        c.setCurrent(square);
    }

    public static Boolean applySquareProperties(IsoGridSquare dst, IsoGridSquare src) {
        if (dst.room == null && src.room != null) {
            dst.room = src.room;
            Game.assignRoomId(dst, src.getRoomID());
            var isExterior = Game.squareHas(dst, IsoFlagType.exterior);
            if (isExterior) {
                Game.setSquareProperty(dst, IsoFlagType.exterior, false);
            }
            return isExterior;
        }
        return null;
    }

    public static void applyPosAndSquare(IsoGameCharacter c, Vector3 pos, IsoGridSquare square) {
        applyPos(c, pos);
        applyCurrentSquare(c, square);
    }

    public static void applyPosAndSquare(IsoCamera.FrameState fs, Vector3 pos, IsoGridSquare square) {
        Game.setCamCharPos(fs, pos.x, pos.y, pos.z);
        Game.setCamCharSquare(fs, square);
    }

    public static void resetSquareProperties(IsoGridSquare square, boolean exterior) {
        if (Mod.instance.debugOptions.assignRoomPermanently.getValue()) {
            return;
        }
        square.room = null;
        Game.assignRoomId(square, -1);
        if (exterior) {
            Game.setSquareProperty(square, IsoFlagType.exterior, true);
        }
    }

    public void applyFakeSquareProperties(IsoGridSquare src) {
        if (isFakeSquareExterior == null) {
            isFakeSquareExterior = applySquareProperties(fakeSquare, src);
        }
    }

    public void resetFakeSquareProperties() {
        if (fakeSquare != null && isFakeSquareExterior != null) {
            resetSquareProperties(fakeSquare, isFakeSquareExterior);
            isFakeSquareExterior = null;
        }
    }

    public void revert(IsoCamera.FrameState fs, IsoGameCharacter camChar) {
        rendering = false;
        if (camChar != null) {
            applyPosAndSquare(camChar, realPos, realSquare);
            Game.setLastPos(camChar, realPos.x, realPos.y, realPos.z);
        }
        if (fs != null) {
            applyPosAndSquare(fs, realPos, realSquare);
        }
        resetFakeSquareProperties();
    }

    public static void recoverFromError(Throwable t) {
        if (Mod.instance.disabled) {
            return;
        }
        Mod.instance.disable();
        if (t != null) {
            t.printStackTrace();
        }
        try {
            var fs = IsoCamera.frameState;
            if (fs != null) {
                for (int i = 0; i < frameState.length; ++i) {
                    var ffs = frameState[i];
                    if (ffs != null && ffs.frameCounter == fs.frameCount) {
                        ffs.frameCounter = 0;
                        if (i == fs.playerIndex) {
                            ffs.revert(fs, Game.getCamChar(fs));
                        } else {
                            ffs.revert(null, IsoPlayer.players[i]);
                        }
                    }
                }
            }
        } catch (Throwable tt) {
            System.err.println("[Staircast] Failed to recover from error");
            tt.printStackTrace();
        }
        DebugLog.log(DebugType.Mod, "[Staircast] Mod disabled due to an error");
    }

    public void renderBegin() {
        if (!rendering) {
            rendering = true;
            var fs = IsoCamera.frameState;
            applyFakeSquareProperties(fakeRoomSquare);
            applyPosAndSquare(fs, fakePos, fakeSquare);
            applyPosAndSquare(Game.getCamChar(fs), fakePos, fakeSquare);
        }
    }

    public void renderEnd() {
        if (rendering) {
            rendering = false;
            resetFakeSquareProperties();
            var fs = IsoCamera.frameState;
            applyPosAndSquare(fs, realPos, realSquare);
            applyPosAndSquare(Game.getCamChar(fs), realPos, realSquare);
        }
    }
}
