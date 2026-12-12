package com.buildwithoutreason.villagersalive.mixin;

import com.buildwithoutreason.villagersalive.behavior.ReactionHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//#if MC >= 1.21
import net.minecraft.core.Holder;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.JukeboxSongPlayer;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Final;
//#else
//$ import net.minecraft.world.level.Level;
//$ import net.minecraft.world.level.block.entity.BlockEntity;
//$ import net.minecraft.world.level.block.entity.BlockEntityType;
//$ import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
//#endif

/** Publishes a music event when a song starts and every five seconds while it keeps playing. */
//#if MC >= 1.21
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
//#else
//$ @Mixin(JukeboxBlockEntity.class)
//$ public abstract class JukeboxSongPlayerMixin extends BlockEntity {
//$     @Shadow private long tickCount;
//$     @Shadow private long recordStartedTick;
//$     @Shadow private boolean isPlaying;
//$
//$     private JukeboxSongPlayerMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state); }
//$
//$     @Inject(method = "startPlaying", at = @At("TAIL"))
//$     private void villagersalive$play(CallbackInfo callback) {
//$         if (level instanceof ServerLevel server && isPlaying) ReactionHooks.music(server, worldPosition);
//$     }
//$
//$     @Inject(method = "tick", at = @At("TAIL"))
//$     private void villagersalive$tick(Level level, BlockPos pos, BlockState state, CallbackInfo callback) {
//$         if (level instanceof ServerLevel server && isPlaying && (tickCount - recordStartedTick) % 100 == 99) ReactionHooks.music(server, pos);
//$     }
//$ }
//#endif
