package com.buildwithoutreason.villagersalive.mixin;

import com.buildwithoutreason.villagersalive.behavior.ReactionHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.JukeboxSongPlayer;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Publishes a music event when a song starts and every five seconds while it keeps playing. */
@Mixin(JukeboxSongPlayer.class)
public abstract class JukeboxSongPlayerMixin {
    @Shadow @Final private BlockPos blockPos;
    @Shadow private long ticksSinceSongStarted;

    @Shadow public abstract boolean isPlaying();

    @Inject(method = "play", at = @At("TAIL"))
    private void villagersalive$play(LevelAccessor level, Holder<JukeboxSong> song, CallbackInfo callback) {
        if (level instanceof ServerLevel server && isPlaying()) ReactionHooks.music(server, blockPos);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void villagersalive$tick(LevelAccessor level, BlockState state, CallbackInfo callback) {
        if (level instanceof ServerLevel server && isPlaying() && ticksSinceSongStarted % 100 == 99) ReactionHooks.music(server, blockPos);
    }
}
