package pzmod.staircast;

import me.zed_0xff.zombie_buddy.Patch;
import zombie.characters.IsoPlayer;
import zombie.iso.IsoCamera;
import zombie.iso.IsoGridSquare;
import zombie.iso.Vector3;

public class Patch_WeatherFxMask {
    @Patch(className = "zombie.iso.weather.fx.WeatherFxMask", methodName = "initMask", warmUp = true)
    public static class Patch_initMask {
        @Patch.OnEnter
        public static void enter(
                @Patch.Local("backupPos") Vector3 backupPos,
                @Patch.Local("backupSquare") IsoGridSquare backupSquare)
        {
            if (Mod.instance.disabled) {
                return;
            }
            try {
                if (Mod.DEBUG) Mod.instance.trace("WeatherFxMask::initMask");

                var ffs = FakeFrameState.getActive(IsoCamera.frameState.playerIndex);
                if (ffs != null) {
                    var camChar = Game.getCamChar(IsoCamera.frameState);
                    backupPos = camChar.getPosition(new Vector3());
                    backupSquare = camChar.getCurrentSquare();
                    ffs.applyFakeSquareProperties(ffs.fakeRoomSquare);
                    FakeFrameState.applyPosAndSquare(camChar, ffs.fakePos, ffs.fakeSquare);
                }
            } catch (Throwable t) {
                FakeFrameState.recoverFromError(t);
            }
        }

        @Patch.OnExit(onThrowable = Throwable.class)
        public static void exit(
                @Patch.Local("backupPos") Vector3 backupPos,
                @Patch.Local("backupSquare") IsoGridSquare backupSquare)
        {
            if (Mod.instance.disabled) {
                return;
            }
            if (backupPos != null) {
                try {
                    FakeFrameState.applyPosAndSquare(Game.getCamChar(IsoCamera.frameState), backupPos, backupSquare);
                    var ffs = FakeFrameState.get(IsoCamera.frameState.playerIndex);
                    if (ffs != null && !ffs.rendering) {
                        ffs.resetFakeSquareProperties();
                    }
                } catch (Throwable t) {
                    FakeFrameState.recoverFromError(t);
                }
            }
        }
    }

    @Patch(className = "zombie.iso.weather.fx.WeatherFxMask", methodName = "renderFxMask", warmUp = true)
    public static class Patch_renderFxMask {
        @Patch.OnEnter
        public static void enter(
                @Patch.Local("backupPos") Vector3 backupPos,
                @Patch.Local("backupSquare") IsoGridSquare backupSquare,
                @Patch.Argument(0) int playerIndex)
        {
            if (Mod.instance.disabled) {
                return;
            }
            try {
                if (Mod.DEBUG) Mod.instance.trace("WeatherFxMask::renderFxMask");

                var ffs = FakeFrameState.getActive(playerIndex);
                if (ffs != null) {
                    var player = IsoPlayer.players[playerIndex];
                    backupPos = player.getPosition(new Vector3());
                    backupSquare = player.getCurrentSquare();
                    ffs.applyFakeSquareProperties(ffs.fakeRoomSquare);
                    ffs.applyFakeSquareProperties(ffs.realSquare);
                    FakeFrameState.applyPosAndSquare(player, ffs.fakePos, ffs.fakeSquare);

                    if (Mod.instance.debugOptions.testGracefulFailure.getValue()) {
                        throw new RuntimeException("StaircastGracefulFailure");
                    }
                }
            } catch (Throwable t) {
                FakeFrameState.recoverFromError(t);
            }
        }

        @Patch.OnExit(onThrowable = Throwable.class)
        public static void exit(
                @Patch.Local("backupPos") Vector3 backupPos,
                @Patch.Local("backupSquare") IsoGridSquare backupSquare,
                @Patch.Argument(0) int playerIndex)
        {
            if (Mod.instance.disabled) {
                return;
            }
            if (backupPos != null) {
                try {
                    var ffs = FakeFrameState.get(playerIndex);
                    if (ffs != null) {
                        ffs.resetFakeSquareProperties();
                    }
                    FakeFrameState.applyPosAndSquare(IsoPlayer.players[playerIndex], backupPos, backupSquare);
                } catch (Throwable t) {
                    FakeFrameState.recoverFromError(t);
                }
            }
        }
    }
}
