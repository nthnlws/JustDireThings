package com.direwolf20.justdirethings.mixin;

import com.direwolf20.justdirethings.compat.attachments.AttachmentStore;
import com.direwolf20.justdirethings.compat.attachments.IAttachmentHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntity.class)
public abstract class AttachmentBlockEntityMixin implements IAttachmentHolder {
    @Unique
    private AttachmentStore justdirethings$attachments;

    @Override
    public AttachmentStore justdirethings$getAttachments() {
        if (justdirethings$attachments == null) {
            justdirethings$attachments = new AttachmentStore(this);
        }
        return justdirethings$attachments;
    }

    @Inject(method = "saveAdditional", at = @At("RETURN"))
    private void justdirethings$saveAttachments(ValueOutput output, CallbackInfo ci) {
        if (justdirethings$attachments != null) {
            justdirethings$attachments.save(output);
        }
    }

    @Inject(method = "loadAdditional", at = @At("RETURN"))
    private void justdirethings$loadAttachments(ValueInput input, CallbackInfo ci) {
        justdirethings$getAttachments().load(input);
    }
}
