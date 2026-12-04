package pzmod.staircast;

import me.zed_0xff.zombie_buddy.Patch;
import zombie.characters.IsoPlayer;
import zombie.iso.Vector3;

public class Patch_LightingJNI {
    @Patch(className = "zombie.iso.LightingJNI", methodName = "checkPlayerTorches")
    public static class Patch_checkPlayerTorches {
        @Patch.OnEnter
        public static void enter(
                @Patch.Local("backupPos") Vector3 backupPos,
                @Patch.Argument(0) IsoPlayer player,
                @Patch.Argument(1) int playerIndex)
        {
            if (Mod.instance.disabled) {
                return;
            }
            try {
                if (Mod.DEBUG) Mod.instance.trace("LightingJNI::checkPlayerTorches");

                if (player == null) {
                    return;
                }
                int playerIdx = playerIndex;
                if (Game.isClient()) {
                    if (player != IsoPlayer.getInstance()) {
                        return;
                    }
                    playerIdx = IsoPlayer.getPlayerIndex();
                }
                var ffs = FakeFrameState.getActive(playerIdx);
                if (ffs != null && ffs.renderLighting) {
                    backupPos = player.getPosition(new Vector3());
                    FakeFrameState.applyPos(player, ffs.fakePos);
                }
            } catch (Throwable t) {
                FakeFrameState.recoverFromError(t);
            }
        }

        @Patch.OnExit(onThrowable = Throwable.class)
        public static void exit(@Patch.Local("backupPos") Vector3 backupPos, @Patch.Argument(0) IsoPlayer player) {
            if (Mod.instance.disabled) {
                return;
            }
            if (backupPos != null) {
                try {
                    FakeFrameState.applyPos(player, backupPos);
                } catch (Throwable t) {
                    FakeFrameState.recoverFromError(t);
                }
            }
        }
    }

    @Patch(className = "zombie.iso.LightingJNI", methodName = "updatePlayer")
    public static class Patch_updatePlayer {
        @Patch.OnEnter
        public static void enter(@Patch.Local("backupPos") Vector3 backupPos, @Patch.Argument(0) int playerIndex) {
            if (Mod.instance.disabled) {
                return;
            }
            try {
                if (Mod.DEBUG) Mod.instance.trace("LightingJNI::updatePlayer");

                var ffs = FakeFrameState.getActive(playerIndex);
                if (ffs != null) {
                    var player = IsoPlayer.players[playerIndex];
                    if (player != null && ffs.renderLighting) {
                        backupPos = player.getPosition(new Vector3());
                        FakeFrameState.applyPos(player, ffs.fakePos);
                    }
                }
            } catch (Throwable t) {
                FakeFrameState.recoverFromError(t);
            }
        }

        @Patch.OnExit(onThrowable = Throwable.class)
        public static void exit(@Patch.Local("backupPos") Vector3 backupPos, @Patch.Argument(0) int playerIndex) {
            if (Mod.instance.disabled) {
                return;
            }
            if (backupPos != null) {
                try {
                    FakeFrameState.applyPos(IsoPlayer.players[playerIndex], backupPos);
                } catch (Throwable t) {
                    FakeFrameState.recoverFromError(t);
                }
            }
        }
    }
}
